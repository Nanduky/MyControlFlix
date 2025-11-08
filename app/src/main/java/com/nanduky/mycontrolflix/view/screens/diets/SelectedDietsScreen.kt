package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsScreen.kt
 * Fecha de creación: 03/08/2025 a las 16:31
 * Composable para recoger los precios de las dietas
 *
 */

/**
 * Composable que muestra una lista de tipos de dieta para que el usuario seleccione una.
 * La UI se actualiza según el estado proporcionado por [SelectedDietsViewModel].
 *
 * @param selectedDietsViewModel El ViewModel que gestiona el estado y la lógica de esta pantalla.
 * @param navController El controlador de navegación para acciones como volver a la pantalla de inicio.
 */
@Composable
fun SelectedDietScreen(
    selectedDietsViewModel: SelectedDietsViewModel = hiltViewModel(),
    navController: NavController
) {

    // Obtener la instancia del ViewModel y su estado
    val uiState by selectedDietsViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { MyAppFABHome(navController = navController) }
    ) { innerPadding ->

        // Gestión de los estados.
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MyTheme.colors.primary)
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    val errorMessage =
                        uiState.error ?: stringResource(R.string.diets_screen_error_unknown)
                    MyAppText(
                        text = stringResource(
                            R.string.selected_diets_screen_error_prefix,
                            errorMessage
                        )
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MyTheme.colors.background)
                        .padding(innerPadding)
                ) {
                    item {
                        Box(
                            Modifier
                                .padding(
                                    horizontal = Dimens.SpacingNormal,
                                    vertical = Dimens.SpacingSmall
                                )
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MyTheme.colors.surface)
                        ) {

                            MyAppText(
                                text = stringResource(R.string.selected_diets_screen_selected_type_diet),
                                modifier = Modifier.padding(Dimens.SpacingLarge),
                                color = MyTheme.colors.onSurface,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Recorre la lista de dietas y crea un botón para cada una
                    items(uiState.yearsList, key = { it }) { yearItem ->
                        val isSelected = uiState.selectedItem == yearItem
                        val textColor =
                            if (isSelected) MyTheme.colors.onSecondary else MyTheme.colors.onPrimary
                        val backgroundColor =
                            if (isSelected) MyTheme.colors.secondary else MyTheme.colors.primary
                        Box(
                            modifier = Modifier
                                .padding(
                                    horizontal = Dimens.SpacingNormal,
                                    vertical = Dimens.SpacingSmall
                                )
                                .clickable(onClick = {
//                                    selectedDietsViewModel.onDietItemSelect(dietItem)
                                    // Envía el nombre de la dieta (dietItem) a la pantalla anterior
                                    navController.previousBackStackEntry?.savedStateHandle?.set(
                                        "selected_diet_name",
                                        yearItem
                                    )
                                    // Cierra esta pantalla y vuelve a HomeScreen
                                    navController.popBackStack()
                                })

                        ) {
                            // Botón con el texto de la dieta
                            MyAppStyleButton(
                                text = yearItem,
                                textColor = textColor,
                                backgroundColor = backgroundColor
                            )
                        }
                    }
                }
            }
        }
    }
}


