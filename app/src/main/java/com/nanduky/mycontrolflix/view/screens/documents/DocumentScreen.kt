package com.nanduky.mycontrolflix.view.screens.documents

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.nanduky.mycontrolflix.ui.components.MyAppText

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:56
 * Archivo que contiene la pantalla de Hoja Mensual
 */

@Composable
fun DocumentScreen(
    date: String,
    /*    adr: String,
        horaInicio: String,
        horaFin: String,
        totalHoras: String,
        desayuno: Double,
        comida: Double,
        cena: Double,
        dormir: Double,
        totalDietas: Double,
        navController: NavController*/
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Green)
    ) {
        MyAppText(
            text = "Document Screen: $date, "/*$adr, $horaInicio, " +
                "$horaFin, $totalHoras, $desayuno, $comida, $cena, $dormir," +
                " $totalDietas "*/,
            modifier = Modifier.fillMaxWidth()
        )
        Log.i("fer", "DocumentScreen: ")
    }
}