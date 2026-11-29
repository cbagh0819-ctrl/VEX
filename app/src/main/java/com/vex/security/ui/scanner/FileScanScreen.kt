package com.vex.security.ui.scanner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.model.FileMetadata
import com.vex.security.monitor.AutomaticFileAnalyzer
import com.vex.security.monitor.StorageScanner
import com.vex.security.repository.ThreatRepository
import com.vex.security.scanner.FileScanner
import com.vex.security.scanner.FileThreatAnalyzer
import com.vex.security.scanner.FileThreatReport
import com.vex.security.security.ThreatAnalysis
import com.vex.security.security.ThreatEngine
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexScoreProgressBar
import com.vex.security.ui.components.VexSecondaryButton
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class FileScanResultUi(
    val metadata: FileMetadata,
    val contentReport: FileThreatReport,
    val engineAnalysis: ThreatAnalysis
)

@Composable
fun FileScanScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var isScanning by remember { mutableStateOf(false) }
    var activeResult by remember { mutableStateOf<FileScanResultUi?>(null) }
    var batchResults by remember { mutableStateOf<List<FileScanResultUi>>(emptyList()) }

    fun scanSingleUri(uri: Uri) {
        scope.launch {
            isScanning = true
            val res = withContext(Dispatchers.IO) {
                val meta = FileScanner.scanFile(context, uri, "MANUAL_FILE_SCAN")
                val report = FileThreatAnalyzer.analyzeContent(context, uri, meta.extension)
                val autoInds = AutomaticFileAnalyzer.analyze(meta).toMutableList()
                val engine = ThreatEngine.analyze(autoInds, context)
                val mergedScore = maxOf(engine.score, (report.riskScore * 100f).toInt()).coerceIn(0, 100)

                runCatching {
                    ThreatRepository.sendThreatEvent(
                        context = context,
                        deviceId = DeviceIdentity.getDeviceId(context),
                        threatType = "FILE_DEEP_SCAN",
                        riskScore = mergedScore,
                        riskLevel = when {
                            mergedScore >= 75 -> "QUARANTINE"
                            mergedScore >= 50 -> "BLOCK"
                            mergedScore >= 25 -> "WARN"
                            else -> "SAFE"
                        },
                        action = if (mergedScore >= 50) "BLOCK" else "ALLOW",
                        status = if (mergedScore >= 50) "OPEN" else "RESOLVED",
                        indicators = autoInds,
                        source = meta.fileName,
                        explanation = report.findings.firstOrNull() ?: engine.explanation.reasons.firstOrNull() ?: "",
                        recommendation = engine.explanation.recommendation
                    )
                }

                FileScanResultUi(meta, report, engine)
            }
            activeResult = res
            isScanning = false
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) scanSingleUri(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "FILE SECURITY",
            accentWord = "SCAN",
            subtitle = "Magic-Byte, PDF JS, ZIP Bomb & SHA-256 Analyzer",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Scan Files & Storage Card
            item {
                VexPlumCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "SCAN FILES & STORAGE",
                            color = VexWhite,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Inspect Downloads, masquerading extensions, script payloads, & compute SHA-256 file hashes.",
                            color = VexLavender,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        VexPrimaryButton(
                            text = if (isScanning) "SCANNING STORAGE..." else "SCAN DEVICE STORAGE FILES",
                            icon = Icons.Default.FolderOpen,
                            enabled = !isScanning,
                            onClick = {
                                scope.launch {
                                    isScanning = true
                                    val list = withContext(Dispatchers.IO) {
                                        val files = StorageScanner.getRecentFiles(context).take(20)
                                        files.map { sf ->
                                            val meta = FileScanner.scanFile(context, sf.uri, "STORAGE_SCAN")
                                            val report = FileThreatAnalyzer.analyzeContent(context, sf.uri, meta.extension)
                                            val inds = AutomaticFileAnalyzer.analyze(meta)
                                            val engine = ThreatEngine.analyze(inds, context)
                                            FileScanResultUi(meta, report, engine)
                                        }
                                    }
                                    batchResults = list
                                    activeResult = list.maxByOrNull {
                                        maxOf(it.engineAnalysis.score, (it.contentReport.riskScore * 100).toInt())
                                    }
                                    isScanning = false
                                    Toast.makeText(
                                        context,
                                        "Inspected ${list.size} storage file(s).",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        VexSecondaryButton(
                            text = "PICK SPECIFIC FILE TO SCAN",
                            icon = Icons.Default.FileOpen,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { filePicker.launch(arrayOf("*/*")) }
                        )
                    }
                }
            }

            if (isScanning) {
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

            // 2. File Security Result + SHA-256 Digest Card
            activeResult?.let { res ->
                val combinedScore = maxOf(res.engineAnalysis.score, (res.contentReport.riskScore * 100f).toInt()).coerceIn(0, 100)
                val level = when {
                    combinedScore >= 75 -> "CRITICAL"
                    combinedScore >= 50 -> "BLOCK"
                    combinedScore >= 25 -> "WARN"
                    else -> "SAFE"
                }
                val accent = riskLevelColor(level)

                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.5f),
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
                                    text = "FILE SECURITY RESULT",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                                VexStatusPill(text = res.contentReport.verdict, color = accent)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "TARGET FILE",
                                color = VexLavender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${res.metadata.fileName} (${res.contentReport.trueType})",
                                color = VexWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "SHA-256 DIGEST",
                                color = VexLavender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VexPlumSurfaceAlt,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = res.metadata.sha256 ?: "UNAVAILABLE",
                                        color = VexWhite,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(res.metadata.sha256 ?: ""))
                                            Toast.makeText(context, "SHA-256 copied", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCopy,
                                            contentDescription = "Copy SHA-256",
                                            tint = VexCrimson,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            VexScoreProgressBar(
                                label = "RISK SCORE",
                                score = combinedScore,
                                color = accent
                            )
                        }
                    }
                }

                // 3. Deep File Inspection Findings Card
                item {
                    VexPlumCard(cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "DEEP FILE INSPECTION FINDINGS",
                                color = VexWhite,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.5.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val allFindings = (res.contentReport.findings + res.engineAnalysis.explanation.reasons).distinct()
                            allFindings.forEach { finding ->
                                val isClean = combinedScore < 25
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (isClean) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (isClean) VexEmerald else accent,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = finding,
                                        color = VexWhite.copy(alpha = 0.9f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (batchResults.isNotEmpty()) {
                item {
                    Text(
                        text = "SCANNED STORAGE FILES (${batchResults.size})",
                        color = VexTextDark,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.sp
                    )
                }

                items(batchResults) { item ->
                    val score = maxOf(item.engineAnalysis.score, (item.contentReport.riskScore * 100f).toInt())
                    val color = if (score >= 50) VexCrimson else VexEmerald
                    VexPlumCard(
                        cornerRadius = 16.dp,
                        onClick = { activeResult = item }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FindInPage,
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.metadata.fileName,
                                    color = VexWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.contentReport.trueType} • ${item.metadata.sizeBytes / 1024} KB",
                                    color = VexLavender,
                                    fontSize = 11.sp
                                )
                            }
                            VexStatusPill(text = item.contentReport.verdict, color = color)
                        }
                    }
                }
            }
        }
    }
}
