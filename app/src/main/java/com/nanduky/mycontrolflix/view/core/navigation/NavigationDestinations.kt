package com.nanduky.mycontrolflix.view.core.navigation

import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationDestinations.kt
 * Fecha de creación: 12/10/2025 a las 22:04
 * Fecha de revisión 23/11/2026
 *
 */

/**
 * Mapa centralizado de rutas de la aplicación.
 * Utiliza [Serializable] para compatibilidad con Navigation Compose Type-Safe.
 */
@Serializable
sealed interface NavigationDestinations {
    // --- FLUJO PRINCIPAL ---

    /** Pantalla principal. Permite editar una fecha específica o iniciar hoy. */
    @Serializable
    data class Home(
        val dateToEdit: String? = null,
    ) : NavigationDestinations

    /** Ajustes de la aplicación (Acceso desde el menú de desbordamiento/tres puntos). */
    @Serializable
    data object Settings : NavigationDestinations

    // --- FLUJO DE DIETAS ---

    /** Listado de años disponibles para dietas (Acceso desde el Menú Lateral). */
    @Serializable
    data object DietsYears : NavigationDestinations

    /** Dietas de un año concreto. */
    @Serializable
    data class Diets(
        val anio: Int,
    ) : NavigationDestinations

    /**
     * Detalle de dietas seleccionadas.
     * @param dietType Categoría de la dieta.
     * @param dietNames Lista de nombres (ej. Desayuno, Comida) a mostrar.
     */
    @Serializable
    data class SelectedDiets(
        val dietType: EnumDietaDetalle,
        val dietNames: List<String>,
    ) : NavigationDestinations {
        companion object {
            const val KEY_DIET_TYPE = "diet_type"
            const val KEY_DIET_NAME = "selected_diet_name"
        }
    }

    // --- OTROS FLUJOS / MENÚ LATERAL ---

    /** Gestión de eventos laborales no productivos (Vacaciones, festivos, bajas, etc.). */
    @Serializable
    data object OtherActivity : NavigationDestinations

    /** Pantalla de gestión de documentos (Acceso desde el Menú Lateral). */
    @Serializable
    data object Document : NavigationDestinations {
        const val KEY_EDIT_SUCCESS = "edit_success"
    }

    /** Pantalla de archivo histórico (Acceso desde el Menú Lateral). */
    @Serializable
    data object Archive : NavigationDestinations

    /** Pantalla con los 12 meses de un año seleccionado en Archivo. */
    @Serializable
    data class ArchiveMonths(
        val anio: Int,
    ) : NavigationDestinations

    /** Pantalla con la hoja mensual (Canvas + PDF) de un mes archivado concreto. */
    @Serializable
    data class ArchiveMonthDetail(
        val anio: Int,
        val mes: Int,
    ) : NavigationDestinations
}

