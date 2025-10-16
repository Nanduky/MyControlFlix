package com.nanduky.mycontrolflix.domain.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumDietaDetalle
 * Fecha de creación: 08/09/2025 a las 21:23
 *
 * Enum con los nombres de las dietas detalle
 */
/**
 * Enum con los nombres de las dietas detalle
 */

enum class EnumDietaDetalle(@param:StringRes val stringResId: Int) {
    NORMAL(stringResId = R.string.obj_normal),
    CON_ADR(stringResId = R.string.obj_with_adr),
    COMIDA(stringResId = R.string.obj_lunch),
    CENA(stringResId = R.string.obj_dinner),
    DESAYUNO(stringResId = R.string.obj_breakfast),
    DORMIR(stringResId = R.string.obj_sleep)
}

