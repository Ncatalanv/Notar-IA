package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.DocumentoFirmadoLocal
import com.duoc.notar_ia.utils.formatearPrecio
import com.duoc.notar_ia.viewmodel.DetalleTramiteUi
import com.duoc.notar_ia.viewmodel.DetalleTramiteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetalleTramiteScreen(
    viewModel: DetalleTramiteViewModel,
    onVolver: () -> Unit = {}
) {
    val estado by viewModel.uiState.collectAsState()

    Column(
        Modifier.fillMaxSize().background(FondoOscuro).padding(20.dp)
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

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val actual = estado) {
                is UiState.Loading -> PantallaCargando()

                is UiState.Error -> PantallaError(
                    mensaje = actual.mensaje,
                    onReintentar = viewModel::cargar
                )

                is UiState.Success -> DetalleTramiteContenido(
                    detalle = actual.data,
                    onVolver = onVolver
                )
            }
        }
    }
}

@Composable
private fun DetalleTramiteContenido(
    detalle: DetalleTramiteUi,
    onVolver: () -> Unit
) {
    val tramite = detalle.tramite
    val context = LocalContext.current
    val documentoFirmado by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        tramite.id
    ) {
        value = withContext(Dispatchers.IO) {
            DocumentoFirmadoLocal.cargarDocumentoFirmado(context, tramite.id)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            tramite.nombre,
            color = Dorado,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text("Trámite N.º ${tramite.id}", color = TextoClaro, fontSize = 13.sp)

        Spacer(Modifier.height(20.dp))
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GrisMedio)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Categoría", color = Dorado)
                Text(tramite.categoria, color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Estado", color = Dorado)
                Text(tramite.estado, color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Precio", color = Dorado)
                Text(formatearPrecio(tramite.precio), color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Fecha de creación", color = Dorado)
                Text(formatearFecha(tramite.createdAt), color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Última actualización", color = Dorado)
                Text(formatearFecha(tramite.updatedAt), color = TextoClaro)
            }
        }

        // Documentos cargados en el trámite.
        SeccionDetalle("Documentos") {
            if (detalle.documentos.isEmpty()) {
                TextoPendiente()
            } else {
                detalle.documentos.forEachIndexed { index, documento ->
                    if (index > 0) Spacer(Modifier.height(14.dp))
                    if (detalle.documentos.size > 1) {
                        Text(
                            "Documento ${index + 1}",
                            color = Dorado,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(documento.nombreArchivo, color = TextoClaro)
                    Text("Tipo: ${documento.tipo}", color = TextoClaro, fontSize = 13.sp)
                    Text(
                        "Fecha: ${formatearFecha(documento.createdAt)}",
                        color = TextoClaro,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Firma seleccionada.
        SeccionDetalle("Firma") {
            val firma = detalle.firma
            if (firma == null) {
                TextoPendiente()
            } else {
                CampoDetalle("Tipo de firma", firma.tipoFirma)
                CampoDetalle("Método", firma.metodo)
                Text("Fecha: ${formatearFecha(firma.createdAt)}", color = TextoClaro, fontSize = 13.sp)
            }

            documentoFirmado?.let { imagen ->
                Spacer(Modifier.height(16.dp))
                Text(
                    "Documento firmado (demostración)",
                    color = Dorado,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Image(
                    bitmap = imagen.asImageBitmap(),
                    contentDescription = "Documento con la firma del cliente",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Firma de demostración, sin validez legal. Se guarda solo en este dispositivo.",
                    color = TextoClaro,
                    fontSize = 11.sp
                )
            }
        }

        // Antecedentes legales.
        SeccionDetalle("Antecedentes") {
            val antecedentes = detalle.antecedentes
            if (antecedentes == null) {
                TextoPendiente()
            } else {
                CampoDetalle("Nombre", antecedentes.nombre)
                CampoDetalle("RUT", antecedentes.rut)
                CampoDetalle("Domicilio", antecedentes.domicilio)
                CampoDetalle("Nacionalidad", antecedentes.nacionalidad)
                CampoDetalle("Profesión", antecedentes.profesion)
                Text(
                    "Fecha: ${formatearFecha(antecedentes.createdAt)}",
                    color = TextoClaro,
                    fontSize = 13.sp
                )
            }
        }

        // Pago registrado.
        SeccionDetalle("Pago") {
            val pago = detalle.pago
            if (pago == null) {
                TextoPendiente()
            } else {
                CampoDetalle("Monto", formatearPrecio(pago.monto))
                CampoDetalle("Estado", pago.estado)
                CampoDetalle("Método de pago", pago.metodoPago ?: "No informado")
                val fecha = pago.fechaPago ?: pago.createdAt
                Text("Fecha: ${formatearFecha(fecha)}", color = TextoClaro, fontSize = 13.sp)
            }
        }

        // Verificación de identidad.
        SeccionDetalle("Verificación") {
            val verificacion = detalle.verificacion
            if (verificacion == null) {
                TextoPendiente()
            } else {
                CampoDetalle("Verificado", if (verificacion.verificado) "Sí" else "No")
                val fecha = verificacion.fechaVerificacion ?: verificacion.createdAt
                Text("Fecha: ${formatearFecha(fecha)}", color = TextoClaro, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(22.dp))
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Dorado)
        ) {
            Text("Volver a mis trámites")
        }
    }
}

@Composable
private fun SeccionDetalle(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Spacer(Modifier.height(18.dp))
    Text(titulo, color = Dorado, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GrisMedio)
    ) {
        Column(Modifier.padding(18.dp), content = contenido)
    }
}

@Composable
private fun CampoDetalle(etiqueta: String, valor: String) {
    Text(etiqueta, color = Dorado, fontSize = 13.sp)
    Text(valor, color = TextoClaro)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun TextoPendiente() {
    Text("Pendiente", color = TextoClaro)
}

/**
 * Xano puede entregar fechas como milisegundos o como texto ISO.
 * Los milisegundos se muestran legibles; el texto se deja tal cual.
 */
private fun formatearFecha(valor: String): String {
    val texto = valor.trim()
    if (texto.isBlank()) return "No informada"

    val millis = texto.toLongOrNull() ?: return texto
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))
        .format(Date(millis))
}
