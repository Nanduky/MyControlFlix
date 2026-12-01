package com.nanduky.mycontrolflix.view.screens.archive

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.MonthlyPdfGenerator
import com.nanduky.mycontrolflix.view.screens.documents.DocumentContent
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.documents.TotalsState
import com.nanduky.mycontrolflix.view.screens.documents.components.DocumentActionsBottomBar
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthDetailScreen.kt
 * Fecha de creación: 01/12/2026 a las 19:22
 *
 * Muestra la hoja mensual en Canvas de un mes seleccionado desde Archivo
 * y permite generar su PDF en Documentos/TransFlix/<anio>/<MM mes anio>.pdf.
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val undoLabel = stringResource(R.string.document_screen_undo)
    val openPdfLabel = stringResource(R.string.archive_month_pdf_open)
    val pdfErrorMessage = stringResource(R.string.archive_month_pdf_error)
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
    var showOverwriteDialog by remember { mutableStateOf(false) }
    val pdfFileName =
        remember(viewModel.anio, viewModel.mes) {
            MonthlyPdfGenerator.buildPdfFileName(viewModel.anio, viewModel.mes)
        }

    val executePdfGeneration: () -> Unit = {
        scope.launch {
            val result =
                MonthlyPdfGenerator.generateMonthlyPdf(
                    context = context,
                    anio = viewModel.anio,
                    mes = viewModel.mes,
                    state = uiState,
                )
            if (result != null) {
                val savedMsg =
                    context.getString(
                        R.string.archive_month_pdf_saved,
                        result.anio,
                        result.fileName,
                    )
                val snackbarResult =
                    snackbarHostState.showSnackbar(
                        message = savedMsg,
                        actionLabel = openPdfLabel,
                        duration = SnackbarDuration.Long,
                    )
                if (snackbarResult == SnackbarResult.ActionPerformed) {
                    val openIntent =
                        Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(result.uri, "application/pdf")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    runCatching { context.startActivity(openIntent) }
                }
            } else {
                snackbarHostState.showSnackbar(pdfErrorMessage)
            }
        }
    }

    if (showOverwriteDialog) {
        AlertDialog(
            onDismissRequest = { showOverwriteDialog = false },
            containerColor = MyTheme.colors.surface,
            title = {
                MyAppText(
                    text = stringResource(R.string.archive_month_pdf_overwrite_title),
                    color = MyTheme.colors.onSurface,
                )
            },
            text = {
                MyAppText(
                    text =
                        stringResource(
                            R.string.archive_month_pdf_overwrite_message,
                            pdfFileName,
                            viewModel.anio,
                        ),
                    color = MyTheme.colors.onSurface,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showOverwriteDialog = false
                        executePdfGeneration()
                    },
                ) {
                    MyAppText(
                        text = stringResource(R.string.archive_month_pdf_overwrite_confirm),
                        color = MyTheme.colors.primary,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showOverwriteDialog = false }) {
                    MyAppText(
                        text = stringResource(R.string.archive_month_pdf_overwrite_cancel),
                        color = MyTheme.colors.onSurface,
                    )
                }
            },
        )
    }

    ArchiveMonthDetailContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onZoomChanged = viewModel::onZoomChanged,
        modifier = modifier,
        onRowLongClick = viewModel::onDiaSeleccionado,
        showPdfButton = uiState.hasData && !isSelectionMode && snackbarHostState.currentSnackbarData == null,
        onGeneratePdfClick = {
            if (MonthlyPdfGenerator.pdfAlreadyExists(context, viewModel.anio, viewModel.mes)) {
                showOverwriteDialog = true
            } else {
                executePdfGeneration()
            }
        },
    )
}

@Composable
fun ArchiveMonthDetailContent(
    uiState: DocumentState,
    snackbarHostState: SnackbarHostState,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onRowLongClick: (String) -> Unit = {},
    showPdfButton: Boolean = false,
    onGeneratePdfClick: () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize()) {
        DocumentContent(
            state = uiState,
            snackbarHostState = snackbarHostState,
            onZoomChanged = onZoomChanged,
            onRowLongClick = onRowLongClick,
            modifier = Modifier.fillMaxSize(),
        )

        if (showPdfButton) {
            ExtendedFloatingActionButton(
                onClick = onGeneratePdfClick,
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(Dimens.SpacingL),
                containerColor = MyTheme.colors.primary,
                contentColor = MyTheme.colors.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = stringResource(R.string.archive_month_pdf_fab_label),
                    )
                },
                text = {
                    MyAppText(
                        text = stringResource(R.string.archive_month_pdf_fab_label),
                        color = MyTheme.colors.onPrimary,
                    )
                },
            )
        }
    }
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
                showPdfButton = true,
            )
        }
    }
}
