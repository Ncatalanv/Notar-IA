package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.remote.dto.TramiteDto
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.DocumentoFirmadoLocal
import com.duoc.notar_ia.utils.formatearPrecio
import com.duoc.notar_ia.viewmodel.MisTramitesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MisTramitesScreen(
    viewModel: MisTramitesViewModel,
    onAbrir: (Int) -> Unit = {},
    onVolver: () -> Unit = {}
) {
    var filtro by remember { mutableStateOf("Activos") }
    var tramiteACancelar by remember { mutableStateOf<TramiteDto?>(null) }
    var tramiteAEliminar by remember { mutableStateOf<TramiteDto?>(null) }

    val estado by viewModel.uiState.collectAsState()
    val cancelandoId by viewModel.cancelandoId.collectAsState()
    val errorCancelacion by viewModel.errorCancelacion.collectAsState()
    val eliminandoId by viewModel.eliminandoId.collectAsState()
    val errorEliminacion by viewModel.errorEliminacion.collectAsState()

    val accionHabilitada = cancelandoId == null && eliminandoId == null

    Column(
        Modifier.fillMaxSize().background(FondoOscuro).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onVolver) {
                Text(text = "‹ Volver", color = Dorado, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("NOTAR-IA", color = Dorado)
            Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(64.dp))
        }

        Spacer(Modifier.height(12.dp))
        Text("Mis trámites", color = Dorado, fontSize = 28.sp)
        Text("Consulta el estado de tus solicitudes.", color = TextoClaro)

        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val actual = estado) {
                is UiState.Loading -> PantallaCargando()

                is UiState.Error -> PantallaError(
                    mensaje = actual.mensaje,
                    onReintentar = viewModel::cargar
                )

                is UiState.Success -> {
                    if (actual.data.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No tienes trámites registrados todavía.",
                                color = TextoClaro
                            )
                        }
                    } else {
                        // "Activos" y "Todos" siempre están disponibles; el resto
                        // se agrega según los estados que devuelve Xano.
                        val estados = (
                            listOf("Activos", "Todos") +
                                actual.data.map { it.estado }
                            ).distinct()

                        val filtrados = actual.data.filter {
                            when (filtro) {
                                "Todos" -> true
                                "Activos" -> it.estado != ESTADO_CANCELADO
                                else -> it.estado == filtro
                            }
                        }

                        Column(Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                estados.forEach { opcion ->
                                    FilterChip(
                                        selected = filtro == opcion,
                                        onClick = { filtro = opcion },
                                        label = { Text(opcion, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Dorado,
                                            selectedLabelColor = FondoOscuro
                                        )
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                if (filtrados.isEmpty()) {
                                    Text(
                                        mensajeListaVacia(filtro),
                                        color = TextoClaro,
                                        modifier = Modifier.padding(vertical = 20.dp)
                                    )
                                } else {
                                    filtrados.forEach { tramite ->
                                        TarjetaTramite(
                                            tramite = tramite,
                                            cancelando = cancelandoId == tramite.id,
                                            eliminando = eliminandoId == tramite.id,
                                            accionHabilitada = accionHabilitada,
                                            onAbrir = { onAbrir(tramite.id) },
                                            onCancelar = { tramiteACancelar = tramite },
                                            onEliminar = { tramiteAEliminar = tramite }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    tramiteACancelar?.let { tramite ->
        AlertDialog(
            onDismissRequest = { if (accionHabilitada) tramiteACancelar = null },
            title = { Text("Cancelar trámite") },
            text = {
                Text(
                    "¿Cancelar el trámite N.º ${tramite.id} \"${tramite.nombre}\"? " +
                        "Se mantendrá el historial."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = accionHabilitada,
                    onClick = {
                        viewModel.cancelar(tramite.id)
                        tramiteACancelar = null
                    }
                ) {
                    Text("Sí, cancelar", color = Dorado)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = accionHabilitada,
                    onClick = { tramiteACancelar = null }
                ) {
                    Text("Volver")
                }
            }
        )
    }

    tramiteAEliminar?.let { tramite ->
        AlertDialog(
            onDismissRequest = { if (accionHabilitada) tramiteAEliminar = null },
            title = { Text("Eliminar trámite") },
            text = {
                Text(
                    "¿Eliminar definitivamente el trámite N.º ${tramite.id} " +
                        "\"${tramite.nombre}\"? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = accionHabilitada,
                    onClick = {
                        viewModel.eliminar(tramite.id)
                        tramiteAEliminar = null
                    }
                ) {
                    Text("Sí, eliminar", color = Dorado)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = accionHabilitada,
                    onClick = { tramiteAEliminar = null }
                ) {
                    Text("Volver")
                }
            }
        )
    }

    errorCancelacion?.let { mensaje ->
        AlertDialog(
            onDismissRequest = viewModel::limpiarErrorCancelacion,
            title = { Text("No se pudo cancelar") },
            text = { Text(mensaje) },
            confirmButton = {
                TextButton(onClick = viewModel::limpiarErrorCancelacion) {
                    Text("Aceptar")
                }
            }
        )
    }

    errorEliminacion?.let { mensaje ->
        AlertDialog(
            onDismissRequest = viewModel::limpiarErrorEliminacion,
            title = { Text("No se pudo eliminar") },
            text = { Text(mensaje) },
            confirmButton = {
                TextButton(onClick = viewModel::limpiarErrorEliminacion) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaTramite(
    tramite: TramiteDto,
    cancelando: Boolean,
    eliminando: Boolean,
    accionHabilitada: Boolean,
    onAbrir: () -> Unit,
    onCancelar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onAbrir() },
        colors = CardDefaults.cardColors(containerColor = GrisMedio)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Trámite N.º ${tramite.id}",
                color = Dorado,
                fontSize = 12.sp
            )
            Text(
                tramite.nombre,
                color = TextoClaro,
                fontSize = 17.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                tramite.categoria,
                color = TextoClaro,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Estado: ${tramite.estado}",
                color = Dorado
            )
            Text(
                formatearPrecio(tramite.precio),
                color = TextoClaro,
                fontSize = 13.sp
            )
            MiniaturaFirma(tramite.id)
            Spacer(Modifier.height(6.dp))
            Text(
                "Ver detalle →",
                color = TextoClaro,
                fontSize = 12.sp
            )

            when (tramite.estado) {
                ESTADO_PENDIENTE -> {
                    Spacer(Modifier.height(8.dp))
                    BotonAccionTramite(
                        texto = "Eliminar",
                        textoCargando = "Eliminando...",
                        cargando = eliminando,
                        habilitado = accionHabilitada,
                        onClick = onEliminar
                    )
                }

                ESTADO_EN_REVISION -> {
                    Spacer(Modifier.height(8.dp))
                    BotonAccionTramite(
                        texto = "Cancelar",
                        textoCargando = "Cancelando...",
                        cargando = cancelando,
                        habilitado = accionHabilitada,
                        onClick = onCancelar
                    )
                }
            }
        }
    }
}

@Composable
private fun BotonAccionTramite(
    texto: String,
    textoCargando: String,
    cargando: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Dorado)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = Dorado,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(8.dp))
            Text(textoCargando, fontSize = 12.sp)
        } else {
            Text(texto, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MiniaturaFirma(tramiteId: Int) {
    val context = LocalContext.current
    val firma by produceState<android.graphics.Bitmap?>(initialValue = null, tramiteId) {
        value = withContext(Dispatchers.IO) {
            DocumentoFirmadoLocal.cargarMiniaturaFirma(context, tramiteId)
        }
    }

    val imagen = firma ?: return
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            bitmap = imagen.asImageBitmap(),
            contentDescription = "Firma de demostración",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(40.dp)
                .widthIn(max = 120.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
        )
        Spacer(Modifier.width(8.dp))
        Text("Firmado (demo)", color = Dorado, fontSize = 11.sp)
    }
}

private fun mensajeListaVacia(filtro: String): String = when (filtro) {
    "Activos" -> "No tienes trámites activos."
    "Todos" -> "No tienes trámites registrados todavía."
    else -> "No hay trámites con estado \"$filtro\"."
}

private const val ESTADO_PENDIENTE = "Pendiente"
private const val ESTADO_EN_REVISION = "En Revisión"
private const val ESTADO_CANCELADO = "Cancelado"
