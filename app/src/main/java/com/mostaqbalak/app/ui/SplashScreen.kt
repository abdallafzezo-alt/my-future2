package com.mostaqbalak.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostaqbalak.app.R
import com.mostaqbalak.app.audio.SoundEffectsEngine
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Graceful 5.0-second animated Splash Screen using TWO SEPARATE image assets:
 * 1) R.drawable.splash_london_bg (vertical cosmic London skyline, no text/logo)
 * 2) R.drawable.splash_mostaqbalak_logo (transparent PNG logo emblem)
 */
@Composable
fun SplashScreen(
    localizedSubtitle: String,
    startupSoundEnabled: Boolean,
    onSplashFinished: () -> Unit
) {
    val bgAlpha = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.76f) }
    val textAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "splash_glow")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_phase"
    )

    LaunchedEffect(Unit) {
        if (startupSoundEnabled) {
            SoundEffectsEngine.playStartupIntro()
        }
        bgAlpha.animateTo(1f, tween(durationMillis = 700))
        coroutineScope {
            launch { logoAlpha.animateTo(1f, tween(durationMillis = 700)) }
            launch { logoScale.animateTo(1f, tween(durationMillis = 900)) }
        }
        textAlpha.animateTo(1f, tween(durationMillis = 600))
        delay(2800)
        onSplashFinished()
    }

    val pulseColors = listOf(Color(0xFF32B8FF), Color(0xFF7255E8), Color(0xFFFFC247))
    val activePulseColor = pulseColors[((phase / 2.1f).toInt()) % pulseColors.size]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101027))
    ) {
        // Layer 1: Separate Vertical London Cosmic Background
        Image(
            painter = painterResource(id = R.drawable.splash_london_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(bgAlpha.value)
        )

        // Contrast scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF101027).copy(alpha = 0.65f),
                            Color(0xFF101027).copy(alpha = 0.38f),
                            Color(0xFF101027).copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Centerpiece: Alternating Light Aura + Golden Particles + Transparent Logo PNG + Brand Titles
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val pulseR = size.minDimension * (0.40f + 0.04f * sin(phase))

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(activePulseColor.copy(alpha = 0.55f), Color.Transparent),
                            center = c,
                            radius = pulseR * 1.35f
                        ),
                        radius = pulseR * 1.35f,
                        center = c
                    )
                    drawCircle(
                        color = Color(0xFFFFC247).copy(alpha = 0.55f),
                        radius = pulseR * 1.12f,
                        center = c,
                        style = Stroke(width = 3f)
                    )
                    for (i in 0 until 8) {
                        val a = phase + i * (Math.PI / 4).toFloat()
                        val pr = pulseR * 1.18f
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFFFFC247) else Color(0xFF32B8FF),
                            radius = 5f,
                            center = Offset(c.x + cos(a) * pr, c.y + sin(a) * pr)
                        )
                    }
                }

                // Layer 2: Separate Transparent Logo PNG
                Image(
                    painter = painterResource(id = R.drawable.splash_mostaqbalak_logo),
                    contentDescription = "Mostaqbalak Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(188.dp)
                        .alpha(logoAlpha.value)
                        .scale(logoScale.value)
                )

                // Sweeping Golden Arrow Glow
                Canvas(
                    modifier = Modifier
                        .size(40.dp)
                        .offset(x = 58.dp, y = (-32).dp)
                        .alpha(logoAlpha.value * (0.45f + 0.45f * sin(phase * 2)))
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFC247).copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.alpha(textAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Mostaqbalak · مستقبلك",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your Future Starts Here!",
                    color = Color(0xFFFFC247),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Future in 5000 English Sentences",
                    color = Color(0xFF32B8FF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                if (localizedSubtitle != "Your Future in 5000 English Sentences") {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = localizedSubtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
