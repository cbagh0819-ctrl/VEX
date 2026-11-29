package com.vex.security.ui.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.data.AssetDbStatus
import com.vex.security.telecom.BombShieldManager
import com.vex.security.ui.components.VexCyberOwlMascot
import com.vex.security.ui.components.VexDiagonalRibbonBackground
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexHairlineLight
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexTextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    var targetProgress by remember { mutableFloatStateOf(0.15f) }
    var statusText by remember { mutableStateOf("INITIALIZING SECURITY ENGINE...") }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 420),
        label = "splashProgress"
    )

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching { BombShieldManager.init(context) }
        }
        statusText = "VERIFYING THREAT SIGNATURES..."
        targetProgress = 0.42f
        delay(350)

        withContext(Dispatchers.IO) {
            AssetDbStatus.isPhishingDbReady(context)
            AssetDbStatus.isSpamDbReady(context)
            AssetDbStatus.isUsbDbReady(context)
            AssetDbStatus.isMalwareHashDbReady(context)
        }
        statusText = "ARMING ZERO-TRUST TELECOM SHIELD..."
        targetProgress = 0.78f
        delay(350)

        statusText = "VEX ENGINE ACTIVE • READY"
        targetProgress = 1.0f
        delay(420)
        onFinished()
    }

    VexDiagonalRibbonBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Center Brand Hero: Cyber Owl Mascot holding V-Shield + Wordmarks
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VexCyberOwlMascot(
                    modifier = Modifier.size(164.dp),
                    isSafe = true,
                    animatePulse = true
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "VEX",
                    color = VexCrimson,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 48.sp,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "CYBER GUARD",
                    color = VexTextDark,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    letterSpacing = 3.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "— YOUR ANDROID SECURITY SHIELD —",
                    color = VexTextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.1.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Bottom Engine Initialization Meter
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        color = VexPlum,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        color = VexCrimson,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = VexCrimson,
                    trackColor = VexHairlineLight,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
