package com.nanduky.mycontrolflix.domain.model

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Diet.kt
 * Fecha de creación: 24/01/2026 a las 18:33
 *
 */

/**
 * Representa una dieta en la capa de dominio.
 *
 * Esta es una clase de datos pura (POKO - Plain Old Kotlin Object) que contiene
 * la información de una dieta, agnóstica a la fuente de datos (Room, API, etc.).
 *
 * @property id El identificador único de la dieta.
 * @property anio El año al que pertenece la dieta.
 * @property ambito El ámbito de la dieta (e.g., NACIONAL, ADR).
 * @property tipoDieta El tipo específico de dieta (e.g., COMIDA, CENA).
 * @property esAdr Indica si la condición ADR está activa para esta dieta.
 * @property precio El valor monetario de la dieta.
 * @property nombreDescriptivo Nombre completo para mostrar (e.g., "Nacional Comida").
 * @property ordenEnGrupo Orden para la visualización en la UI.
 */
data class Diet(
    val id: Int = 0,
    val anio: Int,
    val ambito: String,
    val tipoDieta: String,
    val esAdr: Boolean,
    val precio: Double,
    val nombreDescriptivo: String,
    val ordenEnGrupo: Int
)
