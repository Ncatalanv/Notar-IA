package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.R
import com.duoc.notar_ia.remote.dto.NotariaDto
import com.duoc.notar_ia.ui.common.EstadoHorarioBadge
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.rememberHoraChile
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.estadoHorario
import com.duoc.notar_ia.utils.formatearUbicacion
import com.duoc.notar_ia.viewmodel.DetalleNotariaViewModel

@Composable
fun DetalleNotariaScreen(
    viewModel: DetalleNotariaViewModel,
    onSeleccionar: () -> Unit = {},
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

                is UiState.Success -> DetalleNotariaContenido(
                    notaria = actual.data,
                    onSeleccionar = onSeleccionar,
                    onVolver = onVolver
                )
            }
        }
    }
}

@Composable
private fun DetalleNotariaContenido(
    notaria: NotariaDto,
    onSeleccionar: () -> Unit,
    onVolver: () -> Unit
) {
    val ahora = rememberHoraChile()
    val ubicacion = formatearUbicacion(notaria.direccion, notaria.comuna)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.logo_notar_ia),
                contentDescription = "Logo de Notar-IA",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notaria.nombre,
                        color = Dorado,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    EstadoHorarioBadge(estadoHorario(notaria.horario, ahora))
                }

                Spacer(Modifier.height(4.dp))
                Text(ubicacion, color = TextoClaro, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GrisMedio)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Ubicación", color = Dorado)
                Text(ubicacion, color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Horario", color = Dorado)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notaria.horario ?: "No informado",
                        color = TextoClaro,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    EstadoHorarioBadge(estadoHorario(notaria.horario, ahora))
                }

                Spacer(Modifier.height(12.dp))
                Text("Contacto", color = Dorado)
                Text(notaria.contacto ?: "No informado", color = TextoClaro)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Confirma la dirección y los horarios con la notaría antes de acudir.",
            color = TextoClaro,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onSeleccionar,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Dorado)
        ) {
            Text("Seleccionar notaría", color = FondoOscuro)
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Dorado)
        ) {
            Text("Volver al listado")
        }
    }
}
