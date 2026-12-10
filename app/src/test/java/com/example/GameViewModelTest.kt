package com.example

import com.example.data.MorphologyQuestions
import com.example.data.QuestionBankRepository
import com.example.model.AppScreen
import com.example.model.MorphologyQuestion
import com.example.model.NodeStatus
import com.example.model.QuestionPackMode
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeQuestionBankRepository : QuestionBankRepository {
    private val _custom = MutableStateFlow<List<MorphologyQuestion>>(emptyList())
    private val _mode = MutableStateFlow(QuestionPackMode.DEFAULT_ONLY)
    private var nextId = 1

    override val customQuestions: Flow<List<MorphologyQuestion>> = _custom
    override val packMode: Flow<QuestionPackMode> = _mode

    override suspend fun saveQuestion(question: MorphologyQuestion) {
        val current = _custom.value.toMutableList()
        if (question.id == 0) {
            current.add(question.copy(id = nextId++, isCustom = true))
        } else {
            val idx = current.indexOfFirst { it.id == question.id }
            if (idx >= 0) current[idx] = question.copy(isCustom = true)
        }
        _custom.value = current
    }

    override suspend fun deleteQuestion(id: Int) {
        _custom.value = _custom.value.filterNot { it.id == id }
    }

    override suspend fun clearCustomQuestions() {
        _custom.value = emptyList()
        _mode.value = QuestionPackMode.DEFAULT_ONLY
    }

    override suspend fun setPackMode(mode: QuestionPackMode) {
        _mode.value = mode
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `questions count is 10 with valid options and answers`() {
        assertEquals(10, MorphologyQuestions.all.size)
        MorphologyQuestions.all.forEachIndexed { idx, q ->
            assertEquals(idx + 1, q.id)
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
        }
    }

    @Test
    fun `correct answer adds 10 points and advances progress on continue`() = runTest {
        val vm = GameViewModel(FakeQuestionBankRepository())
        advanceUntilIdle()
        vm.startNewGame()
        assertEquals(AppScreen.GAME, vm.uiState.value.currentScreen)
        assertEquals(3, vm.uiState.value.lives)
        assertEquals(0, vm.uiState.value.score)

        vm.openActiveChallenge()
        assertTrue(vm.uiState.value.isQuizModalOpen)

        val correctIdx = vm.uiState.value.activeQuestion!!.correctIndex
        vm.selectAnswer(correctIdx)
        assertEquals(10, vm.uiState.value.score)
        assertEquals(3, vm.uiState.value.lives)
        assertTrue(vm.uiState.value.isAnswerSubmitted)

        vm.selectAnswer((correctIdx + 1) % 4)
        assertEquals(correctIdx, vm.uiState.value.selectedOptionIndex)

        vm.continueAfterFeedback()
        advanceTimeBy(800)
        assertEquals(1, vm.uiState.value.completedCount)
        assertEquals(NodeStatus.COMPLETED, vm.uiState.value.nodeStatus(0))
        assertEquals(NodeStatus.ACTIVE, vm.uiState.value.nodeStatus(1))
    }

    @Test
    fun `losing all 3 lives transitions to game over`() = runTest {
        val vm = GameViewModel(FakeQuestionBankRepository())
        advanceUntilIdle()
        vm.startNewGame()

        repeat(3) {
            vm.openActiveChallenge()
            val wrongIdx = (vm.uiState.value.activeQuestion!!.correctIndex + 1) % 4
            vm.selectAnswer(wrongIdx)
            vm.continueAfterFeedback()
            advanceTimeBy(800)
        }

        assertEquals(0, vm.uiState.value.lives)
        assertEquals(AppScreen.GAME_OVER, vm.uiState.value.currentScreen)
    }

    @Test
    fun `pause freezes game interactions`() = runTest {
        val vm = GameViewModel(FakeQuestionBankRepository())
        advanceUntilIdle()
        vm.startNewGame()
        vm.pauseGame()
        assertTrue(vm.uiState.value.isPaused)

        vm.openActiveChallenge()
        assertFalse(vm.uiState.value.isQuizModalOpen)

        vm.resumeGame()
        assertFalse(vm.uiState.value.isPaused)
        vm.openActiveChallenge()
        assertTrue(vm.uiState.value.isQuizModalOpen)
    }

    @Test
    fun `teacher can add custom question and play custom pack to victory`() = runTest {
        val vm = GameViewModel(FakeQuestionBankRepository())
        advanceUntilIdle()

        vm.saveTeacherQuestion(
            editingId = 0,
            topic = "Konfiks ke-an",
            questionText = "Kata 'keindahan' menggunakan imbuhan ...",
            options = listOf("ke-an", "ber-", "me-kan", "-em-"),
            correctIndex = 0,
            explanation = "ke-an adalah konfiks."
        )
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.customQuestions.size)
        assertEquals(QuestionPackMode.CUSTOM_ONLY, vm.uiState.value.packMode)
        assertEquals(1, vm.uiState.value.questions.size)

        vm.startNewGame()
        vm.openActiveChallenge()
        vm.selectAnswer(0)
        vm.continueAfterFeedback()
        advanceTimeBy(800)

        assertEquals(AppScreen.VICTORY, vm.uiState.value.currentScreen)
        assertEquals(10, vm.uiState.value.score)
    }

    @Test
    fun `character selection allows choosing avatar and custom name before starting game`() = runTest {
        val vm = GameViewModel(FakeQuestionBankRepository())
        advanceUntilIdle()

        vm.openCharacterSelect()
        assertEquals(AppScreen.CHARACTER_SELECT, vm.uiState.value.currentScreen)

        vm.updateCharacterSelection(
            name = "Nadia Putri",
            avatar = com.example.model.CharacterAvatar.CEWEK_NADIA
        )
        assertEquals("Nadia Putri", vm.uiState.value.playerName)
        assertEquals(com.example.model.CharacterAvatar.CEWEK_NADIA, vm.uiState.value.selectedAvatar)

        vm.startNewGame(
            playerName = "   ",
            avatar = com.example.model.CharacterAvatar.CEWEK_SARI
        )
        assertEquals(AppScreen.GAME, vm.uiState.value.currentScreen)
        assertEquals("Sari", vm.uiState.value.playerName)
        assertEquals(com.example.model.CharacterAvatar.CEWEK_SARI, vm.uiState.value.selectedAvatar)
    }
}
