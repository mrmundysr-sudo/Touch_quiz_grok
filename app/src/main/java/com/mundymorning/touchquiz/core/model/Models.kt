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
    val answerText: String = "",
    val choices: List<String> = emptyList(),
    val correctIndices: List<Int> = emptyList(),
    val explanation: String = "",
    val type: QuestionType = QuestionType.OPEN,
    val included: Boolean = true,
    val orderIndex: Int = 0
)

@Serializable
data class StudyProject(
    val id: String = newId(),
    val title: String = "Untitled Project",
    val folderId: String? = null,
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

@Serializable
data class ProjectExport(
    val title: String,
    val questions: List<StudyQuestion>
)

// Category colors matching Touch family direction
object CategoryColors {
    const val Question = 0xFF1565C0.toInt()
    const val Answer = 0xFF2E7D32.toInt()
    const val Choice = 0xFFE64A19.toInt()
    const val Explanation = 0xFF6A1B9A.toInt()
}
