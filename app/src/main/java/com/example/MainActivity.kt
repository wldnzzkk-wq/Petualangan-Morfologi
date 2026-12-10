package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.GameSoundManager
import com.example.audio.SoundEffect
import com.example.model.AppScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.InstructionsScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.TeacherModeScreen
import com.example.ui.screens.VictoryScreen
import com.example.ui.theme.NegeriMorfologiTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NegeriMorfologiTheme {
                NegeriMorfologiApp()
            }
        }
    }
}

@Composable
fun NegeriMorfologiApp() {
    val application = LocalContext.current.applicationContext as Application
    val gameViewModel: GameViewModel = viewModel(factory = GameViewModel.Factory(application))
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

    val soundManager = remember { GameSoundManager() }
    val isSoundEnabled by soundManager.isSoundEnabled.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, soundManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> soundManager.setLifecyclePaused(false)
                Lifecycle.Event.ON_PAUSE -> soundManager.setLifecyclePaused(true)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        soundManager.startBgmIfEnabled()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            soundManager.release()
        }
    }

    LaunchedEffect(uiState.isPaused) {
        soundManager.setGamePaused(uiState.isPaused)
    }

    LaunchedEffect(uiState.isAnswerSubmitted, uiState.isLastAnswerCorrect) {
        if (uiState.isAnswerSubmitted && uiState.isLastAnswerCorrect != null) {
            soundManager.play(
                if (uiState.isLastAnswerCorrect == true) SoundEffect.CORRECT else SoundEffect.WRONG
            )
        }
    }

    LaunchedEffect(uiState.currentScreen) {
        when (uiState.currentScreen) {
            AppScreen.VICTORY -> soundManager.play(SoundEffect.VICTORY)
            AppScreen.GAME_OVER -> soundManager.play(SoundEffect.GAME_OVER)
            else -> Unit
        }
    }

    Crossfade(
        targetState = uiState.currentScreen,
        animationSpec = tween(durationMillis = 260),
        label = "screenTransition"
    ) { screen ->
        when (screen) {
            AppScreen.MENU -> MainMenuScreen(
                uiState = uiState,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = { soundManager.toggleSound() },
                onStartAdventure = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.openCharacterSelect()
                },
                onOpenInstructions = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.PETUNJUK)
                },
                onOpenAbout = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.TENTANG)
                },
                onOpenTeacherMode = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.GURU)
                }
            )
            AppScreen.CHARACTER_SELECT -> CharacterSelectScreen(
                initialName = uiState.playerName,
                initialAvatar = uiState.selectedAvatar,
                onBack = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.MENU)
                },
                onAvatarClick = { soundManager.play(SoundEffect.CLICK) },
                onStartAdventure = { name, avatar ->
                    soundManager.play(SoundEffect.CONTINUE)
                    gameViewModel.updateCharacterSelection(name, avatar)
                    gameViewModel.startNewGame(playerName = name, avatar = avatar)
                }
            )
            AppScreen.PETUNJUK -> InstructionsScreen(
                onBack = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.MENU)
                },
                onStartPlay = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.openCharacterSelect()
                }
            )
            AppScreen.TENTANG -> AboutScreen(
                onBack = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.MENU)
                }
            )
            AppScreen.GURU -> TeacherModeScreen(
                uiState = uiState,
                onBack = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.navigateTo(AppScreen.MENU)
                },
                onSelectPackMode = { mode ->
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.setQuestionPackMode(mode)
                },
                onSaveQuestion = { editingId, topic, qText, opts, correctIdx, explain ->
                    soundManager.play(SoundEffect.CORRECT)
                    gameViewModel.saveTeacherQuestion(
                        editingId = editingId,
                        topic = topic,
                        questionText = qText,
                        options = opts,
                        correctIndex = correctIdx,
                        explanation = explain
                    )
                },
                onDeleteQuestion = { id ->
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.deleteTeacherQuestion(id)
                },
                onStartPlay = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.openCharacterSelect()
                }
            )
            AppScreen.GAME -> GameScreen(
                uiState = uiState,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = { soundManager.toggleSound() },
                onOpenActiveChallenge = {
                    soundManager.play(SoundEffect.OPEN_CHALLENGE)
                    gameViewModel.openActiveChallenge()
                },
                onSelectAnswer = { index -> gameViewModel.selectAnswer(index) },
                onContinueAfterFeedback = {
                    soundManager.play(SoundEffect.CONTINUE)
                    gameViewModel.continueAfterFeedback()
                },
                onPause = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.pauseGame()
                },
                onResume = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.resumeGame()
                },
                onRestart = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.restartFromPause()
                },
                onBackToMenu = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.returnToMenu()
                }
            )
            AppScreen.VICTORY -> VictoryScreen(
                uiState = uiState,
                onPlayAgain = {
                    soundManager.play(SoundEffect.CONTINUE)
                    gameViewModel.startNewGame()
                },
                onBackToMenu = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.returnToMenu()
                }
            )
            AppScreen.GAME_OVER -> GameOverScreen(
                uiState = uiState,
                onTryAgain = {
                    soundManager.play(SoundEffect.CONTINUE)
                    gameViewModel.startNewGame()
                },
                onBackToMenu = {
                    soundManager.play(SoundEffect.CLICK)
                    gameViewModel.returnToMenu()
                }
            )
        }
    }
}
