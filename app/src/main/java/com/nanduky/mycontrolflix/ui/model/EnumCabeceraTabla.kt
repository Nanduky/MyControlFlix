package com.nanduky.mycontrolflix.ui.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumCabeceraTabla.kt
 * Fecha de creación: 16/11/2025 a las 18:44
 *
 */

/**
 * Asocia cada columna de la tabla principal con su correspondiente recurso de texto para el encabezado.
 */
enum class EnumCabeceraTabla(@param:StringRes val stringResId: Int) {
    FECHA(stringResId = R.string.header_fecha),
    DIA(stringResId = R.string.header_dia),
    HORA_INICIO(stringResId = R.string.header_hora_inicio),
    HORA_FINAL(stringResId = R.string.header_hora_final),
    TOTAL(stringResId = R.string.header_total),
    ADR(stringResId = R.string.header_adr),
    DESAYUNO(stringResId = R.string.header_desayuno),
    COMIDA(stringResId = R.string.header_comida),
    CENA(stringResId = R.string.header_cena),
    DORMIR(stringResId = R.string.header_dormir),
    EXTRAS(stringResId = R.string.header_extras)
}