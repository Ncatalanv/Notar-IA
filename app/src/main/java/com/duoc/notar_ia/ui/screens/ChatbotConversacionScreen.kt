package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.remote.dto.MensajeChatbotDto
import com.duoc.notar_ia.ui.common.PantallaCargando
import com.duoc.notar_ia.ui.common.PantallaError
import com.duoc.notar_ia.ui.common.UiState
import com.duoc.notar_ia.ui.theme.*
import com.duoc.notar_ia.viewmodel.ChatbotViewModel

@Composable
fun ChatbotConversacionScreen(
    viewModel: ChatbotViewModel,
    onVolver: () -> Unit = {}
) {
    var mensaje by remember { mutableStateOf("") }
    val estado by viewModel.uiState.collectAsState()
    val enviando by viewModel.enviando.collectAsState()
    val errorEnvio by viewModel.errorEnvio.collectAsState()
    val scrollState = rememberScrollState()

    val mensajes = when (val actual = estado) {
        is UiState.Success -> actual.data
        else -> emptyList<MensajeChatbotDto>()
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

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
        Text("Asistente virtual", color = Dorado, fontSize = 27.sp)
        Text("Puedes describir tu necesidad.", color = TextoClaro)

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
                                "Todavía no hay mensajes. Escribe el primero.",
                                color = TextoClaro
                            )
                        }
                    } else {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(vertical = 16.dp)
                        ) {
                            actual.data.forEach { item ->
                                MensajeBurbuja(item)
                            }
                        }
                    }
                }
            }
        }

        errorEnvio?.let { error ->
            Text(
                text = error,
                color = Color(0xFFE57373),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        OutlinedTextField(
            value = mensaje,
            onValueChange = { mensaje = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Escribe tu mensaje...") },
            enabled = !enviando
        )

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val texto = mensaje.trim()
                if (texto.isNotEmpty() && !enviando) {
                    viewModel.enviar(texto)
                    mensaje = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = mensaje.isNotBlank() && !enviando,
            colors = ButtonDefaults.buttonColors(containerColor = Dorado)
        ) {
            Text(if (enviando) "Enviando..." else "Enviar", color = FondoOscuro)
        }
    }
}

@Composable
private fun MensajeBurbuja(mensaje: MensajeChatbotDto) {
    val esUsuario = mensaje.autor.equals("usuario", ignoreCase = true) ||
            mensaje.autor.equals("user", ignoreCase = true) ||
            mensaje.autor.equals("tú", ignoreCase = true)

    Card(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (esUsuario) Color(0xFF393124) else GrisMedio
        )
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                if (esUsuario) "Tú" else mensaje.autor.replaceFirstChar { it.uppercase() },
                color = Dorado,
                fontSize = 12.sp
            )
            Text(mensaje.texto, color = TextoClaro)
        }
    }
}
