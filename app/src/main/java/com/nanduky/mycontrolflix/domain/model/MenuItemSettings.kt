package com.nanduky.mycontrolflix.domain.model

import androidx.compose.ui.graphics.vector.ImageVector

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MenuItemSettings.kt
 * Fecha de creación: 11/10/2025 a las 13:38
 *
 * Descripción:
 * Esta clase representa un elemento de menú de ajustes en la aplicación.
 */

/**
 *
 * Clase que representa un elemento de menú de ajustes
 *
 * @param text Texto del elemento de menú
 * @param icon Icono del elemento de menú
 * @param onClick Función que se ejecuta al hacer click en el elemento de menú
 */

data class MenuItemSettings(val text: String, val icon: ImageVector, val onClick: () -> Unit)
