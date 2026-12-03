package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.R
import com.duoc.notar_ia.ui.common.EstadoHorarioBadge
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.common.rememberHoraChile
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.estadoHorario
import com.duoc.notar_ia.utils.formatearUbicacion
import com.duoc.notar_ia.viewmodel.NotariasViewModel

@Composable
fun NotariasDisponiblesScreen(
    viewModel: NotariasViewModel,
    onSeleccionar: (Int) -> Unit = {},
    onVolver: () -> Unit = {}
) {
    var busqueda by remember { mutableStateOf("") }
    val estado by viewModel.uiState.collectAsState()
    val ahora = rememberHoraChile()

    Column(
        Modifier.fillMaxSize().background(FondoOscuro).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onVolver) {
                Text(
                    text = "‹ Volver",
                    color = Dorado,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text("NOTAR-IA", color = Dorado)
            Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(24.dp))


        Text("Notarías disponibles", color = Dorado, fontSize = 27.sp)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar por nombre o comuna") },
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val actual = estado) {
                is UiState.Loading -> PantallaCargando()

                is UiState.Error -> PantallaError(
                    mensaje = actual.mensaje,
                    onReintentar = viewModel::cargar
                )

                is UiState.Success -> {
                    val filtradas = actual.data.filter { notaria ->
                        notaria.nombre.contains(busqueda, ignoreCase = true) ||
                                notaria.comuna.contains(busqueda, ignoreCase = true) ||
                                notaria.direccion.contains(busqueda, ignoreCase = true)
                    }

                    if (filtradas.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (actual.data.isEmpty()) {
                                    "No hay notarías registradas."
                                } else {
                                    "No se encontraron notarías con ese criterio."
                                },
                                color = TextoClaro
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            filtradas.forEach { notaria ->
                                Card(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clickable { onSeleccionar(notaria.id) },
                                    colors = CardDefaults.cardColors(containerColor = GrisMedio)
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Image(
                                                painter = painterResource(R.drawable.logo_notar_ia),
                                                contentDescription = "Logo de Notar-IA",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    notaria.nombre,
                                                    color = TextoClaro,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    formatearUbicacion(
                                                        notaria.direccion,
                                                        notaria.comuna
                                                    ),
                                                    color = TextoClaro,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(12.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Horario: ${notaria.horario ?: "No informado"}",
                                                color = TextoClaro,
                                                fontSize = 12.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            EstadoHorarioBadge(
                                                estadoHorario(notaria.horario, ahora)
                                            )
                                        }

                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "Consultar información →",
                                            color = Dorado,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "Consulta la dirección y los horarios antes de acudir.",
            color = TextoClaro,
            fontSize = 11.sp
        )
    }
}
