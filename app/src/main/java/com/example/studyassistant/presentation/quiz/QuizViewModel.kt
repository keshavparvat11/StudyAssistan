package com.example.studyassistant.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyassistant.data.repository.GeminiRepository
import com.example.studyassistant.data.repository.QuizRepository
import com.example.studyassistant.domain.model.ApiResult
import com.example.studyassistant.domain.model.QuizQuestion
import com.example.studyassistant.domain.model.QuizResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val topic: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val answers: List<Int?> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isFinished: Boolean = false,
    val score: Int = 0,
    val pastResults: List<QuizResult> = emptyList(),
    val showExplanation: Boolean = false
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            quizRepository.getAllResults().collect { results ->
                _uiState.value = _uiState.value.copy(pastResults = results)
            }
        }
    }

    fun onTopicChange(topic: String) {
        _uiState.value = _uiState.value.copy(topic = topic)
    }

    fun generateQuiz() {
        val topic = _uiState.value.topic.trim()
        if (topic.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = geminiRepository.generateQuiz(topic)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        questions = result.data,
                        currentIndex = 0,
                        selectedAnswer = null,
                        answers = emptyList(),
                        isFinished = false,
                        score = 0,
                        showExplanation = false
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
                else -> Unit
            }
        }
    }

    fun selectAnswer(index: Int) {
        if (_uiState.value.selectedAnswer != null) return
        _uiState.value = _uiState.value.copy(selectedAnswer = index, showExplanation = true)
    }

    fun nextQuestion() {
        val state = _uiState.value
        val newAnswers = state.answers + state.selectedAnswer
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.questions.size) {
            val score = newAnswers.zip(state.questions).count { (answer, question) ->
                answer == question.correctIndex
            }
            viewModelScope.launch {
                quizRepository.saveResult(
                    QuizResult(topic = state.topic, score = score, totalQuestions = state.questions.size)
                )
            }
            _uiState.value = state.copy(answers = newAnswers, isFinished = true, score = score)
        } else {
            _uiState.value = state.copy(
                currentIndex = nextIndex, selectedAnswer = null,
                answers = newAnswers, showExplanation = false
            )
        }
    }

    fun resetQuiz() {
        _uiState.value = _uiState.value.copy(
            questions = emptyList(), topic = "", isFinished = false,
            currentIndex = 0, selectedAnswer = null, answers = emptyList()
        )
    }
}
