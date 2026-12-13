package com.nanduky.mycontrolflix.view.screens.settings

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.ChangelogDialog
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SettingsScreen
 * Fecha de creación: 05/09/2025 a las 21:35
 * Fecha de revisión: 13/12/2026
 *
 * Pantalla para los ajustes de la aplicación.
 */

@Composable
fun MySettingScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    onBottomBarChange: (@Composable () -> Unit) -> Unit = {},
) {
    SettingsContent(modifier = modifier)
}

@Composable
fun SettingsContent(modifier: Modifier = Modifier) {
    var showChangelogHistory by rememberSaveable { mutableStateOf(false) }

    if (showChangelogHistory) {
        ChangelogDialog(
            onDismiss = { showChangelogHistory = false },
            showAllVersions = true,
        )
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(Dimens.SpacingXL),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXL),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.SpacingL),
                colors = CardDefaults.cardColors(containerColor = MyTheme.colors.surface),
                border = BorderStroke(1.dp, MyTheme.colors.primary.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(Dimens.Spacing2XL),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = stringResource(R.string.settings_screen_coming_soon_title),
                        tint = MyTheme.colors.primary,
                        modifier = Modifier.size(Dimens.FabIconSize),
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingL))
                    MyAppText(
                        text = stringResource(R.string.settings_screen_coming_soon_title),
                        fontSize = Dimens.FontSizeXL,
                        fontWeight = FontWeight.Bold,
                        color = MyTheme.colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingS))
                    MyAppText(
                        text = stringResource(R.string.settings_screen_coming_soon_subtitle),
                        fontSize = Dimens.FontSizeS,
                        color = MyTheme.colors.onSurface.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { showChangelogHistory = true },
            ) {
                MyAppStyleButton(
                    text = stringResource(R.string.settings_changelog_button),
                )
            }

            MyAppText(
                text =
                    stringResource(
                        R.string.settings_current_version_label,
                        ChangelogProvider.CURRENT_VERSION_NAME,
                    ),
                fontSize = Dimens.FontSizeXS,
                color = MyTheme.colors.onBackground.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsContent()
        }
    }
}
