package com.nanduky.mycontrolflix.view.screens.documents

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.model.EnumCabeceraTabla
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.dosDecimales
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import java.util.Calendar

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:56
 * Archivo que contiene la pantalla de Hoja Mensual
 */



@Composable
fun DocumentScreen(
    documentViewModel: DocumentViewModel = hiltViewModel(),
    navController: NavController,
) {
    val state by documentViewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 50.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isError -> {
                Text(
                    text = "Ha ocurrido un error al cargar los datos",
                    color = MyTheme.colors.error,
                    fontSize = Dimens.FontSizeLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = Dimens.SpacingExtraLarge)
                )
            }

            state.dias.isNotEmpty() -> {
                TablaDeDocumentos(
                    state = state,
                    onZoomChanged = documentViewModel::onZoomChanged
                )
            }

            !state.hasData && !state.isLoading -> {
                Text(text = "No hay datos para mostrar")
            }
        }
    }
}

class TablaCanvasState(
    escalaInicial: Float = 1f,
    offsetXInicial: Float = 0f,
    offsetYInicial: Float = 0f
) {
    var escala by mutableFloatStateOf(escalaInicial)
    var offsetX by mutableFloatStateOf(offsetXInicial)
    var offsetY by mutableFloatStateOf(offsetYInicial)

    /**
     * Aplica un zoom centrado en puntoFocal manteniendo el foco visual.
     * zoom: factor multiplicativo (ej. 1.1 = +10%, 0.9 = -10%)
     */
    fun aplicarZoom(zoom: Float, puntoFocal: Offset) {
        val nuevaEscala = (escala * zoom).coerceIn(0.5f, 3f) // Rango A: 0.5 - 3
        if (nuevaEscala == escala) return
        val cambioEscala = nuevaEscala / escala
        // Ajustamos offsets para que el punto focal se mantenga en su posición visual
        offsetX = puntoFocal.x - (puntoFocal.x - offsetX) * cambioEscala
        offsetY = puntoFocal.y - (puntoFocal.y - offsetY) * cambioEscala
        escala = nuevaEscala
    }

    /** Aplica arrastre (pan) directo en px */
    fun aplicarArrastre(delta: Offset) {
        offsetX += delta.x
        offsetY += delta.y
    }

    companion object {
        val Saver: Saver<TablaCanvasState, List<Float>> = Saver(
            save = { listOf(it.escala, it.offsetX, it.offsetY) },
            restore = { TablaCanvasState(it[0], it[1], it[2]) }
        )
    }
}

@Composable
fun rememberTablaCanvasState(
    escalaInicial: Float = 1f,
    offsetXInicial: Float = 0f,
    offsetYInicial: Float = 0f
): TablaCanvasState {
    return rememberSaveable(saver = TablaCanvasState.Saver) {
        TablaCanvasState(escalaInicial, offsetXInicial, offsetYInicial)
    }
}

private fun getCabeceraTextos(context: android.content.Context): List<String> {
    return listOf(
        context.getString(EnumCabeceraTabla.FECHA.stringResId),
        "DÍA",
        "INICIO",
        "FINAL",
        "TOTAL",
        "",
        "ADR",
        "",
        "DESAYUNO",
        "COMIDA",
        "CENA",
        "DORMIR",
        "TOTAL",
        "",
        "EXTRAS"
    )
}


// Agrupamos todos los colores que necesita la tabla en una sola clase
private data class TablaColors(
    val textoNormal: Color,
    val textoCeroOTransparente: Color,
    val textoCabeceraPrincipal: Color,
    val textoCabeceraSecundario: Color,
    val textoFinDeSemana: Color,
    val fondoPrimario: Color,
    val fondoSecundario: Color
)


@Composable
fun TablaDeDocumentos(
    state: DocumentState,
    onZoomChanged: (Float) -> Unit
) {
    val canvasState = rememberTablaCanvasState(escalaInicial = state.zoomLevel)
    val density = LocalDensity.current

    val baseFontSizePx = remember { with(density) { 10.sp.toPx() } }
    val cellHeightPx = remember { with(density) { 24.dp.toPx() } }


    // columnas (dp list) y conversión a px
    val anchosDp = remember {
        listOf(
            70.dp, // Fecha
            60.dp, // Día
            50.dp, // inicio
            50.dp, // Final
            40.dp, // Total horas
            8.dp, // space
            40.dp, // ADR
            8.dp, // space
            65.dp, // Desayuno
            50.dp, // Comida
            45.dp, // Cena
            50.dp, // Dormir
            50.dp, // Total dieta
            8.dp, // space
            55.dp // Extra
        )
    }
    val anchosPx = remember(anchosDp) { anchosDp.map { with(density) { it.toPx() } } }
    val totalTableWidthPx = remember(anchosPx) { anchosPx.sum() }
    val spacerWidthPx = remember { with(density) { 8.dp.toPx() } }
    val borderWidthPx = remember { with(density) { 1.dp.toPx() } }

    // Para añadir un padding top a la linea de totales
    val totalsPaddingTopPx = remember { with(density) { 4.dp.toPx() } }

    val textPaint =
        remember { Paint().apply { isAntiAlias = true; textAlign = Paint.Align.CENTER } }

    val cabeceraTextos = getCabeceraTextos(LocalContext.current)

    // todos los colores en un contexto composable
    val tablaColors = TablaColors(
        textoNormal = MyTheme.colors.onBackground,
        textoCeroOTransparente = MyTheme.colors.onBackground.copy(alpha = 0.2f),
        textoCabeceraPrincipal = Color.White,
        textoCabeceraSecundario = MyTheme.colors.onTertiary,
        textoFinDeSemana = Color.Red,
        fondoPrimario = MyTheme.colors.background,
        fondoSecundario = MyTheme.colors.secondary
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, rotation ->
                    canvasState.aplicarZoom(zoom, centroid)
                    canvasState.aplicarArrastre(pan)
                    onZoomChanged(canvasState.escala)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // calculamos límites (en px) para evitar que la tabla "se escape"
            val minOffsetX = (size.width - totalTableWidthPx * canvasState.escala).coerceAtMost(0f)
            val totalTableHeightPx =
                (state.dias.size + 2) * cellHeightPx // +1 para cabecera, +1 para totales
            val minOffsetY =
                (size.height - totalTableHeightPx * canvasState.escala).coerceAtMost(
                    0f
                )

            // Forzamos offsets dentro de límites aquí (render time clamp)
            canvasState.offsetX = canvasState.offsetX.coerceIn(minOffsetX, 0f)
            canvasState.offsetY = canvasState.offsetY.coerceIn(minOffsetY, 0f)

            drawIntoCanvas { canvas ->
                // aplicamos translate + scale -> to.do el dibujo queda en este sistema de coordenadas
                canvas.translate(canvasState.offsetX, canvasState.offsetY)
                canvas.scale(canvasState.escala, canvasState.escala)

                // DIBUJAR CABECERA
                dibujarFila(
                    drawScope = this,
                    textPaint = textPaint,
                    rowIndex = -1,
                    totalFilasDeDatos = state.dias.size,
                    dia = null,
                    anchosPx = anchosPx,
                    cellHeightPx = cellHeightPx,
                    baseFontSizePx = baseFontSizePx,
                    spacerWidthPx = spacerWidthPx,
                    textosDeFila = cabeceraTextos,
                    borderWidthPx = borderWidthPx,
                    colores = tablaColors,
                    totalsPaddingTopPx = totalsPaddingTopPx
                )

                // DIBUJAR FILAS DE DATOS
                state.dias.forEachIndexed { rowIndex, dia ->
                    val dataTextos = listOf(
                        dia.fecha,
                        dia.diaSemana,
                        if (dia.totalMinutos == 0) "00:00" else dia.horaInicio,
                        if (dia.totalMinutos == 0) "00:00" else dia.horaFinal,
                        formatTotalMinutes(dia.totalMinutos.toLong()),
                        "",
                        if (dia.esAdr) "SI" else "NO",
                        "",
                        dia.desayuno.dosDecimales(),
                        dia.comida.dosDecimales(),
                        dia.cena.dosDecimales(),
                        dia.dormir.dosDecimales(),
                        dia.totalDietas.dosDecimales(),
                        "",
                        dia.extras.dosDecimales()
                    )
                    dibujarFila(
                        drawScope = this,
                        textPaint = textPaint,
                        rowIndex = rowIndex,
                        totalFilasDeDatos = state.dias.size,
                        dia = dia,
                        anchosPx = anchosPx,
                        cellHeightPx = cellHeightPx,
                        baseFontSizePx = baseFontSizePx,
                        spacerWidthPx = spacerWidthPx,
                        textosDeFila = dataTextos,
                        borderWidthPx = borderWidthPx,
                        colores = tablaColors,
                        totalsPaddingTopPx = totalsPaddingTopPx

                    )
                }

                // Dibujar fila de totales
                val totalesTextos = listOf(
                    "TOTALES", // Fecha
                    "", // Día
                    "", // Inicio
                    "", // Final
                    formatTotalMinutes(state.totales.totalHoras), // Total Horas
                    "", // space
                    state.totales.totalDiasAdr.toString(), // Total ADR
                    "", // space
                    state.totales.totalDesayuno.dosDecimales(), // Desayuno
                    state.totales.totalComida.dosDecimales(),   // Comida
                    state.totales.totalCena.dosDecimales(),     // Cena
                    state.totales.totalDormir.dosDecimales(),   // Dormir
                    state.totales.totalDietas.dosDecimales(),   // Total Dieta
                    "", // space
                    state.totales.totalExtras.dosDecimales()    // Extras
                )
                dibujarFila(
                    drawScope = this,
                    textPaint = textPaint,
                    rowIndex = state.dias.size, // La fila que va justo después de la última de datos
                    totalFilasDeDatos = state.dias.size, // Pasamos el total de filas
                    dia = null, // No es un día
                    anchosPx = anchosPx,
                    cellHeightPx = cellHeightPx,
                    baseFontSizePx = baseFontSizePx,
                    spacerWidthPx = spacerWidthPx,
                    textosDeFila = totalesTextos,
                    borderWidthPx = borderWidthPx,
                    colores = tablaColors,
                    totalsPaddingTopPx = totalsPaddingTopPx
                )

            }
        }
    }
}

/** Función para dibujar celdas con diseño independiente*/
private fun DrawScope.dibujarCelda(
    texto: String,
    x: Float,
    y: Float,
    ancho: Float,
    alto: Float,
    backgroundColor: Color,
    textColor: Color,
    isBold: Boolean,
    textAlign: Paint.Align,
    textPaint: Paint,
    borderWidthPx: Float,
    baseFontSizePx: Float,
) {
    // Dibuja fondo y borde
    drawRect(color = backgroundColor, topLeft = Offset(x, y), size = Size(ancho, alto))
    drawRect(
        color = Color.DarkGray,
        topLeft = Offset(x, y),
        size = Size(ancho, alto),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = borderWidthPx)
    )

    // Dibuja texto
    drawIntoCanvas { canvas ->
        textPaint.textSize = baseFontSizePx
        textPaint.isFakeBoldText = isBold
        textPaint.color = textColor.toArgb()
        textPaint.textAlign = textAlign

        val textX = when (textAlign) {
            Paint.Align.CENTER -> x + ancho / 2
            Paint.Align.LEFT -> x + 8.dp.toPx() // Padding izquierdo
            Paint.Align.RIGHT -> x + ancho - 8.dp.toPx() // Padding derecho
        }
        val textY = y + alto / 2 + textPaint.textSize / 3
        canvas.nativeCanvas.drawText(texto, textX, textY, textPaint)
    }
}


/** Función para dibujar una fila de la tabla */
private fun dibujarFila(
    drawScope: DrawScope,
    textPaint: Paint,
    rowIndex: Int,
    totalFilasDeDatos: Int,
    dia: DiaEntity?,
    anchosPx: List<Float>,
    cellHeightPx: Float,
    baseFontSizePx: Float,
    spacerWidthPx: Float,
    textosDeFila: List<String>,
    borderWidthPx: Float,
    colores: TablaColors,
    totalsPaddingTopPx : Float
) {
    val isHeader = rowIndex == -1
    val isTotalsRow = rowIndex == totalFilasDeDatos
    var yPos = (rowIndex + 1) * cellHeightPx

    if (isTotalsRow) {
        yPos += totalsPaddingTopPx
    }

    val esFinDeSemana =
        !isHeader && !isTotalsRow && (dia?.fecha?.getDayOfWeekAsInt() == Calendar.SATURDAY ||
                dia?.fecha?.getDayOfWeekAsInt() == Calendar.SUNDAY)
    val esDiaDeRelleno = !isHeader && !isTotalsRow && dia?.totalMinutos == 0


    var currentX = 0f

    if (isTotalsRow) {
        // --- FILA DE TOTALES CON CELDA UNIDA ---

        // para crear un espacio vacío al principio. (Día, Inicio, Final)
        val anchoDelHueco = anchosPx[1] + anchosPx[2] + anchosPx[3]
        currentX += anchoDelHueco

        // Dibuja la primera celda con el texto "TOTALES"
        val anchoPrimeraCelda = anchosPx[0]
        drawScope.dibujarCelda(
            texto = "TOTALES",
            x = currentX, y = yPos,
            ancho = anchoPrimeraCelda, alto = cellHeightPx,
            backgroundColor = colores.fondoPrimario,
            textColor = colores.textoNormal,
            isBold = true,
            textAlign = Paint.Align.CENTER,
            textPaint = textPaint,
            borderWidthPx = borderWidthPx,
            baseFontSizePx = baseFontSizePx
        )
        currentX += anchoPrimeraCelda

        // 2. Celdas restantes de la fila de totales
        for (colIndex in 4 until anchosPx.size) {
            val ancho = anchosPx[colIndex]
            if (ancho == spacerWidthPx) {
                currentX += ancho
                continue
            }
            val texto = textosDeFila.getOrNull(colIndex) ?: ""
            drawScope.dibujarCelda(
                texto = texto,
                x = currentX, y = yPos,
                ancho = ancho, alto = cellHeightPx,
                backgroundColor = colores.fondoSecundario,
                textColor = colores.textoNormal,
                isBold = true,
                textAlign = Paint.Align.CENTER,
                textPaint = textPaint,
                borderWidthPx = borderWidthPx,
                baseFontSizePx = baseFontSizePx
            )
            currentX += ancho
        }
    } else {
        for (colIndex in anchosPx.indices) {
            val ancho = anchosPx[colIndex]
            if (ancho == spacerWidthPx) {
                currentX += ancho
                continue
            }

            val texto = textosDeFila.getOrNull(colIndex) ?: ""
            val backgroundColor: Color
            val textColor: Color

            if (isHeader) {
                backgroundColor = colores.fondoPrimario
                textColor = if (colIndex in listOf(0, 1, 6)) {
                    colores.textoCabeceraPrincipal
                } else {
                    colores.textoCabeceraSecundario
                }
            } else {
                backgroundColor =
                    if (colIndex == 0) colores.fondoPrimario else colores.fondoSecundario
                textColor = when {
                    esDiaDeRelleno -> colores.textoCeroOTransparente
                    esFinDeSemana -> colores.textoFinDeSemana
                    else -> colores.textoNormal
                }
            }

            with(drawScope) {
                drawRect(
                    color = backgroundColor,
                    topLeft = Offset(currentX, yPos),
                    size = Size(ancho, cellHeightPx)
                )
                drawRect(
                    color = Color.DarkGray,
                    topLeft = Offset(currentX, yPos),
                    size = Size(ancho, cellHeightPx),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = borderWidthPx)
                )
                this.drawIntoCanvas { canvas ->
                    textPaint.textSize = baseFontSizePx
                    textPaint.isFakeBoldText = isHeader || isTotalsRow
                    textPaint.color = textColor.toArgb()
                    // centrado horizontal y vertical (aprox.)
                    canvas.nativeCanvas.drawText(
                        texto,
                        currentX + ancho / 2,
                        yPos + cellHeightPx / 2 + baseFontSizePx / 3,
                        textPaint
                    )
                }
            }
            currentX += ancho
        }

    }
}
