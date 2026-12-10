package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MorphologyQuestions
import com.example.data.QuestionBankRepository
import com.example.data.RoomQuestionBankRepository
import com.example.model.AppScreen
import com.example.model.CharacterAvatar
import com.example.model.CharacterMood
import com.example.model.GameUiState
import com.example.model.MorphologyQuestion
import com.example.model.QuestionPackMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: QuestionBankRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(questions = MorphologyQuestions.all)
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.customQuestions,
                repository.packMode
            ) { custom, mode ->
                custom to mode
            }.collect { (custom, mode) ->
                val effectiveMode = if (mode == QuestionPackMode.CUSTOM_ONLY && custom.isEmpty()) {
                    QuestionPackMode.DEFAULT_ONLY
                } else {
                    mode
                }
                val activeList = resolveQuestions(effectiveMode, custom)
                _uiState.update { current ->
                    current.copy(
                        customQuestions = custom,
                        packMode = effectiveMode,
                        questions = if (current.currentScreen == AppScreen.GAME) current.questions else activeList
                    )
                }
            }
        }
    }

    private fun resolveQuestions(
        mode: QuestionPackMode,
        custom: List<MorphologyQuestion>
    ): List<MorphologyQuestion> {
        return when (mode) {
            QuestionPackMode.DEFAULT_ONLY -> MorphologyQuestions.all
            QuestionPackMode.CUSTOM_ONLY -> if (custom.isNotEmpty()) custom else MorphologyQuestions.all
            QuestionPackMode.COMBINED -> MorphologyQuestions.all + custom
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen, isPaused = false) }
    }

    fun openCharacterSelect() {
        _uiState.update { it.copy(currentScreen = AppScreen.CHARACTER_SELECT, isPaused = false) }
    }

    fun updateCharacterSelection(name: String, avatar: CharacterAvatar) {
        val cleanName = name.trim().ifBlank { avatar.displayName }
        _uiState.update {
            it.copy(
                playerName = cleanName,
                selectedAvatar = avatar
            )
        }
    }

    fun startNewGame(
        playerName: String = _uiState.value.playerName,
        avatar: CharacterAvatar = _uiState.value.selectedAvatar
    ) {
        val snapshot = _uiState.value
        val activeQuestions = resolveQuestions(snapshot.packMode, snapshot.customQuestions)
        val cleanName = playerName.trim().ifBlank { avatar.displayName }
        _uiState.value = GameUiState(
            currentScreen = AppScreen.GAME,
            playerName = cleanName,
            selectedAvatar = avatar,
            currentChallengeIndex = 0,
            completedCount = 0,
            score = 0,
            lives = 3,
            maxLives = 3,
            correctAnswers = 0,
            wrongAnswers = 0,
            isPaused = false,
            isQuizModalOpen = false,
            selectedOptionIndex = null,
            isAnswerSubmitted = false,
            isLastAnswerCorrect = null,
            characterMood = CharacterMood.HAPPY,
            isCharacterMoving = false,
            questions = activeQuestions,
            customQuestions = snapshot.customQuestions,
            packMode = snapshot.packMode
        )
    }

    fun openActiveChallenge() {
        val state = _uiState.value
        if (state.isPaused || state.isCharacterMoving) return
        if (state.completedCount >= state.totalChallenges) return
        _uiState.update {
            it.copy(
                isQuizModalOpen = true,
                selectedOptionIndex = null,
                isAnswerSubmitted = false,
                isLastAnswerCorrect = null
            )
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isAnswerSubmitted) return
        val question = state.activeQuestion ?: return

        val isCorrect = optionIndex == question.correctIndex
        _uiState.update { current ->
            current.copy(
                selectedOptionIndex = optionIndex,
                isAnswerSubmitted = true,
                isLastAnswerCorrect = isCorrect,
                score = if (isCorrect) current.score + 10 else current.score,
                lives = if (isCorrect) current.lives else (current.lives - 1).coerceAtLeast(0),
                correctAnswers = if (isCorrect) current.correctAnswers + 1 else current.correctAnswers,
                wrongAnswers = if (isCorrect) current.wrongAnswers else current.wrongAnswers + 1,
                characterMood = if (isCorrect) CharacterMood.CELEBRATING else CharacterMood.SAD
            )
        }
    }

    fun continueAfterFeedback() {
        val state = _uiState.value
        if (state.isPaused || !state.isAnswerSubmitted) return

        if (state.lives <= 0) {
            _uiState.update {
                it.copy(
                    isQuizModalOpen = false,
                    currentScreen = AppScreen.GAME_OVER,
                    characterMood = CharacterMood.SAD
                )
            }
            return
        }

        val nextCompleted = state.completedCount + 1
        val total = state.totalChallenges

        _uiState.update {
            it.copy(
                isQuizModalOpen = false,
                completedCount = nextCompleted,
                currentChallengeIndex = nextCompleted.coerceAtMost(total),
                selectedOptionIndex = null,
                isAnswerSubmitted = false,
                isLastAnswerCorrect = null,
                isCharacterMoving = true,
                characterMood = CharacterMood.WALKING
            )
        }

        viewModelScope.launch {
            delay(750L)
            _uiState.update { latest ->
                if (latest.currentScreen != AppScreen.GAME) {
                    latest
                } else if (nextCompleted >= total) {
                    latest.copy(
                        isCharacterMoving = false,
                        characterMood = CharacterMood.CELEBRATING,
                        currentScreen = AppScreen.VICTORY
                    )
                } else {
                    latest.copy(
                        isCharacterMoving = false,
                        characterMood = CharacterMood.HAPPY
                    )
                }
            }
        }
    }

    fun pauseGame() {
        if (_uiState.value.currentScreen == AppScreen.GAME) {
            _uiState.update { it.copy(isPaused = true) }
        }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    fun restartFromPause() {
        startNewGame()
    }

    fun returnToMenu() {
        val snapshot = _uiState.value
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MENU,
                isPaused = false,
                isQuizModalOpen = false,
                questions = resolveQuestions(snapshot.packMode, snapshot.customQuestions)
            )
        }
    }

    fun saveTeacherQuestion(
        editingId: Int,
        topic: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) {
        viewModelScope.launch {
            val newQuestion = MorphologyQuestion(
                id = editingId,
                title = topic,
                topic = topic,
                question = questionText,
                options = options,
                correctIndex = correctIndex,
                explanation = explanation,
                isCustom = true
            )
            repository.saveQuestion(newQuestion)
            if (_uiState.value.packMode == QuestionPackMode.DEFAULT_ONLY && editingId == 0) {
                repository.setPackMode(QuestionPackMode.CUSTOM_ONLY)
            }
        }
    }

    fun deleteTeacherQuestion(id: Int) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
        }
    }

    fun clearAllTeacherQuestions() {
        viewModelScope.launch {
            repository.clearCustomQuestions()
        }
    }

    fun setQuestionPackMode(mode: QuestionPackMode) {
        viewModelScope.launch {
            repository.setPackMode(mode)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(RoomQuestionBankRepository(application)) as T
        }
    }
}
