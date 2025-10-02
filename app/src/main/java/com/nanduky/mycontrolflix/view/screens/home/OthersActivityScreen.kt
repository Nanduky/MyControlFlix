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
import com.nanduky.mycontrolflix.domain.model.EnumOthersActivityOptions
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


    // Variable que guarda la actividad seleccionada inicialmente es null
    var selectedItem by remember { mutableStateOf<EnumOthersActivityOptions?>(null) }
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
            items(EnumOthersActivityOptions.entries) { itemEnum ->

                val textColor =
                    if (selectedItem == itemEnum) myColors.onPrimary else myColors.onTertiary
                val colorDeFondo =
                    if (selectedItem == itemEnum) myColors.primary else myColors.primary.copy(0.5f)

                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable(onClick = { selectedItem = itemEnum })
                ) {
                    MyBoxButtonNormal(
                        text = stringResource(itemEnum.stringRes),
                        textColor = textColor,
                        colorDeFondo = colorDeFondo
                    )
                }
            }
        }
    }
}


