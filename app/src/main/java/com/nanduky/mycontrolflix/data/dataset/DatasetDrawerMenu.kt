package com.nanduky.mycontrolflix.data.dataset

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DrawerItem

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatasetDrawerMenu
 * Fecha de creación: 27/08/2025 a las 16:46
 *
 *Revisado
 */


// Lista de los elementos del menú lateral
object DefaultDrawerItems {
    val mainMenuItems = listOf(
        DrawerItem(title = "Inicio", iconResId = R.drawable.ic_home),
        DrawerItem(title = "Mes actual", iconResId = R.drawable.ic_document),
        DrawerItem(title = "Archivo", iconResId = R.drawable.ic_archive),
        DrawerItem(title = " Precio dietas", iconResId = R.drawable.ic_dinner)
    )
}