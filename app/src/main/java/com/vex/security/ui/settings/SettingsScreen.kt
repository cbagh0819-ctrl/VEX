package com.vex.security.ui.settings

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.data.AssetDbStatus
import com.vex.security.db.VexDatabase
import com.vex.security.notification.AlarmPlayer
import com.vex.security.security.VexSettingsPrefs
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexHairlinePlum
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenReports: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var realtimeMonitor by remember { mutableStateOf(VexSettingsPrefs.isRealtimeMonitorEnabled(context)) }
    var usbShield by remember { mutableStateOf(VexSettingsPrefs.isUsbShieldEnabled(context)) }
    var autoUsbScan by remember { mutableStateOf(VexSettingsPrefs.isAutoUsbScanEnabled(context)) }
    var alarmSound by remember { mutableStateOf(VexSettingsPrefs.isAlarmSoundEnabled(context)) }
    var malwareAlerts by remember { mutableStateOf(VexSettingsPrefs.isMalwareAlertsEnabled(context)) }
    var standalonePrivacy by remember { mutableStateOf(VexSettingsPrefs.isPrivacyStandaloneEnabled(context)) }
    var scanIntervalHours by remember { mutableIntStateOf(VexSettingsPrefs.getAutoScanIntervalHours(context)) }

    var showIntervalDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var alarmPlaying by remember { mutableStateOf(false) }

    if (showIntervalDialog) {
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            containerColor = VexPlum,
            titleContentColor = VexWhite,
            title = {
                Text(
                    text = "BACKGROUND SCAN INTERVAL",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp
                )
            },
            text = {
                Column {
                    listOf(1, 6, 12, 24).forEach { hrs ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scanIntervalHours = hrs
                                    VexSettingsPrefs.setAutoScanIntervalHours(context, hrs)
                                    showIntervalDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = scanIntervalHours == hrs,
                                onClick = {
                                    scanIntervalHours = hrs
                                    VexSettingsPrefs.setAutoScanIntervalHours(context, hrs)
                                    showIntervalDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = VexCrimson, unselectedColor = VexLavender)
                            )
                            Text("Every $hrs hour(s)", color = VexWhite, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text("CLOSE", color = VexCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = VexPlum,
            titleContentColor = VexWhite,
            textContentColor = VexLavender,
            title = {
                Text(
                    text = "CLEAR THREAT HISTORY?",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp
                )
            },
            text = {
                Text("This permanently clears all Room-persisted local threat events and SOC counters on this device.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                runCatching { VexDatabase.getInstance(context).threatEventDao().clearAll() }
                            }
                            Toast.makeText(context, "Threat history cleared.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("CLEAR ALL", color = VexCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("CANCEL", color = VexLavender)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "VEX",
            accentWord = "SETTINGS",
            subtitle = "Engine Preferences, Hardware Shield & Standalone Privacy",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: PROTECTION
            item {
                SettingsGroupHeader("PROTECTION")
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Default.Security,
                            title = "Real-Time Protection Monitor",
                            subtitle = "Background file & anomaly scanner",
                            checked = realtimeMonitor,
                            onCheckedChange = {
                                realtimeMonitor = it
                                VexSettingsPrefs.setRealtimeMonitorEnabled(context, it)
                            }
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsNavRow(
                            icon = Icons.Default.Schedule,
                            title = "Auto-Scan Schedule",
                            subtitle = "Every $scanIntervalHours hour(s)",
                            onClick = { showIntervalDialog = true }
                        )
                    }
                }
            }

            // Section 2: USB / OTG SECURITY
            item {
                SettingsGroupHeader("USB / OTG SECURITY")
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Default.Usb,
                            title = "BadUSB Attack Shield",
                            subtitle = "Block unauthorized USB HID injection",
                            checked = usbShield,
                            onCheckedChange = {
                                usbShield = it
                                VexSettingsPrefs.setUsbShieldEnabled(context, it)
                            }
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsSwitchRow(
                            icon = Icons.Default.Usb,
                            title = "Auto-Scan External Storage",
                            subtitle = "Audit OTG flash drives immediately",
                            checked = autoUsbScan,
                            onCheckedChange = {
                                autoUsbScan = it
                                VexSettingsPrefs.setAutoUsbScanEnabled(context, it)
                            }
                        )
                    }
                }
            }

            // Section 3: NOTIFICATIONS & ALARM
            item {
                SettingsGroupHeader("NOTIFICATIONS & ALARM")
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Default.NotificationsActive,
                            title = "Malware & High-Risk Alerts",
                            subtitle = "Instant priority alerts on threat interception",
                            checked = malwareAlerts,
                            onCheckedChange = {
                                malwareAlerts = it
                                VexSettingsPrefs.setMalwareAlertsEnabled(context, it)
                            }
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsSwitchRow(
                            icon = Icons.Default.Campaign,
                            title = "Emergency Alarm Siren",
                            subtitle = "Sound loud alert when USB hardware attack occurs",
                            checked = alarmSound,
                            onCheckedChange = {
                                alarmSound = it
                                VexSettingsPrefs.setAlarmSoundEnabled(context, it)
                            }
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsNavRow(
                            icon = Icons.Default.Campaign,
                            title = if (alarmPlaying) "Stop Test Alarm" else "Test Emergency Alarm",
                            subtitle = if (alarmPlaying) "Tap to silence siren immediately" else "Verify audio siren channel",
                            trailingBadge = if (alarmPlaying) "ACTIVE" else "TEST",
                            onClick = {
                                if (alarmPlaying) {
                                    AlarmPlayer.stopAlarm(context)
                                    alarmPlaying = false
                                } else {
                                    AlarmPlayer.playAlarm(context)
                                    alarmPlaying = true
                                }
                            }
                        )
                    }
                }
            }

            // Section 4: PRIVACY & SCAN HISTORY
            item {
                SettingsGroupHeader("PRIVACY & DATA")
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Default.PrivacyTip,
                            title = "100% Standalone On-Device Mode",
                            subtitle = "Keep all scans, ML & threat logs strictly local",
                            checked = standalonePrivacy,
                            onCheckedChange = {
                                standalonePrivacy = it
                                VexSettingsPrefs.setPrivacyStandaloneEnabled(context, it)
                            }
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsNavRow(
                            icon = Icons.Default.History,
                            title = "Security Scan History",
                            subtitle = "Inspect all past alerts and AI logs",
                            onClick = onOpenReports
                        )
                        HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                        SettingsNavRow(
                            icon = Icons.Default.DeleteSweep,
                            title = "Clear Local Threat History",
                            subtitle = "Wipe Room database audit entries",
                            onClick = { showClearConfirm = true }
                        )
                    }
                }
            }

            // Section 5: ABOUT VEX
            item {
                val deviceId = remember { DeviceIdentity.getDeviceId(context).take(12) }
                SettingsGroupHeader("ABOUT VEX")
                VexPlumCard(cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = VexCrimson, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VEX CyberGuard v2.4.0",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "Zero-Trust Device Shield • ID: $deviceId",
                                    color = VexLavender,
                                    fontSize = 11.sp
                                )
                            }
                            VexStatusPill(
                                text = if (AssetDbStatus.isPhishingDbReady(context) || AssetDbStatus.isMalwareHashDbReady(context)) "DB READY" else "LOCAL AI",
                                color = VexEmerald
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title,
        color = VexTextDark,
        fontWeight = FontWeight.Black,
        fontStyle = FontStyle.Italic,
        fontSize = 12.5.sp,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VexPlumSurfaceAlt,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = VexCrimson, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = VexWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = VexLavender, fontSize = 11.sp, lineHeight = 14.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VexWhite,
                checkedTrackColor = VexCrimson,
                uncheckedThumbColor = VexLavender,
                uncheckedTrackColor = VexPlumSurfaceAlt
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VexPlumSurfaceAlt,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = VexCrimson, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = VexWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = VexLavender, fontSize = 11.sp)
        }
        if (trailingBadge != null) {
            VexStatusPill(text = trailingBadge, color = VexCrimson)
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = VexLavender
        )
    }
}
