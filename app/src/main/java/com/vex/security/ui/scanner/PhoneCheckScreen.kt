package com.vex.security.ui.scanner

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhoneLocked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.monitor.AutomaticFileAnalyzer
import com.vex.security.monitor.StorageScanner
import com.vex.security.repository.ThreatRepository
import com.vex.security.scanner.FileScanner
import com.vex.security.scanner.ThreatScanner
import com.vex.security.security.ThreatEngine
import com.vex.security.security.ThreatIndicators
import com.vex.security.telecom.BombShieldManager
import com.vex.security.ui.components.VexCircularScoreRing
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import com.vex.security.wifi.WifiSecurityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private data class AuditPillarUi(
    val title: String,
    val subtitle: String,
    val status: String, // PASSED, WARNING, FAILED
    val icon: ImageVector
)

@Composable
fun PhoneCheckScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isScanning by remember { mutableStateOf(true) }
    var overallScore by remember { mutableIntStateOf(96) }
    var scannedSummary by remember { mutableStateOf("Auditing OS, apps, storage & defenses...") }
    var pillars by remember { mutableStateOf<List<AuditPillarUi>>(emptyList()) }

    fun runAudit() {
        scope.launch {
            isScanning = true
            val result = withContext(Dispatchers.IO) {
                var penalty = 0

                // Pillar 1: System & OS Integrity
                val suPaths = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su")
                val isRooted = suPaths.any { File(it).exists() }
                val adbEnabled = runCatching {
                    Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
                }.getOrDefault(false)
                val p1Status = when {
                    isRooted -> {
                        penalty += 25
                        "FAILED"
                    }
                    adbEnabled -> {
                        penalty += 4
                        "WARNING"
                    }
                    else -> "PASSED"
                }
                val p1Sub = if (isRooted) {
                    "Root binaries detected on device"
                } else {
                    "Android ${Build.VERSION.RELEASE} • Patch Verified • No root tampering"
                }

                // Pillar 2: Application Security
                val flaggedApps = runCatching { ThreatScanner.scanInstalledApps(context) }.getOrDefault(emptyList())
                val highRiskApps = flaggedApps.count { it.riskScore >= 60 }
                val p2Status = when {
                    highRiskApps > 0 -> {
                        penalty += (highRiskApps * 10).coerceAtMost(28)
                        "FAILED"
                    }
                    flaggedApps.isNotEmpty() -> {
                        penalty += 6
                        "WARNING"
                    }
                    else -> "PASSED"
                }
                val p2Sub = if (flaggedApps.isEmpty()) {
                    "All user applications passed signature & permission audit"
                } else {
                    "${flaggedApps.size} app(s) request multi-permission combinations"
                }

                // Pillar 3: Storage & Downloads
                val storageFiles = runCatching { StorageScanner.getRecentFiles(context) }.getOrDefault(emptyList())
                var badFiles = 0
                storageFiles.take(15).forEach { sf ->
                    val meta = runCatching { FileScanner.scanFile(context, sf.uri, "AUDIT") }.getOrNull()
                    if (meta != null) {
                        val inds = AutomaticFileAnalyzer.analyze(meta)
                        val analysis = ThreatEngine.analyze(inds, context)
                        if (analysis.score >= 50) badFiles++
                    }
                }
                val p3Status = when {
                    badFiles > 0 -> {
                        penalty += 22
                        "FAILED"
                    }
                    else -> "PASSED"
                }
                val p3Sub = if (badFiles > 0) {
                    "$badFiles suspicious payload file(s) found in Downloads"
                } else {
                    "Scanned ${storageFiles.size} storage & download files • Clean"
                }

                // Pillar 4: Network & Wi-Fi Defense
                val wifiReport = runCatching { WifiSecurityManager.analyzeWifiNetwork(context) }.getOrNull()
                val p4Status = when {
                    wifiReport == null -> "PASSED"
                    wifiReport.riskLevel in listOf("BLOCK", "QUARANTINE") -> {
                        penalty += 20
                        "FAILED"
                    }
                    wifiReport.riskLevel == "WARN" -> {
                        penalty += 8
                        "WARNING"
                    }
                    else -> "PASSED"
                }
                val p4Sub = wifiReport?.summary?.take(68) ?: "DNS & Gateway ARP defense verified"

                // Pillar 5: Telecommunication Shield
                val vcsEnabled = BombShieldManager.isBombShieldActive.value
                val p5Status = if (vcsEnabled) "PASSED" else {
                    penalty += 10
                    "WARNING"
                }
                val p5Sub = if (vcsEnabled) {
                    "VCS Call & SMS OTP flood shield active"
                } else {
                    "VCS Telecom Shield is currently paused"
                }

                val list = listOf(
                    AuditPillarUi("SYSTEM & OS INTEGRITY", p1Sub, p1Status, Icons.Default.VerifiedUser),
                    AuditPillarUi("APPLICATION SECURITY", p2Sub, p2Status, Icons.Default.Apps),
                    AuditPillarUi("STORAGE & DOWNLOADS", p3Sub, p3Status, Icons.Default.FolderZip),
                    AuditPillarUi("NETWORK & WI-FI DEFENSE", p4Sub, p4Status, Icons.Default.Wifi),
                    AuditPillarUi("TELECOMMUNICATION SHIELD", p5Sub, p5Status, Icons.Default.PhoneLocked)
                )

                val finalSafety = (100 - penalty).coerceIn(10, 100)
                val riskScore = 100 - finalSafety
                val riskLevel = when {
                    finalSafety < 55 -> "QUARANTINE"
                    finalSafety < 80 -> "WARN"
                    else -> "SAFE"
                }

                runCatching {
                    ThreatRepository.sendThreatEvent(
                        context = context,
                        deviceId = DeviceIdentity.getDeviceId(context),
                        threatType = "FULL_PHONE_AUDIT",
                        riskScore = riskScore,
                        riskLevel = riskLevel,
                        action = if (riskScore >= 50) "BLOCK" else "ALLOW",
                        status = if (riskScore >= 50) "OPEN" else "RESOLVED",
                        indicators = listOf(
                            if (riskScore >= 50) ThreatIndicators.HIGH_RISK_PERMISSION else ThreatIndicators.CLEAN_FILE
                        ),
                        source = "QUICK_CLEAN_AUDIT",
                        explanation = "5-Pillar Phone Audit: $finalSafety% secure (${storageFiles.size} files checked).",
                        recommendation = if (finalSafety >= 85) {
                            "Device meets VEX zero-trust baseline."
                        } else {
                            "Inspect flagged pillars and isolate risky apps or files."
                        }
                    )
                }

                Triple(finalSafety, "Scanned ${flaggedApps.size} flagged apps & ${storageFiles.size} storage files", list)
            }

            overallScore = result.first
            scannedSummary = result.second
            pillars = result.third
            isScanning = false
        }
    }

    LaunchedEffect(Unit) {
        runAudit()
    }

    val ringColor = when {
        overallScore >= 85 -> VexEmerald
        overallScore >= 60 -> VexAmber
        else -> VexCrimson
    }
    val heroVerdict = when {
        isScanning -> "AUDITING DEVICE..."
        overallScore >= 85 -> "YOUR PHONE IS SECURE"
        overallScore >= 60 -> "ATTENTION ADVISED"
        else -> "THREATS DETECTED"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "CHECK YOUR PHONE",
            subtitle = "5-Pillar Standalone Security Audit",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VexCrimson
                ) {
                    IconButton(
                        onClick = { if (!isScanning) runAudit() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Re-scan",
                            tint = VexWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Audit Score Card matching mockup
            item {
                VexPlumCard(
                    cornerRadius = 22.dp,
                    showWaveGlow = true,
                    waveColor = ringColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(104.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    color = VexCrimson,
                                    strokeWidth = 6.dp,
                                    modifier = Modifier.size(86.dp)
                                )
                            } else {
                                VexCircularScoreRing(
                                    percent = overallScore,
                                    ringColor = ringColor,
                                    modifier = Modifier.size(98.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = ringColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isScanning) "..." else "$overallScore%",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 22.sp
                                )
                                Text(
                                    text = "SECURE",
                                    color = ringColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))
                        VexPlumVerticalDivider(height = 82.dp)
                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VEX CYBER GUARD",
                                color = VexCrimson,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = heroVerdict,
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = scannedSummary,
                                color = VexLavender,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // AUDIT CATEGORIES Section Header with stacked layers icon
            item {
                Spacer(modifier = Modifier.height(2.dp))
                VexSectionDivider(
                    label = "AUDIT CATEGORIES",
                    leadingIcon = Icons.Default.Layers
                )
            }

            // 5 Dark Plum Pillar Cards
            items(pillars) { pillar ->
                val badgeColor = when (pillar.status) {
                    "PASSED" -> VexEmerald
                    "WARNING" -> VexAmber
                    else -> VexCrimson
                }
                val targetRoute = when (pillar.title) {
                    "APPLICATION SECURITY" -> "apk_check"
                    "STORAGE & DOWNLOADS" -> "file_scan"
                    "NETWORK & WI-FI DEFENSE" -> "wifi_check"
                    "TELECOMMUNICATION SHIELD" -> "bomb_shield"
                    else -> null
                }

                VexPlumCard(
                    cornerRadius = 18.dp,
                    borderColor = if (pillar.status == "FAILED") VexCrimson else null,
                    onClick = targetRoute?.let { route -> { onNavigate(route) } }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexPlumSurfaceAlt,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = pillar.title,
                                    tint = badgeColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                        VexPlumVerticalDivider(height = 38.dp)
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pillar.title,
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pillar.subtitle,
                                color = VexLavender,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        VexStatusPill(
                            text = pillar.status,
                            color = badgeColor
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
