package com.vex.security.ui.scanner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatAnalysis
import com.vex.security.security.ThreatEngine
import com.vex.security.security.ThreatIndicators
import com.vex.security.security.UrlAnalyzer
import com.vex.security.ui.components.ThreatExplanationCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexScoreProgressBar
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QrCheckScreen(
    initialPayload: String? = null,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scannedContent by remember { mutableStateOf(initialPayload ?: "") }
    var qrAnalysis by remember { mutableStateOf<ThreatAnalysis?>(null) }

    fun inspectQrPayload(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        scannedContent = text
        scope.launch {
            val analysis = withContext(Dispatchers.IO) {
                val indicators = if (
                    text.startsWith("http", ignoreCase = true) ||
                    text.contains(".") ||
                    text.contains("://")
                ) {
                    UrlAnalyzer.analyze(text).toMutableList()
                } else {
                    mutableListOf(ThreatIndicators.NORMAL_URL)
                }

                // Check SMS/UPI/Executable payloads inside QR
                val lower = text.lowercase()
                if (lower.startsWith("javascript:") || lower.contains(".apk") || lower.contains("upi://pay?pa=")) {
                    if (!indicators.contains(ThreatIndicators.SUSPICIOUS_URL) && !lower.contains("upi://")) {
                        indicators.add(ThreatIndicators.SUSPICIOUS_URL)
                    }
                }
                val res = ThreatEngine.analyze(indicators, context)
                runCatching {
                    ThreatRepository.sendThreatEvent(
                        context = context,
                        deviceId = DeviceIdentity.getDeviceId(context),
                        threatType = "QR_CODE_SECURITY",
                        riskScore = res.score,
                        riskLevel = res.level,
                        action = res.action,
                        status = if (res.score >= 50) "OPEN" else "RESOLVED",
                        indicators = indicators,
                        source = text.take(80),
                        explanation = res.explanation.reasons.firstOrNull() ?: "",
                        recommendation = res.explanation.recommendation
                    )
                }
                res
            }
            qrAnalysis = analysis
        }
    }

    LaunchedEffect(initialPayload) {
        if (!initialPayload.isNullOrBlank()) {
            inspectQrPayload(initialPayload)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val image = InputImage.fromFilePath(context, uri)
                BarcodeScanning.getClient().process(image)
                    .addOnSuccessListener { barcodes ->
                        val firstVal = barcodes.firstOrNull()?.rawValue
                        if (!firstVal.isNullOrBlank()) {
                            inspectQrPayload(firstVal)
                        } else {
                            Toast.makeText(context, "No readable QR code found in image.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Failed to decode QR image.", Toast.LENGTH_SHORT).show()
                    }
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to read image file.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "QR CODE",
            accentWord = "SCANNER",
            subtitle = "Decode & Verify QR Links Before Opening",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Dark Plum Camera Viewfinder Reticle Card
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .background(VexPlumDeep, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(136.dp)) {
                                val corner = 24.dp.toPx()
                                val sw = 3.5.dp.toPx()
                                val w = size.width
                                val h = size.height
                                drawLine(VexCrimson, Offset(0f, 0f), Offset(corner, 0f), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(0f, 0f), Offset(0f, corner), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(w, 0f), Offset(w - corner, 0f), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(w, 0f), Offset(w, corner), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(0f, h), Offset(corner, h), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(0f, h), Offset(0f, h - corner), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(w, h), Offset(w - corner, h), sw, StrokeCap.Round)
                                drawLine(VexCrimson, Offset(w, h), Offset(w, h - corner), sw, StrokeCap.Round)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = VexWhite.copy(alpha = 0.88f),
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ALIGN QR CODE IN FRAME",
                                    color = VexLavender,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenCamera,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VexCrimson)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SCAN QR",
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.5.sp
                                )
                            }

                            Button(
                                onClick = { galleryLauncher.launch("image/*") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VexPlumSurfaceAlt),
                                border = BorderStroke(1.dp, VexLavender.copy(alpha = 0.35f))
                            ) {
                                Icon(Icons.Default.PhotoLibrary, null, tint = VexWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "UPLOAD QR",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. Scan Result Card
            qrAnalysis?.let { res ->
                val safetyScore = (100 - res.score).coerceIn(0, 100)
                val accent = riskLevelColor(res.level)
                val statusLabel = if (res.level == "SAFE") {
                    "SAFE • NO THREAT DETECTED"
                } else {
                    "${res.level} • INSPECT PAYLOAD"
                }

                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.55f),
                        showWaveGlow = true,
                        waveColor = accent
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "SCAN RESULT",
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
                                Text(
                                    text = scannedContent,
                                    color = VexWhite,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            VexScoreProgressBar(
                                label = "SAFETY SCORE",
                                score = safetyScore,
                                color = if (safetyScore >= 75) VexEmerald else accent
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            VexStatusPill(
                                text = statusLabel,
                                color = accent,
                                filled = res.score >= 50
                            )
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
