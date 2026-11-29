package com.vex.security.ui.telecom

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneLocked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.vex.security.telecom.BombShieldManager
import com.vex.security.telecom.VcsProtectionTier
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSecondaryButton
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun BombShieldScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stats by BombShieldManager.stats.collectAsState()

    var selectedTier by remember(stats.activeTier) { mutableStateOf(stats.activeTier) }

    LaunchedEffect(Unit) {
        BombShieldManager.init(context)
    }

    val callRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        Toast.makeText(context, "Call Screening role updated.", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "VCS SPAM CALL",
            accentWord = "& SMS BLOCKER",
            subtitle = "On-Device Truecaller-Equivalent Bomb Shield",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Master VCS Protection Toggle Card
            item {
                VexPlumCard(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = VexCrimson.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = VexCrimson,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VCS SPAM CALL & SMS BLOCKER",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (stats.isEnabled) {
                                    "System Active • ${stats.activeTier.title}"
                                } else {
                                    "Shield Paused • Tap switch to arm"
                                },
                                color = if (stats.isEnabled) VexEmerald else VexLavender,
                                fontSize = 11.5.sp
                            )
                        }

                        Switch(
                            checked = stats.isEnabled,
                            onCheckedChange = { enabled ->
                                BombShieldManager.setEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VexWhite,
                                checkedTrackColor = VexCrimson,
                                uncheckedThumbColor = VexLavender,
                                uncheckedTrackColor = VexPlumSurfaceAlt
                            )
                        )
                    }
                }
            }

            // 2. Emerald-Bordered Call Screening Active Card
            item {
                VexPlumCard(
                    cornerRadius = 20.dp,
                    borderColor = VexEmerald,
                    showWaveGlow = true,
                    waveColor = VexEmerald
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PhoneLocked,
                                    contentDescription = null,
                                    tint = VexEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CALL SCREENING ACTIVE",
                                    color = VexEmerald,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp
                                )
                            }
                            VexStatusPill(
                                text = "TRUECALLER EQUIVALENT",
                                color = VexEmerald
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "VexCallScreeningService filters high-velocity caller bursts and auto-silences SMS OTP flooding in real time.",
                            color = VexLavender,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                VexSecondaryButton(
                                    text = "SET DEFAULT SCREENER",
                                    outlineColor = VexEmerald,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val rm = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
                                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                                            val intent: Intent = rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                                            callRoleLauncher.launch(intent)
                                        } else {
                                            Toast.makeText(context, "Call Screening role handled natively.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                            VexSecondaryButton(
                                text = "TEST FLOOD DRILL",
                                outlineColor = VexCrimson,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    BombShieldManager.recordBlockedSms(context, 3)
                                    BombShieldManager.recordBlockedCall(context, 1)
                                    scope.launch(Dispatchers.IO) {
                                        runCatching {
                                            ThreatRepository.sendThreatEvent(
                                                context = context,
                                                deviceId = DeviceIdentity.getDeviceId(context),
                                                threatType = "OTP_FLOOD_SHIELD",
                                                riskScore = 88,
                                                riskLevel = "QUARANTINE",
                                                action = "BLOCK",
                                                status = "RESOLVED",
                                                indicators = listOf(ThreatIndicators.OTP_FLOOD_PATTERN),
                                                source = "+91-98XXX-FLOOD",
                                                explanation = "VCS (${stats.activeTier.title}) blocked simulated OTP & robocall burst.",
                                                recommendation = "VCS Protection verified and logged."
                                            )
                                        }
                                    }
                                    Toast.makeText(context, "Simulated flood intercepted & logged!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            // 3. Three Counter Cards (SMS BLOCKED / CALLS / NEUTRALIZED)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VcsCounterCard("SMS BLOCKED", stats.smsBlockedCount, VexCrimson, Modifier.weight(1f))
                    VcsCounterCard("CALLS", stats.callsBlockedCount, VexEmerald, Modifier.weight(1f))
                    VcsCounterCard("NEUTRALIZED", stats.threatsNeutralizedCount, VexWhite, Modifier.weight(1f))
                }
            }

            // 4. Section Divider: SELECT PROTECTION VERSION (3 TIERS)
            item {
                Spacer(modifier = Modifier.height(2.dp))
                VexSectionDivider(label = "SELECT PROTECTION VERSION (3 TIERS)")
            }

            // 5. Three Tier Selection Cards
            items(VcsProtectionTier.entries) { tier ->
                val isSelected = selectedTier == tier
                val isActive = stats.activeTier == tier
                VexPlumCard(
                    cornerRadius = 18.dp,
                    borderColor = if (isSelected) VexCrimson else if (isActive) VexEmerald else null,
                    showWaveGlow = isSelected,
                    waveColor = VexCrimson,
                    onClick = { selectedTier = tier }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedTier = tier },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = VexCrimson,
                                    unselectedColor = VexLavender
                                )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tier.title,
                                        color = VexWhite,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.5.sp
                                    )
                                    if (isActive) {
                                        VexStatusPill(text = "ACTIVE", color = VexEmerald)
                                    }
                                }
                                Text(
                                    text = tier.subtitle,
                                    color = VexLavender,
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        if (isSelected) {
                            Spacer(modifier = Modifier.height(8.dp))
                            tier.features.forEach { feat ->
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = VexEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = feat,
                                        color = VexWhite.copy(alpha = 0.9f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Apply Tier CTA Button
            item {
                VexPrimaryButton(
                    text = "APPLY ${selectedTier.title}",
                    icon = Icons.Default.Check,
                    onClick = {
                        BombShieldManager.applyTier(context, selectedTier)
                        Toast.makeText(
                            context,
                            "${selectedTier.title} applied (Call threshold: ${selectedTier.callThreshold}).",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun VcsCounterCard(
    label: String,
    count: Int,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    VexPlumCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        showWaveGlow = true,
        waveColor = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                color = accent,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = VexLavender,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}
