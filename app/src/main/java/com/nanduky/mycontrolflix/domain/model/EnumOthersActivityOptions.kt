package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumOthersActivityOptions.kt
 * Fecha de creación: 02/10/2025 a las 21:56
 *
 * Enum con los nombres de otras actividades
 */
/**
 * Enum con los nombres de otras actividades
 */
enum class EnumOthersActivityOptions(@param:StringRes val stringRes: Int) {
    VACACIONES(stringRes = R.string.enum_others_activity_vacaciones),
    BAJA(stringRes = R.string.enum_others_activity_baja),
    ASUNTOS_PROPIOS(stringRes = R.string.enum_others_activity_asuntos_propios),
    FESTIVO(stringRes = R.string.enum_others_activity_festivo),
    SANCIONES(stringRes = R.string.enum_others_activity_sanciones),
    FIN_DE_SEMANA(stringRes = R.string.enum_others_activity_fin_de_semana),
    OTRAS(stringRes = R.string.enum_others_activity_others)
}





