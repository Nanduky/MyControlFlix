package com.nanduky.mycontrolflix.utils

import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ToSpanishEuroFormat.kt
 * Fecha de creación: 24/11/2026 a las 15:57
 *
 * Utilidad para formatear importes numéricos a moneda en formato español.
 */

private val LOCALE_ES = Locale.forLanguageTag("es-ES")
private const val EURO_PATTERN = "%,.2f €"

/**
 * Formatea un número Double a cadena con formato de moneda en euros para España.
 *
 * Ejemplo: 15.0 -> "15,00 €"
 * Ejemplo: 1250.5 -> "1.250,50 €"
 */
fun Double.toSpanishEuroFormat(): String = String.format(LOCALE_ES, EURO_PATTERN, this)

