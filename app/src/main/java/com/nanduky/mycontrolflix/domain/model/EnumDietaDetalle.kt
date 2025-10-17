package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumDietaDetalle.kt
 * Fecha de creación: 08/09/2025 a las 21:23
 *
 * Enum con los nombres de las dietas detalle
 */
/**
 * Enum con los nombres de las dietas detalle
 */

enum class EnumDietaDetalle(@param:StringRes val stringResId: Int) {
    NORMAL(stringResId = R.string.enum_dieta_detalle_normal),
    CON_ADR(stringResId = R.string.enum_dieta_detalle_with_adr),
    COMIDA(stringResId = R.string.enum_dieta_detalle_lunch),
    CENA(stringResId = R.string.enum_dieta_detalle_dinner),
    DESAYUNO(stringResId = R.string.enum_dieta_detalle_breakfast),
    DORMIR(stringResId = R.string.enum_dieta_detalle_sleep)
}

