package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations

/**
 * Autor: Fernando Piñón
 * Archivo: DrawerItem
 * Fecha de creación: 10/07/2025 a las 20:43
 * Para los Items del menú lateral deslizante
 *
 * Revisado
 */
/**
 * Clase que representa un item del menú lateral deslizante
 * @param destination Destino de navegación asociado al item
 * @param title Título del item
 * @param iconResId Icono del item
 */


data class DrawerItem(
    val destination: NavigationDestinations,
    @param:StringRes val title: Int,
    @param:DrawableRes val iconResId: Int
)

