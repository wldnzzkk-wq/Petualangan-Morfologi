package com.example.model

enum class AppScreen {
    MENU,
    CHARACTER_SELECT,
    PETUNJUK,
    TENTANG,
    GURU,
    GAME,
    VICTORY,
    GAME_OVER
}

enum class NodeStatus {
    LOCKED,
    ACTIVE,
    COMPLETED
}

enum class CharacterMood {
    HAPPY,
    WALKING,
    CELEBRATING,
    SAD
}

enum class CharacterAvatar(
    val displayName: String,
    val genderLabel: String,
    val tagline: String
) {
    COWOK_RAKA("Raka", "Cowok", "Petualang Topi Rimba"),
    COWOK_BIMA("Bima", "Cowok", "Penjelajah Topi Biru"),
    CEWEK_SARI("Sari", "Cewek", "Petualang Pita Merah Muda"),
    CEWEK_NADIA("Nadia", "Cewek", "Penjelajah Jubah Bintang")
}

enum class QuestionPackMode(val label: String, val description: String) {
    DEFAULT_ONLY(
        label = "Soal Bawaan",
        description = "10 soal morfologi standar Negeri Morfologi"
    ),
    CUSTOM_ONLY(
        label = "Soal Guru",
        description = "Hanya memainkan soal buatan guru"
    ),
    COMBINED(
        label = "Gabungan",
        description = "10 soal bawaan + semua soal buatan guru"
    )
}

data class MorphologyQuestion(
    val id: Int,
    val title: String,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isCustom: Boolean = false
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.MENU,
    val playerName: String = "Raka",
    val selectedAvatar: CharacterAvatar = CharacterAvatar.COWOK_RAKA,
    val currentChallengeIndex: Int = 0,
    val completedCount: Int = 0,
    val score: Int = 0,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val isPaused: Boolean = false,
    val isQuizModalOpen: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val isAnswerSubmitted: Boolean = false,
    val isLastAnswerCorrect: Boolean? = null,
    val characterMood: CharacterMood = CharacterMood.HAPPY,
    val isCharacterMoving: Boolean = false,
    val questions: List<MorphologyQuestion> = emptyList(),
    val customQuestions: List<MorphologyQuestion> = emptyList(),
    val packMode: QuestionPackMode = QuestionPackMode.DEFAULT_ONLY
) {
    val totalChallenges: Int get() = questions.size.coerceAtLeast(1)

    val activeQuestion: MorphologyQuestion?
        get() = questions.getOrNull(currentChallengeIndex)

    fun nodeStatus(index: Int): NodeStatus = when {
        index < completedCount -> NodeStatus.COMPLETED
        index == currentChallengeIndex && completedCount < totalChallenges -> NodeStatus.ACTIVE
        else -> NodeStatus.LOCKED
    }
}
