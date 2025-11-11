package com.nanduky.mycontrolflix.view.core.navigation

import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: RutasDeNavigation.kt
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
sealed interface RutasDeNavigation {

    @Serializable
    data object Home : RutasDeNavigation

    @Serializable
    data object OtherActivity : RutasDeNavigation

    @Serializable
    data class DrawerDocument(
        val date: String,
        val adr: String,
        val startHour: Int,
        val startMinute: Int,
        val endHour: Int,
        val endMinute: Int,
        val totalMinutes: Long,
        val desayuno: Double,
        val comida: Double,
        val cena: Double,
        val dormir: Double,
        val totalDietas: Double,

        ) : RutasDeNavigation

    @Serializable
    data object DrawerArchive : RutasDeNavigation

    @Serializable
    data object SettingsObj : RutasDeNavigation

    @Serializable
    data object DrawerDietsAnios : RutasDeNavigation

    /**
     * Ruta para la pantalla que muestra las dietas de un año específico.
     * @property anio El año del que se quieren mostrar las dietas.
     */
    @Serializable
    data class Diets(val anio: Int) : RutasDeNavigation


    /**
     * Ruta para la pantalla de selección de una dieta, que requiere el tipo y el valor ADR.

     */
    @Serializable
    data class SelectedDiets(val dietNames: List<String>) : RutasDeNavigation


}


