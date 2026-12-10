package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CharacterAvatar
import com.example.model.CharacterMood
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.TextPrimary

@Composable
fun AdventurerCharacter(
    mood: CharacterMood,
    modifier: Modifier = Modifier,
    avatar: CharacterAvatar = CharacterAvatar.COWOK_RAKA,
    playerName: String = avatar.displayName,
    size: Dp = 76.dp,
    showNameBadge: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "characterAnim")
    val bounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = when (mood) {
            CharacterMood.WALKING -> -9f
            CharacterMood.CELEBRATING -> -12f
            CharacterMood.HAPPY -> -3f
            CharacterMood.SAD -> 0f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    CharacterMood.WALKING -> 260
                    CharacterMood.CELEBRATING -> 320
                    else -> 900
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    val swayAngle by infiniteTransition.animateFloat(
        initialValue = when (mood) {
            CharacterMood.WALKING -> -6f
            CharacterMood.CELEBRATING -> -5f
            else -> 0f
        },
        targetValue = when (mood) {
            CharacterMood.WALKING -> 6f
            CharacterMood.CELEBRATING -> 5f
            else -> 0f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    val tunicColor = when (avatar) {
        CharacterAvatar.COWOK_RAKA -> PastelPurple
        CharacterAvatar.COWOK_BIMA -> SkyBlueDeep
        CharacterAvatar.CEWEK_SARI -> SoftPink
        CharacterAvatar.CEWEK_NADIA -> MintGreen
    }
    val scarfColor = when (avatar) {
        CharacterAvatar.COWOK_RAKA -> MintGreen
        CharacterAvatar.COWOK_BIMA -> SunnyYellow
        CharacterAvatar.CEWEK_SARI -> SunnyYellow
        CharacterAvatar.CEWEK_NADIA -> SunnyYellow
    }
    val backpackColor = when (avatar) {
        CharacterAvatar.COWOK_RAKA -> Color(0xFFB45309)
        CharacterAvatar.COWOK_BIMA -> Color(0xFF1E3A8A)
        CharacterAvatar.CEWEK_SARI -> PastelPurpleDeep
        CharacterAvatar.CEWEK_NADIA -> SoftPinkDeep
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val yShift = bounce * (h / 76f)

            // Ground shadow
            drawOval(
                color = Color(0x33334155),
                topLeft = Offset(w * 0.22f, h * 0.87f),
                size = Size(w * 0.56f, h * 0.10f)
            )

            rotate(degrees = swayAngle, pivot = Offset(w * 0.5f, h * 0.85f)) {
                // Backpack
                drawRoundRect(
                    color = backpackColor,
                    topLeft = Offset(w * 0.14f, h * 0.45f + yShift),
                    size = Size(w * 0.24f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = SunnyYellow,
                    topLeft = Offset(w * 0.16f, h * 0.48f + yShift),
                    size = Size(w * 0.18f, h * 0.08f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )

                // Boots
                drawRoundRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(w * 0.34f, h * 0.77f + yShift),
                    size = Size(w * 0.13f, h * 0.11f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(w * 0.53f, h * 0.77f + yShift),
                    size = Size(w * 0.13f, h * 0.11f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )

                // Tunic / Dress Body
                if (avatar == CharacterAvatar.CEWEK_SARI) {
                    // Flared adventure tunic dress
                    val dressPath = Path().apply {
                        moveTo(w * 0.33f, h * 0.47f + yShift)
                        lineTo(w * 0.67f, h * 0.47f + yShift)
                        lineTo(w * 0.73f, h * 0.78f + yShift)
                        lineTo(w * 0.27f, h * 0.78f + yShift)
                        close()
                    }
                    drawPath(dressPath, tunicColor)
                } else {
                    drawRoundRect(
                        color = tunicColor,
                        topLeft = Offset(w * 0.31f, h * 0.47f + yShift),
                        size = Size(w * 0.38f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                }

                // Belt
                drawRoundRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(w * 0.31f, h * 0.64f + yShift),
                    size = Size(w * 0.38f, h * 0.055f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                drawRoundRect(
                    color = SunnyYellow,
                    topLeft = Offset(w * 0.45f, h * 0.63f + yShift),
                    size = Size(w * 0.10f, h * 0.075f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )

                // Arms
                val armY = if (mood == CharacterMood.CELEBRATING) h * 0.34f else h * 0.52f
                drawLine(
                    color = Color(0xFFFDE2C4),
                    start = Offset(w * 0.32f, h * 0.52f + yShift),
                    end = Offset(w * 0.18f, armY + yShift),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFFDE2C4),
                    start = Offset(w * 0.68f, h * 0.52f + yShift),
                    end = Offset(w * 0.82f, armY + yShift),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )

                // Scarf / Collar
                drawRoundRect(
                    color = scarfColor,
                    topLeft = Offset(w * 0.33f, h * 0.45f + yShift),
                    size = Size(w * 0.34f, h * 0.095f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )

                // Avatar-specific Hair / Hijab behind head
                when (avatar) {
                    CharacterAvatar.CEWEK_SARI -> {
                        // Cute twin pigtails
                        drawCircle(Color(0xFF451A03), radius = w * 0.11f, center = Offset(w * 0.25f, h * 0.33f + yShift))
                        drawCircle(Color(0xFF451A03), radius = w * 0.11f, center = Offset(w * 0.75f, h * 0.33f + yShift))
                        drawCircle(SunnyYellow, radius = w * 0.035f, center = Offset(w * 0.30f, h * 0.28f + yShift))
                        drawCircle(SunnyYellow, radius = w * 0.035f, center = Offset(w * 0.70f, h * 0.28f + yShift))
                    }
                    CharacterAvatar.CEWEK_NADIA -> {
                        // Pastel purple hijab wrap framing face
                        drawCircle(
                            color = PastelPurple,
                            radius = w * 0.245f,
                            center = Offset(w * 0.50f, h * 0.31f + yShift)
                        )
                        drawRoundRect(
                            color = PastelPurpleDeep,
                            topLeft = Offset(w * 0.28f, h * 0.34f + yShift),
                            size = Size(w * 0.44f, h * 0.17f),
                            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                        )
                    }
                    CharacterAvatar.COWOK_BIMA -> {
                        // Spiky dark hair peeking at temples
                        drawCircle(Color(0xFF1E293B), radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.29f + yShift))
                    }
                    CharacterAvatar.COWOK_RAKA -> {
                        drawCircle(Color(0xFF78350F), radius = w * 0.215f, center = Offset(w * 0.50f, h * 0.29f + yShift))
                    }
                }

                // Face
                drawCircle(
                    color = Color(0xFFFDE2C4),
                    radius = w * 0.195f,
                    center = Offset(w * 0.50f, h * 0.305f + yShift)
                )

                // Bangs for Sari & Bima
                if (avatar == CharacterAvatar.CEWEK_SARI) {
                    drawArc(
                        color = Color(0xFF451A03),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = Offset(w * 0.30f, h * 0.12f + yShift),
                        size = Size(w * 0.40f, h * 0.20f)
                    )
                }

                // Rosy cheeks
                drawCircle(
                    color = SoftPink.copy(alpha = 0.65f),
                    radius = w * 0.04f,
                    center = Offset(w * 0.37f, h * 0.345f + yShift)
                )
                drawCircle(
                    color = SoftPink.copy(alpha = 0.65f),
                    radius = w * 0.04f,
                    center = Offset(w * 0.63f, h * 0.345f + yShift)
                )

                // Eyes
                if (mood == CharacterMood.CELEBRATING) {
                    val leftEye = Path().apply {
                        moveTo(w * 0.39f, h * 0.295f + yShift)
                        quadraticTo(w * 0.42f, h * 0.245f + yShift, w * 0.45f, h * 0.295f + yShift)
                    }
                    val rightEye = Path().apply {
                        moveTo(w * 0.55f, h * 0.295f + yShift)
                        quadraticTo(w * 0.58f, h * 0.245f + yShift, w * 0.61f, h * 0.295f + yShift)
                    }
                    drawPath(leftEye, TextPrimary, style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))
                    drawPath(rightEye, TextPrimary, style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))
                } else {
                    drawCircle(TextPrimary, radius = w * 0.03f, center = Offset(w * 0.42f, h * 0.295f + yShift))
                    drawCircle(TextPrimary, radius = w * 0.03f, center = Offset(w * 0.58f, h * 0.295f + yShift))
                    drawCircle(PureWhite, radius = w * 0.011f, center = Offset(w * 0.41f, h * 0.285f + yShift))
                    drawCircle(PureWhite, radius = w * 0.011f, center = Offset(w * 0.57f, h * 0.285f + yShift))
                }

                // Mouth
                val mouthPath = Path().apply {
                    if (mood == CharacterMood.SAD) {
                        moveTo(w * 0.44f, h * 0.395f + yShift)
                        quadraticTo(w * 0.50f, h * 0.355f + yShift, w * 0.56f, h * 0.395f + yShift)
                    } else {
                        moveTo(w * 0.43f, h * 0.365f + yShift)
                        quadraticTo(w * 0.50f, h * 0.43f + yShift, w * 0.57f, h * 0.365f + yShift)
                    }
                }
                drawPath(mouthPath, TextPrimary, style = Stroke(width = w * 0.028f, cap = StrokeCap.Round))

                // Avatar-specific Headwear
                when (avatar) {
                    CharacterAvatar.COWOK_RAKA -> {
                        drawArc(
                            color = SunnyYellow,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(w * 0.29f, h * 0.05f + yShift),
                            size = Size(w * 0.42f, h * 0.28f)
                        )
                        drawRoundRect(
                            color = PastelPurpleDeep,
                            topLeft = Offset(w * 0.29f, h * 0.16f + yShift),
                            size = Size(w * 0.42f, h * 0.045f),
                            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                        )
                        drawOval(
                            color = SunnyYellowDeep,
                            topLeft = Offset(w * 0.20f, h * 0.18f + yShift),
                            size = Size(w * 0.60f, h * 0.07f)
                        )
                        drawLine(
                            color = SoftPink,
                            start = Offset(w * 0.67f, h * 0.17f + yShift),
                            end = Offset(w * 0.77f, h * 0.06f + yShift),
                            strokeWidth = w * 0.045f,
                            cap = StrokeCap.Round
                        )
                    }
                    CharacterAvatar.COWOK_BIMA -> {
                        // Cool sky-blue explorer cap with front visor
                        drawArc(
                            color = SkyBlue,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(w * 0.28f, h * 0.06f + yShift),
                            size = Size(w * 0.44f, h * 0.26f)
                        )
                        drawRoundRect(
                            color = SkyBlueDeep,
                            topLeft = Offset(w * 0.28f, h * 0.16f + yShift),
                            size = Size(w * 0.50f, h * 0.055f),
                            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                        )
                        drawCircle(SunnyYellow, radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.12f + yShift))
                    }
                    CharacterAvatar.CEWEK_SARI -> {
                        // Cute pink explorer beret with little flower
                        drawOval(
                            color = SoftPinkDeep,
                            topLeft = Offset(w * 0.27f, h * 0.08f + yShift),
                            size = Size(w * 0.46f, h * 0.14f)
                        )
                        drawCircle(SunnyYellow, radius = w * 0.045f, center = Offset(w * 0.66f, h * 0.14f + yShift))
                    }
                    CharacterAvatar.CEWEK_NADIA -> {
                        // Star pin & mint explorer headband over hijab
                        drawRoundRect(
                            color = MintGreen,
                            topLeft = Offset(w * 0.29f, h * 0.12f + yShift),
                            size = Size(w * 0.42f, h * 0.05f),
                            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                        )
                        drawCircle(SunnyYellow, radius = w * 0.045f, center = Offset(w * 0.64f, h * 0.145f + yShift))
                    }
                }

                // Celebration sparkles
                if (mood == CharacterMood.CELEBRATING) {
                    drawCircle(SunnyYellow, radius = w * 0.032f, center = Offset(w * 0.13f, h * 0.22f + yShift))
                    drawCircle(MintGreen, radius = w * 0.028f, center = Offset(w * 0.87f, h * 0.24f + yShift))
                    drawCircle(PastelPurple, radius = w * 0.028f, center = Offset(w * 0.82f, h * 0.10f + yShift))
                }
            }
        }

        if (showNameBadge) {
            Box(
                modifier = Modifier
                    .shadow(2.dp, RoundedCornerShape(10.dp))
                    .background(PureWhite, RoundedCornerShape(10.dp))
                    .border(1.dp, PastelPurple.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = playerName.ifBlank { avatar.displayName },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PastelPurpleDeep
                    )
                )
            }
        }
    }
}
