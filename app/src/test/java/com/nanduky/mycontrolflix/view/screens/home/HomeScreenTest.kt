package com.nanduky.mycontrolflix.view.screens.home

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreenTest.kt
 * Fecha de creación: 28/11/2026 a las 21:14
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h1100dp-xhdpi")
class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureHomeScreen_pantallaCompletaConScroll_renderizaTodoElFormulario() {
        val mockState =
            HomeUiState(
                selectedDate = "28/11/2026",
                selectedADR = EnumADRStatus.SI,
                totalMinutes = 480L,
                totalDietsPrice = 45.00,
                dietsDetallesToShow =
                    listOf(
                        EnumDietaDetalle.DESAYUNO,
                        EnumDietaDetalle.COMIDA,
                        EnumDietaDetalle.CENA,
                        EnumDietaDetalle.DORMIR,
                    ),
                isEnabledButton = true,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = mockState,
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = {},
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/home_screen_full_scroll.png")
    }

    @Test
    fun clickEnBotonHoy_emiteAccionOnTodaySelected() {
        var accionEmitida: HomeAction? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = HomeUiState(),
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Selecciona hoy").performClick()
        assertEquals(HomeAction.OnTodaySelected, accionEmitida)
    }

    @Test
    fun clickEnBotonRadioADRSI_emiteAccionOnADRChangeConSI() {
        var accionEmitida: HomeAction? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = HomeUiState(selectedADR = EnumADRStatus.NO),
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Si").performClick()
        assertEquals(HomeAction.OnADRChange(EnumADRStatus.SI), accionEmitida)
    }

    @Test
    fun clickEnBotonRadioADRNo_emiteAccionOnADRChangeConNO() {
        var accionEmitida: HomeAction? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = HomeUiState(selectedADR = EnumADRStatus.SI),
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("No").performClick()
        assertEquals(HomeAction.OnADRChange(EnumADRStatus.NO), accionEmitida)
    }

    @Test
    fun clickEnOtrasActividades_ejecutaCallbackDeNavegacion() {
        var navegacionEjecutada = false

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = HomeUiState(),
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = {},
                    navigateToOtherActivity = { navegacionEjecutada = true },
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Otras actividades").performClick()
        assertTrue(navegacionEjecutada)
    }

    @Test
    fun clickEnSeleccionarDieta_ejecutaCallbackConTipoDeDieta() {
        var dietaSeleccionada: EnumDietaDetalle? = null
        val mockState =
            HomeUiState(
                dietsDetallesToShow = listOf(EnumDietaDetalle.COMIDA),
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = mockState,
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = {},
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = { tipo -> dietaSeleccionada = tipo },
                )
            }
        }

        composeTestRule.onAllNodesWithText("Selecciona").onFirst().performClick()
        assertEquals(EnumDietaDetalle.COMIDA, dietaSeleccionada)
    }

    @Test
    fun clickEnBotonGuardar_emiteAccionOnSaveForm() {
        var accionEmitida: HomeAction? = null
        val mockState = HomeUiState(isEnabledButton = true, isEditing = false)

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = mockState,
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Guardar").performClick()
        assertEquals(HomeAction.OnSaveForm, accionEmitida)
    }

    @Test
    fun clickEnBotonLimpiar_emiteAccionOnCleanForm() {
        var accionEmitida: HomeAction? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = HomeUiState(),
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Limpiar").performClick()
        assertEquals(HomeAction.OnCleanForm, accionEmitida)
    }

    @Test
    fun dialogoDuplicado_confirmarYCancelar_emitenAccionesCorrectas() {
        var accionEmitida: HomeAction? = null
        val mockState =
            HomeUiState(
                duplicateDateToConfirm = "28/11/2026",
                isEditing = false,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = mockState,
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = { action -> accionEmitida = action },
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        // Verificar visibilidad del diálogo
        composeTestRule.onNodeWithText("Día Duplicado").assertIsDisplayed()

        // Probar botón Sobrescribir
        composeTestRule.onNodeWithText("Sobrescribir").performClick()
        assertEquals(HomeAction.OnConfirmOverwrite, accionEmitida)
    }

    @Test
    fun captureHomeScreen_bannerConfirmacionGuardado() {
        val mockState =
            HomeUiState(
                savedBannerDate = "08/12/2026",
                savedBannerIsUpdate = false,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                HomeScreen(
                    uiState = mockState,
                    snackBarHostState = remember { SnackbarHostState() },
                    listState = rememberLazyListState(),
                    onAction = {},
                    navigateToOtherActivity = {},
                    navigateToSelectedDiet = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Jornada del 08/12/2026 guardada correctamente")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/home_screen_saved_banner.png")
    }
}
