package com.nanduky.mycontrolflix.data.mappers

import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaMappers.kt
 * Fecha de creación: 24/01/2026 a las 20:06
 * Fecha de revisión: 04/12/2026
 *
 */

/**
 * Convierte un objeto de entidad de base de datos (DiaEntity) a un objeto de dominio (Dia).
 */
fun DiaEntity.toDomain(): Dia =
    Dia(
        fecha = this.fecha,
        diaSemana = this.diaSemana,
        esAdr = this.esAdr,
        horaInicio = this.horaInicio,
        horaFinal = this.horaFinal,
        totalMinutos = this.totalMinutos,
        totalDietas = this.totalDietas,
        desayuno = this.desayuno,
        comida = this.comida,
        cena = this.cena,
        dormir = this.dormir,
        extras = this.extras,
        nombreDesayuno = this.nombreDesayuno,
        nombreComida = this.nombreComida,
        nombreCena = this.nombreCena,
        nombreDormir = this.nombreDormir,
        tipoActividad =
            this.tipoActividad
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { EnumTipoActividad.valueOf(it) }.getOrNull() },
        descripcionActividad = this.descripcionActividad,
    )

/**
 * Convierte un objeto de dominio (Dia) a un objeto de entidad de base de datos (DiaEntity).
 */
fun Dia.toEntity(): DiaEntity =
    DiaEntity(
        fecha = this.fecha,
        diaSemana = this.diaSemana,
        esAdr = this.esAdr,
        horaInicio = this.horaInicio,
        horaFinal = this.horaFinal,
        totalMinutos = this.totalMinutos,
        totalDietas = this.totalDietas,
        desayuno = this.desayuno,
        comida = this.comida,
        cena = this.cena,
        dormir = this.dormir,
        extras = this.extras,
        nombreDesayuno = this.nombreDesayuno,
        nombreComida = this.nombreComida,
        nombreCena = this.nombreCena,
        nombreDormir = this.nombreDormir,
        tipoActividad = this.tipoActividad?.name.orEmpty(),
        descripcionActividad = this.descripcionActividad,
    )

