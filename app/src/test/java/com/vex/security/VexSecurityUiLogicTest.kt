package com.vex.security

import com.vex.security.security.VaultCategory
import com.vex.security.security.VexLockerCrypto
import com.vex.security.telecom.BombShieldManager
import com.vex.security.telecom.VcsProtectionTier
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.AEADBadTagException
import java.security.MessageDigest

class VexSecurityUiLogicTest {

    @Test
    fun `vcs protection tiers enforce stricter thresholds for ultra than medium and basic`() {
        assertTrue(VcsProtectionTier.ULTRA.callThreshold < VcsProtectionTier.MEDIUM.callThreshold)
        assertTrue(VcsProtectionTier.MEDIUM.callThreshold < VcsProtectionTier.BASIC.callThreshold)
        assertTrue(VcsProtectionTier.ULTRA.smsBurstThreshold <= VcsProtectionTier.MEDIUM.smsBurstThreshold)
        assertTrue(VcsProtectionTier.MEDIUM.smsBurstThreshold < VcsProtectionTier.BASIC.smsBurstThreshold)
    }

    @Test
    fun `bomb shield spam payload detector flags credential OTP phishing links`() {
        assertTrue(BombShieldManager.isSpamOtpPayload("Urgent verification OTP required: http://bit.ly/3xFake"))
        assertFalse(BombShieldManager.isSpamOtpPayload("Your bank OTP is 492811. Do not share it with anyone."))
        assertFalse(BombShieldManager.isSpamOtpPayload(null))
    }

    @Test
    fun `locker salted sha256 pin verification matches exact pin and rejects wrong pin`() {
        val salt = "c2FsdF92ZXhfMjAyNg=="
        val hashA = VexLockerCrypto.sha256Salted("258096", salt)
        val hashB = VexLockerCrypto.sha256Salted("258096", salt)
        val wrongHash = VexLockerCrypto.sha256Salted("123456", salt)

        assertEquals(64, hashA.length)
        assertEquals(hashA, hashB)
        assertNotEquals(hashA, wrongHash)
    }

    @Test
    fun `locker aes256 gcm round trip encrypts and decrypts payload cleanly`() {
        val rawKey = MessageDigest.getInstance("SHA-256").digest("vex-vault-unit-test-key".toByteArray())
        val key = VexLockerCrypto.buildKeyFromRawBytes(rawKey)
        val secretPayload = "VEX Zero-Knowledge Confidential Audit Report".toByteArray(Charsets.UTF_8)

        val (iv, cipherText) = VexLockerCrypto.encryptAesGcm(secretPayload, key)
        assertFalse(cipherText.contentEquals(secretPayload))

        val restored = VexLockerCrypto.decryptAesGcm(cipherText, iv, key)
        assertArrayEquals(secretPayload, restored)
    }

    @Test(expected = AEADBadTagException::class)
    fun `locker aes256 gcm rejects tampered ciphertext`() {
        val rawKey = MessageDigest.getInstance("SHA-256").digest("vex-vault-unit-test-key".toByteArray())
        val key = VexLockerCrypto.buildKeyFromRawBytes(rawKey)
        val (iv, cipherText) = VexLockerCrypto.encryptAesGcm("Sensitive Data".toByteArray(), key)

        val corrupted = cipherText.copyOf()
        corrupted[0] = (corrupted[0].toInt() xor 0xFF).toByte()
        VexLockerCrypto.decryptAesGcm(corrupted, iv, key)
    }

    @Test
    fun `locker classifies media files into Photos Videos or Documents accurately`() {
        assertEquals(VaultCategory.PHOTOS, VexLockerCrypto.classifyCategory("image/jpeg", "passport.jpg"))
        assertEquals(VaultCategory.VIDEOS, VexLockerCrypto.classifyCategory("video/mp4", "evidence.mp4"))
        assertEquals(VaultCategory.DOCUMENTS, VexLockerCrypto.classifyCategory("application/pdf", "contract.pdf"))
        assertEquals(VaultCategory.PHOTOS, VexLockerCrypto.classifyCategory("application/octet-stream", "scan.PNG"))
    }
}
