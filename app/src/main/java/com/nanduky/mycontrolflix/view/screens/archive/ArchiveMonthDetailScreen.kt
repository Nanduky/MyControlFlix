package com.nanduky.mycontrolflix.view.screens.archive

import android.content.res.Configuration
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.view.screens.documents.DocumentContent
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.documents.TotalsState
import com.nanduky.mycontrolflix.view.screens.documents.components.DocumentActionsBottomBar

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthDetailScreen.kt
 * Fecha de creación: 01/12/2026 a las 19:22
 *
 * Muestra la hoja mensual en Canvas de un mes seleccionado desde Archivo.
 */

@Composable
fun ArchiveMonthDetailScreen(
    onNavigateToEditDay: (String) -> Unit,
    onBottomBarChange: (@Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArchiveMonthDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(R.string.document_screen_undo)
    val deletedDaysMessage =
        if (uiState.deletedDaysCount > 0) {
            pluralStringResource(
                id = R.plurals.document_screen_days_deleted,
                count = uiState.deletedDaysCount,
                uiState.deletedDaysCount,
            )
        } else {
            ""
        }

    LaunchedEffect(uiState.showUndoDeleteSnackbar) {
        if (uiState.showUndoDeleteSnackbar) {
            val result =
                snackbarHostState.showSnackbar(
                    message = deletedDaysMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
            when (result) {
                SnackbarResult.ActionPerformed -> viewModel.onUndoReset()
                SnackbarResult.Dismissed -> viewModel.onSnackbarShown()
            }
        }
    }

    val isSelectionMode = uiState.fechasSeleccionadas.isNotEmpty()
    LaunchedEffect(isSelectionMode, uiState.fechasSeleccionadas) {
        if (isSelectionMode) {
            onBottomBarChange {
                DocumentActionsBottomBar(
                    selectedCount = uiState.fechasSeleccionadas.size,
                    totalDias = uiState.dias.size,
                    onCancelClick = viewModel::onCancelSelection,
                    onSelectAllClick = viewModel::onSelectAll,
                    onDeleteClick = viewModel::onResetSelected,
                    onEditClick = {
                        uiState.fechasSeleccionadas.firstOrNull()?.let { fecha ->
                            viewModel.onCancelSelection()
                            onNavigateToEditDay(fecha)
                        }
                    },
                )
            }
        } else {
            onBottomBarChange {}
        }
    }

    ArchiveMonthDetailContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onZoomChanged = viewModel::onZoomChanged,
        onRowLongClick = viewModel::onDiaSeleccionado,
        modifier = modifier,
    )
}

@Composable
fun ArchiveMonthDetailContent(
    uiState: DocumentState,
    snackbarHostState: SnackbarHostState,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onRowLongClick: (String) -> Unit = {},
) {
    DocumentContent(
        state = uiState,
        snackbarHostState = snackbarHostState,
        onZoomChanged = onZoomChanged,
        onRowLongClick = onRowLongClick,
        modifier = modifier,
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ArchiveMonthDetailContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface {
            ArchiveMonthDetailContent(
                uiState =
                    DocumentState(
                        hasData = true,
                        dias =
                            listOf(
                                Dia(
                                    fecha = "01/11/2026",
                                    diaSemana = "Domingo",
                                    horaInicio = "08:00",
                                    horaFinal = "16:00",
                                    totalMinutos = 480,
                                    comida = 17.78,
                                    totalDietas = 17.78,
                                    extras = 100.0,
                                ),
                            ),
                        totales =
                            TotalsState(
                                totalHoras = 480L,
                                totalComida = 17.78,
                                totalDietas = 17.78,
                                totalExtras = 100.0,
                            ),
                    ),
                snackbarHostState = remember { SnackbarHostState() },
                onZoomChanged = {},
            )
        }
    }
}
