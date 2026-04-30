package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.nanduky.mycontrolflix.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationBarTest.kt
 * Fecha de creación: 30/04/2026 a las 23:57
 *
 */

class NavigationBarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // Helper para obtener el string real desde los recursos durante el test
    private fun getString(resId: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(resId)

    @Test
    fun whenHomeIsClicked_onNavigateToHomeIsCalled() {
        // GIVEN: Usamos una variable booleana para rastrear la llamada
        var wasHomeCalled = false
        val homeLabel = getString(R.string.navigation_bar_go_to_home)

        composeTestRule.setContent {
            MyNavigationBarDietas(
                currentDestination = null,
                onNavigateToHome = { wasHomeCalled = true }, // Cambiamos el valor al pulsar
                onBack = { },
            )
        }

        // WHEN: Buscamos el botón "Inicio" y pulsamos.
        // (Asegúrate de que el texto sea exactamente el que devuelve R.string.navigation_bar_go_to_home)
        composeTestRule.onNodeWithText(homeLabel).performClick()

        // THEN: Verificamos que la variable ahora es true
        assertTrue("La función de navegación al Home debería haberse llamado", wasHomeCalled)
    }

    @Test
    fun whenBackIsClicked_onBackIsCalled() {
        // GIVEN: Variable para rastrear la llamada atrás
        var wasBackCalled = false
        val backLabel = getString(R.string.navigation_bar_go_back)

        composeTestRule.setContent {
            MyNavigationBarDietas(
                currentDestination = null,
                onNavigateToHome = { },
                onBack = { wasBackCalled = true },
            )
        }

        // WHEN: Buscamos el botón por su descripción o texto (ajusta el texto según tus strings)
        // Normalmente el icono de cerrar/atrás suele tener el texto de R.string.navigation_bar_go_back
        composeTestRule.onNodeWithText(backLabel).performClick()

        // THEN: Verificamos la llamada
        assertTrue("La función de retroceso debería haberse llamado", wasBackCalled)
    }
}
