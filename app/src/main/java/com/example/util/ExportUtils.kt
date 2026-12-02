package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader

object ExportUtils {

    fun writePdfReport(
        context: Context,
        uri: Uri,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<Unit> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val lineHeight = 20f
        val maxRowsPerPage = 28

        val titlePaint = Paint().apply {
            color = Color.rgb(183, 28, 28)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(87, 83, 78)
            textSize = 10.5f
        }
        val headerBgPaint = Paint().apply {
            color = Color.rgb(183, 28, 28)
        }
        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint().apply {
            color = Color.rgb(28, 25, 23)
            textSize = 9f
        }
        val zebraPaint = Paint().apply {
            color = Color.rgb(251, 246, 238)
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(214, 204, 190)
            strokeWidth = 1f
        }

        val chunks = if (rows.isEmpty()) listOf(emptyList()) else rows.chunked(maxRowsPerPage)
        val colCount = headers.size.coerceAtLeast(1)
        val usableWidth = pageWidth - margin * 2
        val colWidth = usableWidth / colCount

        chunks.forEachIndexed { pageIndex, pageRows ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawText("Baristama • SDN Kencana Indah 02", margin, 40f, subtitlePaint)
            canvas.drawText(title, margin, 62f, titlePaint)
            canvas.drawText(subtitle, margin, 78f, subtitlePaint)
            canvas.drawLine(margin, 88f, pageWidth - margin, 88f, dividerPaint)

            var y = 104f
            canvas.drawRect(margin, y, pageWidth - margin, y + 22f, headerBgPaint)
            headers.forEachIndexed { colIdx, header ->
                val text = header.take(18)
                canvas.drawText(text, margin + colIdx * colWidth + 4f, y + 15f, headerTextPaint)
            }
            y += 24f

            pageRows.forEachIndexed { rIdx, row ->
                if (rIdx % 2 == 1) {
                    canvas.drawRect(margin, y, pageWidth - margin, y + lineHeight, zebraPaint)
                }
                row.forEachIndexed { colIdx, value ->
                    val clipped = value.replace("\n", " ").take(22)
                    canvas.drawText(clipped, margin + colIdx * colWidth + 4f, y + 14f, cellPaint)
                }
                canvas.drawLine(margin, y + lineHeight, pageWidth - margin, y + lineHeight, dividerPaint)
                y += lineHeight
            }

            canvas.drawText(
                "Gudep 22.119-22.120 • Kwarran Rancaekek • Halaman ${pageIndex + 1}/${chunks.size}",
                margin,
                pageHeight - 24f,
                subtitlePaint
            )
            pdf.finishPage(page)
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            pdf.writeTo(out)
        } ?: error("Tidak dapat membuka berkas tujuan PDF")
        pdf.close()
    }

    fun writeCsvReport(
        context: Context,
        uri: Uri,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
            // UTF-8 BOM so Microsoft Excel renders Indonesian characters cleanly
            writer.write("\uFEFF")
            writer.write(headers.joinToString(",") { escapeCsv(it) })
            writer.newLine()
            rows.forEach { row ->
                writer.write(row.joinToString(",") { escapeCsv(it) })
                writer.newLine()
            }
        } ?: error("Tidak dapat menulis berkas CSV/Excel")
    }

    fun readCsvMembers(context: Context, uri: Uri): Result<List<List<String>>> = runCatching {
        val result = mutableListOf<List<String>>()
        context.contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                lines.drop(1).forEach { rawLine ->
                    val line = rawLine.trim()
                    if (line.isNotEmpty()) {
                        result += parseCsvLine(line)
                    }
                }
            }
        } ?: error("Tidak dapat membaca berkas CSV/Excel")
        result
    }

    fun writeTextFile(context: Context, uri: Uri, content: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
            writer.write(content)
        } ?: error("Tidak dapat menulis berkas cadangan")
    }

    fun readTextFile(context: Context, uri: Uri): Result<String> = runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
            reader.readText()
        } ?: error("Tidak dapat membaca berkas cadangan")
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    private fun parseCsvLine(line: String): List<String> {
        val cells = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    cells += sb.toString().trim()
                    sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        cells += sb.toString().trim()
        return cells
    }
}
