package com.example.studyassistant.data.repository

import com.example.studyassistant.data.local.dao.ChatMessageDao
import com.example.studyassistant.data.local.dao.FlashcardDao
import com.example.studyassistant.data.local.dao.QuizResultDao
import com.example.studyassistant.data.local.dao.StudySessionDao
import com.example.studyassistant.data.local.entity.ChatMessageEntity
import com.example.studyassistant.data.local.entity.FlashcardEntity
import com.example.studyassistant.data.local.entity.QuizResultEntity
import com.example.studyassistant.data.local.entity.StudySessionEntity
import com.example.studyassistant.domain.model.ChatMessage
import com.example.studyassistant.domain.model.Flashcard
import com.example.studyassistant.domain.model.QuizResult
import com.example.studyassistant.domain.model.StudySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) {
    fun getMessages(sessionId: String = "default"): Flow<List<ChatMessage>> =
        chatMessageDao.getMessagesBySession(sessionId).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun saveMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message.toEntity())
    }

    suspend fun clearHistory() = chatMessageDao.clearAll()

    private fun ChatMessageEntity.toDomain() = ChatMessage(
        id = id, text = text, isUser = isUser, timestamp = timestamp, sessionId = sessionId
    )

    private fun ChatMessage.toEntity() = ChatMessageEntity(
        id = id, text = text, isUser = isUser, timestamp = timestamp, sessionId = sessionId
    )
}

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: StudySessionDao
) {
    fun getAllSessions(): Flow<List<StudySession>> =
        sessionDao.getAllSessions().map { entities -> entities.map { it.toDomain() } }

    suspend fun createSession(session: StudySession) =
        sessionDao.insertSession(session.toEntity())

    suspend fun updateSession(session: StudySession) =
        sessionDao.updateSession(session.toEntity())

    suspend fun deleteSession(session: StudySession) =
        sessionDao.deleteSession(session.toEntity())

    fun getTotalMinutes(): Flow<Int> = sessionDao.getTotalStudyMinutes().map { it ?: 0 }
    fun getTotalCount(): Flow<Int> = sessionDao.getTotalSessionCount()

    private fun StudySessionEntity.toDomain() = StudySession(
        id = id, title = title, subject = subject,
        startTime = startTime, endTime = endTime, durationMinutes = durationMinutes
    )

    private fun StudySession.toEntity() = StudySessionEntity(
        id = id, title = title, subject = subject,
        startTime = startTime, endTime = endTime, durationMinutes = durationMinutes
    )
}

@Singleton
class FlashcardRepository @Inject constructor(
    private val flashcardDao: FlashcardDao
) {
    fun getAllFlashcards(): Flow<List<Flashcard>> =
        flashcardDao.getAllFlashcards().map { entities -> entities.map { it.toDomain() } }

    fun getByTopic(topic: String): Flow<List<Flashcard>> =
        flashcardDao.getFlashcardsByTopic(topic).map { entities -> entities.map { it.toDomain() } }

    suspend fun getStudyCards(limit: Int = 20): List<Flashcard> =
        flashcardDao.getUnknownFlashcards(limit).map { it.toDomain() }

    suspend fun saveFlashcards(flashcards: List<Flashcard>) =
        flashcardDao.insertFlashcards(flashcards.map { it.toEntity() })

    suspend fun updateFlashcard(flashcard: Flashcard) =
        flashcardDao.updateFlashcard(flashcard.toEntity())

    suspend fun deleteFlashcard(flashcard: Flashcard) =
        flashcardDao.deleteFlashcard(flashcard.toEntity())

    fun getTotalCount(): Flow<Int> = flashcardDao.getTotalFlashcardCount()
    fun getKnownCount(): Flow<Int> = flashcardDao.getKnownFlashcardCount()

    private fun FlashcardEntity.toDomain() = Flashcard(
        id = id, question = question, answer = answer, topic = topic,
        createdAt = createdAt, reviewCount = reviewCount, isKnown = isKnown
    )

    private fun Flashcard.toEntity() = FlashcardEntity(
        id = id, question = question, answer = answer, topic = topic,
        createdAt = createdAt, reviewCount = reviewCount, isKnown = isKnown
    )
}

@Singleton
class QuizRepository @Inject constructor(
    private val quizResultDao: QuizResultDao
) {
    fun getAllResults(): Flow<List<QuizResult>> =
        quizResultDao.getAllResults().map { entities -> entities.map { it.toDomain() } }

    suspend fun saveResult(result: QuizResult) =
        quizResultDao.insertResult(result.toEntity())

    fun getAverageScore(): Flow<Float> = quizResultDao.getAverageScore().map { it ?: 0f }
    fun getTotalCount(): Flow<Int> = quizResultDao.getTotalQuizCount()

    private fun QuizResultEntity.toDomain() = QuizResult(
        id = id, topic = topic, score = score, totalQuestions = totalQuestions, date = date
    )

    private fun QuizResult.toEntity() = QuizResultEntity(
        id = id, topic = topic, score = score, totalQuestions = totalQuestions, date = date
    )
}
