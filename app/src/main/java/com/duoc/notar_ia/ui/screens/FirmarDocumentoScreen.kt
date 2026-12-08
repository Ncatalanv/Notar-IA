package com.duoc.notar_ia.ui.screens

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.DocumentoFirmadoLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Firma de demostración: el cliente dibuja su firma sobre el documento que subió.
 *
 * El resultado se guarda solo en este dispositivo, asociado al ID del trámite.
 * No se envía a Xano y no tiene validez legal.
 */
@Composable
fun FirmarDocumentoScreen(
    tramite: String = "",
    tramiteId: Int = 0,
    nombreDocumento: String = "",
    onFirmado: () -> Unit = {},
    onVolver: () -> Unit = {}
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val alcance = rememberCoroutineScope()

    val anchoTrazo = with(density) { 3.dp.toPx() }

    val trazos = remember { mutableStateListOf<List<Offset>>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val preview by produceState<Bitmap?>(initialValue = null, tramiteId) {
        value = withContext(Dispatchers.IO) {
            if (tramiteId > 0) {
                DocumentoFirmadoLocal.cargarDocumentoPreview(context, tramiteId)
            } else {
                null
            }
        }
    }

    fun firmar() {
        if (guardando || trazos.isEmpty() || canvasSize.width == 0) return
        guardando = true
        error = null

        // Copia inmutable: el guardado ocurre fuera del hilo principal.
        val trazosParaGuardar = trazos.map { it.toList() }

        alcance.launch {
            val exito = withContext(Dispatchers.IO) {
                val firma = crearBitmapFirma(
                    trazos = trazosParaGuardar,
                    ancho = canvasSize.width,
                    alto = canvasSize.height,
                    anchoTrazo = anchoTrazo
                ) ?: return@withContext false

                val archivo = DocumentoFirmadoLocal.guardarFirma(
                    context = context,
                    tramiteId = tramiteId,
                    documento = preview,
                    firma = firma
                )
                firma.recycle()
                archivo != null
            }

            guardando = false
            if (exito) {
                onFirmado()
            } else {
                error = "No se pudo guardar la firma en este dispositivo."
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(FondoOscuro).padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onVolver, enabled = !guardando) {
                Text("‹ Volver", color = Dorado, fontSize = 16.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("NOTAR-IA", color = Dorado)
        }

        Spacer(Modifier.height(8.dp))
        Text("Firmar documento", color = Dorado, fontSize = 26.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (nombreDocumento.isNotBlank()) nombreDocumento else "Documento del trámite",
            color = TextoClaro,
            fontSize = 14.sp
        )
        if (tramite.isNotBlank()) {
            Text("Trámite: $tramite", color = TextoClaro, fontSize = 12.sp)
        }

        Spacer(Modifier.height(14.dp))

        // Vista previa del documento cargado.
        Card(
            Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = GrisMedio)
        ) {
            Box(
                Modifier.fillMaxSize().padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                val imagen = preview
                if (imagen != null) {
                    Image(
                        bitmap = imagen.asImageBitmap(),
                        contentDescription = "Vista previa del documento",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Vista previa no disponible", color = Dorado)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Puedes firmar igualmente; se guardará una imagen de demostración.",
                            color = TextoClaro,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Dibuja tu firma", color = Dorado, fontSize = 15.sp)
        Spacer(Modifier.height(6.dp))

        // Zona de dibujo de la firma.
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
                .pointerInput(guardando) {
                    if (guardando) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            trazos.add(listOf(offset))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (trazos.isNotEmpty()) {
                                val puntos = trazos.last()
                                trazos[trazos.lastIndex] = puntos + change.position
                            }
                        }
                    )
                }
        ) {
            trazos.forEach { puntos ->
                if (puntos.size > 1) {
                    val path = Path().apply {
                        moveTo(puntos.first().x, puntos.first().y)
                        for (i in 1 until puntos.size) {
                            lineTo(puntos[i].x, puntos[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = anchoTrazo,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                } else if (puntos.size == 1) {
                    drawCircle(
                        color = Color.Black,
                        radius = anchoTrazo / 2f,
                        center = puntos.first()
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "Firma de demostración, sin validez legal. Se guarda solo en este dispositivo.",
            color = TextoClaro,
            fontSize = 11.sp
        )

        error?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = Dorado, fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { trazos.clear() },
                enabled = trazos.isNotEmpty() && !guardando,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Dorado)
            ) {
                Text("Limpiar")
            }

            Button(
                onClick = ::firmar,
                enabled = trazos.isNotEmpty() && !guardando,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Dorado)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = FondoOscuro,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Firmar documento", color = FondoOscuro)
                }
            }
        }

        if (trazos.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Dibuja tu firma para continuar.",
                color = TextoClaro,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Reconstruye los trazos de la firma en un bitmap y lo recorta al área dibujada.
 * Se ejecuta fuera del hilo principal.
 */
private fun crearBitmapFirma(
    trazos: List<List<Offset>>,
    ancho: Int,
    alto: Int,
    anchoTrazo: Float
): Bitmap? {
    if (ancho <= 0 || alto <= 0 || trazos.isEmpty()) return null

    val completo = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(completo)
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = anchoTrazo
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val relleno = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.FILL
    }

    val limites = RectF(Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE)

    trazos.forEach { puntos ->
        if (puntos.isEmpty()) return@forEach

        if (puntos.size == 1) {
            canvas.drawCircle(puntos[0].x, puntos[0].y, anchoTrazo / 2f, relleno)
        } else {
            val path = android.graphics.Path().apply {
                moveTo(puntos[0].x, puntos[0].y)
                for (i in 1 until puntos.size) {
                    lineTo(puntos[i].x, puntos[i].y)
                }
            }
            canvas.drawPath(path, pincel)
        }

        puntos.forEach { punto ->
            limiteHacia(limites, punto)
        }
    }

    if (limites.left > limites.right || limites.top > limites.bottom) {
        completo.recycle()
        return null
    }

    val margen = anchoTrazo * 2f
    val izquierda = (limites.left - margen).coerceAtLeast(0f).toInt()
    val arriba = (limites.top - margen).coerceAtLeast(0f).toInt()
    val derecha = (limites.right + margen).coerceAtMost(ancho.toFloat()).toInt()
    val abajo = (limites.bottom + margen).coerceAtMost(alto.toFloat()).toInt()

    val anchoRecorte = derecha - izquierda
    val altoRecorte = abajo - arriba
    if (anchoRecorte <= 0 || altoRecorte <= 0) {
        completo.recycle()
        return null
    }

    val recortado = Bitmap.createBitmap(completo, izquierda, arriba, anchoRecorte, altoRecorte)
    if (recortado !== completo) completo.recycle()
    return recortado
}

private fun limiteHacia(limites: RectF, punto: Offset) {
    if (punto.x < limites.left) limites.left = punto.x
    if (punto.y < limites.top) limites.top = punto.y
    if (punto.x > limites.right) limites.right = punto.x
    if (punto.y > limites.bottom) limites.bottom = punto.y
}
