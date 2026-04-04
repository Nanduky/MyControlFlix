package com.nanduky.mycontrolflix.ui.model.mappers

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasDetalleMapper.kt
 * Fecha de creación: 24/01/2026 a las 11:39
 * Fecha de revisión: 04/04/2026
 *
 */

/**
 * Traduce (mapea) un objeto [EnumDietaDetalle] del dominio a su
 * correspondiente ID de recurso de texto para ser mostrado en la UI.
 *
 * Esto es una función de extensión para facilitar su uso.
 */
@get:StringRes
val EnumDietaDetalle.stringResId: Int
    get() =
        when (this) {
            EnumDietaDetalle.DESAYUNO -> R.string.enum_dieta_detalle_breakfast
            EnumDietaDetalle.COMIDA -> R.string.enum_dieta_detalle_lunch
            EnumDietaDetalle.CENA -> R.string.enum_dieta_detalle_dinner
            EnumDietaDetalle.DORMIR -> R.string.enum_dieta_detalle_sleep
            EnumDietaDetalle.NORMAL -> R.string.enum_dieta_detalle_normal
            EnumDietaDetalle.CON_ADR -> R.string.enum_dieta_detalle_with_adr
        }
