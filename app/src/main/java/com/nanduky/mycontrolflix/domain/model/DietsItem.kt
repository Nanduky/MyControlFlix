package com.nanduky.mycontrolflix.domain.model

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsItemDC
 * Fecha de creación: 12/08/2025 a las 7:55
 * Clase de datos para las dietas
 *
 * Revisado
 */

// Representa un concepto dentro de una dieta (Por ejemplo: Comida, Cena, Dormir...)
data class DetalleValorizado(
    val detalleNombreDieta: EnumDietaDetalle,   // Ejemplo: "Comida", "Cena", "Dormir"
    val precio: Double    // Ejemplo: 17.15
)

// Representa un tipo de dieta con sus conceptos
data class DietaGeneralConDetalle(
    val nombreId: Int,      // Ejemplo: "Dieta Nacional"
    val detallesValorizados: List<DetalleValorizado> // Lista de conceptos con precios
) {
    // Calcula el total automágicamente sumando todos los precios de los conceptos
    val total: Double
        get() = detallesValorizados.sumOf { it.precio }
}

// Representa un año con todas sus dietas
data class DietasPorAnio(
    val anio: Int,           // Ejemplo: 2025
    val dietas: List<DietaGeneralConDetalle>  // Lista de dietas para ese año
)

