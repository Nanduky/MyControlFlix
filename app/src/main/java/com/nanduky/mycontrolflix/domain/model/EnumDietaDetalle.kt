package com.nanduky.mycontrolflix.domain.model

import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumDietaDetalle.kt
 * Fecha de creación: 24/01/2026 a las 11:33
 * Fecha de revisión: 13/04/2026
 *
 */

/**
 * Define los conceptos puros de las dietas detalladas.
 *
 * Este es el modelo de dominio y no contiene ninguna dependencia
 * de la capa de interfaz de usuario (UI).
 */
@Serializable
enum class EnumDietaDetalle {
    DESAYUNO,
    COMIDA,
    CENA,
    DORMIR,
    NORMAL,
    CON_ADR,
}

