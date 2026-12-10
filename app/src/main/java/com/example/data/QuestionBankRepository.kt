package com.example.data

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.CustomQuestionDao
import com.example.data.local.CustomQuestionEntity
import com.example.model.MorphologyQuestion
import com.example.model.QuestionPackMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface QuestionBankRepository {
    val customQuestions: Flow<List<MorphologyQuestion>>
    val packMode: Flow<QuestionPackMode>

    suspend fun saveQuestion(question: MorphologyQuestion)
    suspend fun deleteQuestion(id: Int)
    suspend fun clearCustomQuestions()
    suspend fun setPackMode(mode: QuestionPackMode)
}

class RoomQuestionBankRepository(
    context: Context,
    private val dao: CustomQuestionDao = AppDatabase.getInstance(context).customQuestionDao()
) : QuestionBankRepository {

    private val prefs = context.getSharedPreferences("negeri_morfologi_prefs", Context.MODE_PRIVATE)
    private val _packMode = MutableStateFlow(loadPackMode())
    override val packMode: Flow<QuestionPackMode> = _packMode.asStateFlow()

    override val customQuestions: Flow<List<MorphologyQuestion>> =
        dao.observeAll().map { entities ->
            entities.mapIndexed { idx, entity ->
                MorphologyQuestion(
                    id = entity.id,
                    title = "Soal Guru ${idx + 1} — ${entity.topic}",
                    topic = entity.topic,
                    question = entity.question,
                    options = listOf(entity.optionA, entity.optionB, entity.optionC, entity.optionD),
                    correctIndex = entity.correctIndex.coerceIn(0, 3),
                    explanation = entity.explanation,
                    isCustom = true
                )
            }
        }

    override suspend fun saveQuestion(question: MorphologyQuestion) {
        val opts = question.options
        val entity = CustomQuestionEntity(
            id = if (question.id > 0 && question.isCustom) question.id else 0,
            topic = question.topic.trim(),
            question = question.question.trim(),
            optionA = opts.getOrElse(0) { "" }.trim(),
            optionB = opts.getOrElse(1) { "" }.trim(),
            optionC = opts.getOrElse(2) { "" }.trim(),
            optionD = opts.getOrElse(3) { "" }.trim(),
            correctIndex = question.correctIndex.coerceIn(0, 3),
            explanation = question.explanation.trim()
        )
        if (entity.id == 0) {
            dao.insert(entity)
        } else {
            dao.update(entity)
        }
    }

    override suspend fun deleteQuestion(id: Int) {
        dao.deleteById(id)
    }

    override suspend fun clearCustomQuestions() {
        dao.deleteAll()
        setPackMode(QuestionPackMode.DEFAULT_ONLY)
    }

    override suspend fun setPackMode(mode: QuestionPackMode) {
        prefs.edit().putString(KEY_PACK_MODE, mode.name).apply()
        _packMode.value = mode
    }

    private fun loadPackMode(): QuestionPackMode {
        val saved = prefs.getString(KEY_PACK_MODE, QuestionPackMode.DEFAULT_ONLY.name)
        return runCatching { QuestionPackMode.valueOf(saved ?: "") }
            .getOrDefault(QuestionPackMode.DEFAULT_ONLY)
    }

    companion object {
        private const val KEY_PACK_MODE = "question_pack_mode"
    }
}
