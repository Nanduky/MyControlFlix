package com.nanduky.mycontrolflix.view.screens.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.SetStatusBarColor

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SettingsScreen
 * Fecha de creación: 05/09/2025 a las 21:35
 *
 * Pantalla para los ajustes de la aplicación
 */

@Composable
fun MySettingScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    onBottomBarChange: (@Composable () -> Unit) -> Unit
) {

    SetStatusBarColor(color = MaterialTheme.colorScheme.secondary, darkIcons = false)
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        MyAppText(
            "Settings Screen",
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(Dimens.SpacingNormal),
            color = MaterialTheme.colorScheme.onBackground
        )
        Log.i("fer", "DocumentScreen: ")
    }
}