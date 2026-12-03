package com.duoc.notar_ia.utils

/**
 * Trámite disponible en el catálogo de la app.
 *
 * El nombre, la categoría y el precio se usan para crear el trámite en Xano.
 */
data class TramiteCatalogo(
    val nombre: String,
    val categoria: String,
    val precio: Double
)

/**
 * Catálogo local de trámites usados por el inicio y el asistente.
 */
object CatalogoTramites {

    val todos = listOf(
        TramiteCatalogo("Firma de Contrato", "Contrato", 8_000.0),
        TramiteCatalogo("Declaración Jurada", "Declaracion", 8_000.0),
        TramiteCatalogo("Poder Especial", "Poderes", 8_000.0),
        TramiteCatalogo("Firma Electrónica", "Firma Electronica", 8_000.0),
        TramiteCatalogo("Autorización de viaje", "Poderes", 8_000.0)
    )

    fun buscar(nombre: String): TramiteCatalogo? =
        todos.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }
}
