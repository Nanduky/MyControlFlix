package com.nanduky.mycontrolflix.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import com.nanduky.mycontrolflix.ui.model.ChangelogRelease
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ChangelogDialog.kt
 * Fecha de creación: 13/12/2026 a las 15:57
 * Fecha de revisión: 13/12/2026
 *
 * Diálogo reutilizable para mostrar las novedades de la última versión
 * o el historial completo de cambios de la aplicación.
 */

@Composable
fun ChangelogDialog(
    onDismiss: () -> Unit,
    showAllVersions: Boolean = false,
) {
    val releasesToShow: List<ChangelogRelease> =
        if (showAllVersions) {
            ChangelogProvider.releases
        } else {
            listOf(ChangelogProvider.latestRelease)
        }

    val dialogTitle =
        if (showAllVersions) {
            stringResource(R.string.changelog_dialog_history_title)
        } else {
            stringResource(
                R.string.changelog_dialog_title,
                ChangelogProvider.latestRelease.versionName,
            )
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MyTheme.colors.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
            ) {
                Icon(
                    imageVector = Icons.Rounded.NewReleases,
                    contentDescription = null,
                    tint = MyTheme.colors.primary,
                )
                MyAppText(
                    text = dialogTitle,
                    fontSize = Dimens.FontSizeL,
                    fontWeight = FontWeight.Bold,
                    color = MyTheme.colors.onSurface,
                )
            }
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingM),
            ) {
                releasesToShow.forEachIndexed { index, release ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXS),
                    ) {
                        MyAppText(
                            text = "v${release.versionName} (${release.releaseDate})",
                            fontSize = Dimens.FontSizeM,
                            fontWeight = FontWeight.Bold,
                            color = MyTheme.colors.primary,
                        )
                        release.features.forEach { featureResId ->
                            MyAppText(
                                text = stringResource(featureResId),
                                fontSize = Dimens.FontSizeS,
                                color = MyTheme.colors.onSurface,
                            )
                        }
                    }
                    if (index < releasesToShow.lastIndex) {
                        Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                        HorizontalDivider(color = MyTheme.colors.onSurface.copy(alpha = 0.15f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                MyAppText(
                    text = stringResource(R.string.changelog_dialog_button_ok),
                    fontWeight = FontWeight.Bold,
                    color = MyTheme.colors.primary,
                )
            }
        },
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChangelogDialogLatestPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Box(modifier = Modifier.size(width = 400.dp, height = 650.dp)) {
            ChangelogDialog(
                onDismiss = {},
                showAllVersions = false,
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChangelogDialogHistoryPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Box(modifier = Modifier.size(width = 400.dp, height = 700.dp)) {
            ChangelogDialog(
                onDismiss = {},
                showAllVersions = true,
            )
        }
    }
}
