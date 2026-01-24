package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseCalculateDietPrice.kt
 * Fecha de creación: 27/10/2025 a las 22:31
 *
 */
/**
 * Busca el precio de una dieta específica para un año y tipo de dieta determinados
 * utilizando el repositorio conectado a la base de datos.
 */
class UseCaseCalculateDietPrice @Inject constructor(
//    private val application: Application,
    private val dietsRepository: DietsRepository
) {
    /**
     * @param anio El año para la consulta.
     * @param ambito El ámbito de la dieta (ej: "NACIONAL", "ADR", "PLAZA").
     * @param tipoDieta El tipo de dieta (ej: "COMIDA", "CENA").
     * @param esAdr Un booleano que indica si la dieta es ADR (especialmente para Plaza).
     * @return El precio como un Double, o null si no se encuentra.
     */

    suspend operator fun invoke(
        anio: Int,
        ambito: String,
        tipoDieta: String,
        esAdr: Boolean
    ): Double? {
        return dietsRepository.getPrice(
            DietsRepository.DietPriceQuery(
                anio = anio,
                ambito = ambito,
                tipoDieta = tipoDieta,
                esAdr = esAdr
            )
        )
    }

}


