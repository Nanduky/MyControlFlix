@file:OptIn(ExperimentalMaterial3Api::class)

package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyDialogsTest.kt
 * Fecha de creación: 01/04/2026 a las 20:48
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "night", sdk = [34])
class MyDialogsTest {
    @get:Rule
    val composableTestRule = createComposeRule()

    private fun getString(resId: Int): String = RuntimeEnvironment.getApplication().getString(resId)

    // ─── MyDateDialog - Visual ──────────────────────────────────

    @Test
    fun myDateDialog_dark_screenshot() {
        val fixedDateMillis = 1758412800000L // 21/09/2025 en UTC
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyDateDialog(
                    initialDateMillis = fixedDateMillis,
                    onDismiss = {},
                    onDateSelected = { _, _, _ -> },
                )
            }
        }
        composableTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/myDateDialog_dark.png")
    }

    // ─── MyTimePicker - Visual ──────────────────────────────────
    @Test
    fun myTimePicker_dark_screenshot() {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                val state =
                    rememberTimePickerState(
                        initialHour = 12,
                        initialMinute = 30,
                        is24Hour = true,
                    )
                MyTimePickerContent(
                    title = "Seleccionar hora",
                    timePickerState = state,
                    onDismiss = {},
                    onTimeSelected = { _, _ -> },
                )
            }
        }
        composableTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/myTimePicker_dark.png")
    }

    // ─── MyDateDialog - Comportamiento ─────────────────────────

    @Test
    fun myDateDialog_onConfirm_callsOnDateSelected() {
        var called = false
        val textConfirm = getString(R.string.my_dialogs_confirm)

        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyDateDialog(
                    onDismiss = {},
                    onDateSelected = { _, _, _ -> called = true },
                )
            }
        }
        composableTestRule
            .onNodeWithText(text = textConfirm, useUnmergedTree = true)
            .performClick()
        assertTrue("onDateSelected debería haberse llamado", called)
    }

    @Test
    fun myDateDialog_onCancel_callsOnDismiss() {
        var dismissed = false
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyDateDialog(
                    onDismiss = { dismissed = true },
                    onDateSelected = { _, _, _ -> },
                )
            }
        }
        composableTestRule
            .onNodeWithText(getString(R.string.my_dialogs_cancel), useUnmergedTree = true)
            .performClick()
        assertTrue("onDismiss debería haberse llamado", dismissed)
    }

    // ─── MyTimePicker - Comportamiento ─────────────────────────

    @Test
    fun myTimePicker_titleIsDisplayed() {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                val state =
                    rememberTimePickerState(
                        // ← aquí dentro
                        initialHour = 9,
                        initialMinute = 25,
                        is24Hour = true,
                    )
                MyTimePickerContent(
                    title = "Seleccionar hora",
                    timePickerState = state,
                    onDismiss = {},
                    onTimeSelected = { _, _ -> },
                )
            }
        }
        composableTestRule
            .onNodeWithText("Seleccionar hora")
            .assertIsDisplayed()
    }
}
