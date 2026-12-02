package com.duoc.notar_ia.ui.common

import java.io.IOException
import retrofit2.HttpException

/**
 * Estado común para las pantallas que consumen datos remotos.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val mensaje: String) : UiState<Nothing>
}

/**
 * Convierte una excepción de red en un mensaje entendible para el usuario.
 */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
        403 -> "No tienes permiso para realizar esta acción."
        404 -> "No se encontró la información solicitada."
        in 500..599 -> "El servidor tuvo un problema. Intenta nuevamente."
        else -> "Error del servidor (${code()})."
    }

    is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
    else -> message ?: "Ocurrió un error inesperado."
}
