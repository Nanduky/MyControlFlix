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
import androidx.compose.ui.tooling.preview.Preview
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsScreen.kt
 * Fecha de creación: 03/08/2025 a las 16:31
 * Fecha de revisión: 24/11/2026
 * Composable para recoger los precios de las dietas
 *
 */

/**
 * Composable que muestra una lista de tipos de dieta para que el usuario seleccione una.
 *
 * @param dietType Categoría de la dieta que se está seleccionando.
 * @param dietList Lista de nombres descriptivos de dietas disponibles.
 * @param onDietSelected Callback al pulsar sobre una dieta con su nombre.
 * @param onNavigateToHome Callback para navegar a la pantalla de inicio.
 * @param modifier Modificador de Compose para el contenedor raíz.
 */
@Composable
fun SelectedDietScreen(
    dietType: EnumDietaDetalle,
    dietList: List<String>,
    onDietSelected: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = { MyAppFABHome(onClick = onNavigateToHome) },
    ) { innerPadding ->

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MyTheme.colors.background)
                    .padding(innerPadding),
        ) {
            item {
                Box(
                    Modifier
                        .padding(
                            horizontal = Dimens.SpacingL,
                            vertical = Dimens.SpacingXS,
                        ).fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MyTheme.colors.surface),
                ) {
                    MyAppText(
                        text = stringResource(R.string.selected_diets_screen_selected_type_diet),
                        modifier = Modifier.padding(Dimens.SpacingXL),
                        color = MyTheme.colors.onSurface,
                        fontSize = Dimens.FontSizeM,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            items(dietList, key = { it }) { dietName ->
                Box(
                    modifier =
                        Modifier
                            .padding(
                                horizontal = Dimens.SpacingL,
                                vertical = Dimens.SpacingXS,
                            ).clickable {
                                onDietSelected(dietName)
                            },
                ) {
                    MyAppStyleButton(text = dietName)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "SelectedDietScreen - Modo Oscuro")
@Composable
private fun SelectedDietsScreenPreview() {
    MyControlFlixTheme(darkTheme = true) {
        val lista = EnumDietaGeneral.entries.map { it.name } + "BORRAR DIETA"
        SelectedDietScreen(
            dietType = EnumDietaDetalle.COMIDA,
            dietList = lista,
            onDietSelected = {},
            onNavigateToHome = {},
        )
    }
}
