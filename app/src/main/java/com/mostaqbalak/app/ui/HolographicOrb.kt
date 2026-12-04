package com.mostaqbalak.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    SUCCESS,
    ERROR,
    CELEBRATION
}

/**
 * 7-state Siri-inspired Holographic AI Orb for Mostaqbalak.
 * Glowing purple (#7255E8), sky blue (#32B8FF), gold (#FFC247), and green (#35D6A0) glass sphere
 * with animated robot eyes, floating particles, and concentric energy rings. Zero human avatar imagery.
 */
@Composable
fun HolographicOrb(
    state: OrbState,
    audioLevel: Float = 0f,
    size: Dp = 156.dp,
    reduceMotion: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "orb_transition")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    OrbState.CELEBRATION -> 1100
                    OrbState.THINKING -> 1400
                    else -> 2800
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    val ringPrimary = when (state) {
        OrbState.CELEBRATION -> Color(0xFFFFC247)
        OrbState.SUCCESS -> Color(0xFF35D6A0)
        OrbState.ERROR -> Color(0xFFFB7185)
        OrbState.THINKING -> Color(0xFFFFC247)
        OrbState.LISTENING -> Color(0xFF32B8FF)
        else -> Color(0xFF7255E8)
    }

    Canvas(
        modifier = Modifier
            .size(size)
            .let { if (onTap != null) it.clickable { onTap() } else it }
    ) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val baseRadius = this.size.minDimension * 0.34f
        val pulseAmp = if (reduceMotion) 0f else sin(pulse) * (if (state == OrbState.CELEBRATION) 0.08f else 0.04f)
        val energyScale = 1f + (audioLevel.coerceIn(0f, 1f) * 0.22f) + pulseAmp
        val radius = baseRadius * energyScale

        // Outer neon aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ringPrimary.copy(alpha = 0.52f), Color.Transparent),
                center = center,
                radius = radius * (if (state == OrbState.CELEBRATION) 1.85f else 1.65f)
            ),
            radius = radius * (if (state == OrbState.CELEBRATION) 1.85f else 1.65f),
            center = center
        )

        // Concentric energy rings (3rd shockwave ring on CELEBRATION)
        drawCircle(
            color = (if (state == OrbState.CELEBRATION) Color(0xFF35D6A0) else Color(0xFF32B8FF)).copy(alpha = 0.6f),
            radius = radius * 1.24f,
            center = center,
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = Color(0xFFFFC247).copy(alpha = if (state == OrbState.CELEBRATION) 0.85f else 0.4f),
            radius = radius * 1.38f,
            center = center,
            style = Stroke(width = if (state == OrbState.CELEBRATION) 3.5f else 2f)
        )
        if (state == OrbState.CELEBRATION) {
            drawCircle(
                color = Color(0xFF32B8FF).copy(alpha = 0.45f),
                radius = radius * 1.56f,
                center = center,
                style = Stroke(width = 2.5f)
            )
        }

        // Core translucent holographic sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (state == OrbState.CELEBRATION) Color(0xFF35D6A0) else Color(0xFF32B8FF)).copy(alpha = 0.92f),
                    Color(0xFF7255E8).copy(alpha = 0.88f),
                    Color(0xFF101027).copy(alpha = 0.95f)
                ),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = center
        )

        // Friendly digital robot eyes
        val eyeWidth = radius * 0.22f
        val eyeHeight = when (state) {
            OrbState.SPEAKING -> radius * 0.28f
            OrbState.SUCCESS, OrbState.CELEBRATION -> radius * 0.14f
            else -> radius * 0.2f
        }
        val eyeColor = when (state) {
            OrbState.ERROR -> Color(0xFFFDA4AF)
            OrbState.CELEBRATION, OrbState.SUCCESS -> Color(0xFFFFC247)
            else -> Color(0xFFE0F7FF)
        }

        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(center.x - radius * 0.38f, center.y - eyeHeight / 2f),
            size = Size(eyeWidth, eyeHeight),
            cornerRadius = CornerRadius(eyeWidth / 2f, eyeWidth / 2f)
        )
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(center.x + radius * 0.16f, center.y - eyeHeight / 2f),
            size = Size(eyeWidth, eyeHeight),
            cornerRadius = CornerRadius(eyeWidth / 2f, eyeWidth / 2f)
        )

        // Orbiting light particles (extra stars during CELEBRATION)
        val particleCount = if (state == OrbState.CELEBRATION) 8 else 6
        for (i in 0 until particleCount) {
            val angle = (if (reduceMotion) 0f else pulse) + (i * (2.0 * Math.PI / particleCount)).toFloat()
            val orbitR = radius * (if (state == OrbState.CELEBRATION) 1.46f else 1.32f)
            val px = center.x + cos(angle) * orbitR
            val py = center.y + sin(angle) * orbitR
            drawCircle(
                color = if (i % 2 == 0) Color(0xFFFFC247) else Color(0xFF32B8FF),
                radius = if (state == OrbState.CELEBRATION) 5.5f else 4f,
                center = Offset(px, py)
            )
        }
    }
}
