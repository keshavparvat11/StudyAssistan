package com.example.studyassistant.presentation.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyassistant.data.repository.FlashcardRepository
import com.example.studyassistant.data.repository.GeminiRepository
import com.example.studyassistant.domain.model.ApiResult
import com.example.studyassistant.domain.model.Flashcard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FlashcardsUiState(
    val flashcards: List<Flashcard> = emptyList(),
    val topic: String = "",
    val isGenerating: Boolean = false,
    val error: String? = null,
    val studyCards: List<Flashcard> = emptyList(),
    val currentStudyIndex: Int = 0,
    val isFlipped: Boolean = false,
    val isStudyMode: Boolean = false
)

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val flashcardRepository: FlashcardRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashcardsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            flashcardRepository.getAllFlashcards().collect { cards ->
                _uiState.value = _uiState.value.copy(flashcards = cards)
            }
        }
    }

    fun onTopicChange(topic: String) {
        _uiState.value = _uiState.value.copy(topic = topic)
    }

    fun generateFlashcards() {
        val topic = _uiState.value.topic.trim()
        if (topic.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGenerating = true, error = null)
            when (val result = geminiRepository.generateFlashcards(topic)) {
                is ApiResult.Success -> {
                    flashcardRepository.saveFlashcards(result.data)
                    _uiState.value = _uiState.value.copy(isGenerating = false, topic = "")
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isGenerating = false, error = result.message)
                }
                else -> Unit
            }
        }
    }

    fun startStudyMode() {
        viewModelScope.launch {
            val cards = flashcardRepository.getStudyCards()
            _uiState.value = _uiState.value.copy(
                studyCards = cards,
                currentStudyIndex = 0,
                isFlipped = false,
                isStudyMode = true
            )
        }
    }

    fun exitStudyMode() {
        _uiState.value = _uiState.value.copy(isStudyMode = false)
    }

    fun flipCard() {
        _uiState.value = _uiState.value.copy(isFlipped = !_uiState.value.isFlipped)
    }

    fun markCard(known: Boolean) {
        val state = _uiState.value
        val currentCard = state.studyCards.getOrNull(state.currentStudyIndex) ?: return

        viewModelScope.launch {
            flashcardRepository.updateFlashcard(
                currentCard.copy(isKnown = known, reviewCount = currentCard.reviewCount + 1)
            )
        }

        val nextIndex = state.currentStudyIndex + 1
        if (nextIndex >= state.studyCards.size) {
            _uiState.value = state.copy(isStudyMode = false)
        } else {
            _uiState.value = state.copy(currentStudyIndex = nextIndex, isFlipped = false)
        }
    }

    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch { flashcardRepository.deleteFlashcard(flashcard) }
    }
}
