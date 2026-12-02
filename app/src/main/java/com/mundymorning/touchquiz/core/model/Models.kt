package com.mundymorning.touchquiz.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class QuestionType { OPEN, SINGLE_CHOICE, MULTI_CHOICE }

@Serializable
data class StudyQuestion(
    val id: String = newId(),
    val projectId: String,
    val questionText: String = "",
    val answerText: String = "", // for open or joined correct answers
    val choices: List<String> = emptyList(), // for MC
    val correctIndices: List<Int> = emptyList(), // 0-based, supports multi
    val explanation: String = "",
    val type: QuestionType = QuestionType.OPEN,
    val included: Boolean = true, // LED on/off for study selection
    val orderIndex: Int = 0
)

@Serializable
data class StudyProject(
    val id: String = newId(),
    val title: String = "Untitled Project",
    val folderId: String? = null, // null = root
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class StudyFolder(
    val id: String = newId(),
    val name: String = "New Folder",
    val parentId: String? = null
)

@Serializable
data class StudyProgress(
    val questionId: String,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val gotItCount: Int = 0,
    val reviewAgainCount: Int = 0,
    val lastStudied: Long = 0L
) {
    val successPercent: Int get() = if (correctCount + wrongCount == 0) 0 else (correctCount * 100 / (correctCount + wrongCount))
}

@Serializable
data class QuizSettings(
    val length: Int = 10,
    val includeOpen: Boolean = true,
    val includeSingle: Boolean = true,
    val includeMulti: Boolean = true,
    val feedbackAfterEach: Boolean = true,
    val timerMode: TimerMode = TimerMode.NONE,
    val timerSeconds: Int = 30,
    val shuffle: Boolean = false
)

@Serializable
enum class TimerMode { NONE, TOTAL, PER_QUESTION }

// Export format: only title + questions (no progress, folders, settings)
@Serializable
data class ProjectExport(
    val title: String,
    val questions: List<StudyQuestion>
)
