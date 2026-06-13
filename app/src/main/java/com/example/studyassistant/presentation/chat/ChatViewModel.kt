package com.example.studyassistant.presentation.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyassistant.BuildConfig
import com.example.studyassistant.data.repository.ChatRepository
import com.example.studyassistant.data.repository.GeminiRepository
import com.example.studyassistant.domain.model.ApiResult
import com.example.studyassistant.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            chatRepository.getMessages().collect { messages ->
                _uiState.value = _uiState.value.copy(messages = messages)
            }
        }
    }

    fun onInputChange(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text, error = null)
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isLoading) return

        viewModelScope.launch {
            val userMessage = ChatMessage(text = text, isUser = true)
            chatRepository.saveMessage(userMessage)

            _uiState.value = _uiState.value.copy(inputText = "", isLoading = true, error = null)

            when (val result = geminiRepository.sendMessage(text, _uiState.value.messages.takeLast(10))) {
                is ApiResult.Success -> {
                    val aiMessage = ChatMessage(text = result.data, isUser = false)
                    chatRepository.saveMessage(aiMessage)
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = result.message
                    )
                }
                else -> Unit
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch { chatRepository.clearHistory() }
    }
}
