package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.components.diets.MostrarDietasPorAnio
import com.nanduky.mycontrolflix.view.core.navigation.MyNavigationBarDietas

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsScreen
 * Fecha de creación: 27/07/2025 a las 7:58
 * Archivo que contiene la pantalla de Dietas y
 * la buttonBar en la misma screen
 */


//@Preview(showBackground = true, device = Devices.PIXEL_3, showSystemUi = true)
//@Composable
//fun PreviewDietsScreen() {
//    val fakeNavController = rememberNavController()
//    DietsScreen(
//        anio = 2023,
//        navController = fakeNavController
//    )
//}

@Composable
fun DietsScreen(navController: NavController) {
    // Obtener la instancia del ViewModel y su estado
    val dietDetailViewModel: DietDetailViewModel = viewModel(factory = DietDetailViewModelFactory())
    val uiState by dietDetailViewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            MyNavigationBarDietas(navController = navController)
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize() // Nueva linea
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.Center // Nueva línea, centra el box
        ) {
            // Lógica para mostrar contenido basado en uiState
            if(uiState.isLoading){
                CircularProgressIndicator()
            } else if(uiState.error != null){
                // Mostrar mensaje de error
                Text(text = uiState.error ?: stringResource(R.string.error_unknown))
            } else if(uiState.dietaAnual != null){
                // No hay error de carga
                MostrarDietasPorAnio(dietasPorAnio = uiState.dietaAnual!!)// Usamos el !! porque ya comprobamos que no es null
            } else{
                Text(text =  stringResource(R.string.no_data_available))
            }
        }
    }
}

/*

@Composable
fun DietsScreen(anio: Int, navController: NavController) {

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            MyNavigationBarDietas(navController = navController) }
    ) { innerPadding ->

        // Lista completa de los años con dietas ejemplo.[2002, 2023, 2024], busca el año
        //seleccionado y devuelve el objeto DietasPorAnio, sino devuelve el último
        // año con dietas
        val datos: DietasPorAnio? = getPreciosDietas().find { it.anio == anio }
            ?: getPreciosDietas().lastOrNull()

        Box(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            datos?.let {
                MostrarDietasPorAnio(dietasPorAnio = it)
            }
        }
    }
}

*/
