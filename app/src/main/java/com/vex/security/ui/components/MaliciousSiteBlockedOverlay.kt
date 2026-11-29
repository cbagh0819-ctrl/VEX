package com.vex.security.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexCrimsonDark
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexWhite

/**
 * Full-screen Active Threat Intercept overlay matching
 * 'URL Check & Phishing Analyzer + Active Threat Intercept.png'.
 */
@Composable
fun MaliciousSiteBlockedOverlay(
    blockedUrl: String,
    riskScore: Int,
    threatIndicators: List<String>,
    onReturnToSafety: () -> Unit,
    onProceedAnyway: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF470B26),
                        VexPlumDeep,
                        Color(0xFF10051E)
                    )
                )
            )
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "VEX CYBER GUARD",
                    color = VexCrimson,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp,
                    letterSpacing = 1.6.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Glowing corner-bracketed crimson shield
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val b = 22.dp.toPx()
                        val s = 3.dp.toPx()
                        val w = size.width
                        val h = size.height
                        drawLine(VexCrimson, Offset(0f, 0f), Offset(b, 0f), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(0f, 0f), Offset(0f, b), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(w, 0f), Offset(w - b, 0f), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(w, 0f), Offset(w, b), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(0f, h), Offset(b, h), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(0f, h), Offset(0f, h - b), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(w, h), Offset(w - b, h), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(VexCrimson, Offset(w, h), Offset(w, h - b), strokeWidth = s, cap = StrokeCap.Round)
                    }

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = VexCrimson.copy(alpha = 0.16f),
                        border = BorderStroke(2.dp, VexCrimson),
                        modifier = Modifier.size(98.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.GppBad,
                                contentDescription = "Blocked",
                                tint = VexCrimson,
                                modifier = Modifier.size(58.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "MALICIOUS SITE BLOCKED\nBY VEX SHIELD",
                    color = VexWhite,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VexPlum,
                    border = BorderStroke(1.dp, VexCrimson.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = blockedUrl,
                        color = VexLavender,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // THREAT DETECTED card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexPlum,
                    border = BorderStroke(1.4.dp, VexCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "THREAT DETECTED",
                                color = VexCrimson,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp
                            )
                            VexStatusPill(
                                text = "SCORE $riskScore • BLOCKED",
                                color = VexCrimson,
                                filled = true
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val displayList = if (threatIndicators.isNotEmpty()) threatIndicators else listOf(
                            "High-risk phishing or malware signature intercepted before connection"
                        )
                        displayList.forEach { reason ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BugReport,
                                    contentDescription = null,
                                    tint = VexCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = reason,
                                    color = VexWhite,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VexPrimaryButton(
                    text = "RETURN TO SAFETY",
                    icon = Icons.AutoMirrored.Filled.Undo,
                    containerColor = VexCrimson,
                    onClick = onReturnToSafety
                )

                if (onProceedAnyway != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onProceedAnyway) {
                        Text(
                            text = "Proceed anyway (Not Recommended)",
                            color = VexLavender.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
