package com.nanduky.mycontrolflix.view.screens.documents

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:56
 * Archivo que contiene la pantalla de Hoja Mensual
 */

@Composable
fun DocumentScreen(
    date: String,
    adr: String = "NO",
    startHour: Int,
    startMinute: Int,
    endHour: Int,
    endMinute: Int,
    totalMinutes: Long,
    desayuno: Double,
    comida: Double,
    cena: Double,
    dormir: Double,
    totalDietas: Double,

    /*





       navController: NavController*/
) {

    val horaInicio: TimeSelected? = if (startHour != -1) {
        TimeSelected(startHour, startMinute)
    } else null

    val horaFin: TimeSelected? = if (endHour != -1) {
        TimeSelected(endHour, endMinute)
    } else null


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
        "Document Screen: Fecha: $date \nADR:  $adr \nHora inicio: $horaInicioFormateada  " +
                "\nHora final: $horaFinFormateada \nTotal Horas: $resul \nDesayuno: $desayunoFormatted \n" +
                "Comida: $comidaFormatted \nCena: $cenaFormatted \nDormir: $dormirFormatted \nTotal Dietas: $totalDietasFormatted"


    } else {
        date
    }


    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        MyAppText(
            text = msg,
            modifier = Modifier.fillMaxWidth()
        )
        Log.i("fer", "DocumentScreen: ")
    }
}


