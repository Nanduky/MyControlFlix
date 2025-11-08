package com.nanduky.mycontrolflix.carpetabasuraparaborrar

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ModelosDeDietas.kt
 * Fecha de creación: 12/08/2025 a las 7:55
 * Clase de datos para las dietas
 *
 */

/*


*/
/**
 * Representa una única línea o concepto dentro de una dieta, con su valor.
 * Ejemplo: "Comida" = 17.15
 *//*

data class DetalleValorizado(
    val detalleNombreDieta: EnumDietaDetalle,
    val precio: Double
)

*/
/**
 * Representa una dieta completa (ej. "Dieta Nacional") con todos sus conceptos y su total.
 *//*

data class DietaGeneralConDetalle(
    val nombreDietaGeneralResId: Int,
    val detallesValorizados: List<DetalleValorizado>
) {
    */
/**
     * Calcula la suma total de los precios de todos los conceptos de esta dieta.
     *//*

    val total: Double
        get() = detallesValorizados.sumOf { it.precio }
}

*/
/**
 * Agrupa todas las dietas completas disponibles para un año específico.
 *//*

data class DietasDelAnio(
    val anio: Int,           // Ejemplo: 2025
    val listaDeDietasGenerales: List<DietaGeneralConDetalle>  // Lista de dietas para ese año
)

*/
