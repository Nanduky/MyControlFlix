package com.nanduky.mycontrolflix.view.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppFABHome
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.composables.DatePickerBridge
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import kotlinx.coroutines.flow.collectLatest

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreen.kt
 * Fecha de creación: 26/07/2025 a las 11:19
 * Fecha de revisión: 26/12/2026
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
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val resources = LocalResources.current

    LaunchedEffect(othersActivityViewModel) {
        othersActivityViewModel.eventFlow.collectLatest { event ->
            when (event) {
                is OthersActivityEvent.ShowSnackbar -> {
                    val msg =
                        if (event.args.isEmpty()) {
                            context.getString(event.messageResId)
                        } else {
                            context.getString(event.messageResId, *event.args.toTypedArray())
                        }
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                }

                is OthersActivityEvent.ShowPluralSnackbar -> {
                    val msg =
                        resources.getQuantityString(
                            event.pluralResId,
                            event.count,
                            event.count,
                        )
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                }
            }
        }
    }

    OthersActivityContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onItemSelected = othersActivityViewModel::onItemSelectedChange,
        onVacacionesStartDateSelected = othersActivityViewModel::onVacacionesStartDateSelected,
        onVacacionesEndDateSelected = othersActivityViewModel::onVacacionesEndDateSelected,
        onToggleVacationDay = othersActivityViewModel::onToggleVacationDay,
        onConfirmVacaciones = othersActivityViewModel::onConfirmVacaciones,
        onDismissVacacionesDialog = othersActivityViewModel::onDismissVacacionesDialog,
        onBajaStartDateSelected = othersActivityViewModel::onBajaStartDateSelected,
        onBajaEndDateSelected = othersActivityViewModel::onBajaEndDateSelected,
        onToggleBajaDay = othersActivityViewModel::onToggleBajaDay,
        onConfirmBaja = othersActivityViewModel::onConfirmBaja,
        onDismissBajaDialog = othersActivityViewModel::onDismissBajaDialog,
        onFestivoDateSelected = othersActivityViewModel::onFestivoDateSelected,
        onTipoFestivoSelected = othersActivityViewModel::onTipoFestivoSelected,
        onFestivoCustomDescripcionChanged = othersActivityViewModel::onFestivoCustomDescripcionChanged,
        onConfirmFestivo = othersActivityViewModel::onConfirmFestivo,
        onDismissFestivoDialog = othersActivityViewModel::onDismissFestivoDialog,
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
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onVacacionesStartDateSelected: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onVacacionesEndDateSelected: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onToggleVacationDay: (String) -> Unit = {},
    onConfirmVacaciones: () -> Unit = {},
    onDismissVacacionesDialog: () -> Unit = {},
    onBajaStartDateSelected: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onBajaEndDateSelected: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onToggleBajaDay: (String) -> Unit = {},
    onConfirmBaja: () -> Unit = {},
    onDismissBajaDialog: () -> Unit = {},
    onFestivoDateSelected: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onTipoFestivoSelected: (EnumTipoFestivo) -> Unit = {},
    onFestivoCustomDescripcionChanged: (String) -> Unit = {},
    onConfirmFestivo: () -> Unit = {},
    onDismissFestivoDialog: () -> Unit = {},
) {
    if (uiState.showVacacionesDialog) {
        VacacionesRangeDialog(
            uiState = uiState,
            onStartDateSelected = onVacacionesStartDateSelected,
            onEndDateSelected = onVacacionesEndDateSelected,
            onToggleVacationDay = onToggleVacationDay,
            onConfirm = onConfirmVacaciones,
            onDismiss = onDismissVacacionesDialog,
        )
    }
    if (uiState.showBajaDialog) {
        BajaRangeDialog(
            uiState = uiState,
            onStartDateSelected = onBajaStartDateSelected,
            onEndDateSelected = onBajaEndDateSelected,
            onToggleBajaDay = onToggleBajaDay,
            onConfirm = onConfirmBaja,
            onDismiss = onDismissBajaDialog,
        )
    }
    if (uiState.showFestivoDialog) {
        FestivoDialog(
            uiState = uiState,
            onDateSelected = onFestivoDateSelected,
            onTipoSelected = onTipoFestivoSelected,
            onCustomDescripcionChanged = onFestivoCustomDescripcionChanged,
            onConfirm = onConfirmFestivo,
            onDismiss = onDismissFestivoDialog,
        )
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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

@Composable
private fun VacacionesRangeDialog(
    uiState: OthersActivityUiState,
    onStartDateSelected: (Int, Int, Int) -> Unit,
    onEndDateSelected: (Int, Int, Int) -> Unit,
    onToggleVacationDay: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val checkedDays = uiState.candidateVacationDays.filter { it.isChecked }
    val conflictCount = checkedDays.count { it.hasExistingData }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MyTheme.colors.surface,
        title = {
            MyAppText(
                text = stringResource(R.string.others_activity_vacaciones_dialog_title),
                fontSize = Dimens.FontSizeL,
                fontWeight = FontWeight.Bold,
                color = MyTheme.colors.onSurface,
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
                ) {
                    DateRangeSelectorColumn(
                        label = stringResource(R.string.others_activity_vacaciones_start_date),
                        dateText = uiState.vacacionesStartDate,
                        dateMillis = uiState.vacacionesStartMillis,
                        onDateSelected = onStartDateSelected,
                        modifier = Modifier.weight(1f),
                    )
                    DateRangeSelectorColumn(
                        label = stringResource(R.string.others_activity_vacaciones_end_date),
                        dateText = uiState.vacacionesEndDate,
                        dateMillis = uiState.vacacionesEndMillis,
                        onDateSelected = onEndDateSelected,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.SpacingM))
                when {
                    uiState.isInvalidVacacionesRange -> {
                        MyAppText(
                            text = stringResource(R.string.others_activity_vacaciones_invalid_range),
                            fontSize = Dimens.FontSizeS,
                            color = MyTheme.colors.error,
                        )
                    }

                    uiState.candidateVacationDays.isEmpty() -> {
                        MyAppText(
                            text = stringResource(R.string.others_activity_vacaciones_empty_range),
                            fontSize = Dimens.FontSizeS,
                            color = MyTheme.colors.onSurface.copy(alpha = 0.75f),
                        )
                    }

                    else -> {
                        MyAppText(
                            text =
                                stringResource(
                                    R.string.others_activity_vacaciones_preview_header,
                                    checkedDays.size,
                                ),
                            fontSize = Dimens.FontSizeS,
                            fontWeight = FontWeight.Bold,
                            color = MyTheme.colors.onSurface,
                        )
                        MyAppText(
                            text = stringResource(R.string.others_activity_vacaciones_preview_hint),
                            fontSize = Dimens.FontSizeXS,
                            color = MyTheme.colors.onSurface.copy(alpha = 0.7f),
                        )
                        if (conflictCount > 0) {
                            Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                            MyAppText(
                                text =
                                    stringResource(
                                        R.string.others_activity_vacaciones_conflict_warning,
                                        conflictCount,
                                    ),
                                fontSize = Dimens.FontSizeXS,
                                color = MyTheme.colors.error,
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.SpacingS))
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                            items(uiState.candidateVacationDays, key = { it.fecha }) { day ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleVacationDay(day.fecha) }
                                            .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = day.isChecked,
                                        onCheckedChange = { onToggleVacationDay(day.fecha) },
                                        colors =
                                            CheckboxDefaults.colors(
                                                checkedColor = MyTheme.colors.primary,
                                                uncheckedColor = MyTheme.colors.onSurface,
                                            ),
                                    )
                                    MyAppText(
                                        text = "${day.fecha} (${day.diaSemana})",
                                        fontSize = Dimens.FontSizeS,
                                        color = MyTheme.colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = checkedDays.isNotEmpty() && !uiState.isInvalidVacacionesRange && !uiState.isSaving,
            ) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_confirm),
                    color =
                        if (checkedDays.isNotEmpty() && !uiState.isInvalidVacacionesRange) {
                            MyTheme.colors.primary
                        } else {
                            MyTheme.colors.onSurface.copy(alpha = 0.38f)
                        },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_cancel),
                    color = MyTheme.colors.onSurface,
                )
            }
        },
    )
}

@Composable
private fun BajaRangeDialog(
    uiState: OthersActivityUiState,
    onStartDateSelected: (Int, Int, Int) -> Unit,
    onEndDateSelected: (Int, Int, Int) -> Unit,
    onToggleBajaDay: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val checkedDays = uiState.candidateBajaDays.filter { it.isChecked }
    val conflictCount = checkedDays.count { it.hasExistingData }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MyTheme.colors.surface,
        title = {
            MyAppText(
                text = stringResource(R.string.others_activity_baja_dialog_title),
                fontSize = Dimens.FontSizeL,
                fontWeight = FontWeight.Bold,
                color = MyTheme.colors.onSurface,
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
                ) {
                    DateRangeSelectorColumn(
                        label = stringResource(R.string.others_activity_baja_start_date),
                        dateText = uiState.bajaStartDate,
                        dateMillis = uiState.bajaStartMillis,
                        onDateSelected = onStartDateSelected,
                        modifier = Modifier.weight(1f),
                    )
                    DateRangeSelectorColumn(
                        label = stringResource(R.string.others_activity_baja_end_date),
                        dateText = uiState.bajaEndDate,
                        dateMillis = uiState.bajaEndMillis,
                        onDateSelected = onEndDateSelected,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.SpacingM))
                when {
                    uiState.isInvalidBajaRange -> {
                        MyAppText(
                            text = stringResource(R.string.others_activity_baja_invalid_range),
                            fontSize = Dimens.FontSizeS,
                            color = MyTheme.colors.error,
                        )
                    }

                    else -> {
                        MyAppText(
                            text =
                                stringResource(
                                    R.string.others_activity_baja_preview_header,
                                    checkedDays.size,
                                ),
                            fontSize = Dimens.FontSizeS,
                            fontWeight = FontWeight.Bold,
                            color = MyTheme.colors.onSurface,
                        )
                        MyAppText(
                            text = stringResource(R.string.others_activity_baja_preview_hint),
                            fontSize = Dimens.FontSizeXS,
                            color = MyTheme.colors.onSurface.copy(alpha = 0.7f),
                        )
                        if (conflictCount > 0) {
                            Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                            MyAppText(
                                text =
                                    stringResource(
                                        R.string.others_activity_baja_conflict_warning,
                                        conflictCount,
                                    ),
                                fontSize = Dimens.FontSizeXS,
                                color = MyTheme.colors.error,
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.SpacingS))
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                            items(uiState.candidateBajaDays, key = { it.fecha }) { day ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleBajaDay(day.fecha) }
                                            .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = day.isChecked,
                                        onCheckedChange = { onToggleBajaDay(day.fecha) },
                                        colors =
                                            CheckboxDefaults.colors(
                                                checkedColor = MyTheme.colors.primary,
                                                uncheckedColor = MyTheme.colors.onSurface,
                                            ),
                                    )
                                    MyAppText(
                                        text = "${day.fecha} (${day.diaSemana})",
                                        fontSize = Dimens.FontSizeS,
                                        color = MyTheme.colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = checkedDays.isNotEmpty() && !uiState.isInvalidBajaRange && !uiState.isSaving,
            ) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_confirm),
                    color =
                        if (checkedDays.isNotEmpty() && !uiState.isInvalidBajaRange) {
                            MyTheme.colors.primary
                        } else {
                            MyTheme.colors.onSurface.copy(alpha = 0.38f)
                        },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_cancel),
                    color = MyTheme.colors.onSurface,
                )
            }
        },
    )
}

@Composable
private fun FestivoDialog(
    uiState: OthersActivityUiState,
    onDateSelected: (Int, Int, Int) -> Unit,
    onTipoSelected: (EnumTipoFestivo) -> Unit,
    onCustomDescripcionChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MyTheme.colors.surface,
        title = {
            MyAppText(
                text = stringResource(R.string.others_activity_festivo_dialog_title),
                fontSize = Dimens.FontSizeL,
                fontWeight = FontWeight.Bold,
                color = MyTheme.colors.onSurface,
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                DateRangeSelectorColumn(
                    label = stringResource(R.string.others_activity_festivo_date_label),
                    dateText = uiState.festivoDate,
                    dateMillis = uiState.festivoMillis,
                    onDateSelected = onDateSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingM))
                MyAppText(
                    text = stringResource(R.string.others_activity_festivo_type_label),
                    fontSize = Dimens.FontSizeS,
                    fontWeight = FontWeight.Bold,
                    color = MyTheme.colors.onSurface,
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                EnumTipoFestivo.entries.forEach { tipo ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onTipoSelected(tipo) }
                                .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.selectedTipoFestivo == tipo,
                            onClick = { onTipoSelected(tipo) },
                            colors =
                                RadioButtonDefaults.colors(
                                    selectedColor = MyTheme.colors.primary,
                                    unselectedColor = MyTheme.colors.onSurface,
                                ),
                        )
                        MyAppText(
                            text = stringResource(tipo.labelResId),
                            fontSize = Dimens.FontSizeS,
                            color = MyTheme.colors.onSurface,
                        )
                    }
                }
                if (uiState.selectedTipoFestivo == EnumTipoFestivo.OTRO_FESTIVO) {
                    Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                    OutlinedTextField(
                        value = uiState.festivoCustomDescripcion,
                        onValueChange = onCustomDescripcionChanged,
                        singleLine = true,
                        label = {
                            MyAppText(
                                text = stringResource(R.string.others_activity_festivo_custom_label),
                                fontSize = Dimens.FontSizeXS,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (uiState.festivoHasExistingData) {
                    Spacer(modifier = Modifier.height(Dimens.SpacingS))
                    MyAppText(
                        text = stringResource(R.string.others_activity_festivo_conflict_warning),
                        fontSize = Dimens.FontSizeXS,
                        color = MyTheme.colors.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = uiState.festivoDate.isNotBlank() && !uiState.isSaving,
            ) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_confirm),
                    color =
                        if (uiState.festivoDate.isNotBlank()) {
                            MyTheme.colors.primary
                        } else {
                            MyTheme.colors.onSurface.copy(alpha = 0.38f)
                        },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_cancel),
                    color = MyTheme.colors.onSurface,
                )
            }
        },
    )
}

@Composable
private fun DateRangeSelectorColumn(
    label: String,
    dateText: String,
    dateMillis: Long?,
    onDateSelected: (Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        MyAppText(
            text = label,
            fontSize = Dimens.FontSizeXS,
            color = MyTheme.colors.onSurface.copy(alpha = 0.75f),
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingXS))
        DatePickerBridge(
            initialDateMillis = dateMillis,
            onDateChange = onDateSelected,
        ) { openPicker ->
            Box(modifier = Modifier.clickable { openPicker() }) {
                MyAppStyleButton(
                    text =
                        dateText.ifBlank {
                            stringResource(R.string.others_activity_vacaciones_select_date)
                        },
                    fontSize = Dimens.FontSizeS,
                )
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

