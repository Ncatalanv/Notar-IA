package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.remote.dto.AntecedentesDto
import com.duoc.notar_ia.remote.dto.DocumentoDto
import com.duoc.notar_ia.remote.dto.FirmaDto
import com.duoc.notar_ia.remote.dto.PagoDto
import com.duoc.notar_ia.remote.dto.TramiteDto
import com.duoc.notar_ia.remote.dto.VerificacionDto
import com.duoc.notar_ia.repository.TramiteRepository
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.toUserMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Datos del trámite junto a los registros de cada etapa del flujo.
 * Un relacionado en `null` significa que esa etapa aún no se completa.
 */
data class DetalleTramiteUi(
    val tramite: TramiteDto,
    val documentos: List<DocumentoDto> = emptyList(),
    val firma: FirmaDto? = null,
    val antecedentes: AntecedentesDto? = null,
    val pago: PagoDto? = null,
    val verificacion: VerificacionDto? = null
)

/**
 * Carga el detalle de un trámite específico usando su ID.
 * Los cinco registros relacionados se consultan en paralelo; si alguno falla
 * o no existe, se muestra como pendiente sin romper el detalle principal.
 */
class DetalleTramiteViewModel(
    private val repository: TramiteRepository,
    private val tramiteId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DetalleTramiteUi>>(UiState.Loading)
    val uiState: StateFlow<UiState<DetalleTramiteUi>> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            repository.obtenerTramite(tramiteId).fold(
                onSuccess = { tramite -> cargarRelacionados(tramite) },
                onFailure = { error -> _uiState.value = UiState.Error(error.toUserMessage()) }
            )
        }
    }

    private suspend fun cargarRelacionados(tramite: TramiteDto) = coroutineScope {
        val documentos = async { repository.listarDocumentos(tramiteId).getOrNull().orEmpty() }
        val firma = async { repository.obtenerFirma(tramiteId).getOrNull() }
        val antecedentes = async { repository.obtenerAntecedentes(tramiteId).getOrNull() }
        val pago = async { repository.obtenerPago(tramiteId).getOrNull() }
        val verificacion = async { repository.obtenerVerificacion(tramiteId).getOrNull() }

        _uiState.value = UiState.Success(
            DetalleTramiteUi(
                tramite = tramite,
                documentos = documentos.await(),
                firma = firma.await(),
                antecedentes = antecedentes.await(),
                pago = pago.await(),
                verificacion = verificacion.await()
            )
        )
    }
}
