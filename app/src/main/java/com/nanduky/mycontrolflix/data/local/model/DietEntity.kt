package com.nanduky.mycontrolflix.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietEntity.kt
 * Fecha de creación: 02/11/2025 a las 21:23
 *
 */

/**
 *
 */
@Entity(tableName = "tabla_precios_dietas")
data class DietEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "anio")
    val anio: Int,

    @ColumnInfo(name = "precio")
    val precio: Double,

    @ColumnInfo(name = "es_adr")
    val esAdr: Boolean,

    /** Ejemplo: "NACIONAL", "PLAZA", "TIR" */
    @ColumnInfo(name = "ambito")
    val ambito: String,

    /** Ejemplo: "DESAYUNO", "COMIDA", "CENA", "DORMIR" */
    @ColumnInfo(name = "tipo_dieta")
    val tipoDieta: String,

    /** Nombre completo para mostrar. Ejemplo: "Nacional Comida", "Plaza Normal" */
    @ColumnInfo(name = "nombre_descriptivo")
    val nombreDescriptivo: String,

    @ColumnInfo(name = "orden_en_grupo", defaultValue = "99")
    val ordenEnGrupo: Int,
)




