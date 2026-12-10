package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MorphologyQuestions
import com.example.model.GameUiState
import com.example.ui.components.ChunkyGameButton
import com.example.ui.components.FloatingStorybookSky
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
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    isSoundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onStartAdventure: () -> Unit,
    onOpenInstructions: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenTeacherMode: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        FloatingStorybookSky()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top playful badge + Sound toggle pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SunnyYellow,
                        shadowElevation = 4.dp,
                        modifier = Modifier.border(2.dp, PureWhite, RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SunnyYellowDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Game Edukasi Bahasa Indonesia",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSoundEnabled) MintGreenSoft else PastelPurpleSoft,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .border(2.dp, PureWhite, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleSound)
                            .testTag("menu_sound_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isSoundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_toggle_sound),
                                tint = if (isSoundEnabled) MintGreenDeep else PastelPurpleDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(if (isSoundEnabled) R.string.sound_on else R.string.sound_off),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSoundEnabled) MintGreenDeep else PastelPurpleDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Storybook Ribbon Title
                Text(
                    text = stringResource(R.string.game_title),
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = PastelPurpleDeep,
                        fontSize = 29.sp,
                        lineHeight = 35.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextSecondary
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Golden-trimmed Storybook Hero Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(30.dp))
                        .border(3.dp, PureWhite, RoundedCornerShape(30.dp)),
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_castle_banner_1796882866565),
                            contentDescription = stringResource(R.string.cd_castle_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(188.dp)
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        )

                        // Active Pack Tag overlapping top-right of banner
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PastelPurpleDeep.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .border(1.5.dp, PureWhite, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "${uiState.packMode.label} • ${uiState.questions.size} Soal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SunnyYellow,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        // Adventurer Portrait overlapping bottom-left of banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 138.dp, start = 16.dp, end = 16.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_adventurer_hero_1796882865539),
                                contentDescription = stringResource(R.string.cd_adventurer_hero),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(88.dp)
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .border(4.dp, SunnyYellow, CircleShape)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.explorer_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = PastelPurpleDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${uiState.questions.size} Tantangan menuju Kastel Morfologi!",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Chunky 3D Primary CTA: MULAI PETUALANGAN
                ChunkyGameButton(
                    text = stringResource(R.string.btn_start_adventure),
                    onClick = onStartAdventure,
                    containerColor = PastelPurpleDeep,
                    lipColor = Color(0xFF5B21B6),
                    contentColor = PureWhite,
                    icon = Icons.Rounded.PlayArrow,
                    height = 58.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "start_adventure_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary 3D Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChunkyGameButton(
                        text = stringResource(R.string.btn_instructions),
                        onClick = onOpenInstructions,
                        containerColor = SkyBlue,
                        lipColor = SkyBlueDeep,
                        contentColor = TextPrimary,
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        height = 52.dp,
                        modifier = Modifier.weight(1f),
                        tag = "instructions_button"
                    )

                    ChunkyGameButton(
                        text = stringResource(R.string.btn_about),
                        onClick = onOpenAbout,
                        containerColor = MintGreen,
                        lipColor = MintGreenDeep,
                        contentColor = TextPrimary,
                        icon = Icons.Rounded.Info,
                        height = 52.dp,
                        modifier = Modifier.weight(1f),
                        tag = "about_button"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Teacher Mode CTA: MODE GURU (BUAT SOAL)
                ChunkyGameButton(
                    text = stringResource(R.string.btn_teacher_mode),
                    onClick = onOpenTeacherMode,
                    containerColor = SunnyYellow,
                    lipColor = SunnyYellowDeep,
                    contentColor = TextPrimary,
                    icon = Icons.Rounded.EditNote,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "teacher_mode_button"
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun InstructionsScreen(
    onBack: () -> Unit,
    onStartPlay: () -> Unit
) {
    BackHandler { onBack() }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingStorybookSky()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(4.dp, CircleShape)
                            .background(PureWhite, CircleShape)
                            .testTag("instructions_back_icon")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = PastelPurpleDeep
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.instructions_title),
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = PastelPurpleDeep
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pillColors = listOf(PastelPurple, SkyBlue, SunnyYellow, MintGreen, SoftPink)
                    MorphologyQuestions.instructionsList.forEachIndexed { index, rule ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, PastelPurpleSoft, RoundedCornerShape(20.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(pillColors[index % pillColors.size], CircleShape)
                                        .border(1.5.dp, PureWhite, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChunkyGameButton(
                        text = stringResource(R.string.btn_back),
                        onClick = onBack,
                        containerColor = PureWhite,
                        lipColor = PastelPurple,
                        contentColor = PastelPurpleDeep,
                        height = 50.dp,
                        modifier = Modifier.weight(1f),
                        tag = "instructions_back_button"
                    )

                    ChunkyGameButton(
                        text = stringResource(R.string.btn_start_play),
                        onClick = onStartPlay,
                        containerColor = PastelPurpleDeep,
                        lipColor = Color(0xFF5B21B6),
                        contentColor = PureWhite,
                        icon = Icons.Rounded.PlayArrow,
                        height = 50.dp,
                        modifier = Modifier.weight(1.3f),
                        tag = "instructions_start_button"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingStorybookSky()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(4.dp, CircleShape)
                            .background(PureWhite, CircleShape)
                            .testTag("about_back_icon")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = PastelPurpleDeep
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.about_title),
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = PastelPurpleDeep
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .background(SunnyYellow, CircleShape)
                                    .border(2.dp, PureWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = SunnyYellowDeep,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.about_game_name),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = PastelPurpleDeep
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.about_description),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Normal
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Text(
                                text = stringResource(R.string.about_materials_title),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = PastelPurpleDeep
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val chipColors = listOf(
                                PastelPurpleSoft to PastelPurpleDeep,
                                SkyBlueSoft to SkyBlueDeep,
                                SunnyYellow to SunnyYellowDeep,
                                MintGreenSoft to MintGreenDeep,
                                SoftPink to TextPrimary,
                                PastelPurpleSoft to PastelPurpleDeep
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MorphologyQuestions.aboutTopics.forEachIndexed { idx, topic ->
                                    val (bg, fg) = chipColors[idx % chipColors.size]
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelLarge.copy(color = fg),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ChunkyGameButton(
                    text = stringResource(R.string.btn_back),
                    onClick = onBack,
                    containerColor = PastelPurpleDeep,
                    lipColor = Color(0xFF5B21B6),
                    contentColor = PureWhite,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "about_back_button"
                )
            }
        }
    }
}
