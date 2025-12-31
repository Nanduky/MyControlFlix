package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations

/*
* Autor: Fernando Piñón (nanduky)
* Archivo: NavItem.kt
* Fecha de creación: 24/08/2025 a las 23:07
* Descripción: Modelo de datos para los elementos de la
* barra de navegación (NavigationBar). Zona de abajo.
*
*/

/**
 * Modelo de datos para un elemento de la barra de navegación inferior (NavigationBar).
 *
 * @param route La ruta de navegación única para este destino.
 * @param labelResId El ID del recurso de string para la etiqueta de texto (ej. R.string.home).
 * @param iconResId El ID del recurso de drawable para el icono (ej. R.drawable.ic_home).
 */
data class NavItem(
    val route: NavigationDestinations,
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int
)

