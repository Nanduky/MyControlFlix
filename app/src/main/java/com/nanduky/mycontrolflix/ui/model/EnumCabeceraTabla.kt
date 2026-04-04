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
enum class EnumCabeceraTabla(
    @get:StringRes val stringResId: Int,
) {
    FECHA(R.string.header_fecha),
    DIA(R.string.header_dia),
    HORA_INICIO(R.string.header_hora_inicio),
    HORA_FINAL(R.string.header_hora_final),
    TOTAL(R.string.header_total),
    ADR(R.string.header_adr),
    DESAYUNO(R.string.header_desayuno),
    COMIDA(R.string.header_comida),
    CENA(R.string.header_cena),
    DORMIR(R.string.header_dormir),
    EXTRAS(R.string.header_extras),
}
