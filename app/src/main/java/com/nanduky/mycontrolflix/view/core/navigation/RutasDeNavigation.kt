package com.nanduky.mycontrolflix.view.core.navigation

import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Rutas.kt
 * Fecha de creación: 12/10/2025 a las 22:04
 *
 */
/**
 * Define un tipo cerrado para todas las posibles rutas de navegación de la app.
 */
sealed interface RutasDeNavigation {
    val id: String

    @Serializable
    data object Home: RutasDeNavigation{
        override val id: String = "home"
    }

    @Serializable
    data object OtherActivity: RutasDeNavigation{
        override val id = "other_Activity"
    }

    @Serializable
    data object DrawerDocument: RutasDeNavigation{
        override val id: String = "drawer_document"
    }

    @Serializable
    data object DrawerArchive : RutasDeNavigation {
        override val id: String = "drawer_archive"
    }

    @Serializable
    data object SettingsObj: RutasDeNavigation{
        override val id: String = "settings_obj"
    }
    @Serializable
    data object DrawerDietsAnios : RutasDeNavigation{
        override val id: String = "drawer_diets_anios"

    }
}


