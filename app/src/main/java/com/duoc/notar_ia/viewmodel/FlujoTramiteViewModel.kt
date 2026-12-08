package com.duoc.notar_ia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.notar_ia.repository.TramiteRepository
import com.duoc.notar_ia.ui.common.toUserMessage
import com.duoc.notar_ia.utils.TramiteCatalogo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Datos y estado del trámite que se está creando.
 */
data class FlujoTramiteUiState(
    val tramiteId: Int? = null,
    val tramiteNombre: String = "",
    val tramiteCategoria: String = "",
    val tramitePrecio: Double = 0.0,
    val nombreDocumento: String = "",
    val firma: String = "",
    val metodo: String = "",
    val verificacionRegistrada: Boolean = false,
    val pagoRegistrado: Boolean = false,
    val creando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
)

/**
 * Eventos que indican a la navegación cuándo avanzar al siguiente paso.
 */
sealed interface FlujoEvento {
    data class TramiteCreado(val id: Int) : FlujoEvento
    data object DocumentoGuardado : FlujoEvento
    data object FirmaGuardada : FlujoEvento
    data object DocumentoFirmado : FlujoEvento
    data object AntecedentesGuardados : FlujoEvento
    data class TramiteEnRevision(val id: Int) : FlujoEvento
}

/**
 * Orquesta la creación del trámite y el guardado de cada etapa en Xano.
 */
class FlujoTramiteViewModel(
    private val repository: TramiteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlujoTramiteUiState())
    val uiState: StateFlow<FlujoTramiteUiState> = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<FlujoEvento>(extraBufferCapacity = 1)
    val eventos: SharedFlow<FlujoEvento> = _eventos.asSharedFlow()

    fun iniciarTramite(tramite: TramiteCatalogo) {
        if (_uiState.value.creando) return

        _uiState.value = FlujoTramiteUiState(
            tramiteNombre = tramite.nombre,
            tramiteCategoria = tramite.categoria,
            tramitePrecio = tramite.precio,
            creando = true
        )

        viewModelScope.launch {
            repository.crearTramite(
                nombre = tramite.nombre,
                categoria = tramite.categoria,
                precio = tramite.precio
            ).onSuccess { creado ->
                _uiState.value = FlujoTramiteUiState(
                    tramiteId = creado.id,
                    tramiteNombre = creado.nombre,
                    tramiteCategoria = creado.categoria,
                    tramitePrecio = creado.precio,
                    creando = false
                )
                _eventos.emit(FlujoEvento.TramiteCreado(creado.id))
            }.onFailure { error ->
                _uiState.update {
                    it.copy(creando = false, error = error.toUserMessage())
                }
            }
        }
    }

    fun guardarDocumento(nombreArchivo: String) {
        val tramiteId = _uiState.value.tramiteId ?: return
        if (_uiState.value.guardando) return

        _uiState.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            repository.subirDocumento(
                tramiteId = tramiteId,
                nombreArchivo = nombreArchivo,
                urlArchivo = urlSimulada(nombreArchivo),
                tipo = tipoDocumento(nombreArchivo)
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        nombreDocumento = nombreArchivo
                    )
                }
                _eventos.emit(FlujoEvento.DocumentoGuardado)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(guardando = false, error = error.toUserMessage())
                }
            }
        }
    }

    fun guardarFirma(tipoFirma: String, metodo: String) {
        val tramiteId = _uiState.value.tramiteId ?: return
        if (_uiState.value.guardando) return

        _uiState.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            repository.crearFirma(
                tramiteId = tramiteId,
                tipoFirma = tipoFirmaApi(tipoFirma),
                metodo = metodoApi(metodo)
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        firma = tipoFirma,
                        metodo = metodo
                    )
                }
                _eventos.emit(FlujoEvento.FirmaGuardada)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(guardando = false, error = error.toUserMessage())
                }
            }
        }
    }

    fun guardarAntecedentes(
        nombre: String,
        rut: String,
        domicilio: String,
        nacionalidad: String,
        profesion: String
    ) {
        val tramiteId = _uiState.value.tramiteId ?: return
        if (_uiState.value.guardando) return

        _uiState.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            repository.crearAntecedentes(
                tramiteId = tramiteId,
                nombre = nombre,
                rut = rut,
                domicilio = domicilio,
                nacionalidad = nacionalidad,
                profesion = profesion
            ).onSuccess {
                _uiState.update { it.copy(guardando = false) }
                _eventos.emit(FlujoEvento.AntecedentesGuardados)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(guardando = false, error = error.toUserMessage())
                }
            }
        }
    }

    /**
     * Guarda la verificación de identidad, el pago y actualiza el trámite
     * a "En Revisión" antes de volver a la pantalla de detalle.
     */
    fun pagar() {
        val estadoActual = _uiState.value
        val tramiteId = estadoActual.tramiteId ?: return
        if (estadoActual.guardando) return

        _uiState.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            if (!estadoActual.verificacionRegistrada) {
                val verificacion = repository.crearVerificacion(
                    tramiteId = tramiteId,
                    verificado = true
                )
                if (verificacion.isFailure) {
                    mostrarError(verificacion.exceptionOrNull())
                    return@launch
                }
                _uiState.update { it.copy(verificacionRegistrada = true) }
            }

            if (!estadoActual.pagoRegistrado) {
                val pago = repository.crearPago(
                    tramiteId = tramiteId,
                    monto = estadoActual.tramitePrecio,
                    metodoPago = "Por definir"
                )
                if (pago.isFailure) {
                    mostrarError(pago.exceptionOrNull())
                    return@launch
                }
                _uiState.update { it.copy(pagoRegistrado = true) }
            }

            val actualizacion = repository.actualizarEstadoTramite(
                tramiteId,
                "En Revisión"
            )
            if (actualizacion.isFailure) {
                mostrarError(actualizacion.exceptionOrNull())
                return@launch
            }

            _uiState.update { it.copy(guardando = false) }
            _eventos.emit(FlujoEvento.TramiteEnRevision(tramiteId))
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Confirma que el documento ya fue firmado en el dispositivo y avanza
     * al siguiente paso. La firma no se envía a Xano.
     */
    fun confirmarFirmaDocumento() {
        viewModelScope.launch {
            _eventos.emit(FlujoEvento.DocumentoFirmado)
        }
    }

    private fun mostrarError(error: Throwable?) {
        _uiState.update {
            it.copy(
                guardando = false,
                error = error?.toUserMessage() ?: "Ocurrió un error inesperado."
            )
        }
    }
}

/**
 * Por ahora el documento no se sube a un almacenamiento real: Xano guarda
 * el nombre y esta URL simulada.
 */
private fun urlSimulada(nombreArchivo: String): String {
    val nombreCodificado = URLEncoder.encode(
        nombreArchivo,
        StandardCharsets.UTF_8.name()
    )
    return "https://simulado.notar-ia.local/documentos/$nombreCodificado"
}

/**
 * Xano solo acepta "pdf" o "imagen" en el documento. Mientras no existe
 * una subida real, cualquier nombre sin extensión se guarda como "pdf"
 * para poder probar el flujo completo.
 */
private fun tipoDocumento(nombreArchivo: String): String {
    return when (nombreArchivo.substringAfterLast('.', "").lowercase()) {
        "jpg", "jpeg", "png", "webp", "heic" -> "imagen"
        else -> "pdf"
    }
}

/**
 * Xano espera los valores de firma en minúscula; la UI muestra etiquetas
 * legibles. Se traduce solo al enviar y se conserva la etiqueta en el estado.
 */
private fun tipoFirmaApi(tipoFirma: String): String = when (tipoFirma) {
    "Firma simple" -> "simple"
    "Firma avanzada" -> "avanzada"
    "Firma notariada" -> "notariada"
    else -> tipoFirma.lowercase()
}

private fun metodoApi(metodo: String): String = when (metodo) {
    "Remoto" -> "remoto"
    "Presencial" -> "presencial"
    else -> metodo.lowercase()
}
