package com.nanduky.mycontrolflix.view.core.navigation

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DrawerItem

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationDrawerItems.kt
 * Fecha de creación: 27/08/2025 a las 16:46
 *
 */
/**
 * Contiene los datos estáticos para los elementos del menú de navegación lateral (Drawer).
 */

// Lista de los elementos del menú lateral
object DefaultDrawerItems {
    val mainMenuItems = listOf(
        DrawerItem(
            destination = NavigationDestinations.Home(),
            title = R.string.dataset_drawer_menu_home,
            iconResId = R.drawable.ic_home
        ),
        DrawerItem(
            destination = NavigationDestinations.DrawerDocument,
            title = R.string.dataset_drawer_menu_document,
            iconResId = R.drawable.ic_document
        ),
        DrawerItem(
            destination = NavigationDestinations.DrawerArchive,
            title = R.string.dataset_drawer_menu_archive,
            iconResId = R.drawable.ic_archive
        ),
        DrawerItem(
            destination = NavigationDestinations.DrawerDietsAnios,
            title = R.string.dataset_drawer_menu_price_diets,
            iconResId = R.drawable.ic_dinner
        )
    )
}


