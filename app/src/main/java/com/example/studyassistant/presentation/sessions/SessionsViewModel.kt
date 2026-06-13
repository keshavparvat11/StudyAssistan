package com.example.studyassistant.presentation.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyassistant.data.repository.SessionRepository
import com.example.studyassistant.domain.model.StudySession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SessionsUiState(
    val sessions: List<StudySession> = emptyList(),
    val newTitle: String = "",
    val newSubject: String = "",
    val isRunning: Boolean = false,
    val activeSession: StudySession? = null,
    val elapsedSeconds: Int = 0,
    val showDialog: Boolean = false
)

@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionRepository.getAllSessions().collect { sessions ->
                _uiState.value = _uiState.value.copy(sessions = sessions)
            }
        }
    }

    fun onTitleChange(title: String) { _uiState.value = _uiState.value.copy(newTitle = title) }
    fun onSubjectChange(s: String) { _uiState.value = _uiState.value.copy(newSubject = s) }
    fun showDialog() { _uiState.value = _uiState.value.copy(showDialog = true) }
    fun dismissDialog() { _uiState.value = _uiState.value.copy(showDialog = false, newTitle = "", newSubject = "") }

    fun startSession() {
        val state = _uiState.value
        if (state.newTitle.isBlank()) return

        val session = StudySession(
            id = UUID.randomUUID().toString(),
            title = state.newTitle,
            subject = state.newSubject.ifBlank { "General" }
        )

        viewModelScope.launch {
            sessionRepository.createSession(session)
            _uiState.value = state.copy(
                activeSession = session, isRunning = true, elapsedSeconds = 0, showDialog = false
            )
            // Timer
            while (_uiState.value.isRunning) {
                delay(1000)
                _uiState.value = _uiState.value.copy(elapsedSeconds = _uiState.value.elapsedSeconds + 1)
            }
        }
    }

    fun stopSession() {
        val state = _uiState.value
        val session = state.activeSession ?: return
        val duration = state.elapsedSeconds / 60

        viewModelScope.launch {
            sessionRepository.updateSession(
                session.copy(
                    endTime = System.currentTimeMillis(),
                    durationMinutes = duration.coerceAtLeast(1)
                )
            )
        }
        _uiState.value = state.copy(isRunning = false, activeSession = null, elapsedSeconds = 0)
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch { sessionRepository.deleteSession(session) }
    }

    fun formatElapsed(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format("%02d:%02d:%02d", h, m, s)
               else String.format("%02d:%02d", m, s)
    }
}
