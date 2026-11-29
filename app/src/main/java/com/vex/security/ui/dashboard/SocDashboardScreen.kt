package com.vex.security.ui.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.LaptopChromebook
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.SocRepository
import com.vex.security.repository.ThreatEventsRepository
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SocKpiTile(
    val label: String,
    val value: Int,
    val accent: Color,
    val icon: ImageVector,
    val routeTarget: String
)

private data class SocDashboardUiState(
    val totalThreats: Int = 0,
    val quarantine: Int = 0,
    val block: Int = 0,
    val warn: Int = 0,
    val safe: Int = 1,
    val blockedActions: Int = 0,
    val filesScanned: Int = 0,
    val urlThreats: Int = 0,
    val protectedDevices: Int = 1
)

@Composable
fun SocDashboardScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var state by remember { mutableStateOf(SocDashboardUiState()) }

    fun loadTelemetry() {
        scope.launch {
            isLoading = true
            val loaded = withContext(Dispatchers.IO) {
                val summary = runCatching { SocRepository.getSummary(context) }.getOrNull() ?: emptyMap()
                val events = runCatching { ThreatEventsRepository.getEvents(context) }.getOrNull() ?: emptyList()

                val fileEvents = events.count { ev ->
                    val type = (ev["threat_type"] as? String ?: "").uppercase()
                    type.contains("FILE") || type.contains("APK") || type.contains("PHOTO") ||
                        type.contains("VIDEO") || type.contains("AUDIT") || type.contains("METADATA")
                }
                val urlThreatEvents = events.count { ev ->
                    val type = (ev["threat_type"] as? String ?: "").uppercase()
                    val score = (ev["risk_score"] as? Number)?.toInt() ?: 0
                    (type.contains("URL") || type.contains("QR") || type.contains("VB_")) && score >= 25
                }

                SocDashboardUiState(
                    totalThreats = (summary["total_threats"] as? Number)?.toInt() ?: 0,
                    quarantine = (summary["quarantine"] as? Number)?.toInt() ?: 0,
                    block = (summary["block"] as? Number)?.toInt() ?: 0,
                    warn = (summary["warn"] as? Number)?.toInt() ?: 0,
                    safe = (summary["safe"] as? Number)?.toInt() ?: 1,
                    blockedActions = (summary["blocked"] as? Number)?.toInt() ?: 0,
                    filesScanned = fileEvents,
                    urlThreats = urlThreatEvents,
                    protectedDevices = (summary["devices"] as? Number)?.toInt() ?: 1
                )
            }
            state = loaded
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadTelemetry() }

    val kpis = listOf(
        SocKpiTile("TOTAL THREATS", state.totalThreats, VexCrimson, Icons.Default.BugReport, "reports"),
        SocKpiTile("QUARANTINE", state.quarantine, VexCrimson, Icons.Default.GppMaybe, "reports"),
        SocKpiTile("BLOCK", state.block, VexCrimson, Icons.Default.Block, "reports"),
        SocKpiTile("WARN", state.warn, VexAmber, Icons.Default.Warning, "reports"),
        SocKpiTile("SAFE", state.safe, VexEmerald, Icons.Default.CheckCircle, "reports"),
        SocKpiTile("BLOCKED ACTIONS", state.blockedActions, VexCrimson, Icons.Default.Shield, "reports"),
        SocKpiTile("FILES SCANNED", state.filesScanned, VexEmerald, Icons.Default.FolderCopy, "file_scan"),
        SocKpiTile("URL THREATS", state.urlThreats, VexCrimson, Icons.Default.LinkOff, "url_scan")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "SOC",
            accentWord = "DASHBOARD",
            subtitle = "Real-Time Standalone Device Security Telemetry",
            onBack = onBack,
            trailing = {
                Surface(shape = CircleShape, color = VexCrimson) {
                    IconButton(
                        onClick = { if (!isLoading) loadTelemetry() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh SOC Telemetry",
                            tint = VexWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VexCrimson)
            }
            return
        }

        val rows = kpis.chunked(2)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { kpi ->
                        VexPlumCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 18.dp,
                            showWaveGlow = true,
                            waveColor = kpi.accent,
                            onClick = { onNavigate(kpi.routeTarget) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = kpi.label,
                                        color = VexLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                    Icon(
                                        imageVector = kpi.icon,
                                        contentDescription = null,
                                        tint = kpi.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${kpi.value}",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 28.sp
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Wide Dark Plum Card: PROTECTED DEVICES
            item {
                val deviceShortId = remember { DeviceIdentity.getDeviceId(context).take(10) }
                VexPlumCard(
                    cornerRadius = 20.dp,
                    borderColor = VexEmerald.copy(alpha = 0.45f),
                    showWaveGlow = true,
                    waveColor = VexEmerald
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexPlumSurfaceAlt,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LaptopChromebook,
                                    contentDescription = null,
                                    tint = VexEmerald,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                        VexPlumVerticalDivider(height = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROTECTED DEVICES",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${state.protectedDevices} Local Endpoint • ID: $deviceShortId",
                                color = VexLavender,
                                fontSize = 11.5.sp
                            )
                        }

                        VexStatusPill(text = "ONLINE", color = VexEmerald)
                    }
                }
            }
        }
    }
}
