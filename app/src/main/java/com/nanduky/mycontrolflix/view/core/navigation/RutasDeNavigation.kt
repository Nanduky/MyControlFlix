package com.nanduky.mycontrolflix.view.core.navigation

import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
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
    ) : RutasDeNavigation

    /*(
        val date: String, // Fecha en formato "dd/MM/yyyy" ¿Date?
        val adr: String, // ADR (Sí/No) podría ser un Boolean
        val horaInicio: String, // Hora de inicio en formato "HH:mm" ¿Float o Double? con los ":" me crea un conflicto
        val horaFin: String, // Hora de fin en formato "HH:mm"
        val totalHoras: String, // Total de horas en formato "HH:mm"
        // podría se para las dietas -> val dietas: Map<EnumDietaDetalle, Double>, // Mapa con el precio de cada dieta
        val desayuno: Double, // Precio del desayuno
        val comida: Double, // Precio de la comida
        val cena: Double, // Precio de la cena
        val dormir: Double, // Precio del dormir
        val totalDietas: Double, // Total de las dietas

    )*/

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
     *
     * @property tipoDietaSeleccionada El tipo de dieta a seleccionar (ej. Desayuno, Comida).
     * @property adr El valor ADR asociado.
     */
    @Serializable
    data class SelectedDiets(
        val tipoDietaSeleccionada: EnumDietaDetalle,
        val adr: String
    ) : RutasDeNavigation {
        /**
         * Contiene las claves utilizadas por `SavedStateHandle` para recuperar los argumentos
         * de esta ruta en el ViewModel. Usar estas constantes previene errores de "magic strings".
         */
        // Declarar constantes
        companion object {
            const val KEY_TIPO_DIETA = "tipoDietaSeleccionada"
            const val KEY_ADR = "adr"
        }
    }
}



