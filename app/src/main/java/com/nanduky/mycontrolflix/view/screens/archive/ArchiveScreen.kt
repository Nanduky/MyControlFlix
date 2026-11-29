package com.nanduky.mycontrolflix.view.screens.archive

import android.content.res.Configuration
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
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveScreen.kt
 * Fecha de creación: 27/07/2025 a las 7:57
 * Fecha de revisión: 29/11/2026
 *
 * Pantalla inicial de Archivo que muestra los años con días trabajados registrados.
 */

@Composable
fun ArchiveScreen(
    onClickAnio: (Int) -> Unit,
    modifier: Modifier = Modifier,
    archiveViewModel: ArchiveViewModel = hiltViewModel(),
) {
    val uiState by archiveViewModel.uiState.collectAsStateWithLifecycle()

    ArchiveContent(
        uiState = uiState,
        onClickAnio = onClickAnio,
        modifier = modifier,
    )
}

@Composable
fun ArchiveContent(
    uiState: ArchiveUiState,
    onClickAnio: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val myColors = MaterialTheme.colorScheme

    if (!uiState.isLoading && uiState.aniosDisponibles.isEmpty()) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(myColors.background)
                    .padding(Dimens.SpacingL),
            contentAlignment = Alignment.Center,
        ) {
            MyAppText(
                text = stringResource(R.string.archive_screen_no_data),
                color = MyTheme.colors.onBackground,
                fontSize = Dimens.FontSizeM,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        LazyColumn(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(myColors.background)
                    .padding(top = Dimens.SpacingL),
        ) {
            item {
                MyAppBoxHeader(
                    text = stringResource(R.string.archive_screen_header_years),
                    fontWeight = FontWeight.Bold,
                )
            }

            item { Spacer(modifier = Modifier.height(Dimens.SpacingL)) }

            items(
                items = uiState.aniosDisponibles,
                key = { it },
            ) { anio ->
                Box(
                    modifier =
                        Modifier
                            .padding(vertical = Dimens.SpacingXS, horizontal = Dimens.SpacingL)
                            .clickable { onClickAnio(anio) },
                ) {
                    MyAppStyleButton(
                        text = stringResource(R.string.archive_screen_button_year, anio),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ArchiveContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ArchiveContent(
                uiState =
                    ArchiveUiState(
                        isLoading = false,
                        aniosDisponibles = listOf(2026, 2025, 2024),
                    ),
                onClickAnio = {},
            )
        }
    }
}

