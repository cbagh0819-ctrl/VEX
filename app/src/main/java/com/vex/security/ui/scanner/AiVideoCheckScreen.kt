package com.vex.security.ui.scanner

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.ThreatRepository
import com.vex.security.scanner.RealAiVideoAnalyzer
import com.vex.security.scanner.VideoAnalysisReport
import com.vex.security.security.ThreatIndicators
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AiVideoCheckScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isAnalyzing by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<VideoAnalysisReport?>(null) }
    var frameThumb by remember { mutableStateOf<Bitmap?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isAnalyzing = true
                val (res, bmp) = withContext(Dispatchers.IO) {
                    val thumb = runCatching {
                        val r = MediaMetadataRetriever()
                        r.setDataSource(context, uri)
                        val f = r.getFrameAtTime(0)
                        r.release()
                        f
                    }.getOrNull()

                    val vidReport = RealAiVideoAnalyzer.analyzeVideo(context, uri)
                    val scoreInt = (vidReport.finalScore * 100f).toInt().coerceIn(0, 100)
                    val level = when {
                        scoreInt >= 70 -> "QUARANTINE"
                        scoreInt >= 45 -> "WARN"
                        else -> "SAFE"
                    }
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "AI_VIDEO_DEEPFAKE",
                            riskScore = scoreInt,
                            riskLevel = level,
                            action = if (scoreInt >= 50) "BLOCK" else "ALLOW",
                            status = if (scoreInt >= 50) "OPEN" else "RESOLVED",
                            indicators = listOf(
                                if (scoreInt >= 65) ThreatIndicators.DEEPFAKE_FACE_SYNTHESIS
                                else ThreatIndicators.CAMERA_RECORDED_VIDEO
                            ),
                            source = vidReport.fileName,
                            explanation = vidReport.findings.firstOrNull() ?: vidReport.verdict,
                            recommendation = if (scoreInt >= 50) {
                                "High synthetic confidence. Verify speaker identity via independent channel."
                            } else {
                                "Video stream passed TFLite & temporal consistency checks."
                            }
                        )
                    }
                    vidReport to thumb
                }
                report = res
                frameThumb = bmp
                isAnalyzing = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "AI VIDEO &",
            accentWord = "DEEPFAKE SCAN",
            subtitle = "On-Device TFLite Frame & Temporal Forensic Analysis",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Video Preview & Scrub Frame Card
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(VexPlumDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            if (frameThumb != null) {
                                Image(
                                    bitmap = frameThumb!!.asImageBitmap(),
                                    contentDescription = "Video Frame",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(
                                        shape = CircleShape,
                                        color = VexCrimson.copy(alpha = 0.9f),
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = VexWhite,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "SELECT VIDEO FOR DEEPFAKE ANALYSIS",
                                        color = VexLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Scrub bar overlay at bottom
                            if (report != null) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(VexPlumDeep.copy(alpha = 0.78f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { report!!.finalScore.coerceIn(0.05f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = VexCrimson,
                                        trackColor = VexPlumSurfaceAlt,
                                        strokeCap = StrokeCap.Round
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "${report!!.durationSeconds}s",
                                        color = VexWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        VexPrimaryButton(
                            text = if (isAnalyzing) "SCANNING VIDEO FRAMES..." else "CHOOSE VIDEO",
                            icon = Icons.Default.VideoLibrary,
                            enabled = !isAnalyzing,
                            onClick = { videoPicker.launch("video/*") }
                        )
                    }
                }
            }

            if (isAnalyzing) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VexCrimson)
                    }
                }
            }

            report?.let { res ->
                val scorePct = (res.finalScore * 100f).toInt().coerceIn(0, 100)
                val accent = when {
                    scorePct >= 65 -> VexCrimson
                    scorePct >= 40 -> VexAmber
                    else -> VexEmerald
                }

                // 2. Analysis Verdict + 3 Metric Tiles (Resolution, Duration, Audio Track)
                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.55f),
                        showWaveGlow = true,
                        waveColor = accent
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ANALYSIS VERDICT",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "$scorePct% SYNTHETIC RISK",
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VideoMetricTile("RESOLUTION", res.resolution, Modifier.weight(1f))
                                VideoMetricTile("DURATION", "${res.durationSeconds} sec", Modifier.weight(1f))
                                VideoMetricTile("AUDIO TRACK", if (res.hasAudio) "Present" else "Silent", Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            res.findings.forEach { finding ->
                                val isClean = scorePct < 40 && !finding.contains("AI", true)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (isClean) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = finding,
                                        color = VexWhite.copy(alpha = 0.92f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            VexStatusPill(
                                text = res.verdict,
                                color = accent,
                                filled = scorePct >= 50
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = VexPlumSurfaceAlt
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = VexLavender,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                color = VexWhite,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}
