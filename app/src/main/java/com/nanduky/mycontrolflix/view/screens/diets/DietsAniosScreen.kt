package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.composables.MyBoxButtonNormal
import com.nanduky.mycontrolflix.view.composables.MyFABHome
import com.nanduky.mycontrolflix.view.composables.MyTextCell

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosScreen
 * Fecha de creación: 15/08/2025 a las 9:19
 * Archivo que contiene la vista de los años que hay dietas
 *
 * Revisado
 */


@Composable
fun DietasAniosList(
    dietsAniosViewModel: DietsAniosViewModel = viewModel(factory = DietsAniosViewModelFactory()),
//    dietaPorAnioList: List<DietasPorAnio>,
    navController: NavController,
    onClickAnio: (Int) -> Unit
) {

    // Acceder al viewModel
    val uiState by dietsAniosViewModel.uiState.collectAsStateWithLifecycle()
    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxWidth(),
        floatingActionButton = { MyFABHome(navController = navController) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(myColors.background)
                .padding(innerPadding)
        ) {
            item {
                MyTextCell(
                    text = stringResource(R.string.Diets_by_years),
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(18))
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }


            // Invertimos la lista para mostrar del año más reciente al más antiguo
            items(items = uiState.newListDietsAnio.asReversed()) { item ->
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable(onClick = { onClickAnio(item.anio) })
                ) {

                    MyBoxButtonNormal(text = "Año: ${item.anio}")
                }
            }
        }
    }
}






