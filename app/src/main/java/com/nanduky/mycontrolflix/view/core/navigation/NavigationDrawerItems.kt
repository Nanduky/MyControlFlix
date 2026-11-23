package com.nanduky.mycontrolflix.view.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * @author Fernando Piñón (nanduky)
 * Archivo: NavigationDrawerItems.kt
 * Fecha de creación: 27/08/2025 a las 16:46
 * Fecha de revisión: 23/11/2026.
 *
 */

/**
 * Clase que representa un item del menú lateral deslizante
 * @property destination Destino de navegación asociado al item
 * @property titleResId Título del item
 * @property iconResId Icono del item
 */
data class NavDrawerItemModel(
    val destination: NavigationDestinations,
    @param:StringRes val titleResId: Int,
    @param:DrawableRes val iconResId: Int,
)

/**
 * Contiene los datos estáticos para los elementos del menú de navegación lateral (Drawer).
 */
object NavigationDrawerItems {
    val menuItems =
        listOf(
            NavDrawerItemModel(
                destination = NavigationDestinations.Home(),
                titleResId = R.string.dataset_drawer_menu_home,
                iconResId = R.drawable.ic_home,
            ),
            NavDrawerItemModel(
                destination = NavigationDestinations.Document,
                titleResId = R.string.dataset_drawer_menu_document,
                iconResId = R.drawable.ic_document,
            ),
            NavDrawerItemModel(
                destination = NavigationDestinations.Archive,
                titleResId = R.string.dataset_drawer_menu_archive,
                iconResId = R.drawable.ic_archive,
            ),
            NavDrawerItemModel(
                destination = NavigationDestinations.DietsYears,
                titleResId = R.string.dataset_drawer_menu_price_diets,
                iconResId = R.drawable.ic_dinner,
            ),
        )
}

