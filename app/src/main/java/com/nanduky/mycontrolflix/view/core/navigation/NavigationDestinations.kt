package com.nanduky.mycontrolflix.view.core.navigation

import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle // <- añadido
import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationDestinations.kt
 * Fecha de creación: 12/10/2025 a las 22:04
 *
 */
/**
 * Define de forma centralizada todas las rutas de navegación de la aplicación
 * utilizando una interfaz sellada para garantizar la seguridad de tipos (type-safety).
 *
 * Cada objeto o clase dentro de esta interfaz representa una pantalla o un destino
 * navegable, y está marcado como [Serializable] para permitir que la librería
 * de Navigation Compose los pase como argumentos.
 */
@Serializable
sealed interface NavigationDestinations {
    /**
     * Ruta para la pantalla principal (Home).
     * @param dateToEdit La fecha del día a editar (ej: "25/12/2025").
     *                   Es opcional (nullable) para cuando se crea un día nuevo.
     */
    @Serializable
    data class Home(val dateToEdit: String? = null) : NavigationDestinations

    @Serializable
    data object OtherActivity : NavigationDestinations

    @Serializable
    data object DrawerDocument : NavigationDestinations

    @Serializable
    data object DrawerArchive : NavigationDestinations

    @Serializable
    data object SettingsObj : NavigationDestinations

    @Serializable
    data object DrawerDietsAnios : NavigationDestinations

    /**
     * Ruta para la pantalla que muestra las dietas de un año específico.
     * @property anio El año del que se quieren mostrar las dietas.
     */
    @Serializable
    data class Diets(val anio: Int) : NavigationDestinations


    /**
     * Ruta para la pantalla de selección de una dieta, que requiere el tipo y el valor ADR.

     */
    @Serializable
    data class SelectedDiets(val dietType: EnumDietaDetalle, val dietNames: List<String>) :
        NavigationDestinations


}



