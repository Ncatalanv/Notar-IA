package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.remote.dto.TramiteDto
import com.duoc.notar_ia.repository.TramiteRepository
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Carga el detalle de un trámite específico usando su ID.
 */
class DetalleTramiteViewModel(
    private val repository: TramiteRepository,
    private val tramiteId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TramiteDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TramiteDto>> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.obtenerTramite(tramiteId)
                .onSuccess { tramite -> _uiState.value = UiState.Success(tramite) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }
}
