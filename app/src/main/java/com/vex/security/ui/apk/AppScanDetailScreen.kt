package com.vex.security.ui.apk

import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.scanner.ApkScanManager
import com.vex.security.ui.components.ThreatExplanationCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexScoreProgressBar
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppScanDetailScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scanResult = ApkScanManager.lastScannedResult

    var permsExpanded by remember { mutableStateOf(true) }
    var certExpanded by remember { mutableStateOf(true) }
    var appIconBmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var certDigest by remember { mutableStateOf("Calculating SHA-256 certificate digest...") }
    var appLabel by remember { mutableStateOf(scanResult?.metadata?.fileName ?: "Analyzed Package") }

    LaunchedEffect(scanResult?.packageName) {
        val pkgName = scanResult?.packageName
        if (!pkgName.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                try {
                    val pm = context.packageManager
                    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        PackageManager.GET_SIGNING_CERTIFICATES
                    } else {
                        @Suppress("DEPRECATION")
                        PackageManager.GET_SIGNATURES
                    }
                    val info = pm.getPackageInfo(pkgName, flags)
                    appLabel = info.applicationInfo?.loadLabel(pm)?.toString() ?: pkgName
                    appIconBmp = info.applicationInfo?.loadIcon(pm)?.let { drawableToBitmap(it) }

                    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
                    } else {
                        @Suppress("DEPRECATION")
                        info.signatures?.firstOrNull()?.toByteArray()
                    }
                    certDigest = if (sigBytes != null) {
                        MessageDigest.getInstance("SHA-256")
                            .digest(sigBytes)
                            .joinToString(":") { "%02X".format(it) }
                    } else {
                        scanResult.metadata.sha256 ?: "EXTERNAL_APK_SIGNATURE_UNAVAILABLE"
                    }
                } catch (_: Exception) {
                    certDigest = scanResult?.metadata?.sha256 ?: "APK_FILE_HASH_UNAVAILABLE"
                }
            }
        } else {
            certDigest = scanResult?.metadata?.sha256 ?: "APK_SHA256_PENDING"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "APP SCAN",
            accentWord = "DETAIL",
            subtitle = "Manifest, Certificate & Behavioral Risk Report",
            onBack = onBack
        )

        if (scanResult == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Select an app or APK from APK & App Check first.",
                    color = VexLavender
                )
            }
            return
        }

        val accent = riskLevelColor(scanResult.riskLevel)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. App Summary Hero Card
            item {
                VexPlumCard(
                    cornerRadius = 22.dp,
                    showWaveGlow = true,
                    waveColor = accent
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VexPlumSurfaceAlt,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (appIconBmp != null) {
                                        Image(
                                            bitmap = appIconBmp!!.asImageBitmap(),
                                            contentDescription = appLabel,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Android,
                                            contentDescription = null,
                                            tint = VexWhite,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))
                            VexPlumVerticalDivider(height = 48.dp)
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = appLabel,
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = scanResult.packageName ?: scanResult.metadata.fileName,
                                    color = VexLavender,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Version ${scanResult.versionName ?: "1.0"} (Build ${scanResult.versionCode})",
                                    color = VexLavender.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        VexScoreProgressBar(
                            label = "RISK SCORE",
                            score = scanResult.riskScore,
                            color = accent
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VexStatusPill(
                                text = "${scanResult.riskLevel} • ${scanResult.action}",
                                color = accent
                            )
                            Text(
                                text = "${scanResult.permissions.size} permissions inspected",
                                color = VexLavender,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // 2. Requested Permissions Accordion Card
            item {
                VexPlumCard(cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { permsExpanded = !permsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "REQUESTED PERMISSIONS (${scanResult.permissions.size})",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = if (permsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = VexLavender
                            )
                        }

                        AnimatedVisibility(visible = permsExpanded) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                if (scanResult.permissions.isEmpty()) {
                                    Text(
                                        text = "No elevated runtime permissions declared.",
                                        color = VexEmerald,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        scanResult.permissions.take(24).forEach { perm ->
                                            val shortName = perm.substringAfterLast('.')
                                            val sensitive = shortName in listOf(
                                                "READ_SMS", "RECEIVE_SMS", "SEND_SMS",
                                                "SYSTEM_ALERT_WINDOW", "BIND_ACCESSIBILITY_SERVICE",
                                                "REQUEST_INSTALL_PACKAGES", "RECORD_AUDIO", "CAMERA"
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (sensitive) VexCrimson.copy(alpha = 0.2f) else VexPlumSurfaceAlt
                                            ) {
                                                Text(
                                                    text = shortName,
                                                    color = if (sensitive) VexCrimson else VexLavender,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Certificate & SHA-256 Digest Accordion Card
            item {
                val isVerifiedCert = !scanResult.indicators.contains("DEBUG_SIGNATURE") &&
                    !scanResult.indicators.contains("SUSPICIOUS_APK")
                VexPlumCard(cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { certExpanded = !certExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = VexCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "PACKAGE CERTIFICATE & SHA-256",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp
                                )
                            }
                            Icon(
                                imageVector = if (certExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = VexLavender
                            )
                        }

                        AnimatedVisibility(visible = certExpanded) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexPlumSurfaceAlt,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = certDigest,
                                            color = VexWhite,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(certDigest))
                                                Toast.makeText(context, "SHA-256 copied", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy SHA-256",
                                                tint = VexCrimson,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = if (isVerifiedCert) VexEmerald else VexCrimson,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    VexStatusPill(
                                        text = if (isVerifiedCert) "VERIFIED • VALID CERTIFICATE" else "UNVERIFIED SIGNATURE",
                                        color = if (isVerifiedCert) VexEmerald else VexCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. AI Threat Intelligence Card
            item {
                ThreatExplanationCard(
                    explanation = scanResult.explanation,
                    riskLevel = scanResult.riskLevel
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
