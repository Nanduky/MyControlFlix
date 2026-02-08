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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreen
 * Fecha de creación: 26/07/2025 a las 11:19
 *
 */


/**
 * Pantalla que muestra una lista de otras actividades (vacaciones, baja, etc.)
 * y permite al usuario seleccionar una de ellas.
 */
@Composable
fun OthersActivityScreen(
    modifier: Modifier = Modifier,
    othersActivityViewModel: OthersActivityViewModel = hiltViewModel(),
    navController: NavController,
    onBottomBarChange: (@Composable () -> Unit) -> Unit
) {


    // Variable que guarda la actividad seleccionada inicialmente es null
    // var selectedItem by remember { mutableStateOf<EnumOthersActivityOptions?>(null) }
    val uiState by othersActivityViewModel.uiState.collectAsStateWithLifecycle()
    // Variable que contendrá los colores de MaterialTheme
    //val myColors = MaterialTheme.colorScheme


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            MyAppFABHome(
                modifier = modifier,
                onClick = {
                    navController.navigate(NavigationDestinations.Home()) {
                        popUpTo(navController.graph.findStartDestination().id)
                        launchSingleTop = true
                    }
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Recorre la lista de actividades y crea un botón para cada una
            items(EnumOthersActivityOptions.entries, key = { it.name }) { itemEnum ->

                val isSelected = uiState.selectedItem == itemEnum

                val textColor =
                    if (isSelected) MyTheme.colors.onPrimary else MyTheme.colors.onTertiary
                val colorDeFondo =
                    if (isSelected) MyTheme.colors.primary else MyTheme.colors.primary.copy(
                        0.5f
                    )

                Box(
                    modifier = Modifier
                        .padding(vertical = Dimens.SpacingSmall, horizontal = Dimens.SpacingNormal)
                        .clickable(onClick = { othersActivityViewModel.onItemSelectedChange(itemEnum) })
                ) {
                    MyAppStyleButton(
                        text = stringResource(itemEnum.stringResId),
                        textColor = textColor,
                        backgroundColor = colorDeFondo
                    )
                }
            }
        }
    }
}



