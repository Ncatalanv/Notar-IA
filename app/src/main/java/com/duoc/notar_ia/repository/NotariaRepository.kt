package com.duoc.notar_ia.repository

import com.duoc.notar_ia.remote.ApiService
import com.duoc.notar_ia.remote.dto.NotariaDto

class NotariaRepository(
    private val api: ApiService
) {
    suspend fun listarNotarias(): Result<List<NotariaDto>> =
        apiCall { api.listarNotarias() }

    suspend fun obtenerNotaria(id: Int): Result<NotariaDto> =
        apiCall { api.obtenerNotaria(id) }
}
