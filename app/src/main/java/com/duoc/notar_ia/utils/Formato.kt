package com.duoc.notar_ia.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatea un monto como moneda chilena. Ejemplo: 8000.0 -> $8.000
 */
fun formatearPrecio(precio: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(precio)
