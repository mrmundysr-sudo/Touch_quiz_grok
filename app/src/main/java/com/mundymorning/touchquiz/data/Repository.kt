package com.mundymorning.touchquiz.data

import com.mundymorning.touchquiz.core.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Repository(private val db: AppDatabase) {
    private val dao = db.dao()
    private val json = Json { ignoreUnknownKeys = true }

    fun projects(): Flow<List<StudyProject>> = dao.allProjects().map { list ->
        list.map { StudyProject(it.id, it.title, it.folderId, it.createdAt, it.updatedAt) }
    }

    fun folders(): Flow<List<StudyFolder>> = dao.allFolders().map { list ->
        list.map { StudyFolder(it.id, it.name, it.parentId) }
    }

    fun questions(projectId: String): Flow<List<StudyQuestion>> = dao.questionsFor(projectId).map { list ->
        list.map { e ->
            StudyQuestion(
                id = e.id,
                projectId = e.projectId,
                questionText = e.questionText,
                answerText = e.answerText,
                choices = json.decodeFromString<List<String>>(e.choicesJson),
                correctIndices = json.decodeFromString<List<Int>>(e.correctIndicesJson),
                explanation = e.explanation,
                type = QuestionType.valueOf(e.type),
                included = e.included,
                orderIndex = e.orderIndex
            )
        }
    }

    suspend fun saveProject(p: StudyProject) {
        dao.upsertProject(ProjectEntity(p.id, p.title, p.folderId, p.createdAt, System.currentTimeMillis()))
    }

    suspend fun saveFolder(f: StudyFolder) = dao.upsertFolder(FolderEntity(f.id, f.name, f.parentId))

    suspend fun saveQuestion(q: StudyQuestion) {
        dao.upsertQuestion(QuestionEntity(
            id = q.id,
            projectId = q.projectId,
            questionText = q.questionText,
            answerText = q.answerText,
            choicesJson = json.encodeToString<List<String>>(q.choices),
            correctIndicesJson = json.encodeToString<List<Int>>(q.correctIndices),
            explanation = q.explanation,
            type = q.type.name,
            included = q.included,
            orderIndex = q.orderIndex
        ))
    }

    suspend fun deleteProject(p: StudyProject) {
        dao.deleteQuestionsFor(p.id)
        dao.deleteProject(ProjectEntity(p.id, p.title, p.folderId, p.createdAt, p.updatedAt))
    }

    suspend fun updateProgress(questionId: String, correct: Boolean, gotIt: Boolean = false, reviewAgain: Boolean = false) {
        val existing = dao.progressFor(questionId) ?: ProgressEntity(questionId, 0, 0, 0, 0, 0)
        val updated = existing.copy(
            correctCount = existing.correctCount + if (correct) 1 else 0,
            wrongCount = existing.wrongCount + if (!correct) 1 else 0,
            gotItCount = existing.gotItCount + if (gotIt) 1 else 0,
            reviewAgainCount = existing.reviewAgainCount + if (reviewAgain) 1 else 0,
            lastStudied = System.currentTimeMillis()
        )
        dao.upsertProgress(updated)
    }

    suspend fun exportProject(project: StudyProject, questions: List<StudyQuestion>): String {
        val export = ProjectExport(project.title, questions.map { it.copy(projectId = "") })
        return json.encodeToString<ProjectExport>(export)
    }
}
