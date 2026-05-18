package com.parisara.cycle.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parisara.cycle.data.remote.GeminiRepository
import com.parisara.cycle.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AiChatUiState {
    data class Active(
        val messages: List<ChatMessage> = emptyList(),
        val inputText: String = "",
        val isLoading: Boolean = false,
        val starterPrompts: List<String> = listOf(
            "What time is safest to cycle?",
            "How do I avoid highways?",
            "What should I carry on a ride?",
            "How to stay safe cycling at night?",
            "Find me a shaded route tip",
            "How much CO2 did I save today?"
        )
    ) : AiChatUiState()
}

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AiChatUiState>(
        AiChatUiState.Active(
            messages = listOf(
                ChatMessage(
                    text = "Hi! I am Parisara 🌿 Ask me anything about safe cycling routes in your town!",
                    isUser = false
                )
            )
        )
    )
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    fun updateInputText(text: String) {
        _uiState.update { state ->
            if (state is AiChatUiState.Active) {
                state.copy(inputText = text)
            } else state
        }
    }

    fun sendMessage(text: String = "") {
        val messageText = text.ifEmpty { _uiState.value.let { (it as? AiChatUiState.Active)?.inputText ?: "" } }
        if (messageText.isBlank()) return

        val userMessage = ChatMessage(text = messageText, isUser = true)

        _uiState.update { state ->
            if (state is AiChatUiState.Active) {
                state.copy(
                    messages = state.messages + userMessage,
                    inputText = "",
                    isLoading = true,
                    starterPrompts = emptyList()
                )
            } else state
        }

        viewModelScope.launch {
            try {
                val response = geminiRepository.sendMessage(messageText)
                val aiMessage = ChatMessage(text = response, isUser = false)

                _uiState.update { state ->
                    if (state is AiChatUiState.Active) {
                        state.copy(
                            messages = state.messages + aiMessage,
                            isLoading = false
                        )
                    } else state
                }
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    text = "Sorry, I encountered an error. Please try again.",
                    isUser = false
                )
                _uiState.update { state ->
                    if (state is AiChatUiState.Active) {
                        state.copy(
                            messages = state.messages + errorMessage,
                            isLoading = false
                        )
                    } else state
                }
            }
        }
    }

    fun sendStarterPrompt(prompt: String) {
        sendMessage(prompt)
    }
}