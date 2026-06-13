package com.example.studyassistant.data.local.dao

import androidx.room.*
import com.example.studyassistant.data.local.entity.ChatMessageEntity
import com.example.studyassistant.data.local.entity.FlashcardEntity
import com.example.studyassistant.data.local.entity.QuizResultEntity
import com.example.studyassistant.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesBySession(sessionId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 50")
    fun getRecentMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteSessionMessages(sessionId: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getSessionById(id: String): StudySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity)

    @Update
    suspend fun updateSession(session: StudySessionEntity)

    @Delete
    suspend fun deleteSession(session: StudySessionEntity)

    @Query("SELECT SUM(durationMinutes) FROM study_sessions")
    fun getTotalStudyMinutes(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM study_sessions")
    fun getTotalSessionCount(): Flow<Int>
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE topic = :topic")
    fun getFlashcardsByTopic(topic: String): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE isKnown = 0 ORDER BY RANDOM() LIMIT :limit")
    suspend fun getUnknownFlashcards(limit: Int = 20): List<FlashcardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: FlashcardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(flashcards: List<FlashcardEntity>)

    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)

    @Delete
    suspend fun deleteFlashcard(flashcard: FlashcardEntity)

    @Query("SELECT COUNT(*) FROM flashcards")
    fun getTotalFlashcardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flashcards WHERE isKnown = 1")
    fun getKnownFlashcardCount(): Flow<Int>
}

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY date DESC")
    fun getAllResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: QuizResultEntity)

    @Query("SELECT AVG(CAST(score AS FLOAT) / totalQuestions * 100) FROM quiz_results")
    fun getAverageScore(): Flow<Float?>

    @Query("SELECT COUNT(*) FROM quiz_results")
    fun getTotalQuizCount(): Flow<Int>
}
