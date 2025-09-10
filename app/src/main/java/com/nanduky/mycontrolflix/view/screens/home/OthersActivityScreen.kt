package com.nanduky.mycontrolflix.view.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.composables.MyBoxButtonNormal
import com.nanduky.mycontrolflix.view.composables.MyFABHome

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreen
 * Fecha de creación: 26/07/2025 a las 11:19
 */


/*
 * Pantalla que muestra una lista de otras actividades (vacaciones, baja, etc.)
 * y permite al usuario seleccionar una de ellas.
 */
@Composable
fun OthersActivityScreen(modifier: Modifier = Modifier, navController: NavController) {

    // Lista de otras actividades diferentes al trabajo diario
    val otherActivityList = listOf(
        stringResource(R.string.vacaciones),
        stringResource(R.string.baja),
        stringResource(R.string.asuntos_propios),
        stringResource(R.string.festivo),
        stringResource(R.string.sanciones),
        stringResource(R.string.fin_de_semana),
        stringResource(R.string.others)
    )


    // Variable que guarda la actividad seleccionada inicialmente es null
    var selectedItem by remember { mutableStateOf<String?>(null) }
    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { MyFABHome(navController = navController) }
    ) { innerPadding ->

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Recorre la lista de actividades y crea un botón para cada una
            items(otherActivityList) { item ->

                val textColor =
                    if (selectedItem == item) myColors.onPrimary else myColors.onTertiary
                val colorDeFondo =
                    if (selectedItem == item) myColors.primary else myColors.primary.copy(0.5f)

                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable(onClick = { selectedItem = item })
                ) {
                    MyBoxButtonNormal(
                        text = item,
                        textColor = textColor,
                        colorDeFondo = colorDeFondo
                    )
                }
            }
        }
    }
} 