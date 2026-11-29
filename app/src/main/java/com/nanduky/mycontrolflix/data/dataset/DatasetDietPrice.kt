package com.nanduky.mycontrolflix.data.dataset

import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.PreciosGrupoGeneral
import com.nanduky.mycontrolflix.domain.model.PreciosPlaza

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatasetDietPrice
 * Fecha de creación: 27/08/2025 a las 13:12
 * Descripción: Contiene los precios finales de cada dieta por año.
 *
 */

// Variable que contiene los precios de las dietas por año
val defaultDietPricesByYearMap =
    mapOf(
        2023 to
            DesgloseDetallesDietas(
                plaza = PreciosPlaza(normal = 11.15, adr = 11.41),
                nacional = PreciosGrupoGeneral(comida = 15.26, cena = 15.26, dormir = 14.36, desayuno = 5.76),
                adr = PreciosGrupoGeneral(comida = 15.62, cena = 15.62, dormir = 14.70, desayuno = 5.90),
                tir = PreciosGrupoGeneral(comida = 24.84, cena = 22.92, dormir = 21.40, desayuno = 8.79),
                italiana = PreciosGrupoGeneral(comida = 26.55, cena = 24.50, dormir = 22.88, desayuno = 9.40),
                alemana = PreciosGrupoGeneral(comida = 31.08, cena = 28.67, dormir = 26.77, desayuno = 11.00),
            ),
        2024 to
            DesgloseDetallesDietas(
                plaza = PreciosPlaza(normal = 12.03, adr = 12.32),
                nacional = PreciosGrupoGeneral(comida = 16.45, cena = 16.45, dormir = 15.49, desayuno = 6.21),
                adr = PreciosGrupoGeneral(comida = 16.84, cena = 16.84, dormir = 15.86, desayuno = 6.36),
                tir = PreciosGrupoGeneral(comida = 26.78, cena = 24.71, dormir = 23.07, desayuno = 9.48),
                italiana = PreciosGrupoGeneral(comida = 28.64, cena = 26.42, dormir = 24.67, desayuno = 10.14),
                alemana = PreciosGrupoGeneral(comida = 33.51, cena = 30.92, dormir = 28.87, desayuno = 11.86),
            ),
        2025 to
            DesgloseDetallesDietas(
                plaza = PreciosPlaza(normal = 12.54, adr = 12.84),
                nacional = PreciosGrupoGeneral(comida = 17.15, cena = 17.15, dormir = 16.15, desayuno = 6.47),
                adr = PreciosGrupoGeneral(comida = 17.56, cena = 17.56, dormir = 16.54, desayuno = 6.62),
                tir = PreciosGrupoGeneral(comida = 27.92, cena = 25.76, dormir = 24.05, desayuno = 9.88),
                italiana = PreciosGrupoGeneral(comida = 29.86, cena = 27.55, dormir = 25.72, desayuno = 10.57),
                alemana = PreciosGrupoGeneral(comida = 34.94, cena = 32.24, dormir = 30.10, desayuno = 12.36),
            ),
        2026 to
            DesgloseDetallesDietas(
                plaza = PreciosPlaza(normal = 13.01, adr = 13.32),
                nacional = PreciosGrupoGeneral(comida = 17.78, cena = 17.78, dormir = 16.75, desayuno = 6.71),
                adr = PreciosGrupoGeneral(comida = 18.21, cena = 18.21, dormir = 17.14, desayuno = 6.88),
                tir = PreciosGrupoGeneral(comida = 28.96, cena = 26.71, dormir = 24.94, desayuno = 10.25),
                italiana = PreciosGrupoGeneral(comida = 30.97, cena = 28.57, dormir = 26.67, desayuno = 10.96),
                alemana = PreciosGrupoGeneral(comida = 36.24, cena = 33.43, dormir = 31.21, desayuno = 12.83),
            ),
    )

