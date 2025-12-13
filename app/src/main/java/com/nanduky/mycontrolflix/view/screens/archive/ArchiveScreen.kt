package com.nanduky.mycontrolflix.view.screens.archive

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.ui.components.MyAppText

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveScreen
 * Fecha de creación: 27/07/2025 a las 7:57
 * Archivo que contiene la pantalla de Archivo
 * con todos los meses trabajados
 */

@Composable
fun ArchiveScreen(
    modifier: Modifier = Modifier,
    onBottomBarChange: (@Composable () -> Unit) -> Unit,
    navController: NavController) {
    Box(
        modifier
            .fillMaxSize()
            .background(Color.Gray)
    ) {
        MyAppText("Archive Screen", modifier = modifier.fillMaxWidth())
        Log.i("fer", "ArchiveScreen: ")
    }
}

