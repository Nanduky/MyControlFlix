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

    // Definir las rutas como constantes
    const val ROUTE_HOME = "home"
    const val ROUTE_DOCUMENT = "document"
    const val ROUTE_ARCHIVE = "archive"
    const val ROUTE_DIETS = "diets"

    val mainMenuItems = listOf(
        DrawerItem(route = ROUTE_HOME,title = "Inicio", iconResId = R.drawable.ic_home),
        DrawerItem(route = ROUTE_DOCUMENT, title = "Mes actual", iconResId = R.drawable.ic_document),
        DrawerItem(route = ROUTE_ARCHIVE, title = "Archivo", iconResId = R.drawable.ic_archive),
        DrawerItem(route = ROUTE_DIETS, title = "Precio dietas", iconResId = R.drawable.ic_dinner)
    )
}


