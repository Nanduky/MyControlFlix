package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DetalleValorizado
import com.nanduky.mycontrolflix.domain.model.DietaGeneralConDetalle
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.DietsRepository

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietasPorAnioCompletas.kt
 * Fecha de creación: 25/09/2025 a las 20:17
 *
 */

class UseCaseGetDietasPorAnioCompletas(
    // Inyecta la dependencia del repositorio de dietas
    private val dietsRepository: DietsRepository
) {

    // Función que se llamará para ejecutar el caso de uso
    operator fun invoke(): List<DietasPorAnio> {

        // 1.- Obtener los datos crudos del repository
        val allYearsData = dietsRepository.getDefaultDietsPricesByYearMap()
        val allTemplates = dietsRepository.getAllDietTemplates()

        // 2.- Procesar los datos para construir las List<DietasPorAnio>
        return allYearsData.map { (anio, _) ->
            val preciosParaElAnio = mapOf(
                EnumDietaGeneral.PLAZA to dietsRepository.getPlazaPrices(anio),
                EnumDietaGeneral.NACIONAL to dietsRepository.getNacionalPrices(anio),
                EnumDietaGeneral.ADR to dietsRepository.getADRPrices(anio),
                EnumDietaGeneral.TIR to dietsRepository.getTIRPrices(anio),
                EnumDietaGeneral.ITALIANA to dietsRepository.getItalianaPrices(anio),
                EnumDietaGeneral.ALEMANA to dietsRepository.getAlemanaPrices(anio)
            )

            val dietasConstruidas = preciosParaElAnio.map { (tipoDietaGeneral, valores) ->
                val detallePlantilla = allTemplates[tipoDietaGeneral]
                    ?: error("No se encontraron plantillas para el tipo de dieta: $tipoDietaGeneral y año: $anio")

                if (detallePlantilla.size != valores.size) {
                    error(
                        "El número de detalles en la plantilla (${detallePlantilla.size}) " +
                                "no coincide con el número de valores de precios (${valores.size}) " +
                                "para el tipo de dieta $tipoDietaGeneral y año $anio."
                    )
                }


                val detallesValorizados = detallePlantilla.mapIndexed { index, unEnumDietaDetalle ->
                    DetalleValorizado(
                        detalleNombreDieta = unEnumDietaDetalle,
                        precio = valores[index]
                    )
                }

            // Necesitamos convertir TipoDietaPrincipal de nuevo a ese Int.
            val nombreIdParaDietaConstructor = when (tipoDietaGeneral) {
                EnumDietaGeneral.PLAZA -> R.string.obj_place
                EnumDietaGeneral.NACIONAL -> R.string.obj_nacional
                EnumDietaGeneral.ADR -> R.string.obj_adr
                EnumDietaGeneral.TIR -> R.string.obj_tir
                EnumDietaGeneral.ITALIANA -> R.string.obj_italiana
                EnumDietaGeneral.ALEMANA -> R.string.obj_alemana
            }
            DietaGeneralConDetalle(nombreId = nombreIdParaDietaConstructor, detallesValorizados = detallesValorizados)
        }

            DietasPorAnio(
                anio = anio,
                dietas = dietasConstruidas)
        }
    }
}