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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.GameUiState
import com.example.model.MorphologyQuestion
import com.example.model.QuestionPackMode
import com.example.ui.components.ChunkyGameButton
import com.example.ui.components.FloatingStorybookSky
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.MintGreenSoft
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PastelPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SoftPinkSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TeacherModeScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onSelectPackMode: (QuestionPackMode) -> Unit,
    onSaveQuestion: (
        editingId: Int,
        topic: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) -> Unit,
    onDeleteQuestion: (Int) -> Unit,
    onStartPlay: () -> Unit
) {
    BackHandler { onBack() }

    var showEditor by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<MorphologyQuestion?>(null) }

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
                    .widthIn(max = 640.dp)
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
                            .testTag("teacher_back_icon")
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
                            text = stringResource(R.string.teacher_title),
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = PastelPurpleDeep
                            )
                        )
                        Text(
                            text = stringResource(R.string.teacher_subtitle),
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
                    // 1. Pack Mode Selector Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Paket Soal yang Dimainkan",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PastelPurpleDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            QuestionPackMode.entries.forEach { mode ->
                                val isSelected = uiState.packMode == mode
                                val isEnabled = mode != QuestionPackMode.CUSTOM_ONLY || uiState.customQuestions.isNotEmpty()
                                val countLabel = when (mode) {
                                    QuestionPackMode.DEFAULT_ONLY -> "10 soal"
                                    QuestionPackMode.CUSTOM_ONLY -> "${uiState.customQuestions.size} soal"
                                    QuestionPackMode.COMBINED -> "${10 + uiState.customQuestions.size} soal"
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) PastelPurpleSoft else Color(0xFFF8FAFC),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) PastelPurpleDeep else Color(0xFFE2E8F0),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = isEnabled) { onSelectPackMode(mode) }
                                        .testTag("pack_mode_${mode.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (!isEnabled) TextSecondary.copy(alpha = 0.4f)
                                            else if (isSelected) PastelPurpleDeep
                                            else TextSecondary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = if (isEnabled) TextPrimary else TextSecondary.copy(alpha = 0.5f),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Text(
                                                text = if (!isEnabled) "Tambahkan minimal 1 soal guru terlebih dahulu" else mode.description,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSecondary
                                                )
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isSelected) PastelPurpleDeep else SunnyYellow
                                        ) {
                                            Text(
                                                text = countLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isSelected) PureWhite else TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Teacher Custom Questions List
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar Soal Buatan Guru (${uiState.customQuestions.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = PastelPurpleDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            if (uiState.customQuestions.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SkyBlueSoft.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = PastelPurpleDeep,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(R.string.teacher_empty_custom),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextPrimary
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                val letters = listOf("A", "B", "C", "D")
                                uiState.customQuestions.forEachIndexed { idx, q ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = PastelPurpleSoft.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.5.dp, PastelPurple.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .background(SunnyYellow, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = SkyBlueSoft
                                                ) {
                                                    Text(
                                                        text = q.topic,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = PastelPurpleDeep,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = q.question,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                )
                                                Text(
                                                    text = "Kunci: ${letters.getOrElse(q.correctIndex) { "A" }}. ${q.options.getOrElse(q.correctIndex) { "" }}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = MintGreenDeep,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    editingQuestion = q
                                                    showEditor = true
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Ubah soal",
                                                    tint = PastelPurpleDeep
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteQuestion(q.id) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Hapus soal",
                                                    tint = SoftPinkDeep
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChunkyGameButton(
                        text = stringResource(R.string.teacher_add_question),
                        onClick = {
                            editingQuestion = null
                            showEditor = true
                        },
                        containerColor = SunnyYellow,
                        lipColor = SunnyYellowDeep,
                        contentColor = TextPrimary,
                        icon = Icons.Rounded.Add,
                        height = 52.dp,
                        modifier = Modifier.weight(1.2f),
                        tag = "teacher_add_question_button"
                    )

                    ChunkyGameButton(
                        text = "MAINKAN",
                        onClick = onStartPlay,
                        containerColor = PastelPurpleDeep,
                        lipColor = Color(0xFF5B21B6),
                        contentColor = PureWhite,
                        icon = Icons.Rounded.PlayArrow,
                        height = 52.dp,
                        modifier = Modifier.weight(1f),
                        tag = "teacher_play_button"
                    )
                }
            }
        }
    }

    if (showEditor) {
        QuestionEditorDialog(
            existing = editingQuestion,
            onDismiss = { showEditor = false },
            onSave = { topic, questionText, options, correctIdx, explanation ->
                onSaveQuestion(
                    editingQuestion?.id ?: 0,
                    topic,
                    questionText,
                    options,
                    correctIdx,
                    explanation
                )
                showEditor = false
            }
        )
    }
}

@Composable
private fun QuestionEditorDialog(
    existing: MorphologyQuestion?,
    onDismiss: () -> Unit,
    onSave: (
        topic: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) -> Unit
) {
    var topic by remember(existing) { mutableStateOf(existing?.topic ?: "") }
    var questionText by remember(existing) { mutableStateOf(existing?.question ?: "") }
    var optionA by remember(existing) { mutableStateOf(existing?.options?.getOrElse(0) { "" } ?: "") }
    var optionB by remember(existing) { mutableStateOf(existing?.options?.getOrElse(1) { "" } ?: "") }
    var optionC by remember(existing) { mutableStateOf(existing?.options?.getOrElse(2) { "" } ?: "") }
    var optionD by remember(existing) { mutableStateOf(existing?.options?.getOrElse(3) { "" } ?: "") }
    var correctIndex by remember(existing) { mutableIntStateOf(existing?.correctIndex ?: 0) }
    var explanation by remember(existing) { mutableStateOf(existing?.explanation ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existing == null) stringResource(R.string.teacher_add_question) else stringResource(R.string.teacher_edit_question),
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = PastelPurpleDeep,
                        fontSize = 21.sp
                    )
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it; errorMsg = null },
                    label = { Text("Topik Materi (mis. Prefiks me-)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_topic_input")
                )

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it; errorMsg = null },
                    label = { Text("Pertanyaan Kuis") },
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_question_input")
                )

                OutlinedTextField(
                    value = optionA,
                    onValueChange = { optionA = it; errorMsg = null },
                    label = { Text("Pilihan A") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_option_a")
                )
                OutlinedTextField(
                    value = optionB,
                    onValueChange = { optionB = it; errorMsg = null },
                    label = { Text("Pilihan B") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_option_b")
                )
                OutlinedTextField(
                    value = optionC,
                    onValueChange = { optionC = it; errorMsg = null },
                    label = { Text("Pilihan C") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_option_c")
                )
                OutlinedTextField(
                    value = optionD,
                    onValueChange = { optionD = it; errorMsg = null },
                    label = { Text("Pilihan D") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_option_d")
                )

                Text(
                    text = "Pilih Jawaban yang Benar:",
                    style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val letters = listOf("A", "B", "C", "D")
                    letters.forEachIndexed { idx, letter ->
                        val selected = correctIndex == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MintGreen else PastelPurpleSoft,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MintGreenDeep else PastelPurple,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { correctIndex = idx }
                                .testTag("editor_correct_$letter")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (selected) MintGreenDeep else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Pembahasan Singkat (Opsional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("editor_explanation_input")
                )

                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftPinkSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SoftPinkDeep,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChunkyGameButton(
                        text = "BATAL",
                        onClick = onDismiss,
                        containerColor = PureWhite,
                        lipColor = PastelPurple,
                        contentColor = PastelPurpleDeep,
                        height = 48.dp,
                        modifier = Modifier.weight(1f),
                        tag = "editor_cancel_button"
                    )

                    ChunkyGameButton(
                        text = stringResource(R.string.teacher_save_question),
                        onClick = {
                            if (topic.isBlank() || questionText.isBlank() ||
                                optionA.isBlank() || optionB.isBlank() ||
                                optionC.isBlank() || optionD.isBlank()
                            ) {
                                errorMsg = "Mohon lengkapi topik, pertanyaan, dan semua pilihan A–D."
                            } else {
                                val finalExplain = explanation.ifBlank {
                                    "Jawaban yang tepat adalah pilihan ${listOf("A", "B", "C", "D")[correctIndex]}."
                                }
                                onSave(
                                    topic.trim(),
                                    questionText.trim(),
                                    listOf(optionA.trim(), optionB.trim(), optionC.trim(), optionD.trim()),
                                    correctIndex,
                                    finalExplain.trim()
                                )
                            }
                        },
                        containerColor = PastelPurpleDeep,
                        lipColor = Color(0xFF5B21B6),
                        contentColor = PureWhite,
                        height = 48.dp,
                        modifier = Modifier.weight(1.3f),
                        tag = "editor_save_button"
                    )
                }
            }
        }
    }
}
