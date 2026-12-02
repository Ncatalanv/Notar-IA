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
 * Carga el detalle de una notaría específica usando su ID.
 */
class DetalleNotariaViewModel(
    private val repository: NotariaRepository,
    private val notariaId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NotariaDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<NotariaDto>> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.obtenerNotaria(notariaId)
                .onSuccess { notaria -> _uiState.value = UiState.Success(notaria) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }
}
