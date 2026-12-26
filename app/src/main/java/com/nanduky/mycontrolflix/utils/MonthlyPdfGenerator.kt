package com.nanduky.mycontrolflix.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.graphics.toColorInt
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad
import com.nanduky.mycontrolflix.ui.model.EnumCabeceraTabla
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import java.io.File
import java.io.FileOutputStream
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MonthlyPdfGenerator.kt
 * Fecha de creación: 01/12/2026 a las 2022
 * Fecha de revisión: 19/12/2026
 *
 * Genera el informe PDF mensual en formato A4 apaisado
 * con cabeceras azules y fondo blanco,
 * guardándolo en
 * Documentos/TransFlix/<anio>/<MM mes YYYY>.pdf.
 */

data class PdfGenerationResult(
    val uri: Uri,
    val anio: Int,
    val fileName: String,
)

object MonthlyPdfGenerator {
    private const val PAGE_WIDTH_A4_LANDSCAPE = 842
    private const val PAGE_HEIGHT_A4_LANDSCAPE = 595
    private const val MARGIN_HORIZONTAL = 24f
    private const val MARGIN_TOP = 32f
    private const val HEADER_BLUE_HEX = "#1565C0"
    private const val DISABLED_TEXT_HEX = "#BDBDBD"
    private const val DISABLED_WEEKEND_TEXT_HEX = "#EF9A9A"
    private const val BORDER_GRAY_HEX = "#607D8B"
    private const val EXCESO_MINUTOS_MENSUALES = 160 * 60

    fun buildPdfFileName(
        anio: Int,
        mes: Int,
    ): String {
        val localeEs = Locale.forLanguageTag("es-ES")
        val mesNombre =
            Month
                .of(mes)
                .getDisplayName(TextStyle.FULL, localeEs)
                .lowercase(localeEs)
        return String.format(Locale.ROOT, "%02d %s %d.pdf", mes, mesNombre, anio)
    }

    fun pdfAlreadyExists(
        context: Context,
        anio: Int,
        mes: Int,
    ): Boolean {
        val fileName = buildPdfFileName(anio, mes)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection =
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf(fileName, "%TransFlix/$anio%")
            context.contentResolver
                .query(
                    MediaStore.Files.getContentUri("external"),
                    projection,
                    selection,
                    selectionArgs,
                    null,
                )?.use { cursor -> cursor.count > 0 } ?: false
        } else {
            @Suppress("DEPRECATION")
            val file =
                File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    "TransFlix/$anio/$fileName",
                )
            file.exists()
        }
    }

    fun generateMonthlyPdf(
        context: Context,
        anio: Int,
        mes: Int,
        state: DocumentState,
    ): PdfGenerationResult? {
        if (state.dias.isEmpty()) return null

        val localeEs = Locale.forLanguageTag("es-ES")
        val mesNombre =
            Month
                .of(mes)
                .getDisplayName(TextStyle.FULL, localeEs)
                .lowercase(localeEs)
        val mesCapitalizado = mesNombre.replaceFirstChar { it.titlecase(localeEs) }
        val baseName = String.format(Locale.ROOT, "%02d %s %d", mes, mesNombre, anio)
        val fileName = "$baseName.pdf"
        val tituloDocumento = "$mesCapitalizado $anio"

        val pdfDocument = PdfDocument()
        val pageInfo =
            PdfDocument.PageInfo
                .Builder(PAGE_WIDTH_A4_LANDSCAPE, PAGE_HEIGHT_A4_LANDSCAPE, 1)
                .create()
        val page = pdfDocument.startPage(pageInfo)

        drawPdfTable(
            context = context,
            canvas = page.canvas,
            title = tituloDocumento,
            state = state,
        )

        pdfDocument.finishPage(page)

        return try {
            val savedUri = savePdfToDocumentsTransFlix(context, pdfDocument, anio, fileName)
            pdfDocument.close()
            savedUri?.let { PdfGenerationResult(uri = it, anio = anio, fileName = fileName) }
        } catch (_: Exception) {
            pdfDocument.close()
            null
        }
    }

    private fun drawPdfTable(
        context: Context,
        canvas: Canvas,
        title: String,
        state: DocumentState,
    ) {
        canvas.drawColor(Color.WHITE)

        val anchosColumnas =
            listOf(
                64f, // Fecha
                62f, // Día
                46f, // Inicio
                46f, // Final
                44f, // Total hora
                8f, // Espacio
                34f, // ADR
                8f, // Espacio
                62f, // Desayuno
                56f, // Comida
                52f, // Cena
                56f, // Dormir
                62f, // Total dieta
                8f, // Espacio
                58f, // Extras
            )

        val totalTableWidth = anchosColumnas.sum()
        val startX = ((PAGE_WIDTH_A4_LANDSCAPE - totalTableWidth) / 2f).coerceAtLeast(MARGIN_HORIZONTAL)
        val endX = startX + totalTableWidth

        val titlePaint =
            Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
        canvas.drawText(title, startX, MARGIN_TOP, titlePaint)

        if (state.userName.isNotBlank()) {
            val driverPaint =
                Paint().apply {
                    isAntiAlias = true
                    color = Color.BLACK
                    textSize = 13f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
            val driverText = context.getString(R.string.driver_label, state.userName)
            canvas.drawText(driverText, endX, MARGIN_TOP, driverPaint)
        }

        val startY = MARGIN_TOP + 14f

        val diasVacacionesLaborables =
            state.dias.count { dia ->
                val esFinde = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
                dia.tipoActividad == EnumTipoActividad.VACACIONES && !esFinde
            }
        val baseMinutosMensuales =
            (EXCESO_MINUTOS_MENSUALES - (diasVacacionesLaborables * 7 * 60)).coerceAtLeast(0)
        val excesoMinutos = (state.totales.totalHoras - baseMinutosMensuales).coerceAtLeast(0L)
        val mostrarFilaTramos = state.totales.totalHoras > baseMinutosMensuales
        val totalFilas = state.dias.size + 2 + if (mostrarFilaTramos) 1 else 0
        val availableHeight = PAGE_HEIGHT_A4_LANDSCAPE - startY - 20f
        val rowHeight = (availableHeight / totalFilas).coerceIn(12f, 16f)
        val fontSize = (rowHeight * 0.56f).coerceIn(7.5f, 9.5f)

        val bgPaint = Paint().apply { style = Paint.Style.FILL }
        val borderPaint =
            Paint().apply {
                style = Paint.Style.STROKE
                color = BORDER_GRAY_HEX.toColorInt()
                strokeWidth = 0.8f
            }
        val textPaint =
            Paint().apply {
                isAntiAlias = true
                textSize = fontSize
                textAlign = Paint.Align.CENTER
            }

        val cabeceras =
            listOf(
                context.getString(EnumCabeceraTabla.FECHA.stringResId),
                context.getString(EnumCabeceraTabla.DIA.stringResId),
                context.getString(EnumCabeceraTabla.HORA_INICIO.stringResId),
                context.getString(EnumCabeceraTabla.HORA_FINAL.stringResId),
                context.getString(EnumCabeceraTabla.TOTAL.stringResId),
                "",
                context.getString(EnumCabeceraTabla.ADR.stringResId),
                "",
                context.getString(EnumCabeceraTabla.DESAYUNO.stringResId),
                context.getString(EnumCabeceraTabla.COMIDA.stringResId),
                context.getString(EnumCabeceraTabla.CENA.stringResId),
                context.getString(EnumCabeceraTabla.DORMIR.stringResId),
                context.getString(EnumCabeceraTabla.TOTAL.stringResId),
                "",
                context.getString(EnumCabeceraTabla.EXTRAS.stringResId),
            )

        val textoTotales = context.getString(R.string.document_screen_totals)
        val textoSi = context.getString(R.string.document_screen_yes)
        val textoNo = context.getString(R.string.document_screen_no)
        val textoFinde = context.getString(R.string.document_screen_weekend)
        val textoVacaciones = context.getString(R.string.enum_others_activity_vacaciones)
        val textoBaja = context.getString(R.string.document_screen_baja_medica)
        val textoFestivo = context.getString(R.string.enum_others_activity_festivo)
        val textoHoraDefecto = context.getString(R.string.document_screen_default_time)

        val headerBlue = HEADER_BLUE_HEX.toColorInt()

        // 1. Cabecera azul con texto blanco
        drawRowPdf(
            canvas = canvas,
            y = startY,
            startX = startX,
            anchos = anchosColumnas,
            rowHeight = rowHeight,
            textos = cabeceras,
            bgColor = headerBlue,
            textColor = Color.WHITE,
            isBold = true,
            bgPaint = bgPaint,
            borderPaint = borderPaint,
            textPaint = textPaint,
        )

        // 2. Filas de cada día del mes
        state.dias.forEachIndexed { index, dia ->
            val yRow = startY + (index + 1) * rowHeight
            val esFinde = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
            val esVacaciones = dia.tipoActividad == EnumTipoActividad.VACACIONES
            val esBaja = dia.tipoActividad == EnumTipoActividad.BAJA
            val esFestivo = dia.tipoActividad == EnumTipoActividad.FESTIVO
            val esRelleno = dia.totalMinutos == 0 && !esVacaciones && !esBaja && !esFestivo

            val textosDia =
                listOf(
                    dia.fecha,
                    dia.diaSemana,
                    if (esRelleno) textoHoraDefecto else dia.horaInicio,
                    if (esRelleno) textoHoraDefecto else dia.horaFinal,
                    formatTotalMinutes(dia.totalMinutos.toLong()),
                    "",
                    if (dia.esAdr) textoSi else textoNo,
                    "",
                    dia.desayuno.dosDecimales(),
                    dia.comida.dosDecimales(),
                    dia.cena.dosDecimales(),
                    dia.dormir.dosDecimales(),
                    dia.totalDietas.dosDecimales(),
                    "",
                    dia.extras.dosDecimales(),
                )

            val rowTextColor =
                when {
                    esFinde && !esRelleno -> Color.rgb(183, 28, 28)
                    esFinde && esRelleno -> DISABLED_WEEKEND_TEXT_HEX.toColorInt()
                    esRelleno -> DISABLED_TEXT_HEX.toColorInt()
                    else -> Color.BLACK
                }

            drawDayRowPdf(
                canvas = canvas,
                y = yRow,
                startX = startX,
                anchos = anchosColumnas,
                rowHeight = rowHeight,
                dia = dia,
                textos = textosDia,
                textColor = rowTextColor,
                textoFinde = textoFinde,
                textoVacaciones = textoVacaciones,
                textoBaja = textoBaja,
                textoFestivo = textoFestivo,
                bgPaint = bgPaint,
                borderPaint = borderPaint,
                textPaint = textPaint,
            )
        }

        // 3. Fila de Totales en azul claro con texto azul marino
        val yTotales = startY + (state.dias.size + 1) * rowHeight + 4f
        val textosTotales =
            listOf(
                "",
                "",
                "",
                textoTotales,
                formatTotalMinutes(state.totales.totalHoras),
                "",
                state.totales.totalDiasAdr.toString(),
                "",
                state.totales.totalDesayuno.dosDecimales(),
                state.totales.totalComida.dosDecimales(),
                state.totales.totalCena.dosDecimales(),
                state.totales.totalDormir.dosDecimales(),
                state.totales.totalDietas.dosDecimales(),
                "",
                state.totales.totalExtras.dosDecimales(),
            )
        drawRowPdf(
            canvas = canvas,
            y = yTotales,
            startX = startX,
            anchos = anchosColumnas,
            rowHeight = rowHeight,
            textos = textosTotales,
            bgColor = Color.WHITE,
            textColor = headerBlue,
            isBold = true,
            bgPaint = bgPaint,
            borderPaint = borderPaint,
            textPaint = textPaint,
            skipEmptyLeadingCells = 3,
        )
// 4. Fila de Tramos Extra (+160 h) si aplica
        if (mostrarFilaTramos) {
            val horasTramo = excesoMinutos / 60
            val importeTramos =
                when {
                    horasTramo in 1..15 -> 100.0
                    horasTramo in 16..30 -> 200.0
                    horasTramo in 31..45 -> 300.0
                    horasTramo in 46..60 -> 400.0
                    horasTramo > 60 -> 500.0
                    else -> 0.0
                }
            val yTramos = yTotales + rowHeight
            val textosTramos =
                listOf(
                    "",
                    "",
                    "",
                    "",
                    formatTotalMinutes(excesoMinutos),
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    importeTramos.dosDecimales(),
                )
            drawRowPdf(
                canvas = canvas,
                y = yTramos,
                startX = startX,
                anchos = anchosColumnas,
                rowHeight = rowHeight,
                textos = textosTramos,
                bgColor = Color.WHITE,
                textColor = headerBlue,
                isBold = true,
                bgPaint = bgPaint,
                borderPaint = borderPaint,
                textPaint = textPaint,
                skipEmptyLeadingCells = 4,
            )
        }
    }

    private fun drawDayRowPdf(
        canvas: Canvas,
        y: Float,
        startX: Float,
        anchos: List<Float>,
        rowHeight: Float,
        dia: Dia,
        textos: List<String>,
        textColor: Int,
        textoFinde: String,
        textoVacaciones: String,
        textoBaja: String,
        textoFestivo: String,
        bgPaint: Paint,
        borderPaint: Paint,
        textPaint: Paint,
    ) {
        val esFinde = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
        val esVacaciones = dia.tipoActividad == EnumTipoActividad.VACACIONES
        val esBaja = dia.tipoActividad == EnumTipoActividad.BAJA
        val esFestivo = dia.tipoActividad == EnumTipoActividad.FESTIVO
        val esRelleno = dia.totalMinutos == 0 && !esVacaciones && !esBaja && !esFestivo
        var currentX = startX
        var col = 0
        while (col < anchos.size) {
            val ancho = anchos[col]
            if (col == 5 || col == 7 || col == 13) {
                currentX += ancho
                col++
                continue
            }
            if (col == 2 && ((esFinde && esRelleno) || esVacaciones || esBaja || esFestivo)) {
                val anchoUnido = anchos[col] + anchos[col + 1]
                val textoAMostrar =
                    when {
                        esVacaciones -> textoVacaciones
                        esBaja -> dia.descripcionActividad.ifBlank { textoBaja }
                        esFestivo -> dia.descripcionActividad.ifBlank { textoFestivo }
                        else -> textoFinde
                    }
                val textoColor =
                    if (esFestivo) Color.rgb(183, 28, 28) else textColor

                drawCellPdf(
                    canvas = canvas,
                    x = currentX,
                    y = y,
                    width = anchoUnido,
                    height = rowHeight,
                    text = textoAMostrar,
                    bgColor = Color.WHITE,
                    textColor = textoColor,
                    isBold = false,
                    bgPaint = bgPaint,
                    borderPaint = borderPaint,
                    textPaint = textPaint,
                )
                currentX += anchoUnido
                col += 2
            } else {
                drawCellPdf(
                    canvas = canvas,
                    x = currentX,
                    y = y,
                    width = ancho,
                    height = rowHeight,
                    text = textos.getOrNull(col) ?: "",
                    bgColor = Color.WHITE,
                    textColor = textColor,
                    isBold = false,
                    bgPaint = bgPaint,
                    borderPaint = borderPaint,
                    textPaint = textPaint,
                )
                currentX += ancho
                col++
            }
        }
    }

    private fun drawRowPdf(
        canvas: Canvas,
        y: Float,
        startX: Float,
        anchos: List<Float>,
        rowHeight: Float,
        textos: List<String>,
        bgColor: Int,
        textColor: Int,
        isBold: Boolean,
        bgPaint: Paint,
        borderPaint: Paint,
        textPaint: Paint,
        skipEmptyLeadingCells: Int = 0,
    ) {
        var currentX = startX
        for (col in anchos.indices) {
            val ancho = anchos[col]
            val texto = textos.getOrNull(col) ?: ""
            if (col == 5 || col == 7 || col == 13 || (col < skipEmptyLeadingCells && texto.isBlank())) {
                currentX += ancho
                continue
            }
            if (skipEmptyLeadingCells > 0 && texto.isBlank()) {
                currentX += ancho
                continue
            }
            drawCellPdf(
                canvas = canvas,
                x = currentX,
                y = y,
                width = ancho,
                height = rowHeight,
                text = texto,
                bgColor = bgColor,
                textColor = textColor,
                isBold = isBold,
                bgPaint = bgPaint,
                borderPaint = borderPaint,
                textPaint = textPaint,
            )
            currentX += ancho
        }
    }

    private fun drawCellPdf(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        isBold: Boolean,
        bgPaint: Paint,
        borderPaint: Paint,
        textPaint: Paint,
    ) {
        bgPaint.color = bgColor
        canvas.drawRect(x, y, x + width, y + height, bgPaint)
        canvas.drawRect(x, y, x + width, y + height, borderPaint)
        textPaint.color = textColor
        textPaint.typeface =
            if (isBold) {
                Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            } else {
                Typeface.DEFAULT
            }
        val originalSize = textPaint.textSize
        val maxTextWidth = (width - 4f).coerceAtLeast(1f)
        while (textPaint.measureText(text) > maxTextWidth && textPaint.textSize > 5f) {
            textPaint.textSize -= 0.4f
        }
        val textY = y + height / 2f + textPaint.textSize / 3f
        canvas.drawText(text, x + width / 2f, textY, textPaint)
        textPaint.textSize = originalSize
    }

    private fun savePdfToDocumentsTransFlix(
        context: Context,
        pdfDocument: PdfDocument,
        anio: Int,
        fileName: String,
    ): Uri? {
        val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/TransFlix/$anio"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val selection =
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf(fileName, "%TransFlix/$anio%")
            resolver.delete(MediaStore.Files.getContentUri("external"), selection, selectionArgs)
            val contentValues =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            val uri =
                resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
                    ?: return null
            resolver.openOutputStream(uri)?.use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            contentValues.clear()
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
            uri
        } else {
            @Suppress("DEPRECATION")
            val docsDir =
                File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    "TransFlix/$anio",
                )
            if (!docsDir.exists()) docsDir.mkdirs()
            val file = File(docsDir, fileName)
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            Uri.fromFile(file)
        }
    }
}
