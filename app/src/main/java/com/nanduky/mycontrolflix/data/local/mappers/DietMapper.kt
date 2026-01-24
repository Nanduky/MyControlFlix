package com.nanduky.mycontrolflix.data.local.mappers

import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.model.Diet

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietMapper.kt
 * Fecha de creación: 24/01/2026 a las 18:38
 *
 */


/**
 * Convierte un objeto de base de datos [DietEntity] a un objeto de dominio [Diet].
 *
 * @return El objeto [Diet] correspondiente.
 */
fun DietEntity.toDomain(): Diet {
    return Diet(
        id = this.id,
        anio = this.anio,
        ambito = this.ambito,
        tipoDieta = this.tipoDieta,
        esAdr = this.esAdr,
        precio = this.precio,
        nombreDescriptivo = this.nombreDescriptivo,
        ordenEnGrupo = this.ordenEnGrupo
    )
}