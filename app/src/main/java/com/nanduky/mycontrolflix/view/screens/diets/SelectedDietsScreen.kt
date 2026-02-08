package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations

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
 * @param navController El controlador de navegación para acciones como volver a la pantalla de inicio.
 */
@Composable
fun SelectedDietScreen(
    navController: NavController,
    dietType: EnumDietaDetalle,
    dietList: List<String>,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            MyAppFABHome(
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

            items(dietList, key = { it }) { dietName ->
                Box(
                    modifier = Modifier
                        .padding(
                            horizontal = Dimens.SpacingNormal,
                            vertical = Dimens.SpacingSmall
                        )
                        .clickable {
                            // Le decimos a la pantalla anterior cuál es el TIPO que estábamos editando
                            navController.previousBackStackEntry?.savedStateHandle?.set(
                                "diet_type",
                                dietType // <--- ¡¡¡AÑADE ESTA LÍNEA!!!
                            )
                            // Y le decimos el NOMBRE que hemos seleccionado
                            navController.previousBackStackEntry?.savedStateHandle?.set(
                                "selected_diet_name",
                                dietName
                            )
                            // Y ahora sí, volvemos
                            navController.popBackStack()
                        }
                ) {
                    MyAppStyleButton(text = dietName)
                }
            }

        }
    }
}



