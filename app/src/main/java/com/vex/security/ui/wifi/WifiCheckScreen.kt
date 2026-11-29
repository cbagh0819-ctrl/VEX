package com.vex.security.ui.wifi

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkPing
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatIndicators
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.scanner.MetadataRowItem
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexHairlinePlum
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import com.vex.security.wifi.WifiSecurityManager
import com.vex.security.wifi.WifiSecurityReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WifiCheckScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var report by remember { mutableStateOf<WifiSecurityReport?>(null) }

    fun scanWifi() {
        scope.launch {
            isLoading = true
            val res = withContext(Dispatchers.IO) {
                val r = WifiSecurityManager.analyzeWifiNetwork(context)
                runCatching {
                    ThreatRepository.sendThreatEvent(
                        context = context,
                        deviceId = DeviceIdentity.getDeviceId(context),
                        threatType = "WIFI_SECURITY_CHECK",
                        riskScore = r.riskScore,
                        riskLevel = r.riskLevel,
                        action = r.action,
                        status = if (r.riskScore >= 50) "OPEN" else "RESOLVED",
                        indicators = listOf(
                            if (r.riskScore >= 50) ThreatIndicators.SUSPICIOUS_URL else ThreatIndicators.NORMAL_URL
                        ),
                        source = r.ssid,
                        explanation = r.summary,
                        recommendation = r.recommendations.firstOrNull() ?: ""
                    )
                }
                r
            }
            report = res
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { scanWifi() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "WI-FI SECURITY",
            accentWord = "CHECK",
            subtitle = "Rogue AP, Evil Twin & DNS MITM Protection",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = VexCrimson
                ) {
                    IconButton(
                        onClick = { if (!isLoading) scanWifi() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Wi-Fi Scan",
                            tint = VexWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        if (isLoading && report == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VexCrimson)
            }
            return
        }

        val r = report ?: return
        val accent = riskLevelColor(r.riskLevel)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Wi-Fi Score Card
            item {
                VexPlumCard(
                    cornerRadius = 22.dp,
                    showWaveGlow = true,
                    waveColor = accent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(2.dp, accent),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))
                        VexPlumVerticalDivider(height = 56.dp)
                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RISK SCORE: ${r.riskScore} / 100",
                                color = VexLavender,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = r.riskLevel,
                                    color = accent,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 26.sp
                                )
                                VexStatusPill(text = r.action, color = accent)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = r.summary,
                                color = VexWhite.copy(alpha = 0.88f),
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // 2. Side-by-Side KPI Cards (Signal Quality + Gateway Ping)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VexPlumCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        showWaveGlow = true,
                        waveColor = VexEmerald
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.SignalWifi4Bar,
                                    null,
                                    tint = VexEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SIGNAL QUALITY",
                                    color = VexLavender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${r.signalStrengthPercent}%",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 22.sp
                            )
                            Text(
                                text = "${r.linkSpeedMbps} Mbps",
                                color = VexLavender,
                                fontSize = 11.sp
                            )
                        }
                    }

                    VexPlumCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        showWaveGlow = true,
                        waveColor = VexCrimson
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.NetworkPing,
                                    null,
                                    tint = VexCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "GATEWAY PING",
                                    color = VexLavender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${r.pingLatencyMs} ms",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 22.sp
                            )
                            Text(
                                text = r.connectionType,
                                color = VexLavender,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // 3. Connection Specifications Table Card
            item {
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "CONNECTION SPECIFICATIONS",
                            color = VexWhite,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MetadataRowItem("Network (SSID)", r.ssid)
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        MetadataRowItem("Security", r.securityProtocol)
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        MetadataRowItem("Gateway / IP", "${r.gatewayIp} / ${r.ipAddress}")
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        MetadataRowItem(
                            "DNS Servers",
                            if (r.dnsServers.isNotEmpty()) r.dnsServers.joinToString(", ") else "Private / Auto"
                        )
                    }
                }
            }

            // 4. Nearby Wi-Fi Access Points List
            item {
                Text(
                    text = "NEARBY WI-FI ACCESS POINTS (${r.nearbyAps.size})",
                    color = VexTextDark,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.5.sp
                )
            }

            items(r.nearbyAps) { ap ->
                val isCurrent = ap.ssid.equals(r.ssid, ignoreCase = true)
                val statusLabel = when {
                    isCurrent && ap.isSecure -> "Connected"
                    !ap.isSecure -> "Open"
                    ap.signalPercent >= 65 -> "Safe"
                    else -> "Moderate"
                }
                val apColor = when (statusLabel) {
                    "Connected", "Safe" -> VexEmerald
                    "Moderate" -> VexAmber
                    else -> VexCrimson
                }
                VexPlumCard(cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VexPlumSurfaceAlt,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = apColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ap.ssid.ifBlank { "<Hidden Network>" },
                                color = VexWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "${ap.encryptionType} • ${ap.frequencyGhz} GHz • ${ap.signalPercent}%",
                                color = VexLavender,
                                fontSize = 11.sp
                            )
                        }
                        VexStatusPill(text = statusLabel, color = apColor)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}
