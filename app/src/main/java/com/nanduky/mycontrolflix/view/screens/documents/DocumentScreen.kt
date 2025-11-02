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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Locale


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
            totalDietas = 52.50
        )
    }
}

@Composable
fun DocumentScreen(
    navController: NavController,
    date: String, adr: String = "NO",
    startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, totalMinutes: Long,
    desayuno: Double, comida: Double, cena: Double, dormir: Double, totalDietas: Double,

    ) {

    val horaInicio: TimeSelected? =
        if (startHour != -1) TimeSelected(startHour, startMinute) else null
    val horaFin: TimeSelected? = if (endHour != -1) TimeSelected(endHour, endMinute) else null


    val horaInicioFormateada = if (horaInicio != null) {
        String.format(Locale.ROOT, "%02d:%02d", horaInicio.hour, horaInicio.minute)
    } else "No establecida"
    val horaFinFormateada = if (horaFin != null) {
        String.format(Locale.ROOT, "%02d:%02d", horaFin.hour, horaFin.minute)
    } else "No establecida"

    val resul = formatTotalMinutes(totalMinutes)

    // Formatear los valores de las dietas para que tengan dos decimales
    val desayunoFormatted = String.format(Locale.ROOT, "%.2f", desayuno)
    val comidaFormatted = String.format(Locale.ROOT, "%.2f", comida)
    val cenaFormatted = String.format(Locale.ROOT, "%.2f", cena)
    val dormirFormatted = String.format(Locale.ROOT, "%.2f", dormir)
    val totalDietasFormatted = String.format(Locale.ROOT, "%.2f", totalDietas)

    val msg = if (date != stringResource(R.string.no_data_found_placeholder)) {
        // mostrar MyTablaSuperAvanzada()
    } else date

    MyTablaSuperAvanzada(navController = navController)
}

// Crear un SAVER para el estado de la tabla
val OffsetSaver = Saver<Offset, List<Float>>(
    save = { listOf(it.x, it.y) },
    restore = { Offset(it[0], it[1]) }
)


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyTablaSuperAvanzada(navController: NavController) {
    // --- ESTADO PARA EL ZOOM U EL PANEO ---
    var scale by rememberSaveable { mutableFloatStateOf(1f) }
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

    Scaffold(
        modifier = Modifier.fillMaxWidth(),
        floatingActionButton = { MyAppFABHome(navController = navController ) }
    ) {paddingValues ->

        Box(
            modifier = Modifier
                .padding(paddingValues)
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
                ) {
                    // Celda de cabecera fija
                    CeldaDeCabecera(
                        texto = "FECHA",
                        fontSize = fontSizePrincipal,
                        width = anchoFecha,
                        background = MyTheme.colors.background
                    )
                    //  El resto de las celdas de cabecera con scroll
                    CeldaDeCabecera(
                        texto = "DÍA",
                        fontSize = fontSizePrincipal,
                        width = anchoDia,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "HORA INICIO",
                        fontSize = fontSizePrincipal,
                        width = anchoHora,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "HORA FINAL",
                        fontSize = fontSizePrincipal,
                        width = anchoHora,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "TOTAL HORAS",
                        fontSize = fontSizePrincipal,
                        width = anchoTotalH,
                        background = MyTheme.colors.background
                    )

                    // Separador visual 1
                    Spacer(modifier = Modifier.width(separadorAncho))

                    CeldaDeCabecera(
                        texto = "ADR",
                        fontSize = fontSizePrincipal,
                        width = anchoAdr,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "DESAYUNO",
                        fontSize = fontSizePrincipal,
                        width = anchoDieta,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "COMIDA",
                        fontSize = fontSizePrincipal,
                        width = anchoDieta,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "CENA",
                        fontSize = fontSizePrincipal,
                        width = anchoDieta,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "DORMIR",
                        fontSize = fontSizePrincipal,
                        width = anchoDieta,
                        background = MyTheme.colors.background
                    )
                    CeldaDeCabecera(
                        texto = "TOTAL",
                        fontSize = fontSizePrincipal,
                        width = anchoDieta,
                        background = MyTheme.colors.background
                    )

                    // Separador visual 2
                    Spacer(modifier = Modifier.width(separadorAncho))

                    CeldaDeCabecera(
                        texto = "EXTRAS",
                        fontSize = fontSizePrincipal,
                        width = anchoExtras,
                        background = MyTheme.colors.background
                    )
                }


                // --- FILAS DE DATOS ---
                val listaDeDias = (1..30).toList()
                listaDeDias.forEach { dia ->
                    Row(
                        modifier = Modifier
                            .height(IntrinsicSize.Min)
                    ) {
                        //  Celda de dato fija (la primera columna)
                        CeldaDeDato(
                            texto = " $dia/10/2025", // Fecha dd/mm/YYYY
                            width = anchoFecha,
                            borderSize = 1.dp,
                            background = MyTheme.colors.background,
                            borderColor = MyTheme.colors.onBackground,
                            fontSize = fontSizePrincipal,
                        )

                        //  El resto de las celdas de dato con scroll
                        CeldaDeDato(
                            texto = "Miércoles",
                            width = anchoDia,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Día de la semana
                        CeldaDeDato(
                            texto = "08:00",
                            width = anchoHora,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Hora inicio
                        CeldaDeDato(
                            texto = "16:00",
                            width = anchoHora,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Hora final
                        CeldaDeDato(
                            texto = "08:00",
                            width = anchoTotalH,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Total horas trabajadas día

                        // Separador visual 1
                        Spacer(modifier = Modifier.width(separadorAncho))

                        CeldaDeDato(
                            texto = "Si",
                            width = anchoAdr,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // ADR
                        CeldaDeDato(
                            texto = "12.50€",
                            width = anchoDieta,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Desayuno
                        CeldaDeDato(
                            texto = "15.00€",
                            width = anchoDieta,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Comida
                        CeldaDeDato(
                            texto = "0.00€",
                            width = anchoDieta,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Cena
                        CeldaDeDato(
                            texto = "25.00€",
                            width = anchoDieta,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Dormir
                        CeldaDeDato(
                            texto = "52.50€",
                            width = anchoDieta,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Total dietas

                        // Separador visual 2
                        Spacer(modifier = Modifier.width(separadorAncho))

                        CeldaDeDato(
                            texto = "0.00€",
                            width = anchoExtras,
                            background = celdasColor,
                            fontSize = fontSizePrincipal
                        ) // Extras
                    }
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
) {
    Text(
        text = texto,
        modifier = Modifier
            .width(width)
            .background(background)
            .border(borderSize, borderColor)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = textColor,
        textAlign = TextAlign.End,
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Visible
    )
}





