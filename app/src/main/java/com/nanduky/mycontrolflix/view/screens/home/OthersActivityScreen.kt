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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.domain.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.ui.components.MyControlFlixEffectButtonNormal
import com.nanduky.mycontrolflix.view.composables.MyFABHome

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreen
 * Fecha de creación: 26/07/2025 a las 11:19
 *
 * Revisado
 */


/*
 * Pantalla que muestra una lista de otras actividades (vacaciones, baja, etc.)
 * y permite al usuario seleccionar una de ellas.
 */
@Composable
fun OthersActivityScreen(
    modifier: Modifier = Modifier,
    othersActivityViewModel: OthersActivityViewModel = viewModel(factory = OthersActivityViewModelFactory()), // factory = OthersActivityViewModelFactory() puede borrarese creo
    navController: NavController
) {


    // Variable que guarda la actividad seleccionada inicialmente es null
    // var selectedItem by remember { mutableStateOf<EnumOthersActivityOptions?>(null) }
    val uiState by othersActivityViewModel.uiState.collectAsStateWithLifecycle()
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
                    if (uiState.selectedItem == itemEnum) myColors.onPrimary else myColors.onTertiary
                val colorDeFondo =
                    if (uiState.selectedItem == itemEnum) myColors.primary else myColors.primary.copy(
                        0.5f
                    )

                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        //.clickable(onClick = { selectedItem = itemEnum)  })
                        .clickable(onClick = { othersActivityViewModel.onItemSelectedChange(itemEnum) })
                ) {
                    MyControlFlixEffectButtonNormal(
                        text = stringResource(itemEnum.stringRes),
                        textColor = textColor,
                        colorDeFondo = colorDeFondo
                    )
                }
            }
        }
    }
}


