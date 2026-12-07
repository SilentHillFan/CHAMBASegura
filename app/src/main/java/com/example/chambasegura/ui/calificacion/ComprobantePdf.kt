package com.example.chambasegura.ui.calificacion

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.chambasegura.domain.model.Solicitud
import com.example.chambasegura.domain.model.Trabajador
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Genera el comprobante PDF del servicio terminado.
 *
 * En Android 10+ (API 29) se escribe en `MediaStore.Downloads`, que es la
 * forma correcta de publicar archivos sin pedir permiso de almacenamiento.
 * En versiones anteriores se guarda en el directorio privado de la app.
 *
 * Se usa `PdfDocument` de la plataforma (sin librerias externas): el documento
 * se dibuja celda por celda y se cierra en un bloque `use` para no dejar
 * manejadores abiertos si falla la escritura.
 */
object ComprobantePdf {

    private const val ANCHO = 595   // A4 a 72 dpi
    private const val ALTO = 842
    private const val MARGEN = 48

    data class ResultadoPdf(val ruta: String, val nombre: String)

    fun generar(context: Context, solicitud: Solicitud, trabajador: Trabajador?): Result<ResultadoPdf> {
        return try {
            val documento = PdfDocument()
            val pagina = documento.startPage(
                PdfDocument.PageInfo.Builder(ANCHO, ALTO, 1).create()
            )
            val lienzo = pagina.canvas

            val titulo = Paint().apply {
                color = Color.rgb(15, 118, 110)
                textSize = 22f
                isFakeBoldText = true
            }
            val subtitulo = Paint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 11f
            }
            val etiqueta = Paint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 10f
            }
            val valor = Paint().apply {
                color = Color.rgb(23, 28, 27)
                textSize = 12f
            }
            val linea = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 1f
            }

            var y = MARGEN.toFloat() + 20f

            lienzo.drawText("CHAMBASegura", MARGEN.toFloat(), y, titulo)
            y += 18f
            lienzo.drawText("Comprobante de servicio", MARGEN.toFloat(), y, subtitulo)
            y += 10f
            lienzo.drawLine(MARGEN.toFloat(), y, (ANCHO - MARGEN).toFloat(), y, linea)
            y += 34f

            val folio = "CS-%06d".format(solicitud.id)
            val emitido = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

            val filas = listOf(
                "Folio" to folio,
                "Fecha de emision" to emitido,
                "Cliente" to solicitud.clienteNombre,
                "Profesional" to (trabajador?.nombre ?: "—"),
                "Oficio" to solicitud.oficio,
                "Fecha del servicio" to "${solicitud.fecha} ${solicitud.hora}",
                "Direccion" to listOf(solicitud.direccion, solicitud.colonia)
                    .filter { it.isNotBlank() }.joinToString(", "),
                "Descripcion" to solicitud.descripcion,
                "Estado" to solicitud.estado.titulo,
                "Monto estimado" to "$${solicitud.montoEstimado} MXN"
            )

            for ((clave, dato) in filas) {
                lienzo.drawText(clave, MARGEN.toFloat(), y, etiqueta)
                val lineas = partirTexto(dato, valor, ANCHO - (MARGEN * 2))
                for (lineaTexto in lineas) {
                    y += 16f
                    lienzo.drawText(lineaTexto, MARGEN + 150f, y, valor)
                }
                y += 10f
            }

            y += 14f
            lienzo.drawLine(MARGEN.toFloat(), y, (ANCHO - MARGEN).toFloat(), y, linea)
            y += 24f
            lienzo.drawText(
                "Gracias por usar CHAMBASegura. Trabajando local, con vision global.",
                MARGEN.toFloat(), y, subtitulo
            )

            documento.finishPage(pagina)

            val nombre = "Comprobante_CHAMBASegura_${solicitud.id}.pdf"
            val ruta = guardar(context, documento, nombre)
            documento.close()

            if (ruta == null) Result.failure(
                IllegalStateException("No se pudo guardar el comprobante")
            ) else Result.success(ResultadoPdf(ruta, nombre))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Evita el desbordamiento de la columna de valores. */
    private fun partirTexto(texto: String, paint: Paint, anchoMax: Int): List<String> {
        if (paint.measureText(texto) <= anchoMax) return listOf(texto)
        val palabras = texto.split(" ")
        val lineas = mutableListOf<String>()
        val actual = StringBuilder()
        for (palabra in palabras) {
            val candidato = if (actual.isEmpty()) palabra else "$actual $palabra"
            if (paint.measureText(candidato) > anchoMax && actual.isNotEmpty()) {
                lineas += actual.toString()
                actual.clear()
                actual.append(palabra)
            } else {
                actual.clear()
                actual.append(candidato)
            }
        }
        if (actual.isNotEmpty()) lineas += actual.toString()
        return lineas
    }

    private fun guardar(context: Context, documento: PdfDocument, nombre: String): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val valores = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, nombre)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores
            ) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { salida ->
                documento.writeTo(salida)
            } ?: return null
            valores.clear()
            valores.put(MediaStore.Downloads.IS_PENDING, 0)
            context.contentResolver.update(uri, valores, null, null)
            uri.toString()
        } else {
            val carpeta = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: context.filesDir
            val archivo = File(carpeta, nombre)
            FileOutputStream(archivo).use { documento.writeTo(it) }
            archivo.absolutePath
        }
    }
}
