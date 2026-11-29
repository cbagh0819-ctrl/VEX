package com.vex.security.ui.scanner

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatAnalysis
import com.vex.security.security.ThreatEngine
import com.vex.security.security.UrlAnalyzer
import com.vex.security.ui.components.MaliciousSiteBlockedOverlay
import com.vex.security.ui.components.ThreatExplanationCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexScoreProgressBar
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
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

@Composable
fun UrlScanScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var urlInput by remember { mutableStateOf("") }
    var lastCheckedUrl by remember { mutableStateOf("") }
    var analysisResult by remember { mutableStateOf<ThreatAnalysis?>(null) }
    var showBlockOverlay by remember { mutableStateOf(false) }

    fun evaluateUrl(target: String) {
        val cleaned = target.trim()
        if (cleaned.isEmpty()) return
        urlInput = cleaned
        lastCheckedUrl = cleaned

        scope.launch {
            val res = withContext(Dispatchers.IO) {
                val indicators = UrlAnalyzer.analyze(cleaned)
                val analysis = ThreatEngine.analyze(indicators, context)
                runCatching {
                    ThreatRepository.sendThreatEvent(
                        context = context,
                        deviceId = DeviceIdentity.getDeviceId(context),
                        threatType = "URL_PHISHING_CHECK",
                        riskScore = analysis.score,
                        riskLevel = analysis.level,
                        action = analysis.action,
                        status = if (analysis.score >= 50) "OPEN" else "RESOLVED",
                        indicators = indicators,
                        source = cleaned,
                        explanation = analysis.explanation.reasons.firstOrNull() ?: "",
                        recommendation = analysis.explanation.recommendation
                    )
                }
                analysis
            }
            analysisResult = res
            if (res.score >= 50) {
                showBlockOverlay = true
            }
        }
    }

    if (showBlockOverlay && analysisResult != null) {
        MaliciousSiteBlockedOverlay(
            blockedUrl = lastCheckedUrl,
            riskScore = analysisResult!!.score,
            threatIndicators = analysisResult!!.explanation.reasons,
            onReturnToSafety = {
                showBlockOverlay = false
            },
            onProceedAnyway = {
                showBlockOverlay = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "URL CHECK &",
            accentWord = "PHISHING",
            subtitle = "On-Device Heuristic Phishing & Malware Link Inspector",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Dark Plum URL Input Card
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "ENTER WEB URL TO SCAN",
                            color = VexLavender,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            placeholder = {
                                Text("https://example.com or link...", color = VexLavender.copy(alpha = 0.6f))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VexCrimson,
                                unfocusedBorderColor = VexPlumSurfaceAlt,
                                focusedContainerColor = VexPlumSurfaceAlt,
                                unfocusedContainerColor = VexPlumSurfaceAlt,
                                focusedTextColor = VexWhite,
                                unfocusedTextColor = VexWhite,
                                cursorColor = VexCrimson
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        VexPrimaryButton(
                            text = "ANALYZE URL SAFETY",
                            icon = Icons.Default.Search,
                            onClick = { evaluateUrl(urlInput) }
                        )
                    }
                }
            }

            // 2. Quick Test Samples
            item {
                VexSectionDivider(label = "QUICK TEST SAMPLES")
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SampleChipButton(
                        label = "Phishing",
                        color = VexCrimson,
                        modifier = Modifier.weight(1f),
                        onClick = { evaluateUrl("http://paypal-verify-login.xyz/auth") }
                    )
                    SampleChipButton(
                        label = "Malware",
                        color = VexAmber,
                        modifier = Modifier.weight(1f),
                        onClick = { evaluateUrl("http://185.220.101.4/update-payload.apk") }
                    )
                    SampleChipButton(
                        label = "Safe",
                        color = VexEmerald,
                        modifier = Modifier.weight(1f),
                        onClick = { evaluateUrl("https://github.com/cbagh0819-ctrl/VEX") }
                    )
                }
            }

            // 3. URL Security Result Card
            analysisResult?.let { res ->
                val accent = riskLevelColor(res.level)
                val displayLevel = if (res.score >= 75) "CRITICAL" else res.level

                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.6f),
                        showWaveGlow = true,
                        waveColor = accent
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "URL SECURITY RESULT",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp
                            )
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
                                        text = lastCheckedUrl,
                                        color = VexWhite,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (res.score < 50) {
                                                val safeUrl = if (lastCheckedUrl.startsWith("http")) lastCheckedUrl else "https://$lastCheckedUrl"
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                                                }
                                            } else {
                                                showBlockOverlay = true
                                            }
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Inspect",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            VexScoreProgressBar(
                                label = "RISK SCORE",
                                score = res.score,
                                color = accent
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VexStatusPill(
                                    text = "RISK LEVEL: $displayLevel",
                                    color = accent,
                                    filled = res.score >= 50
                                )
                                if (res.score >= 50) {
                                    Text(
                                        text = "OPEN INTERCEPT SHIELD",
                                        color = VexCrimson,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.clickable { showBlockOverlay = true }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    ThreatExplanationCard(
                        explanation = res.explanation,
                        riskLevel = res.level
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleChipButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.2.dp, color)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        }
    }
}
