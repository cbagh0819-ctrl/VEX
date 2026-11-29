package com.vex.security.ui.locker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.vex.security.security.VaultCategory
import com.vex.security.security.VaultFileEntry
import com.vex.security.security.VexVaultManager
import com.vex.security.ui.components.VexDiagonalRibbonBackground
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexSecondaryButton
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun triggerBiometricAuth(
    context: Context,
    onSuccess: () -> Unit,
    onFailure: (String) -> Unit
) {
    val bm = context.getSystemService(Context.BIOMETRIC_SERVICE) as? BiometricManager
    val canAuth = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        bm?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
    } else {
        @Suppress("DEPRECATION")
        bm?.canAuthenticate()
    }
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
        onFailure("Biometric sensor unavailable or no fingerprint enrolled on device.")
        return
    }
    val builder = BiometricPrompt.Builder(context)
        .setTitle("VEX Private Vault")
        .setSubtitle("Verify biometric identity to unlock AES-256 vault")
        .setNegativeButton("Use PIN", ContextCompat.getMainExecutor(context)) { _, _ -> }

    builder.build().authenticate(
        CancellationSignal(),
        ContextCompat.getMainExecutor(context),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                ) {
                    onFailure(errString?.toString() ?: "Biometric authentication failed.")
                }
            }
        }
    )
}

@Composable
fun VexLockerScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasPin by remember { mutableStateOf(VexVaultManager.hasPinConfigured(context)) }
    var isUnlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var activeCategory by remember { mutableStateOf(VaultCategory.ALL) }
    var entries by remember { mutableStateOf<List<VaultFileEntry>>(emptyList()) }
    var previewEntry by remember { mutableStateOf<VaultFileEntry?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isUnlocked) {
        if (isUnlocked) {
            entries = VexVaultManager.getEntries(context)
        }
    }

    val multiFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                var addedCount = 0
                uris.forEach { uri ->
                    if (VexVaultManager.hideUri(context, uri) != null) {
                        addedCount++
                    }
                }
                entries = VexVaultManager.getEntries(context)
                Toast.makeText(
                    context,
                    "$addedCount file(s) encrypted with AES-256-GCM inside VEX Vault.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun submitPin() {
        if (pinInput.length < 6) {
            errorMsg = "Enter 6 digits"
            return
        }
        if (!hasPin) {
            VexVaultManager.setPin(context, pinInput)
            hasPin = true
            isUnlocked = true
            pinInput = ""
            errorMsg = null
            Toast.makeText(context, "Vault PIN configured!", Toast.LENGTH_SHORT).show()
        } else if (VexVaultManager.verifyPin(context, pinInput)) {
            isUnlocked = true
            pinInput = ""
            errorMsg = null
        } else {
            errorMsg = "Incorrect PIN. Try again."
            pinInput = ""
        }
    }

    // Secure Preview Modal
    if (previewEntry != null) {
        val item = previewEntry!!
        AlertDialog(
            onDismissRequest = {
                previewEntry = null
                previewBitmap = null
                previewText = null
            },
            containerColor = VexPlum,
            titleContentColor = VexWhite,
            textContentColor = VexLavender,
            title = {
                Text(
                    text = item.originalName,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = item.originalName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else if (previewText != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VexPlumDeep,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = previewText!!,
                                color = VexWhite,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "AES-256-GCM File decrypted in volatile RAM (${item.sizeBytes / 1024} KB • ${item.mimeType}).",
                            color = VexEmerald
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        previewEntry = null
                        previewBitmap = null
                        previewText = null
                    }
                ) {
                    Text("LOCK & CLOSE", color = VexCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (!isUnlocked) {
        VexDiagonalRibbonBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                VexSubScreenHeader(
                    title = "VEX LOCKER",
                    subtitle = "Zero-Knowledge Encrypted Vault",
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    VexPlumCard(
                        cornerRadius = 24.dp,
                        showWaveGlow = true,
                        waveColor = VexCrimson
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = VexCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(1.8.dp, VexCrimson),
                                modifier = Modifier.size(66.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.EnhancedEncryption,
                                        contentDescription = "Locked",
                                        tint = VexCrimson,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (hasPin) "UNLOCK PRIVATE VAULT" else "SET 6-DIGIT VAULT PIN",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 17.sp
                            )

                            if (errorMsg != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = errorMsg!!,
                                    color = VexCrimson,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 6-Box PIN Indicator Row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(6) { idx ->
                                    val filled = idx < pinInput.length
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = VexPlumSurfaceAlt,
                                        border = BorderStroke(
                                            1.4.dp,
                                            if (filled) VexCrimson else VexLavender.copy(alpha = 0.3f)
                                        ),
                                        modifier = Modifier.size(width = 40.dp, height = 46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (filled) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(11.dp)
                                                        .clip(CircleShape)
                                                        .background(VexWhite)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Numeric Keypad Grid
                            val keypadRows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("BACK", "0", "OK")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                keypadRows.forEach { row ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        row.forEach { key ->
                                            when (key) {
                                                "BACK" -> KeypadActionButton(
                                                    icon = Icons.AutoMirrored.Filled.Backspace,
                                                    bgColor = VexPlumSurfaceAlt,
                                                    onClick = {
                                                        errorMsg = null
                                                        if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                                                    }
                                                )
                                                "OK" -> KeypadActionButton(
                                                    icon = Icons.Default.Check,
                                                    bgColor = VexCrimson,
                                                    onClick = { submitPin() }
                                                )
                                                else -> KeypadDigitButton(
                                                    digit = key,
                                                    onClick = {
                                                        errorMsg = null
                                                        if (pinInput.length < 6) {
                                                            pinInput += key
                                                            if (pinInput.length == 6 && hasPin) {
                                                                submitPin()
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            VexSectionDivider(label = "OR")
                            Spacer(modifier = Modifier.height(12.dp))

                            VexSecondaryButton(
                                text = "Use Fingerprint to Unlock",
                                icon = Icons.Default.Fingerprint,
                                outlineColor = VexCrimson,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (!hasPin) {
                                        errorMsg = "Please set your 6-digit backup PIN first."
                                    } else {
                                        triggerBiometricAuth(
                                            context = context,
                                            onSuccess = {
                                                isUnlocked = true
                                                errorMsg = null
                                            },
                                            onFailure = { msg -> errorMsg = msg }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    } else {
        val visibleItems = remember(entries, activeCategory) {
            if (activeCategory == VaultCategory.ALL) entries
            else entries.filter { it.category == activeCategory }
        }
        val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

        Scaffold(
            containerColor = VexCanvas,
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { multiFilePicker.launch(arrayOf("*/*")) },
                    containerColor = VexCrimson,
                    contentColor = VexWhite,
                    shape = RoundedCornerShape(50),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = {
                        Text(
                            text = "HIDE FILES",
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                )
            }
        ) { innerPad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPad)
                    .background(VexCanvas)
            ) {
                VexSubScreenHeader(
                    title = "VEX LOCKER",
                    accentWord = "UNLOCKED",
                    subtitle = "AES-256-GCM Hardware KeyStore Encrypted",
                    onBack = onBack,
                    trailing = {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexCrimson,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { isUnlocked = false }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, null, tint = VexWhite, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "LOCK NOW",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                )

                // Category Filter Pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VaultCategory.entries) { category ->
                        val selected = activeCategory == category
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) VexCrimson else VexPlum,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { activeCategory = category }
                        ) {
                            Text(
                                text = category.label,
                                color = VexWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = VexCrimson,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "VAULT EMPTY",
                                color = VexPlum,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap '+ HIDE FILES' below to encrypt sensitive photos, videos, or documents inside your private AES-256 vault.",
                                color = VexLavender,
                                textAlign = TextAlign.Center,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(visibleItems, key = { it.id }) { entry ->
                            var menuOpen by remember { mutableStateOf(false) }
                            val typeIcon = when (entry.category) {
                                VaultCategory.PHOTOS -> Icons.Default.Image
                                VaultCategory.VIDEOS -> Icons.Default.Videocam
                                else -> Icons.Default.Description
                            }

                            VexPlumCard(
                                cornerRadius = 18.dp,
                                onClick = {
                                    scope.launch {
                                        val bytes = VexVaultManager.decryptEntryBytes(context, entry)
                                        if (bytes != null) {
                                            previewBitmap = if (entry.category == VaultCategory.PHOTOS) {
                                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                            } else null
                                            previewText = if (entry.mimeType.startsWith("text/")) {
                                                bytes.decodeToString().take(800)
                                            } else null
                                            previewEntry = entry
                                        }
                                    }
                                }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(VexPlumDeep),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = typeIcon,
                                            contentDescription = null,
                                            tint = VexLavender.copy(alpha = 0.55f),
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = VexCrimson.copy(alpha = 0.9f),
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Lock,
                                                    null,
                                                    tint = VexWhite,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.originalName,
                                                color = VexWhite,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${(entry.sizeBytes / 1024).coerceAtLeast(1)} KB • ${dateFormat.format(Date(entry.addedAtMillis))}",
                                                color = VexLavender,
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                        Box {
                                            IconButton(
                                                onClick = { menuOpen = true },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.MoreVert,
                                                    contentDescription = "Vault Menu",
                                                    tint = VexLavender,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            DropdownMenu(
                                                expanded = menuOpen,
                                                onDismissRequest = { menuOpen = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Decrypt & View") },
                                                    leadingIcon = { Icon(Icons.Default.LockOpen, null) },
                                                    onClick = {
                                                        menuOpen = false
                                                        scope.launch {
                                                            val bytes = VexVaultManager.decryptEntryBytes(context, entry)
                                                            if (bytes != null) {
                                                                previewBitmap = if (entry.category == VaultCategory.PHOTOS) {
                                                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                                } else null
                                                                previewEntry = entry
                                                            }
                                                        }
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Delete Permanently", color = VexCrimson) },
                                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = VexCrimson) },
                                                    onClick = {
                                                        menuOpen = false
                                                        scope.launch {
                                                            VexVaultManager.deleteEntry(context, entry)
                                                            entries = VexVaultManager.getEntries(context)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    VexStatusPill(text = "AES-256", color = VexEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = VexPlumSurfaceAlt,
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                color = VexWhite,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
        }
    }
}

@Composable
private fun KeypadActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VexWhite,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
