package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABDrawerTest.kt
 * Fecha de creación: 07/02/2026 a las 23:14
 *
 */
// Usamos el Runner más simple de Robolectric
@RunWith(RobolectricTestRunner::class)
// Habilitamos el modo gráfico nativo para que Compose pueda dibujar
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Definimos una versión de SDK para el test
@Config(sdk = [33])
class MyAppFABDrawerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppFABDrawer_LightMode_Snapshot() {
        // 1. Preparamos el componente
        val dummyDrawerState = DrawerState(initialValue = DrawerValue.Closed)

        // 2. Le decimos a Compose qué contenido renderizar
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = false) {
                MyAppFABDrawer(drawerState = dummyDrawerState)
            }
        }

        // 3. Seleccionamos el nodo raíz de la UI y lo capturamos
        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun myAppFABDrawer_DarkMode_Snapshot() {
        // 1. Preparamos el componente
        val dummyDrawerState = DrawerState(initialValue = DrawerValue.Closed)

        // 2. Le decimos a Compose qué contenido renderizar
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyAppFABDrawer(drawerState = dummyDrawerState)
            }
        }

        // 3. Seleccionamos el nodo raíz de la UI y lo capturamos
        composeTestRule.onRoot().captureRoboImage()
    }
}