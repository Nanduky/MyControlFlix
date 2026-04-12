package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.model.MenuItemSettings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppMenuAjustesTest.kt
 * Fecha de creación: 21/02/2026 a las 14:34
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppMenuAjustesTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppMenuAjustes_Expanded_Snapshot() {
        // Preparamos una lista de opciones de menú de prueba
        val testMenuList =
            listOf(
                MenuItemSettings(
                    textRes = R.string.appbar_item_settings,
                    icon = Icons.Default.Settings,
                    onClick = {},
                ),
                MenuItemSettings(
                    textRes = R.string.enum_dieta_detalle_breakfast,
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    onClick = {},
                ),
                MenuItemSettings(
                    textRes = R.string.dataset_drawer_menu_document,
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    onClick = {},
                ),
            )

        composeTestRule.setContent {
            // Renderizamos el componente forzando su estado expandido
            MyAppMenuAjustes(
                expandedSettings = true,
                onDismiss = {},
                menuList = testMenuList,
            )
        }

        // Capturamos la imagen del menú desplegado
        composeTestRule.onRoot().captureRoboImage("src/test/snapshots/images/Menu_Ajustes_Expandido.png")
    }
}
