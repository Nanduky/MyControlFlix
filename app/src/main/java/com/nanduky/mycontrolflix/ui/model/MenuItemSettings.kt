package com.nanduky.mycontrolflix.ui.model

import androidx.compose.ui.graphics.vector.ImageVector

/*
 * @author Fernando Piñón (nanduky)
 * Archivo: MenuItemSettings.kt
 * Fecha de creación: 11/10/2025 a las 13:38
 *
 */

/**
Representa el estado y comportamiento de un único elemento de menú en la pantalla de Ajustes.
 *
 * Esta es una clase de modelo de UI, ya que contiene elementos específicos de la capa de
 * presentación como el icono (`ImageVector`) y la acción de click (`onClick`).
 *
 * @param text Texto del elemento de menú
 * @param icon Icono del elemento de menú
 * @param onClick Función que se ejecuta al hacer click en el elemento de menú
 */

data class MenuItemSettings(val text: String, val icon: ImageVector, val onClick: () -> Unit)