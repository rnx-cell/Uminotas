package com.example.uminotas

import android.content.Context
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

object PdfUtils {
    fun guardarComoPdf(context: Context, titulo: String, contenido: String): File? {
        val documento = PdfDocument()
        val paginaInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val pagina = documento.startPage(paginaInfo)

        val canvas = pagina.canvas
        val paint = android.graphics.Paint()
        paint.textSize = 12f

        val lineas = contenido.chunked(40)
        var y = 25
        lineas.forEach {
            canvas.drawText(it, 10f, y.toFloat(), paint)
            y += 20
        }

        documento.finishPage(pagina)

        val fileName = "$titulo.pdf"
        val file = File(context.filesDir, fileName)
        try {
            documento.writeTo(FileOutputStream(file))
            documento.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            documento.close()
            return null
        }
    }

    fun obtenerPdfs(context: Context): List<File> {
        return context.filesDir.listFiles()?.filter { it.extension == "pdf" } ?: emptyList()
    }

    fun generarPDF(context: Context, title: String, text: String) {

    }
}