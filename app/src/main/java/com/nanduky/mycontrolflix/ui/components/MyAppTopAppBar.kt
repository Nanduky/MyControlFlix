package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.MenuItemSettings
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.SetStatusBarColor


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppTopAppBar.kt
 * Fecha de creación: ???
 * Composable para la barra de navegación superior
 *
 * Revisado
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Barra de navegación superior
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


    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme
    SetStatusBarColor(color = myColors.background, darkIcons = false)

    val menuItemSettings = listOf(
        MenuItemSettings(
            text = stringResource(R.string.appbar_item_settings),
            icon = Icons.Default.ChevronRight,
            onClick = onNavigateToSettings
        )
    )


    TopAppBar(
        title = {
            MyAppText(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            if (navigationIcon != null) {
                navigationIcon()
            } else {

                Icon(
                    painter = painterResource(R.drawable.ic_menu),
                    contentDescription = stringResource(R.string.appbar_description_menu),
                    modifier = Modifier
                        .clickable { onOpenDrawer() }
                        .padding(start = Dimens.SpacingNormal, end = Dimens.SpacingNormal)
                )
            }
        },
        actions = {
            actions() // Acciones que vienen de fuera del top app bar

            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_options),
                    contentDescription = stringResource(R.string.appbar_description_settings),
                    modifier = Modifier
                        .clickable { onOpenSettings() }
                        .padding(end = Dimens.SpacingNormal)
                )

                MyAppMenuAjustes(
                    modifier = Modifier,
                    expandedSettings = expandedSettings,
                    onDismiss = onDismissSettings,
                    menuList = menuItemSettings,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = myColors.secondary,
            titleContentColor = myColors.onBackground,
            navigationIconContentColor = myColors.onBackground,
            actionIconContentColor = myColors.onBackground
        )
    )
}



