package com.nanduky.mycontrolflix.view.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreen.kt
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
    navigateToHome: () -> Unit,
) {
    val uiState by othersActivityViewModel.uiState.collectAsStateWithLifecycle()

    OthersActivityContent(
        uiState = uiState,
        onItemSelected = othersActivityViewModel::onItemSelectedChange,
        navigateToHome = navigateToHome,
        modifier = modifier,
    )
}

/**
 * Contenido visual puro y sin estado para la lista de otras actividades.
 */
@Composable
fun OthersActivityContent(
    uiState: OthersActivityUiState,
    onItemSelected: (EnumOthersActivityOptions) -> Unit,
    navigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = { MyAppFABHome(onClick = navigateToHome) },
    ) { innerPadding ->

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding),
        ) {
            // Recorre la lista de actividades y crea un botón para cada una
            items(EnumOthersActivityOptions.entries, key = { it.name }) { itemEnum ->

                val isSelected = uiState.selectedItem == itemEnum
                val textColor = if (isSelected) MyTheme.colors.onPrimary else MyTheme.colors.onTertiary
                val colorDeFondo = if (isSelected) MyTheme.colors.primary else MyTheme.colors.primary.copy(0.5f)

                Box(
                    modifier =
                        Modifier
                            .padding(vertical = Dimens.SpacingXS, horizontal = Dimens.SpacingL)
                            .clickable { onItemSelected(itemEnum) },
                ) {
                    MyAppStyleButton(
                        text = stringResource(itemEnum.stringResId),
                        textColor = textColor,
                        backgroundColor = colorDeFondo,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OthersActivityContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            OthersActivityContent(
                uiState =
                    OthersActivityUiState(
                        selectedItem = EnumOthersActivityOptions.entries.firstOrNull(),
                    ),
                onItemSelected = {},
                navigateToHome = {},
            )
        }
    }
}

