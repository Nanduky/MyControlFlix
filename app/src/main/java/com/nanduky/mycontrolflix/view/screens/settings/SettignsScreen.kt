package com.nanduky.mycontrolflix.view.screens.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SettignsScreen
 * Fecha de creación: 05/09/2025 a las 21:35
 */

@Composable
fun MySettingScreen(modifier: Modifier = Modifier, navController: NavController) {
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            "Settings Screen",
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onBackground
        )
        Log.i("fer", "DocumentScreen: ")
    }
}