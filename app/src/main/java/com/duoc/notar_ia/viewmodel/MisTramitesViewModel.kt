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
import retrofit2.HttpException

/**
 * Carga los trámites del usuario autenticado desde Xano y permite cancelarlos.
 */
class MisTramitesViewModel(
    private val repository: TramiteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<TramiteDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<TramiteDto>>> = _uiState.asStateFlow()

    private val _cancelandoId = MutableStateFlow<Int?>(null)
    val cancelandoId: StateFlow<Int?> = _cancelandoId.asStateFlow()

    private val _errorCancelacion = MutableStateFlow<String?>(null)
    val errorCancelacion: StateFlow<String?> = _errorCancelacion.asStateFlow()

    private val _eliminandoId = MutableStateFlow<Int?>(null)
    val eliminandoId: StateFlow<Int?> = _eliminandoId.asStateFlow()

    private val _errorEliminacion = MutableStateFlow<String?>(null)
    val errorEliminacion: StateFlow<String?> = _errorEliminacion.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.listarTramites()
                .onSuccess { tramites -> _uiState.value = UiState.Success(tramites) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }

    /**
     * Cancela un trámite cambiando su estado a "Cancelado" en Xano.
     * No usa el trámite devuelto por el PATCH: la respuesta omite `created_at`
     * y la lista se recarga desde el listado para quedar sincronizada.
     */
    fun cancelar(id: Int) {
        if (_cancelandoId.value != null) return

        viewModelScope.launch {
            _cancelandoId.value = id

            repository.actualizarEstadoTramite(id, ESTADO_CANCELADO)
                .onSuccess {
                    _cancelandoId.value = null
                    cargar()
                }
                .onFailure { error ->
                    _cancelandoId.value = null
                    _errorCancelacion.value = error.toUserMessage()
                }
        }
    }

    fun limpiarErrorCancelacion() {
        _errorCancelacion.value = null
    }

    /**
     * Elimina definitivamente un trámite en estado "Pendiente".
     * Xano borra primero sus registros relacionados y luego el trámite.
     */
    fun eliminar(id: Int) {
        if (_eliminandoId.value != null) return

        viewModelScope.launch {
            _eliminandoId.value = id

            repository.eliminarTramite(id)
                .onSuccess {
                    _eliminandoId.value = null
                    cargar()
                }
                .onFailure { error ->
                    _eliminandoId.value = null
                    _errorEliminacion.value = error.mensajeEliminacion()
                }
        }
    }

    fun limpiarErrorEliminacion() {
        _errorEliminacion.value = null
    }

    /**
     * Xano rechaza el borrado si el trámite ya no está en "Pendiente".
     */
    private fun Throwable.mensajeEliminacion(): String =
        if (this is HttpException && code() == 400) {
            "Solo se pueden eliminar trámites en estado Pendiente."
        } else {
            toUserMessage()
        }

    private companion object {
        const val ESTADO_CANCELADO = "Cancelado"
    }
}
