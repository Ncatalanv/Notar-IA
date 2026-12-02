package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.remote.dto.MensajeChatbotDto
import com.duoc.notar_ia.repository.ChatbotRepository
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Carga el historial del chatbot y envía mensajes nuevos a Xano.
 */
class ChatbotViewModel(
    private val repository: ChatbotRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<UiState<List<MensajeChatbotDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<MensajeChatbotDto>>> = _uiState.asStateFlow()

    private val _enviando = MutableStateFlow(false)
    val enviando: StateFlow<Boolean> = _enviando.asStateFlow()

    private val _errorEnvio = MutableStateFlow<String?>(null)
    val errorEnvio: StateFlow<String?> = _errorEnvio.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.listarMensajes()
                .onSuccess { mensajes -> _uiState.value = UiState.Success(mensajes) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }

    fun enviar(texto: String) {
        val mensaje = texto.trim()
        if (mensaje.isEmpty() || _enviando.value) return

        viewModelScope.launch {
            _enviando.value = true
            _errorEnvio.value = null

            repository.enviarMensaje(mensaje)
                .onSuccess { mensajes ->
                    // Xano puede devolver el historial actualizado o solo el mensaje guardado.
                    if (mensajes.isNotEmpty()) {
                        _uiState.value = UiState.Success(mensajes)
                    } else {
                        cargar()
                    }
                }
                .onFailure { error ->
                    _errorEnvio.value = error.toUserMessage()
                }

            _enviando.value = false
        }
    }
}
