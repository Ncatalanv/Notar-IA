package com.duoc.notar_ia.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatea un monto como moneda chilena. Ejemplo: 8000.0 -> $8.000
 */
fun formatearPrecio(precio: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(precio)

/**
 * Une dirección y comuna evitando repetir el mismo texto.
 * Ejemplo: "Santiago" + "Santiago" -> "Santiago".
 */
fun formatearUbicacion(direccion: String, comuna: String): String {
    val dir = direccion.trim()
    val com = comuna.trim()

    return when {
        dir.isBlank() && com.isBlank() -> "Ubicación no informada"
        dir.isBlank() -> com
        com.isBlank() -> dir
        dir.equals(com, ignoreCase = true) -> com
        else -> "$dir, $com"
    }
}
