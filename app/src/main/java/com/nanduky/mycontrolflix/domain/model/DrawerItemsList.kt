package com.nanduky.mycontrolflix.domain.model

import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DrawerItemsList
 * Fecha de creación: 27/08/2025 a las 16:46
 */

// Lista de los elementos del menú lateral
object DrawerItemsList {
    val items = listOf(
        DrawerItem(title = "Inicio", iconResId = R.drawable.ic_home),
        DrawerItem(title = "Mes actual", iconResId = R.drawable.ic_document),
        DrawerItem(title = "Archivo", iconResId = R.drawable.ic_archive),
        DrawerItem(title = " Precio dietas", iconResId = R.drawable.ic_dinner)
    )
}