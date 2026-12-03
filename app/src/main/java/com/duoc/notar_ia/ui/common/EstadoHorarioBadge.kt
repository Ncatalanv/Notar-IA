package com.duoc.notar_ia.ui.common

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.utils.EstadoHorario
import com.duoc.notar_ia.utils.horaActualChile
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Hora de Chile que se actualiza cada minuto mientras la pantalla está visible.
 */
@Composable
fun rememberHoraChile(): Calendar {
    var ahora by remember { mutableStateOf(horaActualChile()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            ahora = horaActualChile()
        }
    }

    return ahora
}

/**
 * Etiqueta visual para el estado de atención de una notaría.
 */
@Composable
fun EstadoHorarioBadge(estado: EstadoHorario) {
    val (texto, color) = when (estado) {
        EstadoHorario.ABIERTO -> "Abierto" to Color(0xFF2E7D32)
        EstadoHorario.CERRADO -> "Cerrado" to Color(0xFFC62828)
        EstadoHorario.DESCONOCIDO -> return
    }

    Surface(
        color = color,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
