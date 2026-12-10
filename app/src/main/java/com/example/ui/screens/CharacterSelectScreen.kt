package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CharacterAvatar
import com.example.model.CharacterMood
import com.example.ui.components.AdventurerCharacter
import com.example.ui.components.ChunkyGameButton
import com.example.ui.components.FloatingStorybookSky
import com.example.ui.theme.MintGreenSoft
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PastelPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SoftPinkSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CharacterSelectScreen(
    initialName: String,
    initialAvatar: CharacterAvatar,
    onBack: () -> Unit,
    onAvatarClick: () -> Unit = {},
    onStartAdventure: (playerName: String, avatar: CharacterAvatar) -> Unit
) {
    BackHandler { onBack() }

    var selectedAvatar by remember { mutableStateOf(initialAvatar) }
    var nameInput by remember { mutableStateOf(initialName) }
    var hasEditedName by remember { mutableStateOf(false) }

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
                // Header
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
                            .testTag("char_select_back_icon")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = PastelPurpleDeep
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.char_select_title),
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = PastelPurpleDeep
                            )
                        )
                        Text(
                            text = stringResource(R.string.char_select_subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Preview & Name Card
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, PastelPurpleSoft, RoundedCornerShape(26.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(116.dp)
                                    .background(SunnyYellow.copy(alpha = 0.45f), CircleShape)
                                    .border(3.dp, PastelPurple, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                AdventurerCharacter(
                                    mood = CharacterMood.HAPPY,
                                    avatar = selectedAvatar,
                                    playerName = nameInput.ifBlank { selectedAvatar.displayName },
                                    size = 86.dp,
                                    showNameBadge = false
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = selectedAvatar.tagline,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = PastelPurpleDeep
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = {
                                    if (it.length <= 18) {
                                        nameInput = it
                                        hasEditedName = true
                                    }
                                },
                                label = { Text(stringResource(R.string.char_name_label)) },
                                placeholder = { Text("Masukkan namamu...") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Badge,
                                        contentDescription = null,
                                        tint = PastelPurpleDeep
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PastelPurpleDeep,
                                    unfocusedBorderColor = PastelPurple
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("character_name_input")
                            )
                        }
                    }

                    // 4 Character Avatars (2 Cowok, 2 Cewek)
                    Text(
                        text = stringResource(R.string.char_pick_avatar),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PastelPurpleDeep,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    val avatars = CharacterAvatar.entries
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (rowIndex in 0 until 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                for (colIndex in 0 until 2) {
                                    val avatar = avatars[rowIndex * 2 + colIndex]
                                    val isSelected = selectedAvatar == avatar
                                    val isGirl = avatar == CharacterAvatar.CEWEK_SARI || avatar == CharacterAvatar.CEWEK_NADIA
                                    val badgeBg = if (isGirl) SoftPinkSoft else SkyBlueSoft
                                    val badgeFg = if (isGirl) SoftPinkDeep else SkyBlueDeep

                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (isSelected) MintGreenSoft else PureWhite,
                                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (isSelected) 3.dp else 1.5.dp,
                                                color = if (isSelected) PastelPurpleDeep else PastelPurpleSoft,
                                                shape = RoundedCornerShape(22.dp)
                                            )
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable {
                                                onAvatarClick()
                                                selectedAvatar = avatar
                                                if (!hasEditedName) {
                                                    nameInput = avatar.displayName
                                                }
                                            }
                                            .testTag("avatar_card_${avatar.name}")
                                    ) {
                                        Box(modifier = Modifier.padding(12.dp)) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = PastelPurpleDeep,
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .align(Alignment.TopEnd)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = badgeBg,
                                                    modifier = Modifier.align(Alignment.Start)
                                                ) {
                                                    Text(
                                                        text = avatar.genderLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = badgeFg,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                AdventurerCharacter(
                                                    mood = if (isSelected) CharacterMood.CELEBRATING else CharacterMood.HAPPY,
                                                    avatar = avatar,
                                                    size = 68.dp,
                                                    showNameBadge = false
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = avatar.displayName,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp
                                                    ),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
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
                        height = 52.dp,
                        modifier = Modifier.weight(1f),
                        tag = "char_select_back_button"
                    )

                    ChunkyGameButton(
                        text = stringResource(R.string.char_start_journey),
                        onClick = {
                            val finalName = nameInput.trim().ifBlank { selectedAvatar.displayName }
                            onStartAdventure(finalName, selectedAvatar)
                        },
                        containerColor = PastelPurpleDeep,
                        lipColor = Color(0xFF5B21B6),
                        contentColor = PureWhite,
                        icon = Icons.Rounded.PlayArrow,
                        height = 52.dp,
                        modifier = Modifier.weight(1.45f),
                        tag = "char_select_start_button"
                    )
                }
            }
        }
    }
}
