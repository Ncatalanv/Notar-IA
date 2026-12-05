package com.duoc.notar_ia.repository

import com.duoc.notar_ia.remote.ApiService
import com.duoc.notar_ia.remote.dto.AntecedentesDto
import com.duoc.notar_ia.remote.dto.DocumentoDto
import com.duoc.notar_ia.remote.dto.FirmaDto
import com.duoc.notar_ia.remote.dto.PagoDto
import com.duoc.notar_ia.remote.dto.TramiteDto
import com.duoc.notar_ia.remote.dto.VerificacionDto
import com.duoc.notar_ia.remote.dto.requests.ActualizarTramiteRequest
import com.duoc.notar_ia.remote.dto.requests.CrearAntecedentesRequest
import com.duoc.notar_ia.remote.dto.requests.CrearFirmaRequest
import com.duoc.notar_ia.remote.dto.requests.CrearPagoRequest
import com.duoc.notar_ia.remote.dto.requests.CrearTramiteRequest
import com.duoc.notar_ia.remote.dto.requests.CrearVerificacionRequest
import com.duoc.notar_ia.remote.dto.requests.SubirDocumentoRequest

class TramiteRepository(
    private val api: ApiService
) {
    suspend fun listarTramites(): Result<List<TramiteDto>> =
        apiCall { api.listarTramites() }

    suspend fun obtenerTramite(id: Int): Result<TramiteDto> =
        apiCall { api.obtenerTramite(id) }

    suspend fun listarDocumentos(tramiteId: Int): Result<List<DocumentoDto>> =
        apiCall { api.listarDocumentos(tramiteId) }

    suspend fun obtenerFirma(tramiteId: Int): Result<FirmaDto?> =
        apiCall { api.obtenerFirma(tramiteId) }

    suspend fun obtenerAntecedentes(tramiteId: Int): Result<AntecedentesDto?> =
        apiCall { api.obtenerAntecedentes(tramiteId) }

    suspend fun obtenerPago(tramiteId: Int): Result<PagoDto?> =
        apiCall { api.obtenerPago(tramiteId) }

    suspend fun obtenerVerificacion(tramiteId: Int): Result<VerificacionDto?> =
        apiCall { api.obtenerVerificacion(tramiteId) }

    suspend fun crearTramite(
        nombre: String,
        categoria: String,
        precio: Double,
        estado: String = "Pendiente"
    ): Result<TramiteDto> = apiCall {
        api.crearTramite(
            CrearTramiteRequest(
                nombre = nombre,
                categoria = categoria,
                precio = precio,
                estado = estado
            )
        )
    }

    suspend fun actualizarEstadoTramite(id: Int, estado: String): Result<TramiteDto> =
        apiCall {
            api.actualizarTramite(id, ActualizarTramiteRequest(estado = estado))
        }

    suspend fun eliminarTramite(id: Int): Result<Unit> =
        apiCall { api.eliminarTramite(id) }

    suspend fun subirDocumento(
        tramiteId: Int,
        nombreArchivo: String,
        urlArchivo: String,
        tipo: String
    ): Result<DocumentoDto> = apiCall {
        api.subirDocumento(
            SubirDocumentoRequest(
                tramiteId = tramiteId,
                nombreArchivo = nombreArchivo,
                urlArchivo = urlArchivo,
                tipo = tipo
            )
        )
    }

    suspend fun crearFirma(
        tramiteId: Int,
        tipoFirma: String,
        metodo: String
    ): Result<FirmaDto> = apiCall {
        api.crearFirma(
            CrearFirmaRequest(
                tramiteId = tramiteId,
                tipoFirma = tipoFirma,
                metodo = metodo
            )
        )
    }

    suspend fun crearAntecedentes(
        tramiteId: Int,
        nombre: String,
        rut: String,
        domicilio: String,
        nacionalidad: String,
        profesion: String
    ): Result<AntecedentesDto> = apiCall {
        api.crearAntecedentes(
            CrearAntecedentesRequest(
                tramiteId = tramiteId,
                nombre = nombre,
                rut = rut,
                domicilio = domicilio,
                nacionalidad = nacionalidad,
                profesion = profesion
            )
        )
    }

    suspend fun crearVerificacion(
        tramiteId: Int,
        verificado: Boolean,
        fotoUrl: String? = null
    ): Result<VerificacionDto> = apiCall {
        api.crearVerificacion(
            CrearVerificacionRequest(
                tramiteId = tramiteId,
                verificado = verificado,
                fotoUrl = fotoUrl
            )
        )
    }

    suspend fun crearPago(
        tramiteId: Int,
        monto: Double,
        metodoPago: String? = null
    ): Result<PagoDto> = apiCall {
        api.crearPago(
            CrearPagoRequest(
                tramiteId = tramiteId,
                monto = monto,
                metodoPago = metodoPago
            )
        )
    }
}
