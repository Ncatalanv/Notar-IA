package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.utils.formatearPrecio
import com.duoc.notar_ia.viewmodel.MisTramitesViewModel

@Composable
fun MisTramitesScreen(
    viewModel: MisTramitesViewModel,
    onAbrir: (Int) -> Unit = {},
    onVolver: () -> Unit = {}
) {
    var filtro by remember { mutableStateOf("Todos") }
    val estado by viewModel.uiState.collectAsState()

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
                        val estados = listOf("Todos") + actual.data.map { it.estado }.distinct()
                        val filtrados = actual.data.filter {
                            filtro == "Todos" || it.estado == filtro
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
                                        "No hay trámites con estado \"$filtro\".",
                                        color = TextoClaro,
                                        modifier = Modifier.padding(vertical = 20.dp)
                                    )
                                } else {
                                    filtrados.forEach { tramite ->
                                        Card(
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp)
                                                .clickable { onAbrir(tramite.id) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = GrisMedio
                                            )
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
                                                Spacer(Modifier.height(6.dp))
                                                Text(
                                                    "Ver detalle →",
                                                    color = TextoClaro,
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
            }
        }
    }
}
