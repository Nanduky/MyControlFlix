package com.nanduky.mycontrolflix.view.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * @author Fernando Piñón (nanduky)
 * Archivo: NavigationDrawerItems.kt
 * Fecha de creación: 27/08/2025 a las 16:46
 *
 */


/**
 * Clase que representa un item del menú lateral deslizante
 * @property destination Destino de navegación asociado al item
 * @property titleResId Título del item
 * @property iconResId Icono del item
 */
data class NavigationDrawerItem(
    val destination: NavigationDestinations,
    @param:StringRes val titleResId: Int,
    @param:DrawableRes val iconResId: Int
)

/**
 * Contiene los datos estáticos para los elementos del menú de navegación lateral (Drawer).
 */
// Lista de los elementos del menú lateral
object NavigationDrawerItems {
    val menuItems = listOf(
        NavigationDrawerItem(
            destination = NavigationDestinations.Home(),
            titleResId = R.string.dataset_drawer_menu_home,
            iconResId = R.drawable.ic_home
        ),
        NavigationDrawerItem(
            destination = NavigationDestinations.DrawerDocument,
            titleResId = R.string.dataset_drawer_menu_document,
            iconResId = R.drawable.ic_document
        ),
        NavigationDrawerItem(
            destination = NavigationDestinations.DrawerArchive,
            titleResId = R.string.dataset_drawer_menu_archive,
            iconResId = R.drawable.ic_archive
        ),
        NavigationDrawerItem(
            destination = NavigationDestinations.DrawerDietsAnios,
            titleResId = R.string.dataset_drawer_menu_price_diets,
            iconResId = R.drawable.ic_dinner
        )
    )
}


