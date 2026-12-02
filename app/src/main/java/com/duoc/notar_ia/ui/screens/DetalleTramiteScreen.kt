package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.remote.dto.TramiteDto
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.formatearPrecio
import com.duoc.notar_ia.viewmodel.DetalleTramiteViewModel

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
                    tramite = actual.data,
                    onVolver = onVolver
                )
            }
        }
    }
}

@Composable
private fun DetalleTramiteContenido(
    tramite: TramiteDto,
    onVolver: () -> Unit
) {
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
                Text(tramite.createdAt, color = TextoClaro)

                Spacer(Modifier.height(12.dp))
                Text("Última actualización", color = Dorado)
                Text(tramite.updatedAt, color = TextoClaro)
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
