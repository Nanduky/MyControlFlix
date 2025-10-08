package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsScreen
 * Fecha de creación: 03/08/2025 a las 16:31
 * Composable para recoger los precios de las dietas
 *
 * Revisado
 */

//@Preview(showBackground = true, device = Devices.PIXEL_3, showSystemUi = true)
//@Composable
//fun PreviewSelectedDietScreen() {
//    SelectedDietScreen(
//        tipoDietaEnum = TipoDietaEnum.DESAYUNO,
//        adr = "no",
//        navController = rememberNavController() // NavController de prueba
//    )
//}

@Composable
fun SelectedDietScreen(
    selectedDietsViewModel: SelectedDietsViewModel = viewModel(factory = SelectedDietsViewModelFactory()),
    navController: NavController
) {

    // Obtener la instancia del ViewModel y su estado
    val uiState by selectedDietsViewModel.uiState.collectAsStateWithLifecycle()

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { MyAppFABHome(navController = navController) }
    ) { innerPadding ->

        // Mostrar un indicador de carga
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                MyAppText(text = "Error: ${uiState.error}")
            }
        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(myColors.background)
                    .padding(innerPadding)
            ) {
                item {
                    Box(
                        Modifier
                            .padding(horizontal = Dimens.SpacingNormal, vertical = Dimens.SpacingSmall)
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.medium)
                            .background(myColors.surface)
                    ) {

                        MyAppText(
                            text = stringResource(R.string.Selec_tipe_diet),
                            modifier = Modifier.padding(Dimens.SpacingLarge),
                            color = myColors.onPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Recorre la lista de dietas y crea un botón para cada una
                items(uiState.dietsList) { dietItem ->
                    Box(
                        modifier = Modifier
                            .padding( horizontal = Dimens.SpacingNormal, vertical = Dimens.SpacingSmall)
                            .clickable(onClick = {
                                // selectedItem = dietItem
                                selectedDietsViewModel.onDietItemSelect(dietItem)

//                            Log.i(
//                                "fer",
//                                "Tipo de dieta: dietItem, desglose: $tipoDietaEnum, adr $adr, selectedItem: $selectedItem"
//                            )
                            })
                    ) {
                        // Botón con el texto de la dieta
                        MyAppStyleButton(text = dietItem)
                    }
                }
            }
        }


    }
}


