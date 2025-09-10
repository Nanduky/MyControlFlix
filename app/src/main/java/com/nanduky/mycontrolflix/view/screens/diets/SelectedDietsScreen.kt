package com.nanduky.mycontrolflix.view.screens.diets

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.composables.MyBoxButtonNormal
import com.nanduky.mycontrolflix.view.composables.MyFABHome
import com.nanduky.mycontrolflix.view.screens.home.TipoDietaEnum

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsScreen
 * Fecha de creación: 03/08/2025 a las 16:31
 * Composable para recoger los precios de las dietas
 */

@Preview(showBackground = true, device = Devices.PIXEL_3, showSystemUi = true)
@Composable
fun PreviewSelectedDietScreen() {
    SelectedDietScreen(
        tipoDietaEnum = TipoDietaEnum.DESAYUNO,
        adr = "no",
        navController = rememberNavController() // NavController de prueba
    )
}

@Composable
fun SelectedDietScreen(tipoDietaEnum: TipoDietaEnum, adr: String, navController: NavController) {

    // Lista de opciones de dieta
    val dietList = listOf(
        stringResource(R.string.diet_nacional),
        stringResource(R.string.diet_place),
        stringResource(R.string.diet_adr),
        stringResource(R.string.diet_tir),
        stringResource(R.string.diet_italia),
        stringResource(R.string.diet_alemania),
        stringResource(R.string.delete_diet)
    ).filter { it != stringResource(R.string.diet_place) || tipoDietaEnum == TipoDietaEnum.COMIDA }

    // Variable que guarda la dieta seleccionada inicialmente es null
    var selectedItem by remember { mutableStateOf<String?>(null) }

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { MyFABHome(navController = navController) }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(myColors.background)
                .padding(innerPadding)
        ) {
            item {
                Box(
                    Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8))
                        .background(myColors.surface)
                ) {

                    Text(
                        text = stringResource(R.string.Selec_tipe_diet),
                        modifier = Modifier.padding(25.dp),
                        color = myColors.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            // Recorre la lista de dietas y crea un botón para cada una
            items(dietList) { item ->
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable(onClick = {
                            selectedItem = item
                            Log.i(
                                "fer",
                                "Tipo de dieta: $item, desglose: $tipoDietaEnum, adr $adr, selectedItem: $selectedItem"
                            )
                        })
                ) {
                    // Botón con el texto de la dieta
                    MyBoxButtonNormal(text = item)
                }
            }
        }
    }
}