package com.nanduky.mycontrolflix.view.core.navigation

import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import kotlinx.serialization.json.Json
import org.junit.Assert
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationDestinationsTest.kt
 * Fecha de creación: 01/05/2026 a las 19:41
 *
 */

class NavigationDestinationsTest {
    private val json = Json

    @Test
    fun `cuando se serializa SelectedDiets con caracteres especiales mantiene la integridad`() {
        // GIVEN: Un destino con un valor real del Enum (NORMAL) y lista con acentos
        val original =
            NavigationDestinations.SelectedDiets(
                dietType = EnumDietaDetalle.NORMAL,
                dietNames = listOf("Mañana", "Comida", "Merienda", "Cena de Navidad"),
            )

        // WHEN: Lo convertimos a String y volvemos a objeto
        val stringRepresentation = json.encodeToString(original)
        val restored = json.decodeFromString<NavigationDestinations.SelectedDiets>(stringRepresentation)

        // THEN: El objeto recuperado debe ser idéntico al original
        Assert.assertEquals(original.dietType, restored.dietType)
        Assert.assertEquals(original.dietNames.size, restored.dietNames.size)
        Assert.assertEquals("Mañana", restored.dietNames[0])
        Assert.assertEquals(original, restored)
    }

    @Test
    fun `cuando Home tiene fecha nula se serializa correctamente`() {
        // GIVEN: Home con parámetro nulo
        val original = NavigationDestinations.Home(dateToEdit = null)

        // WHEN: Serializamos
        val stringRepresentation = json.encodeToString(original)
        val restored = json.decodeFromString<NavigationDestinations.Home>(stringRepresentation)

        // THEN: Verificamos que el nulo se mantiene
        Assert.assertEquals(original, restored)
    }
}
