package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CharacterMood
import com.example.model.GameUiState
import com.example.ui.components.AdventurerCharacter
import com.example.ui.components.ChunkyGameButton
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.FloatingStorybookSky
import com.example.ui.theme.AppBackground
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.MintGreenSoft
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PastelPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SoftPinkSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VictoryScreen(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    BackHandler { onBackToMenu() }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingStorybookSky()
        ConfettiOverlay(particleCount = 46)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Castle + Celebrating Chosen Character + Animated Golden Trophy Showcase
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(30.dp))
                        .border(3.dp, PureWhite, RoundedCornerShape(30.dp)),
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(226.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_castle_banner_1796882866565),
                            contentDescription = stringResource(R.string.cd_castle_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(28.dp))
                        )

                        // Soft bottom glow scrim for character & trophy contrast
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCCFFFFFF))
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AdventurerCharacter(
                                mood = CharacterMood.CELEBRATING,
                                avatar = uiState.selectedAvatar,
                                playerName = uiState.playerName,
                                size = 94.dp,
                                showNameBadge = true
                            )
                            ChampionTrophyShowcase()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyYellow,
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(2.dp, PureWhite, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = SunnyYellowDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.victory_trophy_badge),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.victory_title),
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = PastelPurpleDeep,
                        fontSize = 26.sp,
                        lineHeight = 32.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Hebat, ${uiState.playerName}! ${stringResource(R.string.victory_subtitle)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_final_score),
                        value = "${uiState.score}",
                        icon = Icons.Rounded.Star,
                        bgColor = SunnyYellow,
                        accentColor = SunnyYellowDeep,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_lives_left),
                        value = "${uiState.lives}",
                        icon = Icons.Rounded.Favorite,
                        bgColor = SoftPinkSoft,
                        accentColor = SoftPinkDeep,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_correct_count),
                        value = "${uiState.correctAnswers}",
                        icon = Icons.Rounded.CheckCircle,
                        bgColor = MintGreenSoft,
                        accentColor = MintGreenDeep,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_wrong_count),
                        value = "${uiState.wrongAnswers}",
                        icon = Icons.Rounded.Close,
                        bgColor = PastelPurpleSoft,
                        accentColor = PastelPurpleDeep,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_play_again),
                    onClick = onPlayAgain,
                    containerColor = PastelPurpleDeep,
                    lipColor = Color(0xFF5B21B6),
                    contentColor = PureWhite,
                    icon = Icons.Rounded.Refresh,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "victory_play_again_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_back_main_menu),
                    onClick = onBackToMenu,
                    containerColor = PureWhite,
                    lipColor = PastelPurple,
                    contentColor = PastelPurpleDeep,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "victory_main_menu_button"
                )
            }
        }
    }
}

/**
 * Animated Champion Golden Trophy with rotating sunburst rays, pop-in spring entrance, and floating bob + sparkles.
 */
@Composable
private fun ChampionTrophyShowcase() {
    val popScale = remember { Animatable(0.25f) }
    LaunchedEffect(Unit) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "trophyChampionAnim")
    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunRotation"
    )
    val trophyBob by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophyBob"
    )
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparklePulse"
    )

    Box(
        modifier = Modifier
            .size(108.dp)
            .scale(popScale.value),
        contentAlignment = Alignment.Center
    ) {
        // Rotating Sunburst Halo + Orbiting Champion Stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            rotate(degrees = sunRotation, pivot = center) {
                for (i in 0 until 8) {
                    val angleRad = Math.toRadians((i * 45).toDouble())
                    val start = Offset(
                        x = center.x + (size.width * 0.22f * cos(angleRad)).toFloat(),
                        y = center.y + (size.height * 0.22f * sin(angleRad)).toFloat()
                    )
                    val end = Offset(
                        x = center.x + (size.width * 0.45f * cos(angleRad)).toFloat(),
                        y = center.y + (size.height * 0.45f * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = GoldAccent.copy(alpha = 0.55f),
                        start = start,
                        end = end,
                        strokeWidth = 6f
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunnyYellow.copy(alpha = 0.85f), Color.Transparent),
                    center = center,
                    radius = size.width * 0.46f
                ),
                radius = size.width * 0.46f,
                center = center
            )
            // Twinkling golden sparks
            drawCircle(GoldAccent.copy(alpha = sparklePulse), radius = 6f, center = Offset(size.width * 0.16f, size.height * 0.20f))
            drawCircle(PureWhite.copy(alpha = sparklePulse), radius = 5f, center = Offset(size.width * 0.84f, size.height * 0.24f))
            drawCircle(GoldAccent.copy(alpha = sparklePulse), radius = 5f, center = Offset(size.width * 0.82f, size.height * 0.76f))
        }

        // Bouncing Golden Trophy Emblem
        Box(
            modifier = Modifier
                .offset(y = trophyBob.dp)
                .size(66.dp)
                .shadow(10.dp, CircleShape)
                .background(
                    Brush.verticalGradient(listOf(SunnyYellow, GoldAccent)),
                    CircleShape
                )
                .border(3.dp, PureWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = stringResource(R.string.victory_trophy_badge),
                tint = Color(0xFF92400E),
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun GameOverScreen(
    uiState: GameUiState,
    onTryAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    BackHandler { onBackToMenu() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SoftPinkSoft, AppBackground))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(30.dp))
                    .border(3.dp, PureWhite, RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AdventurerCharacter(
                        mood = CharacterMood.SAD,
                        avatar = uiState.selectedAvatar,
                        playerName = uiState.playerName,
                        size = 94.dp,
                        showNameBadge = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.gameover_title),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = SoftPinkDeep,
                            fontSize = 26.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.gameover_motivation),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = stringResource(R.string.stat_earned_score),
                            value = "${uiState.score}",
                            icon = Icons.Rounded.Star,
                            bgColor = SunnyYellow,
                            accentColor = SunnyYellowDeep,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_completed_challenges),
                            value = "${uiState.completedCount}/${uiState.totalChallenges}",
                            icon = Icons.Rounded.CheckCircle,
                            bgColor = MintGreenSoft,
                            accentColor = MintGreenDeep,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    ChunkyGameButton(
                        text = stringResource(R.string.btn_try_again),
                        onClick = onTryAgain,
                        containerColor = PastelPurpleDeep,
                        lipColor = Color(0xFF5B21B6),
                        contentColor = PureWhite,
                        icon = Icons.Rounded.Refresh,
                        height = 54.dp,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "gameover_try_again_button"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ChunkyGameButton(
                        text = stringResource(R.string.btn_back_menu),
                        onClick = onBackToMenu,
                        containerColor = PureWhite,
                        lipColor = PastelPurple,
                        contentColor = PastelPurpleDeep,
                        height = 52.dp,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "gameover_back_menu_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(2.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(
                    color = TextPrimary,
                    fontSize = 24.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextSecondary
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
