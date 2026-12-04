package com.nanduky.mycontrolflix.domain.model

import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Dia.kt
 * Fecha de creación: 24/01/2026 a las 19:55
 * Fecha de revisión: 04/12/2026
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
    val esAdr: Boolean = false,
    val horaInicio: String = "",
    val horaFinal: String = "",
    val totalMinutos: Int = 0,
    val totalDietas: Double = 0.0,
    val desayuno: Double = 0.0,
    val comida: Double = 0.0,
    val cena: Double = 0.0,
    val dormir: Double = 0.0,
    val extras: Double = 0.0,
    val nombreDesayuno: String = "",
    val nombreComida: String = "",
    val nombreCena: String = "",
    val nombreDormir: String = "",
    val tipoActividad: EnumTipoActividad? = null,
    val descripcionActividad: String = "",
)

/**
 * Devuelve una nueva instancia de `Dia` con todos sus valores reseteados,
 * conservando únicamente la información estructural (fecha y día de la semana).
 * Esta es la ÚNICA fuente de verdad para la lógica de reseteo en el dominio.
 */
fun Dia.toResetState(): Dia =
    this.copy(
        esAdr = false,
        horaInicio = "",
        horaFinal = "",
        totalMinutos = 0,
        totalDietas = 0.0,
        desayuno = 0.0,
        comida = 0.0,
        cena = 0.0,
        dormir = 0.0,
        extras = 0.0,
        nombreDesayuno = "",
        nombreComida = "",
        nombreCena = "",
        nombreDormir = "",
        tipoActividad = null,
        descripcionActividad = "",
    )
