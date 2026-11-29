package com.nanduky.mycontrolflix.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.model.MenuItemSettings
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.SetStatusBarColor

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppTopAppBar.kt
 * Fecha de creación:???
 * Composable para la barra de navegación superior
 *
 * Revisado
 */

/**
 * Barra de navegación superior personalizada para la aplicación.
 * Gestiona el menú lateral, el título, acciones personalizadas y el menú de ajustes.
 *
 * @param title Título a mostrar en la barra.
 * @param onOpenDrawer Acción para abrir el menú lateral.
 * @param navigationIcon Icono opcional para sustituir al de menú por defecto.
 * @param actions Bloque para añadir iconos de acción adicionales.
 * @param onOpenSettings Acción para abrir el desplegable de ajustes.
 * @param onNavigateToSettings Acción al pulsar en la opción de ajustes del menú.
 * @param expandedSettings Estado de visibilidad del menú de ajustes.
 * @param onDismissSettings Acción para cerrar el menú de ajustes.
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppTopAppBar(
    title: String,
    onOpenDrawer: () -> Unit,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    onOpenSettings: () -> Unit,
    onNavigateToSettings: () -> Unit,
    expandedSettings: Boolean,
    onDismissSettings: () -> Unit,
) {
    SetStatusBarColor(color = MyTheme.colors.secondary, darkIcons = false)

    val menuItemSettings =
        remember(onNavigateToSettings) {
            listOf(
                MenuItemSettings(
                    textRes = R.string.appbar_item_settings,
                    icon = Icons.Default.ChevronRight,
                    onClick = onNavigateToSettings,
                ),
            )
        }

    TopAppBar(
        title = {
            MyAppText(
                text = title,
                fontSize = Dimens.FontSize2XL,
                fontWeight = FontWeight.Bold,
                color = MyTheme.colors.onSecondary,
            )
        },
        navigationIcon = {
            if (navigationIcon != null) {
                navigationIcon()
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_menu),
                    contentDescription = stringResource(R.string.appbar_description_menu),
                    modifier =
                        Modifier
                            .clickable { onOpenDrawer() }
                            .padding(start = Dimens.SpacingL, end = Dimens.SpacingL),
                    tint = MyTheme.colors.onSecondary,
                )
            }
        },
        actions = {
            actions() // Acciones que vienen de fuera del top app bar

            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_options),
                    contentDescription = stringResource(R.string.appbar_description_settings),
                    modifier =
                        Modifier
                            .clickable { onOpenSettings() }
                            .padding(end = Dimens.SpacingL),
                    tint = MyTheme.colors.onSecondary,
                )

                MyAppMenuAjustes(
                    modifier = Modifier,
                    expandedSettings = expandedSettings,
                    onDismiss = onDismissSettings,
                    menuList = menuItemSettings,
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MyTheme.colors.secondary,
                titleContentColor = MyTheme.colors.onBackground,
                navigationIconContentColor = MyTheme.colors.onBackground,
                actionIconContentColor = MyTheme.colors.onBackground,
            ),
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MyAppTopAppBarPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface {
            MyAppTopAppBar(
                title = "Control Flix",
                onOpenDrawer = {},
                onOpenSettings = {},
                onNavigateToSettings = {},
                expandedSettings = false,
                onDismissSettings = {},
            )
        }
    }
}
