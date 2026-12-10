package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PastelPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import kotlin.math.sin

/**
 * 3D tactile arcade-style game button with bottom bevel lip and top glossy highlight.
 */
@Composable
fun ChunkyGameButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    lipColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    tag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val lipHeight = if (isPressed && enabled) 1.dp else 5.dp
    val topOffset = if (isPressed && enabled) 4.dp else 0.dp

    val baseModifier = modifier
        .height(height + 5.dp)
        .let { if (tag != null) it.testTag(tag) else it }

    Box(
        modifier = baseModifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    ) {
        // Bottom 3D Lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .background(
                    color = if (enabled) lipColor else Color(0xFF94A3B8),
                    shape = RoundedCornerShape(24.dp)
                )
        )

        // Top Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = topOffset)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    color = if (enabled) containerColor else Color(0xFFCBD5E1),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(2.dp, PureWhite.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Subtle glossy top highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(6.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .background(PureWhite.copy(alpha = 0.25f), RoundedCornerShape(50))
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Animated whimsical storybook background with drifting clouds, rolling hills, and twinkling stars.
 */
@Composable
fun FloatingStorybookSky(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skyAnim")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloudDrift"
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Multi-stop dreamy pastel sky
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to SkyBlue.copy(alpha = 0.42f),
                0.45f to Color(0xFFF5F3FF),
                1.0f to PastelPurpleSoft
            )
        )

        // Soft glowing sun orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SunnyYellow.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(w * 0.84f, h * 0.12f),
                radius = w * 0.34f
            ),
            radius = w * 0.34f,
            center = Offset(w * 0.84f, h * 0.12f)
        )

        // Rolling pastel hills at the bottom
        val backHill = Path().apply {
            moveTo(0f, h * 0.86f)
            quadraticTo(w * 0.28f, h * 0.76f, w * 0.58f, h * 0.85f)
            quadraticTo(w * 0.82f, h * 0.91f, w, h * 0.82f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, MintGreen.copy(alpha = 0.28f))

        val frontHill = Path().apply {
            moveTo(0f, h * 0.91f)
            quadraticTo(w * 0.38f, h * 0.96f, w * 0.72f, h * 0.87f)
            quadraticTo(w * 0.90f, h * 0.84f, w, h * 0.90f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontHill, PastelPurple.copy(alpha = 0.20f))

        // Drifting fluffy clouds
        val cloud1X = ((drift * 1.2f) % 1.3f - 0.15f) * w
        val cloud2X = (((drift + 0.52f) * 1.1f) % 1.3f - 0.15f) * w
        drawCloudCluster(Offset(cloud1X, h * 0.10f), w * 0.20f)
        drawCloudCluster(Offset(cloud2X, h * 0.22f), w * 0.16f)

        // Twinkling storybook sparkles
        val sparkleSpots = listOf(
            Offset(w * 0.12f, h * 0.14f) to SunnyYellowDeep,
            Offset(w * 0.88f, h * 0.26f) to PastelPurple,
            Offset(w * 0.16f, h * 0.42f) to SoftPink,
            Offset(w * 0.86f, h * 0.58f) to SkyBlue
        )
        sparkleSpots.forEachIndexed { idx, (pos, col) ->
            val bob = sin((drift * 6.28f + idx).toDouble()).toFloat() * 8f
            drawCircle(
                color = col.copy(alpha = twinkle * 0.65f),
                radius = 7f + (idx % 2) * 3f,
                center = Offset(pos.x, pos.y + bob)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloudCluster(
    center: Offset,
    width: Float
) {
    val h = width * 0.44f
    val color = PureWhite.copy(alpha = 0.85f)
    drawCircle(color, radius = h * 0.52f, center = Offset(center.x - width * 0.22f, center.y))
    drawCircle(color, radius = h * 0.70f, center = Offset(center.x, center.y - h * 0.14f))
    drawCircle(color, radius = h * 0.48f, center = Offset(center.x + width * 0.24f, center.y + h * 0.04f))
}

/**
 * Glossy candy-styled progress bar with animated progress and a goal flag icon.
 */
@Composable
fun CandyProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val clamped by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "candyProgress"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(PastelPurpleSoft)
                .border(1.5.dp, PastelPurple.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(PastelPurple, PastelPurpleDeep, MintGreenDeep)
                            )
                        )
                ) {
                    // Glossy highlight strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                            .background(PureWhite.copy(alpha = 0.35f), RoundedCornerShape(50))
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(26.dp)
                .shadow(2.dp, CircleShape)
                .background(
                    color = if (clamped >= 0.99f) MintGreen else SunnyYellow,
                    shape = CircleShape
                )
                .border(1.5.dp, PureWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                tint = if (clamped >= 0.99f) MintGreenDeep else SunnyYellowDeep,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
