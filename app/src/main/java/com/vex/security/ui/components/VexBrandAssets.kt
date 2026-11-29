package com.vex.security.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexCrimsonDark
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumDeep
import com.vex.security.ui.theme.VexRibbonTint
import com.vex.security.ui.theme.VexWhite
import kotlin.math.PI
import kotlin.math.sin

/**
 * Crisp geometric diagonal ribbon canvas background matching the VEX Splash & Locker design.
 */
@Composable
fun VexDiagonalRibbonBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topRibbon = Path().apply {
                moveTo(0f, h * 0.14f)
                lineTo(w * 0.85f, -h * 0.04f)
                lineTo(w, h * 0.08f)
                lineTo(0f, h * 0.30f)
                close()
            }
            drawPath(
                path = topRibbon,
                brush = Brush.linearGradient(
                    colors = listOf(VexRibbonTint.copy(alpha = 0.9f), VexRibbonTint.copy(alpha = 0.25f))
                )
            )

            val bottomRibbon = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w, h * 0.50f)
                lineTo(w, h * 0.68f)
                lineTo(0f, h * 0.90f)
                close()
            }
            drawPath(
                path = bottomRibbon,
                brush = Brush.linearGradient(
                    colors = listOf(VexRibbonTint.copy(alpha = 0.35f), VexRibbonTint.copy(alpha = 0.9f))
                )
            )
        }
        content()
    }
}

/**
 * Subtle layered cyber wave overlay rendered across the bottom of Hero / KPI dark plum cards.
 */
@Composable
fun VexCardWaveOverlay(
    accentColor: Color = VexCrimson,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.82f

        val wave1 = Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY)
            val steps = 24
            for (i in 0..steps) {
                val x = (w * i) / steps
                val y = baseY - sin(i * 0.45f) * (h * 0.055f) - (i / steps.toFloat()) * (h * 0.08f)
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.20f), Color.Transparent),
                startY = h * 0.65f,
                endY = h
            )
        )

        val waveLine = Path().apply {
            val steps = 32
            for (i in 0..steps) {
                val x = (w * i) / steps
                val y = baseY - sin(i * 0.35f + 0.8f) * (h * 0.045f) - (i / steps.toFloat()) * (h * 0.06f)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        drawPath(
            path = waveLine,
            color = accentColor.copy(alpha = 0.32f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Geometric VEX Cyber-Owl mascot inside a glowing crimson ring holding the V-shield emblem.
 */
@Composable
fun VexCyberOwlMascot(
    modifier: Modifier = Modifier,
    isSafe: Boolean = true,
    animatePulse: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "owlGlow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val glowFactor = if (animatePulse) pulse else 1f
    val statusGlow = if (isSafe) VexCrimson else Color(0xFFFF1E46)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.48f
        val radius = minOf(w, h) * 0.44f

        // Outer ambient crimson halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    statusGlow.copy(alpha = 0.36f * glowFactor),
                    statusGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius * 1.18f
            ),
            center = Offset(cx, cy),
            radius = radius * 1.18f
        )

        // Glowing crimson ring backdrop
        drawCircle(
            color = VexPlumDeep,
            center = Offset(cx, cy),
            radius = radius * 0.92f
        )
        drawCircle(
            brush = Brush.linearGradient(listOf(VexCrimson, VexCrimsonDark)),
            center = Offset(cx, cy),
            radius = radius * 0.92f,
            style = Stroke(width = (radius * 0.08f))
        )

        // Geometric Owl Ear Tufts & Silhouette
        val owlHead = Path().apply {
            moveTo(cx - radius * 0.56f, cy - radius * 0.56f) // Left ear tip
            lineTo(cx - radius * 0.22f, cy - radius * 0.38f)
            lineTo(cx + radius * 0.22f, cy - radius * 0.38f)
            lineTo(cx + radius * 0.56f, cy - radius * 0.56f) // Right ear tip
            lineTo(cx + radius * 0.64f, cy - radius * 0.08f)
            lineTo(cx + radius * 0.46f, cy + radius * 0.44f)
            lineTo(cx, cy + radius * 0.58f)
            lineTo(cx - radius * 0.46f, cy + radius * 0.44f)
            lineTo(cx - radius * 0.64f, cy - radius * 0.08f)
            close()
        }
        drawPath(path = owlHead, color = VexWhite)
        drawPath(
            path = owlHead,
            color = VexPlum,
            style = Stroke(width = radius * 0.055f, join = StrokeJoin.Round)
        )

        // Dark Plum cyber visor mask across eyes
        val visor = Path().apply {
            moveTo(cx - radius * 0.50f, cy - radius * 0.14f)
            lineTo(cx - radius * 0.14f, cy - radius * 0.24f)
            lineTo(cx, cy - radius * 0.14f)
            lineTo(cx + radius * 0.14f, cy - radius * 0.24f)
            lineTo(cx + radius * 0.50f, cy - radius * 0.14f)
            lineTo(cx + radius * 0.44f, cy + radius * 0.12f)
            lineTo(cx, cy + radius * 0.20f)
            lineTo(cx - radius * 0.44f, cy + radius * 0.12f)
            close()
        }
        drawPath(path = visor, color = VexPlum)

        // Glowing Owl Eyes (^ ^ when safe, sharp diagonal threat eyes when unsafe)
        val eyeColor = if (isSafe) VexEmerald else VexCrimson
        val eyeStroke = Stroke(width = radius * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val leftEye = Path().apply {
            if (isSafe) {
                moveTo(cx - radius * 0.36f, cy + radius * 0.02f)
                lineTo(cx - radius * 0.24f, cy - radius * 0.08f)
                lineTo(cx - radius * 0.12f, cy + radius * 0.02f)
            } else {
                moveTo(cx - radius * 0.36f, cy - radius * 0.08f)
                lineTo(cx - radius * 0.12f, cy + radius * 0.03f)
            }
        }
        val rightEye = Path().apply {
            if (isSafe) {
                moveTo(cx + radius * 0.12f, cy + radius * 0.02f)
                lineTo(cx + radius * 0.24f, cy - radius * 0.08f)
                lineTo(cx + radius * 0.36f, cy + radius * 0.02f)
            } else {
                moveTo(cx + radius * 0.36f, cy - radius * 0.08f)
                lineTo(cx + radius * 0.12f, cy + radius * 0.03f)
            }
        }
        drawPath(path = leftEye, color = eyeColor, style = eyeStroke)
        drawPath(path = rightEye, color = eyeColor, style = eyeStroke)

        // Small Crimson Shield badge centered on owl chest with stylized 'V'
        val shieldTopY = cy + radius * 0.24f
        val shieldBottomY = cy + radius * 0.86f
        val shieldW = radius * 0.36f
        val shield = Path().apply {
            moveTo(cx, shieldTopY)
            lineTo(cx + shieldW, shieldTopY + radius * 0.11f)
            lineTo(cx + shieldW * 0.88f, shieldBottomY - radius * 0.18f)
            lineTo(cx, shieldBottomY)
            lineTo(cx - shieldW * 0.88f, shieldBottomY - radius * 0.18f)
            lineTo(cx - shieldW, shieldTopY + radius * 0.11f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(VexCrimson, VexCrimsonDark))
        )
        drawPath(
            path = shield,
            color = VexWhite,
            style = Stroke(width = radius * 0.045f, join = StrokeJoin.Round)
        )

        // Stylized bold 'V' inside chest shield
        val vPath = Path().apply {
            moveTo(cx - shieldW * 0.42f, shieldTopY + radius * 0.20f)
            lineTo(cx, shieldBottomY - radius * 0.17f)
            lineTo(cx + shieldW * 0.42f, shieldTopY + radius * 0.20f)
        }
        drawPath(
            path = vPath,
            color = VexWhite,
            style = Stroke(width = radius * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Clean geometric crimson Shield with centered white 'V' emblem.
 */
@Composable
fun VexShieldVEmblem(
    modifier: Modifier = Modifier,
    shieldColor: Color = VexCrimson,
    letterColor: Color = VexWhite
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val pad = minOf(w, h) * 0.08f
        val shield = Path().apply {
            moveTo(cx, pad)
            lineTo(w - pad, h * 0.22f)
            lineTo(w - pad * 1.4f, h * 0.62f)
            lineTo(cx, h - pad)
            lineTo(pad * 1.4f, h * 0.62f)
            lineTo(pad, h * 0.22f)
            close()
        }
        drawPath(path = shield, color = shieldColor)
        drawPath(
            path = shield,
            color = VexWhite.copy(alpha = 0.28f),
            style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
        )

        val vMark = Path().apply {
            moveTo(cx - w * 0.19f, h * 0.34f)
            lineTo(cx, h * 0.66f)
            lineTo(cx + w * 0.19f, h * 0.34f)
        }
        drawPath(
            path = vMark,
            color = letterColor,
            style = Stroke(width = minOf(w, h) * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Circular emerald progress ring used in Check Your Phone Hero Card.
 */
@Composable
fun VexCircularScoreRing(
    percent: Int,
    ringColor: Color = VexEmerald,
    trackColor: Color = Color(0xFF33204E),
    modifier: Modifier = Modifier
) {
    val safePct = percent.coerceIn(0, 100)
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.10f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = 360f * (safePct / 100f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

/**
 * Semi-circular risk score arc gauge used on AI Photo Deepfake / No-Metadata scanners.
 */
@Composable
fun VexSemiArcRiskGauge(
    score: Int,
    gaugeColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(0, 100)
    Canvas(modifier = modifier) {
        val strokeW = 14.dp.toPx()
        val inset = strokeW / 2f
        val diameter = size.width - strokeW
        val topLeft = Offset(inset, inset)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = Color(0xFF362252),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawArc(
            color = gaugeColor,
            startAngle = 180f,
            sweepAngle = 180f * (clamped / 100f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
}
