package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.view.components.diets.MostrarDietasPorAnio
import com.nanduky.mycontrolflix.view.core.navigation.MyNavigationBarDietas

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsScreen
 * Fecha de creación: 27/07/2025 a las 7:58
 * Archivo que contiene la pantalla de Dietas y
 * la buttonBar en la misma screen
 */


@Preview(showBackground = true, device = Devices.PIXEL_3, showSystemUi = true)
@Composable
fun PreviewDietsScreen() {
    val fakeNavController = rememberNavController()
    DietsScreen(
        anio = 2023,
        navController = fakeNavController
    )
}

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

