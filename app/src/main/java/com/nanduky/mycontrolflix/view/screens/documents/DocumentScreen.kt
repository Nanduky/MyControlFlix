package com.nanduky.mycontrolflix.view.screens.documents


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumCabeceraTabla
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.utils.dosDecimales
import java.util.Calendar


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:56
 * Archivo que contiene la pantalla de Hoja Mensual
 */



@Preview(showBackground = true)
@Composable
private fun DocumentScreenPreview() {
    MyControlFlixTheme {
        val navController = rememberNavController()
        DocumentScreen(
            navController = navController,
            /*//            isLoading = false,
                        date = "28/10/2025",
                        adr = "SI",
                        startHour = 8,
                        startMinute = 30,
                        endHour = 17,
                        endMinute = 45,
                        totalMinutes = 555,
                        desayuno = 12.50,
                        comida = 15.0,
                        cena = 0.0,
                        dormir = 25.0,
                        totalDietas = 52.50*/// esto ahora no funciona
        )
    }
}


@Composable
fun DocumentScreen(
    documentViewModel: DocumentViewModel = hiltViewModel(),
    navController: NavController,
) {
    // Cargar el estado desde el ViewModel
    val state by documentViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            // Ponemos el FAB aquí
            MyAppFABHome(navController = navController)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center // Para centrar el CircularProgressIndicator
        ) {
            when {
                state.isLoading -> {
                    // MUESTRA EL INDICADOR SI ESTÁ CARGANDO
                    CircularProgressIndicator(
                        modifier = Modifier.width(64.dp),
                        color = MyTheme.colors.primary,
                        trackColor = MyTheme.colors.secondary,
                    )
                }
                state.isError -> {
                    // CAMBIO: Envolvemos el texto en un Box para unificar el estilo
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ha ocurrido un error al cargar los datos",
                            color = MyTheme.colors.error,
                            fontSize = Dimens.FontSizeLarge,
                            textAlign = TextAlign.Center, // Por si el texto ocupa varias líneas
                            modifier = Modifier.padding(horizontal = Dimens.SpacingExtraLarge) // Añade márgenes
                        )
                    }
                }

                !state.hasData -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No hay datos para mostrar")
                    }
                }

                else ->
                    // MUESTRA LA TABLA CUANDO LA CARGA HA TERMINADO
                    TablaDeDocumentos(
                        state = state,
                        onZoomChanged = documentViewModel::onZoomChanged
                    )
            }
        }
    }
}

// Crear un SAVER para el estado de la tabla
val OffsetSaver = Saver<Offset, List<Float>>(
    save = { listOf(it.x, it.y) },
    restore = { Offset(it[0], it[1]) }
)


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TablaDeDocumentos(
    state: DocumentState,
    onZoomChanged: (Float) -> Unit
) {
    // --- ESTADO PARA EL ZOOM U EL PANEO ---
    var scale by rememberSaveable { mutableFloatStateOf(state.zoomLevel) }
    var offset by rememberSaveable(stateSaver = OffsetSaver) { mutableStateOf(Offset.Zero) }

    // --- ESTADOS DE SCROLL ---
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()

    // --- VARIABLES DE ESTILO Y ANCHOS ---
    val separadorAncho = 8.dp
    val celdasColor = MyTheme.colors.secondary
    val fontSizePrincipal = 8.sp

    val anchoFecha = 70.dp   // Antes 150.dp
    val anchoDia = 60.dp     // Antes 130.dp
    val anchoHora = 80.dp      // Antes 110.dp
    val anchoTotalH = 40.dp    // Antes 130.dp
    val anchoAdr = 40.dp     // Antes 80.dp
    val anchoDieta = 65.dp     // Antes 140.dp
    val anchoExtras = 60.dp    // Antes 140.dp
    val paddingEnPx = 18.dp // Espacio que hay que añadir al tamaño de la tabla

    // Valor para calcular el ancho total de la tabla
    val totalTableWidth =
        remember {
            anchoFecha + anchoDia + (anchoHora * 2) + anchoTotalH + anchoAdr +
                    (anchoDieta * 5) + anchoExtras + (separadorAncho * 2) + (paddingEnPx * 2)
        }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MyTheme.colors.background)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()

                        val zoom = event.calculateZoom()
                        val pan = event.calculatePan()

                        // --- LÓGICA DE MOVIMIENTO UNIFICADA ---
                        val newScale = (scale * zoom).coerceIn(0.5f, 4f) // Mínimo 100%

                        // Si hay zoom, calculamos el offset centrado. Si no, solo aplicamos el paneo.
                        val centroid = if (event.changes.isNotEmpty()) {
                            var sum = Offset.Zero
                            event.changes.forEach { sum += it.position }
                            sum / event.changes.size.toFloat()
                        } else Offset.Zero

                        val newOffset =
                            (offset - centroid) * (newScale / scale) + centroid + pan

                        // Usamos una altura fija por fila,
                        val rowHeight = 36.dp.toPx()
                        val totalContentHeight = (31 * rowHeight)

                        // --- CÁLCULO DE LÍMITES PRECISO ---
                        val maxX =
                            ((totalTableWidth.toPx() * newScale) - size.width).coerceAtLeast(0f)

                        val maxY =
                            (totalContentHeight * newScale - size.height).coerceAtLeast(0f)

                        // --- APLICACIÓN DE ESTADO ---
                        if (scale != newScale) {
                            scale = newScale
                            onZoomChanged(newScale) // <-- ¡AQUÍ ESTÁ LA MAGIA! Guardamos el nuevo zoom.
                        }

                        scale = newScale
                        offset = Offset(
                            x = newOffset.x.coerceIn(-maxX, 0f),
                            y = newOffset.y.coerceIn(-maxY, 0f)
                        )

                        // Consumir el evento para evitar conflictos (ej: abrir menú lateral)
                        event.changes.forEach {
                            if (it.positionChanged()) {
                                it.consume()
                            }
                        }
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(verticalScrollState, enabled = false)
                .horizontalScroll(horizontalScrollState, enabled = false)
                // Aplicamos la escala y el desplazamiento a toda la tabla
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y,
                    transformOrigin = TransformOrigin(0f, 0f)
                )
                .padding(18.dp)
        ) {


            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .width(IntrinsicSize.Max)
            ) {
                // Celda de cabecera fija
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.FECHA.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoFecha,
                    background = MyTheme.colors.background
                ) // "FECHA"
                //  El resto de las celdas de cabecera con scroll
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.DIA.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDia,
                    background = MyTheme.colors.background
                ) // "DIA"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.HORA_INICIO.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoHora,
                    background = MyTheme.colors.background
                ) // "HORA INICIO"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.HORA_FINAL.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoHora,
                    background = MyTheme.colors.background
                ) // "HORA FINAL"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.TOTAL.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoTotalH,
                    background = MyTheme.colors.background
                ) // "TOTAL HORAS"

                // Separador visual 1
                Spacer(modifier = Modifier.width(separadorAncho))

                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.ADR.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoAdr,
                    background = MyTheme.colors.background
                ) // "ADR"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.DESAYUNO.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDieta,
                    background = MyTheme.colors.background
                ) // "DESAYUNO"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.COMIDA.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDieta,
                    background = MyTheme.colors.background
                ) // "COMIDA"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.CENA.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDieta,
                    background = MyTheme.colors.background
                ) // "CENA"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.DORMIR.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDieta,
                    background = MyTheme.colors.background
                ) // "DORMIR"
                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.TOTAL.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoDieta,
                    background = MyTheme.colors.background
                ) // "TOTAL"

                // Separador visual 2
                Spacer(modifier = Modifier.width(separadorAncho))

                CeldaDeCabecera(
                    texto = stringResource(id = EnumCabeceraTabla.EXTRAS.stringResId),
                    fontSize = fontSizePrincipal,
                    width = anchoExtras,
                    background = MyTheme.colors.background
                ) //"EXTRAS"
            }


            // --- FILAS DE DATOS ---
            val listaDeDias = state.dias
            listaDeDias.forEach { dia ->

                // Obtenemos el día de la semana como un número
                val diaDeLaSemanaInt = dia.fecha.getDayOfWeekAsInt()

                // Pintar los fines de semana en rojo, el resto en onBackground
                val colorBase =
                    if (diaDeLaSemanaInt == Calendar.SATURDAY || diaDeLaSemanaInt == Calendar.SUNDAY)
                        Color.Red
                    else MyTheme.colors.onBackground

                // Determinar si es un día sin horas (relleno total)
                val esDiaDeRellenoTotal = dia.totalMinutos == 0

                // Texto para mostrar en celdas sin datos
                val textoRellenoHoras = "00:00"
                val textoRellenoDietas = "00,00" //
                // Valor para el color alfa
                val alphaValue = 0.2f

                // Color según sus datos
                val obtenerColorCelda = { valorNumerico: Number ->
                    when {
                        // Para el relleno total (sin datos)
                        esDiaDeRellenoTotal -> colorBase.copy(alpha = alphaValue)
                        // Si el valor específico de esta celda es cero, atenuado
                        valorNumerico.toFloat() == 0f -> colorBase.copy(alpha = alphaValue)
                        // Si no, el color base normal
                        else -> colorBase
                    }

                }

                Row(
                    modifier = Modifier
                        .height(IntrinsicSize.Min)
                        .width(IntrinsicSize.Max)
                ) {
                    //  Celda de dato fija (la primera columna)
                    CeldaDeDato(
                        texto = dia.fecha,
                        width = anchoFecha,
                        borderSize = 1.dp,
                        background = MyTheme.colors.background,
                        borderColor = MyTheme.colors.onBackground,
                        fontSize = fontSizePrincipal,
                        textColor = if (esDiaDeRellenoTotal) colorBase.copy(alpha = alphaValue) else colorBase,
                    )

                    //  El resto de las celdas de dato con scroll
                    CeldaDeDato(
                        texto = dia.diaSemana,
                        width = anchoDia,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = if (esDiaDeRellenoTotal) colorBase.copy(alpha = alphaValue) else colorBase,
                        textAlign = TextAlign.Center,
                    ) // Día de la semana
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoHoras else dia.horaInicio,
                        width = anchoHora,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = if (dia.horaInicio.isBlank()) colorBase.copy(alpha = alphaValue) else colorBase
                    ) // Hora inicio
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoHoras else dia.horaFinal,
                        width = anchoHora,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = if (dia.horaFinal.isBlank()) colorBase.copy(alpha = alphaValue) else colorBase
                    ) // Hora final
                    CeldaDeDato(
                        texto = formatTotalMinutes(dia.totalMinutos.toLong()),
                        width = anchoTotalH,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.totalMinutos)
                    ) // Total horas trabajadas día

                    // Separador visual 1
                    Spacer(modifier = Modifier.width(separadorAncho))

                    CeldaDeDato(
                        texto = if (dia.esAdr) stringResource(id = R.string.homescreen_radiobutton_yes)
                        else stringResource(id = R.string.homescreen_radiobutton_no),
                        width = anchoAdr,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        // Un día sin horas no tiene ADR. El color se basa en si es relleno total.
                        textColor = if (esDiaDeRellenoTotal) colorBase.copy(alpha = alphaValue) else colorBase
                    ) // ADR
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.desayuno.dosDecimales(),
                        width = anchoDieta,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.desayuno)
                    ) // Desayuno
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.comida.dosDecimales(),
                        width = anchoDieta,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.comida)
                    ) // Comida
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.cena.dosDecimales(),
                        width = anchoDieta,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.cena)
                    ) // Cena
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.dormir.dosDecimales(),
                        width = anchoDieta,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.dormir)
                    ) // Dormir
                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.totalDietas.dosDecimales(),
                        width = anchoDieta,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.totalDietas)
                    ) // Total dietas

                    // Separador visual 2
                    Spacer(modifier = Modifier.width(separadorAncho))

                    CeldaDeDato(
                        texto = if (esDiaDeRellenoTotal) textoRellenoDietas else dia.extras.dosDecimales(),
                        width = anchoExtras,
                        background = celdasColor,
                        fontSize = fontSizePrincipal,
                        textColor = obtenerColorCelda(dia.extras)
                    ) // Extras
                }
            }
        }
    }
}


@Composable
fun CeldaDeCabecera(
    texto: String,
    width: Dp = 150.dp,
    borderSize: Dp = 1.dp,
    background: Color = Color.Transparent,
    textColor: Color = MyTheme.colors.onBackground,
    borderColor: Color = MyTheme.colors.onBackground,
    fontSize: TextUnit = 18.sp,
) {
    Text(
        text = texto,
        modifier = Modifier
            .width(width)
            .background(background)
            .border(borderSize, borderColor)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        fontWeight = FontWeight.Bold,
        color = textColor,
        textAlign = TextAlign.Center,
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Visible
    )
}


// --- Composables de ayuda (modificados para aceptar un fondo) ---
@Composable
fun CeldaDeDato(
    texto: String,
    width: Dp = 150.dp,
    borderSize: Dp = 1.dp,
    background: Color = Color.Transparent,
    textColor: Color = MyTheme.colors.onBackground,
    borderColor: Color = MyTheme.colors.onBackground,
    fontSize: TextUnit = 18.sp,
    textAlign: TextAlign = TextAlign.End
) {
    Text(
        text = texto,
        modifier = Modifier
            .width(width)
            .background(background)
            .border(borderSize, borderColor)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = textColor,
        textAlign = textAlign,
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Visible
    )
}





