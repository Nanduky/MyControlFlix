package com.nanduky.mycontrolflix.domain.model

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DesgloseDetallesDietas
 * Fecha de creación: 27/08/2025 a las 12:53
 *
 * --- OPERACIÓN FÉNIX (Refactorizado) ---
 * La estructura ha sido refactorizada para agrupar los precios por ámbito,
 * mejorando la claridad, mantenibilidad y preparación para futuras versiones.
 *
 * Revisado
 */

/**
 * Contiene el desglose estructurado de los precios de todas las dietas para un año específico.
 *
 * Esta estructura anidada facilita la comprensión y el acceso a los precios,
 * eliminando la ambigüedad de las abreviaturas en una lista plana.
 */
data class DesgloseDetallesDietas(
    val plaza: PreciosPlaza,
    val nacional: PreciosGrupoGeneral,
    val adr: PreciosGrupoGeneral,
    val tir: PreciosGrupoGeneral,
    val italiana: PreciosGrupoGeneral,
    val alemana: PreciosGrupoGeneral
)

/**
 * Define los precios para las dietas de ámbito "Plaza".
 * @property normal Precio de la dieta de plaza sin ADR.
 * @property adr Precio de la dieta de plaza con ADR.
 */
data class PreciosPlaza(
    val normal: Double,
    val adr: Double
)

/**
 * Define la estructura de precios para un grupo general de dietas (Nacional, Internacional, etc.).
 * @property comida Precio de la comida.
 * @property cena Precio de la cena.
 * @property dormir Precio por pernoctar.
 * @property desayuno Precio del desayuno.
 */
data class PreciosGrupoGeneral(
    val comida: Double,
    val cena: Double,
    val dormir: Double,
    val desayuno: Double
)



