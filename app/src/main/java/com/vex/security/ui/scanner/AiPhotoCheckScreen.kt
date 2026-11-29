package com.vex.security.ui.scanner

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.vex.security.metadata.ExtractedMetadata
import com.vex.security.metadata.MetadataExtractor
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatAnalysis
import com.vex.security.security.ThreatEngine
import com.vex.security.security.ThreatIndicators
import com.vex.security.ui.components.ThreatExplanationCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSemiArcRiskGauge
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexHairlinePlum
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

private data class PhotoDeepfakeResult(
    val previewBitmap: Bitmap?,
    val metadata: ExtractedMetadata,
    val cameraDevice: String,
    val softwareTag: String,
    val gpsLocation: String,
    val faceCount: Int,
    val analysis: ThreatAnalysis
)

private suspend fun detectFacesCount(bitmap: Bitmap): Int = suspendCancellableCoroutine { cont ->
    val opts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .build()
    val detector = FaceDetection.getClient(opts)
    detector.process(InputImage.fromBitmap(bitmap, 0))
        .addOnSuccessListener { faces ->
            if (cont.isActive) cont.resume(faces.size)
        }
        .addOnFailureListener {
            if (cont.isActive) cont.resume(0)
        }
}

@Composable
fun AiPhotoCheckScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isAnalyzing by remember { mutableStateOf(false) }
    var photoResult by remember { mutableStateOf<PhotoDeepfakeResult?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isAnalyzing = true
                val res = withContext(Dispatchers.IO) {
                    val metadata = MetadataExtractor.extract(context, uri)
                    val bitmap = runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    }.getOrNull()

                    val faceCount = if (bitmap != null) detectFacesCount(bitmap) else 0
                    val details = metadata.details

                    val cameraMake = details["Camera Make"] ?: details["Make"] ?: ""
                    val cameraModel = details["Camera Model"] ?: details["Model"] ?: ""
                    val cameraDevice = listOf(cameraMake, cameraModel)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { "None (Missing Camera EXIF)" }

                    val software = details["Software"] ?: details["Creator Tool"] ?: details["Processing Software"] ?: "Unknown"
                    val gps = details["GPS Coordinates"] ?: details["GPS Latitude"] ?: "Not Embedded"

                    val indicators = mutableListOf<String>()
                    val swLower = software.lowercase()
                    val nameLower = metadata.name.lowercase()
                    val aiKeywords = listOf(
                        "midjourney", "stable diffusion", "dall-e", "dalle", "firefly",
                        "comfyui", "automatic1111", "novelai", "imagen", "bing image",
                        "generative", "c2pa", "synthid", "ai_generated", "deepfake"
                    )

                    if (aiKeywords.any { swLower.contains(it) || nameLower.contains(it) }) {
                        indicators.add(ThreatIndicators.AI_SYNTHETIC_GENERATOR)
                    } else {
                        if (cameraModel.isBlank() && cameraMake.isBlank()) {
                            indicators.add(ThreatIndicators.MISSING_METADATA)
                            if (faceCount > 0 || swLower.contains("photoshop") || swLower.contains("gimp")) {
                                indicators.add(ThreatIndicators.AI_IMAGE_INDICATOR)
                            }
                        }
                        if (indicators.isEmpty()) {
                            indicators.add(ThreatIndicators.CAMERA_AUTHENTIC)
                        }
                    }

                    val analysis = ThreatEngine.analyze(indicators, context)
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "AI_PHOTO_DEEPFAKE",
                            riskScore = analysis.score,
                            riskLevel = analysis.level,
                            action = analysis.action,
                            status = if (analysis.score >= 50) "OPEN" else "RESOLVED",
                            indicators = indicators,
                            source = metadata.name,
                            explanation = analysis.explanation.reasons.firstOrNull() ?: "",
                            recommendation = analysis.explanation.recommendation
                        )
                    }

                    PhotoDeepfakeResult(
                        previewBitmap = bitmap,
                        metadata = metadata,
                        cameraDevice = cameraDevice,
                        softwareTag = software,
                        gpsLocation = gps,
                        faceCount = faceCount,
                        analysis = analysis
                    )
                }
                photoResult = res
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
            title = "AI PHOTO &",
            accentWord = "DEEPFAKE CHECK",
            subtitle = "EXIF Forensics, Generator Signatures & ML Kit Face Check",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Preview Frame + [AI] Badge + Choose Photo CTA
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(VexPlumDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = photoResult?.previewBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Selected Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ImageSearch,
                                        contentDescription = null,
                                        tint = VexLavender,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "SELECT PHOTO FOR DEEPFAKE INSPECTION",
                                        color = VexLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VexCrimson,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "[AI]",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        VexPrimaryButton(
                            text = if (isAnalyzing) "RUNNING FORENSIC SCAN..." else "CHOOSE PHOTO TO SCAN",
                            icon = Icons.Default.ImageSearch,
                            enabled = !isAnalyzing,
                            onClick = { imagePicker.launch("image/*") }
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

            photoResult?.let { res ->
                val accent = riskLevelColor(res.analysis.level)
                val badgeText = when {
                    res.analysis.score >= 70 -> "SYNTHETIC IMAGE DETECTED"
                    res.analysis.score >= 30 -> "MISSING CAMERA METADATA"
                    else -> "AUTHENTIC CAMERA PHOTO"
                }

                // 2. Metadata Analysis Table Card
                item {
                    VexPlumCard(cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "METADATA ANALYSIS",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.5.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetadataRowItem("Camera Device", res.cameraDevice)
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                            MetadataRowItem("Detected Software", res.softwareTag)
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                            MetadataRowItem("GPS Location", res.gpsLocation)
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 8.dp))
                            MetadataRowItem("Faces Detected (ML Kit)", "${res.faceCount} face(s)")
                        }
                    }
                }

                // 3. Risk Score Arc Gauge Card
                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.5f),
                        showWaveGlow = true,
                        waveColor = accent
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "RISK SCORE",
                                color = VexLavender,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(width = 190.dp, height = 104.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                VexSemiArcRiskGauge(
                                    score = res.analysis.score,
                                    gaugeColor = accent,
                                    modifier = Modifier.size(180.dp)
                                )
                                Text(
                                    text = "${res.analysis.score} / 100",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            VexStatusPill(
                                text = badgeText,
                                color = accent,
                                filled = res.analysis.score >= 50
                            )
                        }
                    }
                }

                // 4. Explainable AI Recommendation
                item {
                    ThreatExplanationCard(
                        explanation = res.analysis.explanation,
                        riskLevel = res.analysis.level,
                        title = "EXPLAINABLE AI RECOMMENDATION"
                    )
                }
            }
        }
    }
}

@Composable
internal fun MetadataRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = VexLavender,
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = VexWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp
        )
    }
}
