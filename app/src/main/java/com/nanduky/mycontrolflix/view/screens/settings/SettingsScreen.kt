package com.nanduky.mycontrolflix.view.screens.settings

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.ChangelogDialog
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SettingsScreen
 * Fecha de creación: 05/09/2025 a las 21:35
 * Fecha de revisión: 25/12/2026
 *
 * Pantalla para los ajustes de la aplicación.
 */

@Suppress("UNUSED_PARAMETER")
@Composable
fun MySettingScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    onBottomBarChange: (@Composable () -> Unit) -> Unit = {},
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        modifier = modifier,
        uiState = uiState,
        onUserNameChange = settingsViewModel::onUserNameInputChange,
        onSaveUserName = settingsViewModel::onSaveUserName,
        generateBackupJson = settingsViewModel::generateBackupJson,
        onExportCompleted = settingsViewModel::onExportCompleted,
        onBackupFileSelected = settingsViewModel::onBackupFileSelected,
        onDismissRestoreDialog = settingsViewModel::onDismissRestoreDialog,
        onConfirmRestoreBackup = settingsViewModel::onConfirmRestoreBackup,
        clearBackupMessages = settingsViewModel::clearBackupMessages,
    )
}

@Composable
fun SettingsContent(
    modifier: Modifier = Modifier,
    uiState: SettingsUiState = SettingsUiState(),
    onUserNameChange: (String) -> Unit = {},
    onSaveUserName: () -> Unit = {},
    generateBackupJson: suspend () -> String? = { null },
    onExportCompleted: (Boolean) -> Unit = {},
    onBackupFileSelected: (String) -> Unit = {},
    onDismissRestoreDialog: () -> Unit = {},
    onConfirmRestoreBackup: () -> Unit = {},
    clearBackupMessages: () -> Unit = {},
) {
    var showChangelogHistory by rememberSaveable { mutableStateOf(false) }
    var showDriverNameDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Launcher SAF para EXPORTAR (.json)
    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val jsonText = generateBackupJson()
                    if (jsonText != null) {
                        try {
                            context.contentResolver.openOutputStream(uri)?.use { output ->
                                output.write(jsonText.toByteArray())
                            }
                            onExportCompleted(true)
                        } catch (_: Exception) {
                            onExportCompleted(false)
                        }
                    }
                }
            }
        }

    // Launcher SAF para IMPORTAR (.json)
    val importLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                try {
                    val jsonText =
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            input.bufferedReader().readText()
                        } ?: ""
                    onBackupFileSelected(jsonText)
                } catch (_: Exception) {
                    onBackupFileSelected("")
                }
            }
        }

    // Temporizador para auto-limpiar el mensaje de confirmación a los 2.5 s
    LaunchedEffect(uiState.backupSuccessMessage, uiState.backupErrorMessage) {
        if (uiState.backupSuccessMessage != null || uiState.backupErrorMessage != null) {
            delay(2500.milliseconds)
            clearBackupMessages()
        }
    }

    // Diálogo de confirmación previa antes de restaurar
    val pendingBackup = uiState.pendingRestoreBackup
    if (pendingBackup != null) {
        AlertDialog(
            onDismissRequest = onDismissRestoreDialog,
            containerColor = MyTheme.colors.surface,
            title = {
                MyAppText(
                    text = stringResource(R.string.settings_backup_import_title),
                    fontSize = Dimens.FontSizeL,
                    fontWeight = FontWeight.Bold,
                    color = MyTheme.colors.onSurface,
                )
            },
            text = {
                MyAppText(
                    text =
                        stringResource(
                            R.string.settings_backup_restore_dialog_message,
                            pendingBackup.createdAt,
                            pendingBackup.dias.size,
                        ),
                    fontSize = Dimens.FontSizeXS,
                    color = MyTheme.colors.onSurface.copy(alpha = 0.85f),
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRestoreBackup) {
                    MyAppText(
                        text = stringResource(R.string.my_dialogs_confirm),
                        fontWeight = FontWeight.Bold,
                        color = MyTheme.colors.primary,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestoreDialog) {
                    MyAppText(
                        text = stringResource(R.string.my_dialogs_cancel),
                        color = MyTheme.colors.onSurface,
                    )
                }
            },
        )
    }

    if (showChangelogHistory) {
        ChangelogDialog(
            onDismiss = { showChangelogHistory = false },
            showAllVersions = true,
        )
    }

    if (showDriverNameDialog) {
        AlertDialog(
            onDismissRequest = { showDriverNameDialog = false },
            containerColor = MyTheme.colors.surface,
            title = {
                MyAppText(
                    text = stringResource(R.string.settings_driver_name_title),
                    fontSize = Dimens.FontSizeL,
                    fontWeight = FontWeight.Bold,
                    color = MyTheme.colors.onSurface,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingS)) {
                    MyAppText(
                        text = stringResource(R.string.settings_driver_name_description),
                        fontSize = Dimens.FontSizeXS,
                        color = MyTheme.colors.onSurface.copy(alpha = 0.75f),
                    )
                    OutlinedTextField(
                        value = uiState.userNameInput,
                        onValueChange = onUserNameChange,
                        singleLine = true,
                        label = {
                            MyAppText(
                                text = stringResource(R.string.settings_driver_name_hint),
                                fontSize = Dimens.FontSizeXS,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveUserName()
                        showDriverNameDialog = false
                    },
                ) {
                    MyAppText(
                        text = stringResource(R.string.my_dialogs_confirm),
                        fontWeight = FontWeight.Bold,
                        color = MyTheme.colors.primary,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDriverNameDialog = false }) {
                    MyAppText(
                        text = stringResource(R.string.my_dialogs_cancel),
                        color = MyTheme.colors.onSurface,
                    )
                }
            },
        )
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = Dimens.SpacingM),
    ) {
        // --- SECCIÓN 1: CONDUCTOR ---
        SettingsSectionHeader(text = stringResource(R.string.settings_driver_name_title))
        SettingsSectionCard {
            SettingsRowItem(
                icon = Icons.Rounded.Person,
                iconTint = MyTheme.colors.onSurface,
                title = stringResource(R.string.settings_driver_name_title),
                valueText = uiState.savedUserName.ifBlank { stringResource(R.string.settings_driver_name_not_set) },
                onClick = {
                    onUserNameChange(uiState.savedUserName)
                    showDriverNameDialog = true
                },
            )
        }

        // --- SECCIÓN 2: COPIAS DE SEGURIDAD ---
        SettingsSectionHeader(text = stringResource(R.string.settings_backup_section_title))
        SettingsSectionCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsRowItem(
                    icon = Icons.Rounded.SaveAlt,
                    iconTint = MyTheme.colors.onSurface,
                    title = stringResource(R.string.settings_backup_export_title),
                    valueText = "",
                    onClick = {
                        val nowStr =
                            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))
                        exportLauncher.launch("mycontrolflix_backup_$nowStr.json")
                    },
                )

                HorizontalDivider(
                    color = MyTheme.colors.onBackground.copy(alpha = 0.12f),
                    modifier = Modifier.padding(horizontal = Dimens.SpacingXL),
                )

                SettingsRowItem(
                    icon = Icons.Rounded.FolderOpen,
                    iconTint = MyTheme.colors.onSurface,
                    title = stringResource(R.string.settings_backup_import_title),
                    valueText = "",
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                )
            }
        }

        // --- SECCIÓN 3: INFORMACIÓN ---
        SettingsSectionHeader(text = stringResource(R.string.settings_info_section_title))
        SettingsSectionCard {
            SettingsRowItem(
                icon = Icons.Rounded.NewReleases,
                iconTint = MyTheme.customColors.success,
                title = stringResource(R.string.settings_changelog_button),
                valueText = "v${ChangelogProvider.CURRENT_VERSION_NAME}",
                onClick = { showChangelogHistory = true },
            )
        }

        // Mensaje de feedback de exportación/restauración
        val feedbackText = uiState.backupSuccessMessage ?: uiState.backupErrorMessage
        if (feedbackText != null) {
            val feedbackColor =
                if (uiState.backupSuccessMessage != null) {
                    MyTheme.customColors.success
                } else {
                    MyTheme.colors.error
                }
            MyAppText(
                text = feedbackText,
                fontSize = Dimens.FontSizeXS,
                fontWeight = FontWeight.Medium,
                color = feedbackColor,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.SpacingXL, vertical = Dimens.SpacingL),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        MyAppText(
            text =
                stringResource(
                    R.string.settings_current_version_label,
                    ChangelogProvider.CURRENT_VERSION_NAME,
                ),
            fontSize = Dimens.FontSizeXS,
            color = MyTheme.colors.onBackground.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.SpacingL),
        )
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    MyAppText(
        text = text.uppercase(),
        fontSize = Dimens.FontSize2XS,
        fontWeight = FontWeight.Bold,
        color = MyTheme.colors.onBackground.copy(alpha = 0.85f),
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = Dimens.SpacingL,
                    top = Dimens.SpacingS,
                    bottom = Dimens.Spacing2XS,
                ),
    )
}

@Composable
private fun SettingsSectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MyTheme.colors.background.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MyTheme.colors.primary.copy(alpha = 0.4f)),
    ) {
        content()
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    valueText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = Dimens.SpacingXL, vertical = Dimens.SpacingL),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingL),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(Dimens.SpacingXL),
        )
        MyAppText(
            text = title,
            fontSize = Dimens.FontSizeXS,
            fontWeight = FontWeight.Medium,
            color = MyTheme.colors.onBackground,
            modifier = Modifier.weight(1f),
        )
        MyAppText(
            text = valueText,
            fontSize = Dimens.FontSize2XS,
            color = MyTheme.colors.onBackground.copy(alpha = 0.55f),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 130.dp),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MyTheme.colors.onBackground.copy(alpha = 0.45f),
            modifier = Modifier.size(Dimens.SpacingTopOffset),
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsContent(
                uiState =
                    SettingsUiState(
                        userNameInput = "Fernando Piñón",
                        savedUserName = "Fernando Piñón",
                    ),
            )
        }
    }
}
