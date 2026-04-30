package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.view.core.navigation.MyNavigationBarDietas
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsScreen
 * Fecha de creación: 27/07/2025 a las 7:58
 * Archivo que contiene la pantalla de Dietas y
 * la buttonBar en la misma screen
 *
 */

/**
 * Archivo que contiene la pantalla de Dietas y
 *  la buttonBar en la misma screen
 */

@Composable
fun DietsScreen(navController: NavController) {
    // Obtener la instancia del ViewModel y su estado
    val dietDetailViewModel: DietDetailViewModel = hiltViewModel()
    val uiState by dietDetailViewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            MyNavigationBarDietas(
                currentDestination = currentDestination,
                onNavigateToHome = {
                    navController.navigate(NavigationDestinations.Home()) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                },
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize() // Nueva linea
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.Center, // Nueva línea, centra el box
        ) {
            // Lógica para mostrar contenido basado en uiState
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else if (uiState.error != null) {
                // Mostrar mensaje de error
                MyAppText(text = uiState.error ?: stringResource(R.string.diets_screen_error_unknown))
            } else if (uiState.dietGroups.isNotEmpty()) {
                // No hay error de carga
                MostrarDietasPorAnio(dietGroups = uiState.dietGroups) // Usamos el !! porque ya comprobamos que no es null
            } else {
                MyAppText(text = stringResource(R.string.diets_screen_data_no_available))
            }
        }
    }
}

