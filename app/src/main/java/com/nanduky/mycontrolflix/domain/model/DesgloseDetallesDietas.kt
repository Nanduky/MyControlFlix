package com.nanduky.mycontrolflix.domain.model

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DesgloseDetallesDietas
 * Fecha de creación: 27/08/2025 a las 12:53
 * data class con las variables de los precios de
 * las dietas
 *
 * Revisado
 */

/**
 * Clase que contiene las variables de precios de las dietas
 *
 */

// Clase que contiene las variables de precios de las dietas
data class DesgloseDetallesDietas(
    val plaNor: Double, val plaAdr: Double,
    val nacCom: Double, val nacCen: Double, val nacDor: Double, val nacDes: Double,
    val adrCom: Double, val adrCen: Double, val adrDor: Double, val adrDes: Double,
    val tirCom: Double, val tirCen: Double, val tirDor: Double, val tirDes: Double,
    val itaCom: Double, val itaCen: Double, val itaDor: Double, val itaDes: Double,
    val aleCom: Double, val aleCen: Double, val aleDor: Double, val aleDes: Double
)