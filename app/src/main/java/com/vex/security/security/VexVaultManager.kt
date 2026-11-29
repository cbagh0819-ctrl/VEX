package com.vex.security.security

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

enum class VaultCategory(val label: String) {
    ALL("All"),
    PHOTOS("Photos"),
    VIDEOS("Videos"),
    DOCUMENTS("Documents")
}

data class VaultFileEntry(
    val id: String,
    val originalName: String,
    val mimeType: String,
    val category: VaultCategory,
    val sizeBytes: Long,
    val addedAtMillis: Long,
    val ivBase64: String,
    val encryptedFileName: String
)

/**
 * Pure JVM-testable cryptographic helper primitives for VEX Locker.
 */
object VexLockerCrypto {
    private const val GCM_TAG_BITS = 128

    fun sha256Salted(pin: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBase64.toByteArray(Charsets.UTF_8))
        val hash = digest.digest(pin.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun generateSaltBase64(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun encryptAesGcm(plainBytes: ByteArray, key: SecretKey): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val encrypted = cipher.doFinal(plainBytes)
        return cipher.iv to encrypted
    }

    fun decryptAesGcm(cipherBytes: ByteArray, iv: ByteArray, key: SecretKey): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(cipherBytes)
    }

    fun buildKeyFromRawBytes(raw32Bytes: ByteArray): SecretKey {
        require(raw32Bytes.size == 32) { "AES-256 requires a 32-byte key" }
        return SecretKeySpec(raw32Bytes, "AES")
    }

    fun classifyCategory(mimeType: String, fileName: String): VaultCategory {
        val lowerMime = mimeType.lowercase()
        val lowerName = fileName.lowercase()
        return when {
            lowerMime.startsWith("image/") ||
                lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
                lowerName.endsWith(".png") || lowerName.endsWith(".webp") -> VaultCategory.PHOTOS
            lowerMime.startsWith("video/") ||
                lowerName.endsWith(".mp4") || lowerName.endsWith(".mkv") ||
                lowerName.endsWith(".mov") || lowerName.endsWith(".webm") -> VaultCategory.VIDEOS
            else -> VaultCategory.DOCUMENTS
        }
    }
}

/**
 * Zero-Knowledge AES-256-GCM Encrypted File Vault Manager backed by AndroidKeyStore.
 */
object VexVaultManager {
    private const val PREFS_NAME = "vex_locker_prefs"
    private const val KEY_PIN_HASH = "vault_pin_hash"
    private const val KEY_PIN_SALT = "vault_pin_salt"
    private const val KEY_ENTRIES_JSON = "vault_entries_json"
    private const val KEYSTORE_ALIAS = "vex_locker_aes256_key"
    private const val VAULT_DIR = "vex_locker"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun vaultDir(context: Context): File =
        File(context.applicationContext.filesDir, VAULT_DIR).apply {
            if (!exists()) mkdirs()
        }

    fun hasPinConfigured(context: Context): Boolean =
        !prefs(context).getString(KEY_PIN_HASH, null).isNullOrBlank()

    fun setPin(context: Context, pin: String) {
        val salt = VexLockerCrypto.generateSaltBase64()
        val hash = VexLockerCrypto.sha256Salted(pin, salt)
        prefs(context).edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        val p = prefs(context)
        val salt = p.getString(KEY_PIN_SALT, null) ?: return false
        val expected = p.getString(KEY_PIN_HASH, null) ?: return false
        return VexLockerCrypto.sha256Salted(pin, salt) == expected
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun getEntries(context: Context): List<VaultFileEntry> {
        val json = prefs(context).getString(KEY_ENTRIES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val catName = obj.optString("category", VaultCategory.DOCUMENTS.name)
                VaultFileEntry(
                    id = obj.optString("id"),
                    originalName = obj.optString("originalName"),
                    mimeType = obj.optString("mimeType", "application/octet-stream"),
                    category = VaultCategory.entries.firstOrNull { it.name == catName } ?: VaultCategory.DOCUMENTS,
                    sizeBytes = obj.optLong("sizeBytes", 0L),
                    addedAtMillis = obj.optLong("addedAtMillis", System.currentTimeMillis()),
                    ivBase64 = obj.optString("ivBase64"),
                    encryptedFileName = obj.optString("encryptedFileName")
                )
            }.sortedByDescending { it.addedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveEntries(context: Context, entries: List<VaultFileEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(JSONObject().apply {
                put("id", entry.id)
                put("originalName", entry.originalName)
                put("mimeType", entry.mimeType)
                put("category", entry.category.name)
                put("sizeBytes", entry.sizeBytes)
                put("addedAtMillis", entry.addedAtMillis)
                put("ivBase64", entry.ivBase64)
                put("encryptedFileName", entry.encryptedFileName)
            })
        }
        prefs(context).edit().putString(KEY_ENTRIES_JSON, arr.toString()).apply()
    }

    suspend fun hideUri(context: Context, uri: Uri): VaultFileEntry? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            var name = "Vault_Item_${System.currentTimeMillis()}"
            var size = 0L
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val ni = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val si = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (ni >= 0 && !cursor.isNull(ni)) name = cursor.getString(ni)
                    if (si >= 0 && !cursor.isNull(si)) size = cursor.getLong(si)
                }
            }
            val mimeType = resolver.getType(uri) ?: "application/octet-stream"
            val plainBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
            if (size <= 0L) size = plainBytes.size.toLong()

            val (iv, cipherBytes) = VexLockerCrypto.encryptAesGcm(plainBytes, getOrCreateKey())
            val id = UUID.randomUUID().toString()
            val encFileName = "enc_$id.vexvault"
            File(vaultDir(context), encFileName).writeBytes(cipherBytes)

            val entry = VaultFileEntry(
                id = id,
                originalName = name,
                mimeType = mimeType,
                category = VexLockerCrypto.classifyCategory(mimeType, name),
                sizeBytes = size,
                addedAtMillis = System.currentTimeMillis(),
                ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP),
                encryptedFileName = encFileName
            )
            val updated = listOf(entry) + getEntries(context)
            saveEntries(context, updated)
            entry
        } catch (_: Exception) {
            null
        }
    }

    suspend fun decryptEntryBytes(context: Context, entry: VaultFileEntry): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val file = File(vaultDir(context), entry.encryptedFileName)
            if (!file.exists()) return@withContext null
            val cipherBytes = file.readBytes()
            val iv = Base64.decode(entry.ivBase64, Base64.NO_WRAP)
            VexLockerCrypto.decryptAesGcm(cipherBytes, iv, getOrCreateKey())
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteEntry(context: Context, entry: VaultFileEntry) = withContext(Dispatchers.IO) {
        try {
            File(vaultDir(context), entry.encryptedFileName).delete()
        } catch (_: Exception) {}
        saveEntries(context, getEntries(context).filterNot { it.id == entry.id })
    }
}
