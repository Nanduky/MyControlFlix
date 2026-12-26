package com.nanduky.mycontrolflix.view.screens.documents

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.model.EnumCabeceraTabla
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.dosDecimales
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.view.screens.documents.components.DocumentActionsBottomBar

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:56
 * Fecha de revisión: 26/12/2026
 *
 * Archivo que contiene la pantalla de Hoja Mensual
 */

@Composable
fun DocumentScreen(
    documentViewModel: DocumentViewModel,
    onNavigateToEditDay: (String) -> Unit,
    onBottomBarChange: (@Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by documentViewModel.uiState.collectAsStateWithLifecycle()
    val enModoSeleccion = state.fechasSeleccionadas.isNotEmpty()

    onBottomBarChange(
        if (enModoSeleccion) {
            // Si hay selección, devolvemos un Composable que pinta la barra.
            {
                DocumentActionsBottomBar(
                    selectedCount = state.fechasSeleccionadas.size,
                    totalDias = state.numDiasMes, // Le pasamos el total de días
                    onSelectAllClick = { documentViewModel.onSelectAll() },
                    onDeleteClick = { documentViewModel.onResetSelected() },
                    onEditClick = {
                        val fechaAEditar = state.fechasSeleccionadas.first()
                        // Navegamos a la ruta Home, pasándole la fecha a editar
                        onNavigateToEditDay(fechaAEditar)
                    },
                    onCancelClick = { documentViewModel.onCancelSelection() },
                )
            }
        } else {
            // Si no hay selección, devolvemos un Composable vacío.
            {}
        },
    )

    // Estado que controla el snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(R.string.document_screen_undo)
    val deletedDaysMessage =
        if (state.deletedDaysCount > 0) {
            pluralStringResource(
                id = R.plurals.document_screen_days_deleted,
                count = state.deletedDaysCount,
                state.deletedDaysCount,
            )
        } else {
            ""
        }

    // Se lanza cuando el showUndoDeleteSnackbar cambia a true
    LaunchedEffect(state.showUndoDeleteSnackbar) {
        if (state.showUndoDeleteSnackbar) {
            val result =
                snackbarHostState.showSnackbar(
                    message = deletedDaysMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
            // Comprobar si se pulsó el botón "Deshacer"
            if (result == SnackbarResult.ActionPerformed) {
                documentViewModel.onUndoReset()
            }
            // Volvemos a ocultar el snackbar
            documentViewModel.onSnackbarShown()
        }
    }

    DocumentContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onZoomChanged = documentViewModel::onZoomChanged,
        onRowLongClick = documentViewModel::onDiaSeleccionado,
        modifier = modifier,
    )
}

@Composable
fun DocumentContent(
    state: DocumentState,
    snackbarHostState: SnackbarHostState,
    onZoomChanged: (Float) -> Unit,
    onRowLongClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .padding(bottom = Dimens.SpacingM),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.isError -> {
                    MyAppText(
                        text = stringResource(R.string.document_screen_error_load_data),
                        color = MyTheme.colors.error,
                        fontSize = Dimens.FontSizeXL,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = Dimens.Spacing2XL),
                    )
                }

                state.dias.isNotEmpty() -> {
                    TablaDeDocumentos(
                        state = state,
                        onZoomChanged = onZoomChanged,
                        onRowLongClick = onRowLongClick,
                        fechasSeleccionadas = state.fechasSeleccionadas,
                    )
                }

                !state.hasData && !state.isLoading -> {
                    MyAppText(
                        text = stringResource(R.string.document_screen_no_data),
                        color = MyTheme.colors.onBackground,
                        fontSize = Dimens.FontSizeM,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

class TablaCanvasState(
    escalaInicial: Float = 1f,
    offsetXInicial: Float = 0f,
    offsetYInicial: Float = 0f,
) {
    var escala by mutableFloatStateOf(escalaInicial)
    var offsetX by mutableFloatStateOf(offsetXInicial)
    var offsetY by mutableFloatStateOf(offsetYInicial)

    /**
     * Aplica un zoom centrado en puntoFocal manteniendo el foco visual.
     * zoom: factor multiplicativo (ej. 1.1 = +10%, 0.9 = -10%)
     */
    fun aplicarZoom(
        zoom: Float,
        puntoFocal: Offset,
    ) {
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
        val Saver: Saver<TablaCanvasState, List<Float>> =
            Saver(
                save = { listOf(it.escala, it.offsetX, it.offsetY) },
                restore = { TablaCanvasState(it[0], it[1], it[2]) },
            )
    }
}

@Composable
fun rememberTablaCanvasState(
    escalaInicial: Float = 1f,
    offsetXInicial: Float = 0f,
    offsetYInicial: Float = 0f,
): TablaCanvasState =
    rememberSaveable(saver = TablaCanvasState.Saver) {
        TablaCanvasState(escalaInicial, offsetXInicial, offsetYInicial)
    }

private fun getCabeceraTextos(context: android.content.Context): List<String> =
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

// Agrupamos todos los colores que necesita la tabla en una sola clase
private data class TablaColors(
    val textoNormal: Color,
    val textoCeroOTransparente: Color,
    val textoCabeceraPrincipal: Color,
    val textoCabeceraSecundario: Color,
    val textoFinDeSemana: Color,
    val textoFinDeSemanaNoTrabajado: Color,
    val fondoPrimario: Color,
    val fondoSecundario: Color,
    val fondoFilaSeleccionada: Color,
    val textoFilaSeleccionada: Color,
)

@Composable
fun TablaDeDocumentos(
    state: DocumentState,
    onZoomChanged: (Float) -> Unit,
    onRowLongClick: (fecha: String) -> Unit,
    fechasSeleccionadas: List<String>,
) {
    val density = LocalDensity.current
    val marginHorizontalPx = remember { with(density) { Dimens.SpacingL.toPx() } }
    val canvasState =
        rememberTablaCanvasState(
            escalaInicial = state.zoomLevel,
            offsetXInicial = marginHorizontalPx,
        )

    val baseFontSizePx = remember { with(density) { Dimens.FontSize4XS.toPx() } }
    val cellHeightPx = remember { with(density) { Dimens.SpacingXL.toPx() } }

    val diasVacacionesLaborables =
        state.dias.count { dia ->
            val esFinde = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
            dia.tipoActividad == EnumTipoActividad.VACACIONES && !esFinde
        }
    val excesoDeHorasTrabajadas =
        ((160 * 60) - (diasVacacionesLaborables * 7 * 60)).coerceAtLeast(0)
    val mostrarFilaTramos = state.totales.totalHoras > excesoDeHorasTrabajadas
    val tramoExtraEnMinutos = (state.totales.totalHoras - excesoDeHorasTrabajadas).coerceAtLeast(0)

    val horasTramosCompletas = (tramoExtraEnMinutos / 60)

    val importeTramosExtras =
        when {
            horasTramosCompletas in 1..15 -> 100.0
            horasTramosCompletas in 16..30 -> 200.0
            horasTramosCompletas in 31..45 -> 300.0
            horasTramosCompletas in 46..60 -> 400.0
            horasTramosCompletas > 60 -> 500.0
            else -> 0.0 // Si las horas extra son 0, el importe es 0
        }

    // columnas (dp list) y conversión a px
    val anchosDp =
        remember {
            listOf(
                74.dp, // Fecha
                68.dp, // Día
                58.dp, // inicio
                58.dp, // Final
                48.dp, // Total hora
                8.dp, // space
                40.dp, // ADR
                8.dp, // space
                72.dp, // Desayuno
                58.dp, // Comida
                48.dp, // Cena
                56.dp, // Dormir
                54.dp, // Total dieta
                8.dp, // space
                58.dp, // Extra
            )
        }
    val anchosPx = remember(anchosDp) { anchosDp.map { with(density) { it.toPx() } } }
    val totalTableWidthPx = remember(anchosPx) { anchosPx.sum() }
    val spacerWidthPx = remember { with(density) { Dimens.SpacingS.toPx() } }
    val borderWidthPx = remember { with(density) { Dimens.BorderNormal.toPx() } }

    // Para añadir un padding top a la línea de totales
    val totalsPaddingTopPx = remember { with(density) { Dimens.SpacingXS.toPx() } }

    val textPaint =
        remember {
            Paint().apply {
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
        }

    val cabeceraTextos = getCabeceraTextos(LocalContext.current)
    val textoTotales = stringResource(R.string.document_screen_totals)
    val textoSi = stringResource(R.string.document_screen_yes)
    val textoNo = stringResource(R.string.document_screen_no)
    val textoFinde = stringResource(R.string.document_screen_weekend)
    val textoVacaciones = stringResource(R.string.enum_others_activity_vacaciones)
    val textoBaja = stringResource(R.string.document_screen_baja_medica)
    val textoFestivo = stringResource(R.string.enum_others_activity_festivo)
    val textoHoraDefecto = stringResource(R.string.document_screen_default_time)

    // todos los colores en un contexto composable
    val tablaColors =
        TablaColors(
            textoNormal = MyTheme.colors.onBackground,
            textoCeroOTransparente = MyTheme.colors.onBackground.copy(alpha = 0.2f),
            textoCabeceraPrincipal = Color.White,
            textoCabeceraSecundario = MyTheme.colors.onTertiary,
            textoFinDeSemana = Color.Red,
            textoFinDeSemanaNoTrabajado = Color.Red.copy(alpha = 0.3f),
            fondoPrimario = MyTheme.colors.background,
            fondoSecundario = MyTheme.colors.secondary,
            fondoFilaSeleccionada = MyTheme.colors.primary,
            textoFilaSeleccionada = MyTheme.textOnSelection,
        )

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { offsetPulsacion ->
                            val yEnCanvas =
                                (offsetPulsacion.y - canvasState.offsetY) / canvasState.escala
                            val rowIndex = (yEnCanvas / cellHeightPx).toInt() - 1
                            // Comprobar si es una fila de datos valida
                            if (rowIndex in state.dias.indices) {
                                val diaPulsado = state.dias[rowIndex]
                                onRowLongClick(diaPulsado.fecha)
                            }
                        },
                        onPress = {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                canvasState.aplicarZoom(zoom, centroid)
                                canvasState.aplicarArrastre(pan)
                                onZoomChanged(canvasState.escala)
                            }
                        },
                    )
                },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // calculamos límites (en px) para evitar que la tabla "se escape"
            val minOffsetX =
                (size.width - totalTableWidthPx * canvasState.escala - marginHorizontalPx).coerceAtMost(
                    marginHorizontalPx,
                )
            val filaTramos = if (mostrarFilaTramos) 2 else 0
            val totalTableHeightPx =
                (state.dias.size + 2 + filaTramos) * cellHeightPx // +1 para cabecera, +1 para totales + filaTramos
            val minOffsetY =
                (size.height - totalTableHeightPx * canvasState.escala).coerceAtMost(
                    0f,
                )

            // Forzamos offsets dentro de límites aquí (render time clamp)
            canvasState.offsetX = canvasState.offsetX.coerceIn(minOffsetX, marginHorizontalPx)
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
                    totalsPaddingTopPx = totalsPaddingTopPx,
                    isSeleccionada = false,
                    textoTotales = textoTotales,
                    textoFinde = textoFinde,
                    textoVacaciones = textoVacaciones,
                    textoBaja = textoBaja,
                    textoFestivo = textoFestivo,
                )

                // DIBUJAR FILAS DE DATOS
                state.dias.forEachIndexed { rowIndex, dia ->
                    val dataTextos =
                        listOf(
                            dia.fecha, // Fecha
                            dia.diaSemana, // Día
                            if (dia.totalMinutos == 0) textoHoraDefecto else dia.horaInicio,
                            if (dia.totalMinutos == 0) textoHoraDefecto else dia.horaFinal,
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
                        totalsPaddingTopPx = totalsPaddingTopPx,
                        isSeleccionada = (dia.fecha in fechasSeleccionadas),
                        textoTotales = textoTotales,
                        textoFinde = textoFinde,
                        textoVacaciones = textoVacaciones,
                        textoBaja = textoBaja,
                        textoFestivo = textoFestivo,
                    )
                }

                // Valores fila de totales
                val totalesTextos =
                    listOf(
                        textoTotales, // Fecha
                        "", // Día
                        "", // Inicio
                        "", // Final
                        formatTotalMinutes(state.totales.totalHoras), // Total Horas
                        "", // space
                        state.totales.totalDiasAdr.toString(), // Total ADR
                        "", // space
                        state.totales.totalDesayuno.dosDecimales(), // Desayuno
                        state.totales.totalComida.dosDecimales(), // Comida
                        state.totales.totalCena.dosDecimales(), // Cena
                        state.totales.totalDormir.dosDecimales(), // Dormir
                        state.totales.totalDietas.dosDecimales(), // Total Dieta
                        "", // space
                        state.totales.totalExtras.dosDecimales(), // Extras
                    )
                // Dibujar fila de totales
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
                    totalsPaddingTopPx = totalsPaddingTopPx,
                    isSeleccionada = false,
                    textoTotales = textoTotales,
                    textoFinde = textoFinde,
                    textoVacaciones = textoVacaciones,
                    textoBaja = textoBaja,
                    textoFestivo = textoFestivo,
                )

                // Dibujar fila tramos extras si se pasan de las 160 horas mensuales
                if (mostrarFilaTramos) {
                    // Valores fila de tramos extra
                    val filaTramosTexto =
                        listOf(
                            "", // Fecha
                            "", // Día
                            "", // Inicio
                            "", // 3: Final
                            formatTotalMinutes(tramoExtraEnMinutos), // Total Horas
                            "", // space
                            "", // Total ADR
                            "", // space
                            "", // Desayuno
                            "", // Comida
                            "", // Cena
                            "", // Dormir
                            "", // Total Dieta
                            "", // space
                            importeTramosExtras.dosDecimales(), // Extras
                        )

                    dibujarFila(
                        drawScope = this,
                        textPaint = textPaint,
                        rowIndex = state.dias.size + 1, // La fila después de totales
                        totalFilasDeDatos = state.dias.size, // Pasamos el total de filas
                        dia = null, // No es un día
                        anchosPx = anchosPx,
                        cellHeightPx = cellHeightPx,
                        baseFontSizePx = baseFontSizePx,
                        spacerWidthPx = spacerWidthPx,
                        textosDeFila = filaTramosTexto,
                        borderWidthPx = borderWidthPx,
                        colores = tablaColors,
                        totalsPaddingTopPx = totalsPaddingTopPx,
                        isSeleccionada = false,
                        textoTotales = textoTotales,
                        textoFinde = textoFinde,
                        textoVacaciones = textoVacaciones,
                        textoBaja = textoBaja,
                        textoFestivo = textoFestivo,
                    )
                }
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
        style =
            androidx.compose.ui.graphics.drawscope
                .Stroke(width = borderWidthPx),
    )

    // Dibuja texto
    drawIntoCanvas { canvas ->

        textPaint.isFakeBoldText = isBold
        textPaint.color = textColor.toArgb()
        textPaint.textAlign = textAlign

        val maxAnchoTexto = (ancho - 6.dp.toPx()).coerceAtLeast(1f)
        var fontSizeFinalPx = baseFontSizePx
        textPaint.textSize = fontSizeFinalPx

        // Reduce el tamaño del texto si no cabe en la celda
        while (textPaint.measureText(texto) > maxAnchoTexto && fontSizeFinalPx > 6.dp.toPx()) {
            fontSizeFinalPx -= 0.5f
            textPaint.textSize = fontSizeFinalPx
        }

        val textX =
            when (textAlign) {
                Paint.Align.CENTER -> x + ancho / 2
                Paint.Align.LEFT -> x + 4.dp.toPx()
                Paint.Align.RIGHT -> x + ancho - 4.dp.toPx()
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
    dia: Dia?,
    anchosPx: List<Float>,
    cellHeightPx: Float,
    baseFontSizePx: Float,
    spacerWidthPx: Float,
    textosDeFila: List<String>,
    borderWidthPx: Float,
    colores: TablaColors,
    totalsPaddingTopPx: Float,
    isSeleccionada: Boolean,
    textoTotales: String,
    textoFinde: String,
    textoVacaciones: String,
    textoBaja: String,
    textoFestivo: String,
) {
    val isHeader = rowIndex == -1
    val isTotalsRow = rowIndex == totalFilasDeDatos
    val isFilaTramo = rowIndex == totalFilasDeDatos + 1
    var yPos = (rowIndex + 1) * cellHeightPx

    if (isTotalsRow || isFilaTramo) {
        yPos += totalsPaddingTopPx // Aplicamos padding a todas las filas de resumen
    }

    val esFinDeSemana =
        !isHeader && !isTotalsRow && (
            dia?.fecha?.getDayOfWeekAsInt() == 6 ||
                dia?.fecha?.getDayOfWeekAsInt() == 7
        ) // 6 = sábado, 7 = domingo
    val esVacaciones =
        !isHeader && !isTotalsRow && dia?.tipoActividad == EnumTipoActividad.VACACIONES
    val esBaja =
        !isHeader && !isTotalsRow && dia?.tipoActividad == EnumTipoActividad.BAJA
    val esFestivo =
        !isHeader && !isTotalsRow && dia?.tipoActividad == EnumTipoActividad.FESTIVO
    val esDiaDeRelleno =
        !isHeader && !isTotalsRow && dia?.totalMinutos == 0 && !esVacaciones && !esFestivo &&
            !esBaja

    var currentX = 0f

    if (isTotalsRow) {
        // --- FILA DE TOTALES CON CELDA UNIDA ---

        // Para crear un espacio vacío al principio. (Día, Inicio, Final)
        val anchoDelHueco = anchosPx[0] + anchosPx[1] + anchosPx[2]
        currentX += anchoDelHueco

        // Dibuja la primera celda con el texto "TOTALES"
        val anchoPrimeraCelda = anchosPx[3]
        drawScope.dibujarCelda(
            texto = textoTotales,
            x = currentX,
            y = yPos,
            ancho = anchoPrimeraCelda,
            alto = cellHeightPx,
            backgroundColor = colores.fondoPrimario,
            textColor = colores.textoNormal,
            isBold = true,
            textAlign = Paint.Align.CENTER,
            textPaint = textPaint,
            borderWidthPx = borderWidthPx,
            baseFontSizePx = baseFontSizePx,
        )
        currentX += anchoPrimeraCelda

        // Celdas restantes de la fila de totales
        for (colIndex in 4 until anchosPx.size) {
            val ancho = anchosPx[colIndex]
            if (ancho == spacerWidthPx) {
                currentX += ancho
                continue
            }
            val texto = textosDeFila.getOrNull(colIndex) ?: ""
            drawScope.dibujarCelda(
                texto = texto,
                x = currentX,
                y = yPos,
                ancho = ancho,
                alto = cellHeightPx,
                backgroundColor = colores.fondoSecundario,
                textColor = colores.textoNormal,
                isBold = true,
                textAlign = Paint.Align.CENTER,
                textPaint = textPaint,
                borderWidthPx = borderWidthPx,
                baseFontSizePx = baseFontSizePx,
            )
            currentX += ancho
        }
    } else if (isFilaTramo) {
        // Hueco inicial
        val huecoInicial = anchosPx.subList(0, 4).sum()
        currentX += huecoInicial
        // // Celda con el texto "Exceso sobre 160 h"
        drawScope.dibujarCelda(
            texto = textosDeFila[4],
            x = currentX,
            y = yPos,
            ancho = anchosPx[4],
            alto = cellHeightPx,
            backgroundColor = colores.fondoSecundario,
            textColor = colores.textoNormal,
            isBold = true,
            textAlign = Paint.Align.CENTER,
            textPaint = textPaint,
            borderWidthPx = borderWidthPx,
            baseFontSizePx = baseFontSizePx,
        )
        currentX += anchosPx[4]

        val huecoIntermedio = anchosPx.subList(5, 14).sum()
        currentX += huecoIntermedio

        // Celda con el valor de las horas extra
        drawScope.dibujarCelda(
            texto = textosDeFila[14], // "textosDeFila" ya contiene el valor formateado
            x = currentX,
            y = yPos,
            ancho = anchosPx[14],
            alto = cellHeightPx,
            backgroundColor = colores.fondoSecundario,
            textColor = colores.textoNormal,
            isBold = true,
            textAlign = Paint.Align.CENTER,
            textPaint = textPaint,
            borderWidthPx = borderWidthPx,
            baseFontSizePx = baseFontSizePx,
        )
    } else {
        var colIndex = 0
        while (colIndex < anchosPx.size) {
            val ancho = anchosPx[colIndex]
            if (ancho == spacerWidthPx) {
                currentX += ancho
                colIndex++
                continue
            }

            val backgroundColor: Color
            val textColor: Color
            val isBold: Boolean

            if (isHeader) {
                backgroundColor = colores.fondoPrimario
                textColor = colores.textoCabeceraPrincipal
                isBold = true
            } else {
                backgroundColor =
                    when {
                        isSeleccionada -> colores.fondoFilaSeleccionada
                        colIndex == 0 -> colores.fondoPrimario
                        else -> colores.fondoSecundario
                    }
                textColor =
                    when {
                        isSeleccionada -> colores.textoFilaSeleccionada
                        esFinDeSemana && !esDiaDeRelleno -> colores.textoFinDeSemana
                        esDiaDeRelleno && esFinDeSemana -> colores.textoFinDeSemanaNoTrabajado
                        esDiaDeRelleno -> colores.textoCeroOTransparente
                        else -> colores.textoNormal
                    }
                isBold = isSeleccionada
            }

            // Si "Inicio" (índice 2) es un fin de semana sin trabajar
            val esCeldaInicioDeFindeSinTrabajo =
                !isHeader && colIndex == 2 && esDiaDeRelleno && esFinDeSemana
            val esCeldaInicioVacaciones =
                !isHeader && colIndex == 2 && esVacaciones
            val esCeldaInicioBaja =
                !isHeader && colIndex == 2 && esBaja
            val esCeldaInicioFestivo =
                !isHeader && colIndex == 2 && esFestivo

            if (esCeldaInicioDeFindeSinTrabajo || esCeldaInicioVacaciones ||
                esCeldaInicioBaja || esCeldaInicioFestivo
            ) {
                // Unimos celdas "Inicio" y "Final"
                val anchoFinde = anchosPx[colIndex] + anchosPx[colIndex + 1]
                val textoAMostrar =
                    when {
                        esCeldaInicioVacaciones -> textoVacaciones
                        esCeldaInicioBaja -> dia.descripcionActividad.ifBlank { textoBaja }
                        esCeldaInicioFestivo -> dia.descripcionActividad.ifBlank { textoFestivo }
                        else -> textoFinde
                    }
                drawScope.dibujarCelda(
                    texto = textoAMostrar,
                    x = currentX,
                    y = yPos,
                    ancho = anchoFinde,
                    alto = cellHeightPx,
                    backgroundColor = backgroundColor,
                    textColor = if (esCeldaInicioFestivo && !isSeleccionada) colores.textoFinDeSemana else textColor,
                    isBold = false,
                    textAlign =
                        if (esCeldaInicioVacaciones || esCeldaInicioBaja ||
                            esCeldaInicioFestivo
                        ) {
                            Paint.Align.CENTER
                        } else {
                            Paint.Align.LEFT
                        },
                    textPaint = textPaint,
                    borderWidthPx = borderWidthPx,
                    baseFontSizePx = baseFontSizePx,
                )
                // Saltar las dos celdas unidas de finde
                currentX += anchoFinde
                colIndex += 2
            } else {
                val texto = textosDeFila.getOrNull(colIndex) ?: ""
                drawScope.dibujarCelda(
                    texto = texto,
                    x = currentX,
                    y = yPos,
                    ancho = ancho,
                    alto = cellHeightPx,
                    backgroundColor = backgroundColor,
                    textColor = textColor,
                    isBold = isBold,
                    textAlign = Paint.Align.CENTER,
                    textPaint = textPaint,
                    borderWidthPx = borderWidthPx,
                    baseFontSizePx = baseFontSizePx,
                )
                // Avanzamos a la siguiente celda
                currentX += ancho
                colIndex++
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = "DocumentContent - Modo Oscuro con Datos",
    device = "spec:width=800dp,height=400dp,orientation=landscape",
)
@Composable
private fun DocumentContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        DocumentContent(
            state =
                DocumentState(
                    dias =
                        listOf(
                            Dia(
                                fecha = "01/04/2026",
                                diaSemana = "Miércoles",
                                horaInicio = "08:00",
                                horaFinal = "16:00",
                                totalMinutos = 480,
                                esAdr = true,
                                desayuno = 10.0,
                                comida = 20.0,
                                cena = 0.0,
                                dormir = 0.0,
                                totalDietas = 30.0,
                                extras = 0.0,
                            ),
                        ),
                    hasData = true,
                    totales =
                        TotalsState(
                            totalHoras = 480L,
                            totalDiasAdr = 1,
                            totalDesayuno = 10.0,
                            totalComida = 20.0,
                            totalDietas = 30.0,
                        ),
                ),
            snackbarHostState = remember { SnackbarHostState() },
            onZoomChanged = {},
            onRowLongClick = {},
        )
    }
}
