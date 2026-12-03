package com.duoc.notar_ia.utils

import java.util.Calendar
import java.util.TimeZone

/**
 * Estado de atención de una notaría.
 */
enum class EstadoHorario {
    ABIERTO,
    CERRADO,
    DESCONOCIDO
}

private val RANGO_HORARIO = Regex(
    pattern = """(\d{1,2}):(\d{2})\s*(?:-|–|a)\s*(\d{1,2}):(\d{2})""",
    option = RegexOption.IGNORE_CASE
)

private val ZONA_CHILE = TimeZone.getTimeZone("America/Santiago")

/**
 * Hora actual en la zona horaria de Chile.
 */
fun horaActualChile(): Calendar = Calendar.getInstance(ZONA_CHILE)

/**
 * Calcula si una notaría está abierta según su horario.
 *
 * Formato esperado: "Lun-Vie 09:00 - 16:00".
 * Mientras el horario no indique días, se asume lunes a viernes.
 */
fun estadoHorario(
    horario: String?,
    ahora: Calendar = horaActualChile()
): EstadoHorario {
    if (horario.isNullOrBlank()) return EstadoHorario.DESCONOCIDO

    val coincidencia = RANGO_HORARIO.find(horario) ?: return EstadoHorario.DESCONOCIDO
    val (horaApertura, minutoApertura, horaCierre, minutoCierre) = coincidencia.destructured

    val aperturaHoras = horaApertura.toIntOrNull() ?: return EstadoHorario.DESCONOCIDO
    val aperturaMinutos = minutoApertura.toIntOrNull() ?: return EstadoHorario.DESCONOCIDO
    val cierreHoras = horaCierre.toIntOrNull() ?: return EstadoHorario.DESCONOCIDO
    val cierreMinutos = minutoCierre.toIntOrNull() ?: return EstadoHorario.DESCONOCIDO

    val dia = ahora.get(Calendar.DAY_OF_WEEK)
    if (dia == Calendar.SATURDAY || dia == Calendar.SUNDAY) {
        return EstadoHorario.CERRADO
    }

    val minutoActual = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
    val apertura = aperturaHoras * 60 + aperturaMinutos
    val cierre = cierreHoras * 60 + cierreMinutos

    if (cierre <= apertura) return EstadoHorario.DESCONOCIDO

    return if (minutoActual in apertura until cierre) {
        EstadoHorario.ABIERTO
    } else {
        EstadoHorario.CERRADO
    }
}
