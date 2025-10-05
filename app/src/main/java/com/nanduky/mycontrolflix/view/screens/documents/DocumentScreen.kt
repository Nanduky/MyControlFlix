package com.nanduky.mycontrolflix.view.screens.documents

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.ui.components.MyControlFlixText

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreen
 * Fecha de creación: 27/07/2025 a las 7:56
 * Archivo que contiene la pantalla de Hoja Mensual
 */

@Composable
fun DocumentScreen(modifier: Modifier = Modifier, navController: NavController) {
    Box(
        modifier
            .fillMaxSize()
            .background(Color.Green)
    ) {
        MyControlFlixText("Document Screen", modifier = modifier.fillMaxWidth())
        Log.i("fer", "DocumentScreen: ")
    }
}