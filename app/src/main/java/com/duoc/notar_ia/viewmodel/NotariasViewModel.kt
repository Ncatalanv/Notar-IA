package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.remote.dto.NotariaDto
import com.duoc.notar_ia.repository.NotariaRepository
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Carga el listado de notarías desde Xano y expone el estado a la pantalla.
 */
class NotariasViewModel(
    private val repository: NotariaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<NotariaDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<NotariaDto>>> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.listarNotarias()
                .onSuccess { notarias -> _uiState.value = UiState.Success(notarias) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }
}
