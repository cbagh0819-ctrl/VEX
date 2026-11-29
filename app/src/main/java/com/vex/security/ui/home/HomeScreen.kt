package com.vex.security.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.SocRepository
import com.vex.security.repository.ThreatEventsRepository
import com.vex.security.ui.components.VexCyberOwlMascot
import com.vex.security.ui.components.VexModuleGridCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexHairlineLight
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexWhite

private data class HomeModuleItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var activeAlertCount by remember { mutableIntStateOf(0) }
    var warnCount by remember { mutableIntStateOf(0) }
    var latestActivityTitle by remember { mutableStateOf("No threats detected today") }

    LaunchedEffect(Unit) {
        val summary = runCatching { SocRepository.getSummary(context) }.getOrNull()
        if (summary != null) {
            val quarantine = (summary["quarantine"] as? Number)?.toInt() ?: 0
            val block = (summary["block"] as? Number)?.toInt() ?: 0
            val warn = (summary["warn"] as? Number)?.toInt() ?: 0
            activeAlertCount = quarantine + block
            warnCount = warn
        }
        val events = runCatching { ThreatEventsRepository.getEvents(context) }.getOrNull()
        val firstReal = events?.firstOrNull()
        if (firstReal != null) {
            val type = (firstReal["threat_type"] as? String ?: "SYSTEM_CHECK").replace('_', ' ')
            val level = (firstReal["risk_level"] as? String ?: "SAFE").uppercase()
            val score = (firstReal["risk_score"] as? Number)?.toInt() ?: 0
            latestActivityTitle = if (type == "SYSTEM INITIALIZE" && activeAlertCount == 0) {
                "No threats detected today • Engine 100% active"
            } else {
                "$type • Score $score ($level)"
            }
        }
    }

    val isSafe = activeAlertCount == 0 && warnCount == 0
    val riskHeadline = when {
        activeAlertCount > 0 -> "CRITICAL"
        warnCount > 0 -> "CAUTION"
        else -> "SAFE"
    }
    val riskColor = when {
        activeAlertCount > 0 -> VexCrimson
        warnCount > 0 -> VexAmber
        else -> VexEmerald
    }
    val riskSubtext = when {
        activeAlertCount > 0 -> "$activeAlertCount high-risk event(s) intercepted"
        warnCount > 0 -> "$warnCount advisory item(s) to review"
        else -> "Everything is good • No threats detected"
    }

    val modules = remember {
        listOf(
            HomeModuleItem("APK CHECK", "Scan and analyze apps", Icons.Default.Android, "apk_check"),
            HomeModuleItem("QR PHOTOS CHECK", "Scan QR codes from camera", Icons.Default.QrCodeScanner, "qr_check"),
            HomeModuleItem("PHOTO SCAN", "Check for hidden threats", Icons.Default.ImageSearch, "ai_photo_check"),
            HomeModuleItem("VIDEO SCAN", "Analyze videos for risks", Icons.Default.VideoLibrary, "ai_video_check"),
            HomeModuleItem("WI-FI CHECK", "Scan Wi-Fi & check safety", Icons.Default.Wifi, "wifi_check"),
            HomeModuleItem("USB / OTG CHECK", "Scan external USB storage", Icons.Default.Usb, "usb_otg_check"),
            HomeModuleItem("NO METADATA", "Audit hidden EXIF & GPS", Icons.Default.PrivacyTip, "no_metadata_check"),
            HomeModuleItem("FILE DEEP SCAN", "Inspect payloads & hashes", Icons.Default.FindInPage, "file_scan"),
            HomeModuleItem("URL CHECK", "Detect phishing & bad links", Icons.Default.Link, "url_scan"),
            HomeModuleItem("BOMB SHIELD", "Stop SMS & call floods", Icons.Default.Shield, "bomb_shield"),
            HomeModuleItem("VEX BROWSER", "Zero-trace DoH browsing", Icons.Default.Public, "browser"),
            HomeModuleItem("VEX LOCKER", "AES-256 encrypted vault", Icons.Default.Lock, "vex_locker")
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Brand Bar + Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "VEX",
                        color = VexCrimson,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 30.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CYBER GUARD",
                        color = VexTextDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable { onNavigate("reports") },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexPlum,
                        border = BorderStroke(1.dp, VexHairlineLight),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Security Alerts",
                                tint = VexWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (activeAlertCount > 0 || warnCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-3).dp, y = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(VexCrimson)
                        )
                    }
                }
            }
        }

        // 2. Hero Risk Card with Cyber-Owl Mascot & ⚡ QUICK CLEAN SCAN
        item {
            VexPlumCard(
                cornerRadius = 22.dp,
                showWaveGlow = true,
                waveColor = riskColor
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VexCyberOwlMascot(
                            modifier = Modifier.size(88.dp),
                            isSafe = isSafe
                        )

                        Spacer(modifier = Modifier.width(12.dp))
                        VexPlumVerticalDivider(height = 76.dp)
                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOUR DEVICE RISK",
                                color = VexLavender,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = riskHeadline,
                                    color = riskColor,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 30.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (isSafe) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = riskColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = riskSubtext,
                                color = VexWhite.copy(alpha = 0.86f),
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    VexPrimaryButton(
                        text = "QUICK CLEAN SCAN",
                        icon = Icons.Default.Bolt,
                        onClick = { onNavigate("phone_check") }
                    )
                }
            }
        }

        // 3. Security Modules Section Label
        item {
            VexSectionDivider(label = "SECURITY MODULES")
        }

        // 4. 2-Column Grid of All 12 Security Modules
        val rows = modules.chunked(2)
        items(rows.size) { rowIndex ->
            val pair = rows[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { mod ->
                    VexModuleGridCard(
                        icon = mod.icon,
                        title = mod.title,
                        subtitle = mod.subtitle,
                        onClick = { onNavigate(mod.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 5. Bottom Wide Card: RECENT ACTIVITY -> Reports
        item {
            VexPlumCard(
                cornerRadius = 18.dp,
                onClick = { onNavigate("reports") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexPlumSurfaceAlt,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Recent Activity",
                                tint = VexCrimson,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    VexPlumVerticalDivider(height = 36.dp)
                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RECENT ACTIVITY",
                            color = VexWhite,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = latestActivityTitle,
                            color = VexLavender,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = VexCrimson,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = VexWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}
