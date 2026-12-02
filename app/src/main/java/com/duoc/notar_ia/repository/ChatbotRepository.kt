package com.duoc.notar_ia.repository

import com.duoc.notar_ia.remote.ApiService
import com.duoc.notar_ia.remote.dto.MensajeChatbotDto
import com.duoc.notar_ia.remote.dto.requests.EnviarMensajeRequest

class ChatbotRepository(
    private val api: ApiService
) {
    suspend fun listarMensajes(): Result<List<MensajeChatbotDto>> =
        apiCall { api.listarMensajes() }

    suspend fun enviarMensaje(texto: String): Result<List<MensajeChatbotDto>> =
        apiCall { api.enviarMensaje(EnviarMensajeRequest(texto)) }
}
