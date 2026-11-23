package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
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
 * Archivo: ModalDrawerTest.kt
 * Fecha de creación: 27/03/2026 a las 19:26
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class ModalDrawerTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureModalDrawerOpen() {
        composeTestRule.setContent {
            // Aplicamos el tema del proyecto en modo oscuro
            MyControlFlixTheme(darkTheme = true) {
                // 2. Estado del menú lateral forzado a abierto para la captura
                val drawerState =
                    rememberDrawerState(initialValue = DrawerValue.Open)

                val navController = rememberNavController()
                MyModalDrawer(
                    drawerState = drawerState,
                    navController = navController,
                    onNavigate = {},
                    content = {
                        // Contenido vacío para el fondo
                    },
                )
            }
        }

        // Captura la pantalla completa y la guarda con un nombre claro
        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/ModalDrawer_Dark_Open.png")
    }
}
