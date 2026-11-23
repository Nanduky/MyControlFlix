package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosScreen.kt
 * Fecha de creación: 15/08/2025 a las 9:19
 * Fecha de revisión: 23/11/2026
 * Archivo que contiene la vista de los años que hay dietas
 *
 */

@Composable
fun DietasAniosList(
    dietsAniosViewModel: DietsAniosViewModel = hiltViewModel(),
    onClickAnio: (Int) -> Unit,
) {
    // Acceder al viewModel
    val uiState by dietsAniosViewModel.uiState.collectAsStateWithLifecycle()
    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .background(myColors.background)
                .padding(top = Dimens.SpacingL),
    ) {
        item {
            MyAppBoxHeader(
                text = stringResource(R.string.diets_anios_screen_label_years),
                fontWeight = FontWeight.Bold,
            )
        }

        item { Spacer(modifier = Modifier.height(Dimens.SpacingL)) }

        // Invertimos la lista para mostrar del año más reciente al más antiguo
        items(items = uiState.newListAnios) { anio ->
            Box(
                modifier =
                    Modifier
                        .padding(vertical = Dimens.SpacingXS, horizontal = Dimens.SpacingL)
                        .clickable(onClick = { onClickAnio(anio) }),
            ) {
                MyAppStyleButton(
                    text = stringResource(R.string.diets_anios_screen_button_year, anio),
                )
            }
        }
    }
}

