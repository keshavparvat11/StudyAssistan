package com.example.studyassistant.domain.model

data class ChatMessage(
    val id: Int = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val sessionId: String = "default"
)

data class StudySession(
    val id: String,
    val title: String,
    val subject: String,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val durationMinutes: Int = 0
)

data class Flashcard(
    val id: Int = 0,
    val question: String,
    val answer: String,
    val topic: String,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewCount: Int = 0,
    val isKnown: Boolean = false
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizResult(
    val id: Int = 0,
    val topic: String,
    val score: Int,
    val totalQuestions: Int,
    val date: Long = System.currentTimeMillis(),
    val questions: List<QuizQuestion> = emptyList()
)

data class StudyStats(
    val totalStudyMinutes: Int = 0,
    val totalSessions: Int = 0,
    val totalFlashcards: Int = 0,
    val knownFlashcards: Int = 0,
    val totalQuizzes: Int = 0,
    val averageQuizScore: Float = 0f
)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}
