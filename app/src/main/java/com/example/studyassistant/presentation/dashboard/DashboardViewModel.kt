package com.example.studyassistant.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyassistant.data.repository.AuthRepository
import com.example.studyassistant.data.repository.FlashcardRepository
import com.example.studyassistant.data.repository.QuizRepository
import com.example.studyassistant.data.repository.SessionRepository
import com.example.studyassistant.domain.model.StudyStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val flashcardRepository: FlashcardRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    val stats: StateFlow<StudyStats> = combine(
        sessionRepository.getTotalMinutes(),
        sessionRepository.getTotalCount(),
        flashcardRepository.getTotalCount(),
        flashcardRepository.getKnownCount(),
        quizRepository.getTotalCount(),
        quizRepository.getAverageScore()
    ) { values ->
        StudyStats(
            totalStudyMinutes = (values[0] as Int),
            totalSessions = (values[1] as Int),
            totalFlashcards = (values[2] as Int),
            knownFlashcards = (values[3] as Int),
            totalQuizzes = (values[4] as Int),
            averageQuizScore = (values[5] as Float)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyStats())

    val userEmail: String get() = authRepository.currentUser?.email ?: "Student"

    fun signOut() = authRepository.signOut()
}
