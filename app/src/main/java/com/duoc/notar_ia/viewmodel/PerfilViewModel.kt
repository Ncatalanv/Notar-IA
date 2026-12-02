package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.remote.dto.UsuarioDto
import com.duoc.notar_ia.repository.UsuarioRepository
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.toUserMessage
import com.duoc.notar_ia.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Refresca los datos del usuario desde /me y actualiza la sesión local.
 */
class PerfilViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val nombreSesion: String = sessionManager.getUserName()
    val correoSesion: String = sessionManager.getUserEmail()

    private val _uiState = MutableStateFlow<UiState<UsuarioDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<UsuarioDto>> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            usuarioRepository.obtenerUsuarioActual()
                .onSuccess { usuario ->
                    _uiState.value = UiState.Success(usuario)
                    sessionManager.getToken()?.let { token ->
                        sessionManager.saveSession(
                            token = token,
                            id = usuario.id,
                            nombre = usuario.nombre,
                            correo = usuario.correo
                        )
                    }
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
        }
    }
}
