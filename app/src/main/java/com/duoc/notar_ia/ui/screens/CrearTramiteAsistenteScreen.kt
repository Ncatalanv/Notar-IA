package com.duoc.notar_ia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.notar_ia.ui.theme.*

@Composable
fun CrearTramiteAsistenteScreen(
    onContinuar: (String) -> Unit = {},
    onVolver: () -> Unit = {}
) {
    var consulta by remember { mutableStateOf("") }
    var mostrarOpciones by remember { mutableStateOf(false) }

    val sugerencias = when {
        consulta.contains("viaje", ignoreCase = true) ->
            listOf("Autorización de viaje", "Poder Especial")

        consulta.contains("poder", ignoreCase = true) ->
            listOf("Poder Especial")

        consulta.contains("contrato", ignoreCase = true) ->
            listOf("Firma de Contrato")

        consulta.contains("declar", ignoreCase = true) ->
            listOf("Declaración Jurada")

        consulta.contains("firma", ignoreCase = true) ->
            listOf("Firma Electrónica", "Firma de Contrato")

        else -> listOf(
            "Declaración Jurada",
            "Poder Especial",
            "Autorización de viaje",
            "Firma de Contrato"
        )
    }

    Column(
        Modifier.fillMaxSize().background(FondoOscuro).padding(20.dp)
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

            Text("NOTAR-IA", color = Dorado, fontSize = 14.sp)
            Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text("Crear trámite con asistente", color = Dorado, fontSize = 27.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            "¿No sabes qué trámite necesitas? Describe tu caso y te sugeriremos una opción.",
            color = TextoClaro
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Si ya sabes cuál necesitas, elígelo directamente en el inicio.",
            color = TextoClaro,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = consulta,
            onValueChange = { consulta = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ej.: autorizar un viaje") },
            minLines = 3
        )

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { mostrarOpciones = consulta.isNotBlank() },
            colors = ButtonDefaults.buttonColors(containerColor = Dorado)
        ) {
            Text("Buscar trámite", color = FondoOscuro)
        }

        if (mostrarOpciones) {
            Spacer(Modifier.height(20.dp))
            Text("Trámites sugeridos", color = Dorado, fontSize = 19.sp)

            sugerencias.forEach { tramite ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clickable { onContinuar(tramite) },
                    colors = CardDefaults.cardColors(containerColor = GrisMedio)
                ) {
                    Text(
                        tramite,
                        Modifier.padding(18.dp),
                        color = TextoClaro
                    )
                }
            }
        }
    }
}
