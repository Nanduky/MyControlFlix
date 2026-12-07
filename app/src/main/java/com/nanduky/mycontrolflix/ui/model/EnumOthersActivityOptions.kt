package com.nanduky.mycontrolflix.ui.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumOthersActivityOptions.kt
 * Fecha de creación: 02/10/2025 a las 21:56
 * Fecha de revisión: 04/04/2026
 *
 */

/**
 * Define las opciones seleccionables para "Otras Actividades" (días no trabajados).
 *
 * Asocia cada tipo de actividad (vacaciones, baja, etc.) con su correspondiente
 * recurso de texto para ser mostrado en la interfaz de usuario.
 *
 */
enum class EnumOthersActivityOptions(
    @get:StringRes val stringResId: Int,
) {
    VACACIONES(stringResId = R.string.enum_others_activity_vacaciones),
    // BAJA(stringResId = R.string.enum_others_activity_baja),
    // ASUNTOS_PROPIOS(stringResId = R.string.enum_others_activity_asuntos_propios),
    // FESTIVO(stringResId = R.string.enum_others_activity_festivo),
    // SANCIONES(stringResId = R.string.enum_others_activity_sanciones),
    // FIN_DE_SEMANA(stringResId = R.string.enum_others_activity_fin_de_semana),
    // OTRAS(stringResId = R.string.enum_others_activity_others),
}
