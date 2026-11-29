package com.vex.security.ui.scanner

import android.content.ContentValues
import android.media.ExifInterface
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.vex.security.metadata.ExtractedMetadata
import com.vex.security.metadata.MetadataExtractor
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatAnalysis
import com.vex.security.security.ThreatEngine
import com.vex.security.security.ThreatIndicators
import com.vex.security.ui.components.ThreatExplanationCard
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSecondaryButton
import com.vex.security.ui.components.VexSemiArcRiskGauge
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexAmber
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexHairlinePlum
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun NoMetadataCheckScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var extracted by remember { mutableStateOf<ExtractedMetadata?>(null) }
    var privacyScore by remember { mutableStateOf(0) }
    var analysis by remember { mutableStateOf<ThreatAnalysis?>(null) }
    var isStripping by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            scope.launch {
                val (meta, score, threatAnalysis) = withContext(Dispatchers.IO) {
                    val m = MetadataExtractor.extract(context, uri)
                    val d = m.details
                    val hasGps = d.keys.any { it.contains("GPS", ignoreCase = true) }
                    val hasCamera = d.keys.any {
                        it.contains("Camera", ignoreCase = true) ||
                            it.contains("Model", ignoreCase = true) ||
                            it.contains("Make", ignoreCase = true)
                    }
                    val hasSoftware = d.keys.any { it.contains("Software", ignoreCase = true) }

                    var s = 5
                    if (hasGps) s += 65
                    if (hasCamera) s += 15
                    if (hasSoftware) s += 10
                    s = s.coerceIn(0, 100)

                    val inds = mutableListOf<String>()
                    if (!m.hasMetadata) {
                        inds.add(ThreatIndicators.MISSING_METADATA)
                    } else if (hasGps) {
                        inds.add(ThreatIndicators.AI_IMAGE_INDICATOR)
                    } else {
                        inds.add(ThreatIndicators.CAMERA_AUTHENTIC)
                    }

                    val engineResult = ThreatEngine.analyze(inds, context)
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "NO_METADATA_PRIVACY_AUDIT",
                            riskScore = s,
                            riskLevel = when {
                                s >= 70 -> "QUARANTINE"
                                s >= 30 -> "WARN"
                                else -> "SAFE"
                            },
                            action = if (hasGps) "WARN" else "ALLOW",
                            status = if (hasGps) "OPEN" else "RESOLVED",
                            indicators = inds,
                            source = m.name,
                            explanation = if (hasGps) {
                                "GPS coordinates & device EXIF metadata exposed inside file."
                            } else if (!m.hasMetadata) {
                                "Metadata completely stripped (zero-EXIF)."
                            } else {
                                "Camera device tags present without sensitive GPS coordinates."
                            },
                            recommendation = if (hasGps) {
                                "Strip EXIF metadata before sharing publicly."
                            } else {
                                "File privacy posture verified."
                            }
                        )
                    }
                    Triple(m, s, engineResult)
                }
                extracted = meta
                privacyScore = score
                analysis = threatAnalysis
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "NO",
            accentWord = "METADATA",
            subtitle = "EXIF Privacy Exposure Audit & Safe Stripping",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "AUDIT HIDDEN EXIF, GPS & AUTHOR TAGS",
                            color = VexWhite,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Detect embedded GPS coordinates, smartphone camera serial metadata, or clean files completely before sharing.",
                            color = VexLavender,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        VexPrimaryButton(
                            text = "PICK IMAGE OR MEDIA FILE",
                            icon = Icons.Default.PrivacyTip,
                            onClick = { filePicker.launch(arrayOf("image/*", "video/*", "*/*")) }
                        )
                    }
                }
            }

            extracted?.let { meta ->
                val accent = when {
                    privacyScore >= 70 -> VexCrimson
                    privacyScore >= 30 -> VexAmber
                    else -> VexEmerald
                }
                val isImage = meta.mimeType?.startsWith("image/") == true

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
                                text = "PRIVACY EXPOSURE SCORE",
                                color = VexLavender,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier.size(width = 186.dp, height = 102.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                VexSemiArcRiskGauge(
                                    score = privacyScore,
                                    gaugeColor = accent,
                                    modifier = Modifier.size(176.dp)
                                )
                                Text(
                                    text = "$privacyScore / 100",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 23.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            VexStatusPill(
                                text = when {
                                    privacyScore >= 70 -> "GPS / EXIF LEAK RISK"
                                    !meta.hasMetadata -> "ZERO METADATA • CLEAN"
                                    else -> "LOW DEVICE METADATA"
                                },
                                color = accent
                            )
                        }
                    }
                }

                item {
                    VexPlumCard(cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "EXTRACTED METADATA (${meta.details.size} TAGS)",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.5.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetadataRowItem("File Name", meta.name)
                            HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                            MetadataRowItem("MIME Type", meta.mimeType ?: "Unknown")
                            if (meta.details.isNotEmpty()) {
                                meta.details.entries.take(10).forEach { (k, v) ->
                                    HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                                    MetadataRowItem(k, v.take(36))
                                }
                            } else {
                                HorizontalDivider(color = VexHairlinePlum, modifier = Modifier.padding(vertical = 7.dp))
                                Text(
                                    text = "No camera, GPS, or software metadata tags detected.",
                                    color = VexEmerald,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                if (isImage && selectedUri != null && meta.hasMetadata) {
                    item {
                        VexSecondaryButton(
                            text = if (isStripping) "STRIPPING METADATA..." else "STRIP EXIF & EXPORT CLEAN COPY",
                            icon = Icons.Default.CleaningServices,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (isStripping) return@VexSecondaryButton
                                isStripping = true
                                scope.launch {
                                    val savedName = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val temp = File.createTempFile("vex_strip_", ".jpg", context.cacheDir)
                                            context.contentResolver.openInputStream(selectedUri!!)?.use { inp ->
                                                FileOutputStream(temp).use { out -> inp.copyTo(out) }
                                            }
                                            val exif = ExifInterface(temp.absolutePath)
                                            val tagsToScrub = listOf(
                                                ExifInterface.TAG_MAKE,
                                                ExifInterface.TAG_MODEL,
                                                ExifInterface.TAG_SOFTWARE,
                                                ExifInterface.TAG_DATETIME,
                                                ExifInterface.TAG_GPS_LATITUDE,
                                                ExifInterface.TAG_GPS_LATITUDE_REF,
                                                ExifInterface.TAG_GPS_LONGITUDE,
                                                ExifInterface.TAG_GPS_LONGITUDE_REF,
                                                ExifInterface.TAG_GPS_ALTITUDE
                                            )
                                            tagsToScrub.forEach { exif.setAttribute(it, null) }
                                            exif.saveAttributes()

                                            val cleanName = "VEX_CLEAN_${System.currentTimeMillis()}.jpg"
                                            val values = ContentValues().apply {
                                                put(MediaStore.Images.Media.DISPLAY_NAME, cleanName)
                                                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/VEX_Clean")
                                            }
                                            val destUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                                            if (destUri != null) {
                                                context.contentResolver.openOutputStream(destUri)?.use { out ->
                                                    temp.inputStream().use { it.copyTo(out) }
                                                }
                                            }
                                            temp.delete()
                                            cleanName
                                        }.getOrNull()
                                    }
                                    isStripping = false
                                    if (savedName != null) {
                                        Toast.makeText(context, "Saved scrubbed photo: $savedName", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Could not scrub this format; only JPEG EXIF is supported.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }

                analysis?.let { a ->
                    item {
                        ThreatExplanationCard(
                            explanation = a.explanation,
                            riskLevel = a.level
                        )
                    }
                }
            }
        }
    }
}
