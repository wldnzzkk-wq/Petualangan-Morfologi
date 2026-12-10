package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SunnyYellow
import kotlin.math.sin

private data class ConfettiParticle(
    val xFraction: Float,
    val startOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val swayAmplitude: Float,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 34
) {
    val palette = remember {
        listOf(PastelPurple, SkyBlue, SunnyYellow, MintGreen, SoftPink)
    }

    val particles = remember(particleCount) {
        List(particleCount) { index ->
            ConfettiParticle(
                xFraction = ((index * 37) % 100) / 100f,
                startOffset = ((index * 19) % 100) / 100f,
                speed = 0.65f + ((index * 13) % 10) * 0.06f,
                sizeDp = 7f + (index % 5) * 2.5f,
                color = palette[index % palette.size],
                swayAmplitude = 14f + (index % 4) * 6f,
                isCircle = index % 3 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val yProgress = (progress * p.speed + p.startOffset) % 1f
            val y = yProgress * (h + 40f) - 20f
            val x = p.xFraction * w + sin((yProgress * 6.28f * 2f).toDouble()).toFloat() * p.swayAmplitude
            val pxSize = p.sizeDp * density

            if (p.isCircle) {
                drawCircle(
                    color = p.color.copy(alpha = 0.88f),
                    radius = pxSize * 0.5f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = yProgress * 360f, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = 0.88f),
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.35f),
                        size = Size(pxSize, pxSize * 0.7f)
                    )
                }
            }
        }
    }
}
