package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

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
 * @param route Ruta asociada al item
 * @param title Título del item
 * @param iconResId Icono del item
 */


data class DrawerItem(val route: String, @param:StringRes val title: Int, @param:DrawableRes val iconResId: Int)

