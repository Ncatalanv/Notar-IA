package com.duoc.notar_ia.repository

import kotlinx.coroutines.CancellationException

/**
 * Ejecuta una llamada a la API y envuelve el resultado en [Result].
 * No captura [CancellationException] para no romper la cancelación de corrutinas.
 */
internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
