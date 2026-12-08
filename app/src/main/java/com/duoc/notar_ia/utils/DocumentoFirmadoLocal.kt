package com.duoc.notar_ia.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileOutputStream

/**
 * Guarda en el dispositivo el documento cargado y la firma de demostración.
 *
 * La firma no se envía a Xano: vive solo en el almacenamiento interno de la app
 * y se asocia al trámite por su ID.
 */
object DocumentoFirmadoLocal {

    private const val DIR_DOCUMENTOS = "documentos"
    private const val DIR_FIRMAS = "firmas"
    private const val MAX_DIMENSION_PREVIEW = 1400
    private const val MAX_DIMENSION_MINIATURA = 400

    private val extensionesImagen = setOf("jpg", "jpeg", "png", "webp")

    /**
     * Copia el archivo elegido desde el selector del sistema al almacenamiento
     * interno. Devuelve el archivo copiado o `null` si no se pudo leer.
     */
    fun copiarDocumento(
        context: Context,
        uri: Uri,
        tramiteId: Int,
        nombreArchivo: String
    ): File? = runCatching {
        val directorio = directorio(context, DIR_DOCUMENTOS)
        eliminarDocumento(context, tramiteId)

        val extension = nombreArchivo
            .substringAfterLast('.', "bin")
            .lowercase()
            .take(8)
            .ifBlank { "bin" }
        val destino = File(directorio, "tramite_${tramiteId}_documento.$extension")

        context.contentResolver.openInputStream(uri)?.use { entrada ->
            destino.outputStream().use { salida -> entrada.copyTo(salida) }
        } ?: return null

        destino
    }.getOrNull()

    fun rutaDocumento(context: Context, tramiteId: Int): File? =
        directorio(context, DIR_DOCUMENTOS)
            .listFiles()
            ?.firstOrNull { it.name.startsWith("tramite_${tramiteId}_documento.") }

    fun eliminarDocumento(context: Context, tramiteId: Int) {
        rutaDocumento(context, tramiteId)?.delete()
        eliminarFirma(context, tramiteId)
    }

    /**
     * Devuelve la primera página del PDF o la imagen completa, escalada para
     * no consumir demasiada memoria. Los formatos no soportados devuelven `null`.
     */
    fun cargarDocumentoPreview(context: Context, tramiteId: Int): Bitmap? {
        val archivo = rutaDocumento(context, tramiteId) ?: return null
        return runCatching {
            when (archivo.extension.lowercase()) {
                "pdf" -> renderizarPrimeraPagina(archivo, MAX_DIMENSION_PREVIEW)
                in extensionesImagen -> decodificar(archivo, MAX_DIMENSION_PREVIEW)
                else -> null
            }
        }.getOrNull()
    }

    /**
     * Guarda la firma sola (para la miniatura) y el documento con la firma
     * superpuesta. Devuelve el archivo compuesto.
     */
    fun guardarFirma(
        context: Context,
        tramiteId: Int,
        documento: Bitmap?,
        firma: Bitmap
    ): File? = runCatching {
        val firmaSobreBlanco = Bitmap.createBitmap(firma.width, firma.height, Bitmap.Config.ARGB_8888)
        Canvas(firmaSobreBlanco).apply {
            drawColor(Color.WHITE)
            drawBitmap(firma, 0f, 0f, null)
        }

        FileOutputStream(rutaFirmaSolo(context, tramiteId)).use { salida ->
            firmaSobreBlanco.compress(Bitmap.CompressFormat.PNG, 100, salida)
        }

        val base = documento ?: crearPlaceholderDocumento()
        val compuesto = Bitmap.createBitmap(base.width, base.height, Bitmap.Config.ARGB_8888)
        Canvas(compuesto).apply {
            drawBitmap(base, 0f, 0f, null)

            val anchoFirma = (base.width * 0.38f).toInt().coerceAtLeast(140)
            val altoFirma = (
                firma.height * (anchoFirma / firma.width.toFloat())
                ).toInt().coerceAtLeast(50)
            val margen = (base.width * 0.05f).toInt().coerceAtLeast(20)

            val destino = Rect(
                base.width - margen - anchoFirma,
                base.height - margen - altoFirma,
                base.width - margen,
                base.height - margen
            )
            drawBitmap(firma, null, destino, null)
        }

        val archivoCompuesto = rutaDocumentoFirmado(context, tramiteId)
        FileOutputStream(archivoCompuesto).use { salida ->
            compuesto.compress(Bitmap.CompressFormat.PNG, 100, salida)
        }

        firmaSobreBlanco.recycle()
        compuesto.recycle()
        if (documento == null) base.recycle()
        archivoCompuesto
    }.getOrNull()

    /** Firma sola sobre fondo blanco, pensada para miniaturas. */
    fun cargarMiniaturaFirma(context: Context, tramiteId: Int): Bitmap? {
        val archivo = rutaFirmaSolo(context, tramiteId)
        if (!archivo.exists()) return null
        return runCatching { decodificar(archivo, MAX_DIMENSION_MINIATURA) }.getOrNull()
    }

    /** Documento completo con la firma superpuesta. */
    fun cargarDocumentoFirmado(context: Context, tramiteId: Int): Bitmap? {
        val archivo = rutaDocumentoFirmado(context, tramiteId)
        if (!archivo.exists()) return null
        return runCatching { decodificar(archivo, MAX_DIMENSION_PREVIEW) }.getOrNull()
    }

    fun existeFirma(context: Context, tramiteId: Int): Boolean =
        rutaDocumentoFirmado(context, tramiteId).exists()

    private fun directorio(context: Context, nombre: String): File =
        File(context.filesDir, nombre).apply { mkdirs() }

    private fun rutaFirmaSolo(context: Context, tramiteId: Int): File =
        File(directorio(context, DIR_FIRMAS), "tramite_${tramiteId}_firma.png")

    private fun rutaDocumentoFirmado(context: Context, tramiteId: Int): File =
        File(directorio(context, DIR_FIRMAS), "tramite_${tramiteId}_firmado.png")

    private fun eliminarFirma(context: Context, tramiteId: Int) {
        rutaFirmaSolo(context, tramiteId).delete()
        rutaDocumentoFirmado(context, tramiteId).delete()
    }

    private fun crearPlaceholderDocumento(): Bitmap {
        val bitmap = Bitmap.createBitmap(1000, 1400, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 36f
            }
            drawText("Documento sin vista previa", 70f, 110f, paint)
            paint.textSize = 24f
            drawText("La firma se guardó en este dispositivo.", 70f, 160f, paint)
        }
        return bitmap
    }

    private fun decodificar(archivo: File, maxDimension: Int): Bitmap? {
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(archivo.absolutePath, medidas)

        var escala = 1
        while (
            medidas.outWidth / escala > maxDimension ||
            medidas.outHeight / escala > maxDimension
        ) {
            escala *= 2
        }

        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        return BitmapFactory.decodeFile(archivo.absolutePath, opciones)
    }

    private fun renderizarPrimeraPagina(archivo: File, maxDimension: Int): Bitmap? {
        ParcelFileDescriptor.open(archivo, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                if (renderer.pageCount == 0) return null

                renderer.openPage(0).use { pagina ->
                    val escala = maxDimension.toFloat() / maxOf(pagina.width, pagina.height)
                    val ancho = (pagina.width * escala).toInt().coerceAtLeast(1)
                    val alto = (pagina.height * escala).toInt().coerceAtLeast(1)

                    val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
                    Canvas(bitmap).drawColor(Color.WHITE)
                    pagina.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    return bitmap
                }
            }
        }
    }
}
