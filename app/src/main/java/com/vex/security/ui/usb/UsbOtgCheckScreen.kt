package com.vex.security.ui.usb

import android.hardware.usb.UsbDevice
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.notification.AlarmPlayer
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatIndicators
import com.vex.security.security.VexSettingsPrefs
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSecondaryButton
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.scanner.MetadataRowItem
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexHairlinePlum
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import com.vex.security.usb.UsbAnalysisResult
import com.vex.security.usb.UsbSecurityManager
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun UsbOtgCheckScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var connectedDevices by remember { mutableStateOf<List<UsbDevice>>(emptyList()) }
    var activeResult by remember { mutableStateOf<UsbAnalysisResult?>(null) }
    var alarmPlaying by remember { mutableStateOf(false) }

    fun refreshUsb() {
        val list = runCatching { UsbSecurityManager.getConnectedDevices(context) }.getOrDefault(emptyList())
        connectedDevices = list
        if (list.isNotEmpty()) {
            val analyzed = UsbSecurityManager.analyzeDevice(list.first())
            activeResult = analyzed
            if (analyzed.riskLevel == "DANGEROUS") {
                if (VexSettingsPrefs.isAlarmSoundEnabled(context)) {
                    AlarmPlayer.playAlarm(context)
                    alarmPlaying = true
                }
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "USB_HARDWARE_ATTACK",
                            riskScore = analyzed.riskScore,
                            riskLevel = "QUARANTINE",
                            action = "BLOCK",
                            status = "OPEN",
                            indicators = listOf(ThreatIndicators.EXECUTABLE_PAYLOAD),
                            source = analyzed.deviceName,
                            explanation = analyzed.findings.firstOrNull() ?: "BadUSB HID hardware detected",
                            recommendation = analyzed.recommendation
                        )
                    }
                }
            }
        } else {
            activeResult = null
        }
    }

    DisposableEffect(Unit) {
        refreshUsb()
        val receiver = runCatching {
            UsbSecurityManager.registerUsbReceiver(
                context = context,
                onDeviceAttached = { refreshUsb() },
                onDeviceDetached = {
                    AlarmPlayer.stopAlarm(context)
                    alarmPlaying = false
                    refreshUsb()
                }
            )
        }.getOrNull()

        onDispose {
            if (receiver != null) {
                runCatching { context.unregisterReceiver(receiver) }
            }
            AlarmPlayer.stopAlarm(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "USB / OTG",
            accentWord = "SHIELD",
            subtitle = "Hardware BadUSB, Rubber Ducky & HID Attack Defense",
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = VexCrimson) {
                        IconButton(
                            onClick = { refreshUsb() },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Default.Refresh, "Refresh USB", tint = VexWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(shape = CircleShape, color = VexPlumSurfaceAlt) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Default.Settings, "USB Settings", tint = VexWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Two Side-by-Side Controller & DB Status Pills
            item {
                val usbShieldOn = VexSettingsPrefs.isUsbShieldEnabled(context)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VexPlumCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 16.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "OTG CONTROLLER",
                                color = VexLavender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            VexStatusPill(
                                text = if (usbShieldOn) "READY • ARMED" else "PAUSED",
                                color = if (usbShieldOn) VexEmerald else VexAmber
                            )
                        }
                    }

                    VexPlumCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 16.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "SIGNATURE DB",
                                color = VexLavender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            VexStatusPill(
                                text = "5 ATTACK PROFILES",
                                color = VexCrimson
                            )
                        }
                    }
                }
            }

            // 2. Active USB Hardware Telemetry OR Ready State
            val result = activeResult
            if (result != null) {
                val vidHex = "0x%04X".format(result.vendorId)
                val pidHex = "0x%04X".format(result.productId)
                val isDangerous = result.riskLevel == "DANGEROUS"
                val accent = if (isDangerous) VexCrimson else if (result.riskLevel == "SUSPICIOUS") VexAmber else VexEmerald

                item {
                    VexPlumCard(cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Usb, null, tint = accent, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "USB DEVICE CONNECTED",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            MetadataRowItem("VID / PID", "$vidHex : $pidHex")
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                            MetadataRowItem("Device Class", "Class ${result.deviceClass}")
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                            MetadataRowItem("Interfaces", "${result.interfaceCount} active endpoint(s)")
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                            MetadataRowItem("Path", result.deviceName)
                        }
                    }
                }

                // 3. Attack Hardware Alert Card (Matching Crimson Border Mockup)
                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent,
                        showWaveGlow = true,
                        waveColor = accent
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isDangerous) Icons.Default.Warning else Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isDangerous) "ATTACK HARDWARE ALERT" else "HARDWARE STATUS",
                                        color = accent,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.sp
                                    )
                                }
                                VexStatusPill(text = result.riskLevel, color = accent, filled = isDangerous)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            result.findings.forEach { finding ->
                                Text(
                                    text = "• $finding",
                                    color = VexWhite,
                                    fontSize = 12.5.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            if (result.findings.isEmpty()) {
                                Text(
                                    text = result.recommendation,
                                    color = VexEmerald,
                                    fontSize = 12.5.sp
                                )
                            }

                            if (isDangerous || alarmPlaying) {
                                Spacer(modifier = Modifier.height(16.dp))
                                VexPrimaryButton(
                                    text = "SILENCE",
                                    icon = Icons.Default.NotificationsOff,
                                    containerColor = VexCrimson,
                                    onClick = {
                                        AlarmPlayer.stopAlarm(context)
                                        alarmPlaying = false
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    VexPlumCard(
                        cornerRadius = 22.dp,
                        showWaveGlow = true,
                        waveColor = VexEmerald
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = VexEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.5.dp, VexEmerald),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Usb,
                                        contentDescription = null,
                                        tint = VexEmerald,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "NO USB / OTG DEVICE CONNECTED",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Plug in any USB flash drive, dock, or OTG adapter. VEX will immediately audit VID/PID & HID injection profiles.",
                                color = VexLavender,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            VexSecondaryButton(
                                text = "SIMULATE BADUSB DRILL",
                                icon = Icons.Default.Warning,
                                modifier = Modifier.fillMaxWidth(),
                                outlineColor = VexCrimson,
                                onClick = {
                                    activeResult = UsbAnalysisResult(
                                        deviceName = "/dev/bus/usb/001/sim_ducky",
                                        vendorId = 0x03EB,
                                        productId = 0x2042,
                                        deviceClass = 3,
                                        interfaceCount = 2,
                                        riskLevel = "DANGEROUS",
                                        riskScore = 95,
                                        findings = listOf(
                                            "Known attack device: Hak5 USB Rubber Ducky (0x03EB:0x2042)",
                                            "HID + Mass Storage combined — classic BadUSB signature"
                                        ),
                                        recommendation = "Disconnect immediately. Simulated drill complete."
                                    )
                                    if (VexSettingsPrefs.isAlarmSoundEnabled(context)) {
                                        AlarmPlayer.playAlarm(context)
                                        alarmPlaying = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
