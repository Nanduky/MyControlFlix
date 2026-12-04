package com.nanduky.mycontrolflix.data

import com.google.common.truth.Truth.assertThat
import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: InitialDataTest.kt
 * Fecha de creación: 18/01/2026 a las 15:37
 * Fecha de revisión: 04/12/2026
 *
 */

class InitialDataTest {
    @Test
    fun `getDiets, devuelve el numero correcto de dietas totales`() {
        // Arrange
        val numeroDeAnios = defaultDietPricesByYearMap.keys.size // 6 años
        val dietasPorAnio = 22 // 2 de Plaza + (5 ámbitos * 4 dietas cada uno)
        val numeroTotalEsperado = numeroDeAnios * dietasPorAnio

        // Act
        val listaDeDietas = InitialData.getDiets()

        // Assert
        assertThat(listaDeDietas).hasSize(numeroTotalEsperado)
    }

    @Test
    fun `getDiets, los datos de una dieta especifica son correctos`() {
        // Arrange
        val anioParaTest = 2026 // Puedes cambiarlo por cualquier año que exista
        val precioEsperado = 17.14

        // Act
        val listaDeDietas = InitialData.getDiets()

        // Buscamos esa dieta en concreto en la lista generada
        val dietaEncontrada =
            listaDeDietas.find {
                it.anio == anioParaTest &&
                    it.ambito == "ADR" &&
                    it.tipoDieta == "DORMIR"
            }

        // Assert
        assertThat(dietaEncontrada).isNotNull() // Nos aseguramos de que la ha encontrado
        assertThat(dietaEncontrada?.precio).isEqualTo(precioEsperado)
        assertThat(dietaEncontrada?.esAdr).isTrue()
    }
}
