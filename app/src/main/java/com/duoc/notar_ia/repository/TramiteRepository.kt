package com.duoc.notar_ia.repository

import com.duoc.notar_ia.remote.ApiService
import com.duoc.notar_ia.remote.dto.TramiteDto

class TramiteRepository(
    private val api: ApiService
) {
    suspend fun listarTramites(): Result<List<TramiteDto>> =
        apiCall { api.listarTramites() }

    suspend fun obtenerTramite(id: Int): Result<TramiteDto> =
        apiCall { api.obtenerTramite(id) }
}
