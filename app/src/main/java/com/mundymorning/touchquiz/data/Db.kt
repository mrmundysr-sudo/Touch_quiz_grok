package com.mundymorning.touchquiz.data

import android.content.Context
import androidx.room.*
import com.mundymorning.touchquiz.core.model.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parentId: String?
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val questionText: String,
    val answerText: String,
    val choicesJson: String, // serialized list
    val correctIndicesJson: String,
    val explanation: String,
    val type: String,
    val included: Boolean,
    val orderIndex: Int
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val questionId: String,
    val correctCount: Int,
    val wrongCount: Int,
    val gotItCount: Int,
    val reviewAgainCount: Int,
    val lastStudied: Long
)

@Dao
interface QuizDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun allProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM folders")
    fun allFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM questions WHERE projectId = :projectId ORDER BY orderIndex")
    fun questionsFor(projectId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM progress WHERE questionId = :id")
    suspend fun progressFor(id: String): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(p: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(f: FolderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestion(q: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(p: ProgressEntity)

    @Delete
    suspend fun deleteProject(p: ProjectEntity)

    @Delete
    suspend fun deleteFolder(f: FolderEntity)

    @Delete
    suspend fun deleteQuestion(q: QuestionEntity)

    @Query("DELETE FROM questions WHERE projectId = :projectId")
    suspend fun deleteQuestionsFor(projectId: String)
}

@Database(entities = [ProjectEntity::class, FolderEntity::class, QuestionEntity::class, ProgressEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): QuizDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "touchquiz.db")
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
        }
    }
}
