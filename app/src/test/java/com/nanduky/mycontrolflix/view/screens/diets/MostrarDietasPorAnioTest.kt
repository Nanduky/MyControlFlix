package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MostrarDietasPorAnioTest.kt
 * Fecha de creación: 24/11/2026
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class MostrarDietasPorAnioTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureMostrarDietasPorAnio_renderizaGruposYTotalesCorrectamente() {
        // GIVEN: Datos ficticios para un grupo con total (NACIONAL) y otro sin total (PLAZA)
        val mockGroupPlaza =
            DietGroupUiModel(
                groupName = "PLAZA",
                dietItems =
                    listOf(
                        Diet(
                            id = 1,
                            anio = 2026,
                            ambito = "PLAZA",
                            tipoDieta = "COMIDA",
                            esAdr = false,
                            precio = 15.0,
                            nombreDescriptivo = "Comida",
                            ordenEnGrupo = 1,
                        ),
                    ),
                showTotal = false,
                total = 0.0,
            )

        val mockGroupNacional =
            DietGroupUiModel(
                groupName = "NACIONAL",
                dietItems =
                    listOf(
                        Diet(
                            id = 2,
                            anio = 2026,
                            ambito = "NACIONAL",
                            tipoDieta = EnumDietaDetalle.COMIDA.name,
                            esAdr = false,
                            precio = 35.0,
                            nombreDescriptivo = "Nacional Comida",
                            ordenEnGrupo = 1,
                        ),
                        Diet(
                            id = 3,
                            anio = 2026,
                            ambito = "NACIONAL",
                            tipoDieta = EnumDietaDetalle.CENA.name,
                            esAdr = false,
                            precio = 50.0,
                            nombreDescriptivo = "Nacional Cena",
                            ordenEnGrupo = 2,
                        ),
                    ),
                showTotal = true,
                total = 85.0,
            )

        // WHEN: Renderizamos el componente con el tema de la aplicación
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MostrarDietasPorAnio(dietGroups = listOf(mockGroupPlaza, mockGroupNacional))
            }
        }

        // THEN: Se realiza la captura visual
        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/mostrar_dietas_por_anio.png")
    }
}
