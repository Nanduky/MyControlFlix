package com.nanduky.mycontrolflix.domain.model

import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Dia.kt
 * Fecha de creación: 24/01/2026 a las 19:55
 *
 */


/**
 * Modelo de dominio que representa un día de trabajo.
 * Esta es la clase que la capa de UI y los Casos de Uso manipulan.
 * Es independiente de la fuete de datos.
 */
@Serializable
data class Dia(
    val fecha: String,
    val diaSemana: String,
    val esAdr: Boolean,
    val horaInicio: String,
    val horaFinal: String,
    val totalMinutos: Int,
    val totalDietas: Double,
    val desayuno: Double,
    val comida: Double,
    val cena: Double,
    val dormir: Double,
    val extras: Double,
    val nombreDesayuno: String,
    val nombreComida: String,
    val nombreCena: String,
    val nombreDormir: String
)
