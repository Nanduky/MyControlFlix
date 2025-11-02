package com.nanduky.mycontrolflix.carpetabasuraparaborrar.dataset

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DrawerItem

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatasetDrawerMenu.kt
 * Fecha de creación: 27/08/2025 a las 16:46
 *
 */
/**
 * Contiene los datos estáticos para los elementos del menú de navegación lateral (Drawer).
 */

// Lista de los elementos del menú lateral
object DefaultDrawerItems {

    // Definir las rutas como constantes
    const val ROUTE_HOME = "home"
    const val ROUTE_DOCUMENT = "document"
    const val ROUTE_ARCHIVE = "archive"
    const val ROUTE_DIETS = "diets"

    val mainMenuItems = listOf(
        DrawerItem(
            route = ROUTE_HOME,
            title = R.string.dataset_drawer_menu_home,
            iconResId = R.drawable.ic_home
        ),
        DrawerItem(
            route = ROUTE_DOCUMENT,
            title = R.string.dataset_drawer_menu_document,
            iconResId = R.drawable.ic_document
        ),
        DrawerItem(
            route = ROUTE_ARCHIVE,
            title = R.string.dataset_drawer_menu_archive,
            iconResId = R.drawable.ic_archive
        ),
        DrawerItem(
            route = ROUTE_DIETS,
            title = R.string.dataset_drawer_menu_price_diets,
            iconResId = R.drawable.ic_dinner
        )
    )
}


