package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.model.MorphologyQuestion
import com.example.ui.components.AdventureMapCanvas
import com.example.ui.components.CandyProgressBar
import com.example.ui.components.ChunkyGameButton
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.AppBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.MintGreenSoft
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PastelPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SoftPinkSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    uiState: GameUiState,
    isSoundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onOpenActiveChallenge: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onContinueAfterFeedback: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onBackToMenu: () -> Unit
) {
    BackHandler {
        if (uiState.isPaused) onResume() else onPause()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            GameHudBar(
                uiState = uiState,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = onToggleSound,
                onPauseClick = onPause
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AdventureMapCanvas(
                    uiState = uiState,
                    onNodeClick = { _ -> onOpenActiveChallenge() },
                    modifier = Modifier.fillMaxSize()
                )

                val activeQ = uiState.activeQuestion
                if (activeQ != null && !uiState.isQuizModalOpen && !uiState.isPaused) {
                    ActiveChallengeBottomBar(
                        challengeNumber = uiState.currentChallengeIndex + 1,
                        topic = activeQ.topic,
                        isMoving = uiState.isCharacterMoving,
                        onOpenChallenge = onOpenActiveChallenge,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }

        if (uiState.isQuizModalOpen && uiState.activeQuestion != null && !uiState.isPaused) {
            QuizModalOverlay(
                question = uiState.activeQuestion!!,
                challengeNumber = uiState.currentChallengeIndex + 1,
                selectedOptionIndex = uiState.selectedOptionIndex,
                isAnswerSubmitted = uiState.isAnswerSubmitted,
                isLastAnswerCorrect = uiState.isLastAnswerCorrect,
                onSelectOption = onSelectAnswer,
                onContinue = onContinueAfterFeedback
            )
        }

        if (uiState.isPaused) {
            PauseMenuOverlay(
                onResume = onResume,
                onRestart = onRestart,
                onBackToMenu = onBackToMenu
            )
        }
    }
}

@Composable
private fun GameHudBar(
    uiState: GameUiState,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onPauseClick: () -> Unit
) {
    val activeStep = (uiState.completedCount + 1).coerceAtMost(uiState.totalChallenges)

    Surface(
        color = Color.Transparent,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    listOf(PastelPurpleSoft, SkyBlueSoft, SunnyYellowSoft)
                ),
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
            )
            .border(
                width = 2.dp,
                color = PureWhite,
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.about_game_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PastelPurpleDeep,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSoundEnabled) MintGreenSoft else SoftPinkSoft,
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                1.5.dp,
                                if (isSoundEnabled) MintGreenDeep else SoftPinkDeep,
                                CircleShape
                            )
                            .clip(CircleShape)
                            .clickable(onClick = onToggleSound)
                            .testTag("hud_sound_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSoundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_toggle_sound),
                                tint = if (isSoundEnabled) MintGreenDeep else SoftPinkDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        modifier = Modifier
                            .border(1.5.dp, PastelPurple, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onPauseClick)
                            .testTag("pause_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause_button),
                                tint = PastelPurpleDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.btn_pause),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PastelPurpleDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyYellow,
                    modifier = Modifier.border(1.5.dp, SunnyYellowDeep.copy(alpha = 0.4f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = SunnyYellowDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.hud_score_label)}: ${uiState.score}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.testTag("hud_score")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftPinkSoft,
                    modifier = Modifier.border(1.5.dp, SoftPinkDeep.copy(alpha = 0.3f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("hud_lives"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 1..uiState.maxLives) {
                            Icon(
                                imageVector = if (i <= uiState.lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_life_heart),
                                tint = if (i <= uiState.lives) SoftPinkDeep else TextSecondary.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.hud_progress_format, activeStep, uiState.totalChallenges),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PastelPurpleDeep
                    ),
                    modifier = Modifier.testTag("hud_progress_label")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CandyProgressBar(
                progress = uiState.completedCount.toFloat() / uiState.totalChallenges.toFloat()
            )
        }
    }
}

@Composable
private fun ActiveChallengeBottomBar(
    challengeNumber: Int,
    topic: String,
    isMoving: Boolean,
    onOpenChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(26.dp))
            .border(2.5.dp, PastelPurple, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(SunnyYellowSoft, PureWhite, PastelPurpleSoft)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tantangan $challengeNumber: $topic",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PastelPurpleDeep,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = if (isMoving) "Penjelajah sedang melangkah..." else stringResource(R.string.tap_active_node_hint),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            ChunkyGameButton(
                text = "BUKA",
                onClick = onOpenChallenge,
                enabled = !isMoving,
                containerColor = PastelPurpleDeep,
                lipColor = Color(0xFF5B21B6),
                contentColor = PureWhite,
                icon = Icons.Rounded.Quiz,
                height = 46.dp,
                modifier = Modifier.width(122.dp),
                tag = "open_challenge_button"
            )
        }
    }
}

@Composable
private fun QuizModalOverlay(
    question: MorphologyQuestion,
    challengeNumber: Int,
    selectedOptionIndex: Int?,
    isAnswerSubmitted: Boolean,
    isLastAnswerCorrect: Boolean?,
    onSelectOption: (Int) -> Unit,
    onContinue: () -> Unit
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isAnswerSubmitted, isLastAnswerCorrect) {
        if (isAnswerSubmitted && isLastAnswerCorrect == false) {
            val deltas = listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f)
            deltas.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(45))
            }
        }
    }

    val optionLetters = listOf("A", "B", "C", "D")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99334155))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isAnswerSubmitted && isLastAnswerCorrect == true) {
            ConfettiOverlay(particleCount = 34)
        }

        Card(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .shadow(20.dp, RoundedCornerShape(30.dp))
                .border(3.dp, SunnyYellow, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(PastelPurpleSoft, SkyBlueSoft.copy(alpha = 0.7f), SunnyYellowSoft)
                        )
                    )
                    .verticalScroll(rememberScrollState())
            ) {
                // Colorful Royal Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(PastelPurpleDeep, Color(0xFF6366F1), SkyBlueDeep)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SunnyYellow,
                            modifier = Modifier.border(1.5.dp, PureWhite, RoundedCornerShape(50))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SunnyYellowDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.challenge_number_format, challengeNumber),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MintGreenSoft,
                            modifier = Modifier.border(1.5.dp, PureWhite, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = question.topic,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MintGreenDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    // Colorful Question Prompt Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, PastelPurple, RoundedCornerShape(22.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(PureWhite, Color(0xFFF5F3FF))
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.testTag("quiz_question_text")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Full-Color Distinct Option Palette (A=Purple, B=Sky, C=Yellow, D=Mint)
                    val idlePalettes = listOf(
                        Triple(PastelPurpleSoft, PastelPurple, PastelPurpleDeep),
                        Triple(SkyBlueSoft, SkyBlue, SkyBlueDeep),
                        Triple(SunnyYellowSoft, SunnyYellowDeep.copy(alpha = 0.65f), SunnyYellowDeep),
                        Triple(MintGreenSoft, MintGreen, MintGreenDeep)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEachIndexed { index, optionText ->
                            val isSelected = selectedOptionIndex == index
                            val isCorrectOption = index == question.correctIndex
                            val (idleBg, idleBorder, idleBadge) = idlePalettes[index % idlePalettes.size]

                            val containerColor = when {
                                !isAnswerSubmitted -> idleBg
                                isCorrectOption -> MintGreen
                                isSelected && !isCorrectOption -> SoftPink
                                else -> PureWhite.copy(alpha = 0.72f)
                            }
                            val borderColor = when {
                                !isAnswerSubmitted -> idleBorder
                                isCorrectOption -> MintGreenDeep
                                isSelected && !isCorrectOption -> SoftPinkDeep
                                else -> Color(0xFFCBD5E1)
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = containerColor,
                                shadowElevation = if (!isAnswerSubmitted) 4.dp else 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.5.dp, borderColor, RoundedCornerShape(20.dp))
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = !isAnswerSubmitted) { onSelectOption(index) }
                                    .testTag("quiz_option_${optionLetters[index]}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                color = when {
                                                    !isAnswerSubmitted -> idleBadge
                                                    isCorrectOption -> MintGreenDeep
                                                    isSelected -> SoftPinkDeep
                                                    else -> Color(0xFF94A3B8)
                                                },
                                                shape = CircleShape
                                            )
                                            .border(1.5.dp, PureWhite, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optionLetters[index],
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isAnswerSubmitted && isCorrectOption) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MintGreenDeep,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else if (isAnswerSubmitted && isSelected && !isCorrectOption) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = SoftPinkDeep,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                AnimatedVisibility(
                    visible = isAnswerSubmitted && isLastAnswerCorrect != null,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f)
                ) {
                    val correct = isLastAnswerCorrect == true
                    val feedbackBg = if (correct) MintGreenSoft else SoftPinkSoft
                    val feedbackBorder = if (correct) MintGreenDeep else SoftPinkDeep
                    val correctLetter = optionLetters.getOrElse(question.correctIndex) { "" }
                    val correctText = question.options.getOrElse(question.correctIndex) { "" }

                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(feedbackBg, RoundedCornerShape(20.dp))
                                .border(2.dp, feedbackBorder, RoundedCornerShape(20.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (correct) {
                                            stringResource(R.string.feedback_correct_title)
                                        } else {
                                            stringResource(R.string.feedback_wrong_title)
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = feedbackBorder,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (correct) SunnyYellow else PureWhite
                                    ) {
                                        Text(
                                            text = if (correct) {
                                                stringResource(R.string.feedback_score_bonus)
                                            } else {
                                                stringResource(R.string.feedback_life_lost)
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (correct) SunnyYellowDeep else SoftPinkDeep,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (!correct) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${stringResource(R.string.feedback_correct_answer_label)} $correctLetter. $correctText",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ChunkyGameButton(
                            text = stringResource(R.string.btn_continue),
                            onClick = onContinue,
                            containerColor = PastelPurpleDeep,
                            lipColor = Color(0xFF5B21B6),
                            contentColor = PureWhite,
                            height = 52.dp,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "continue_button"
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PauseMenuOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA334155))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(30.dp))
                .border(3.dp, PastelPurpleSoft, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(SunnyYellow, CircleShape)
                        .border(2.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = SunnyYellowDeep,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = PastelPurpleDeep
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.pause_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_resume_game),
                    onClick = onResume,
                    containerColor = PastelPurpleDeep,
                    lipColor = Color(0xFF5B21B6),
                    contentColor = PureWhite,
                    icon = Icons.Rounded.PlayArrow,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "resume_game_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_restart_game),
                    onClick = onRestart,
                    containerColor = SunnyYellow,
                    lipColor = SunnyYellowDeep,
                    contentColor = TextPrimary,
                    icon = Icons.Rounded.Refresh,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "restart_game_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_back_main_menu),
                    onClick = onBackToMenu,
                    containerColor = PureWhite,
                    lipColor = PastelPurple,
                    contentColor = PastelPurpleDeep,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "pause_main_menu_button"
                )
            }
        }
    }
}
