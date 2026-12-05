package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Dimens.kt
 * Fecha de creación: 06/10/2025 a las 8:10
 * Fecha de revisión: 05/12/2026
 *
 */

/**
 * Sistema de dimensiones centralizado para la aplicación.
 * Utiliza una escala de tallas (desde 2XS hasta 4XL) para garantizar la consistencia visual.
 *
 * - Spacing: Márgenes y rellenos (Paddings).
 * - FontSize: Tamaños de tipografía.
 * - Height: Alturas de filas y botones.
 * - Components: Dimensiones específicas para elementos complejos.
 * - Borders: Grosor de líneas y bordes.
 */

@Suppress("unused") // Evita warnings de dimensiones preparadas para el futuro
object Dimens {
    // Definimos un objeto para contener todas las dimensiones estándar de la app.
    // Padding
    val Spacing2XS = 2.dp
    val SpacingXS = 4.dp
    val SpacingS = 8.dp
    val SpacingM = 10.dp
    val SpacingL = 16.dp
    val SpacingXL = 24.dp
    val Spacing2XL = 32.dp
    val Spacing3XL = 44.dp
    val Spacing4XL = 90.dp
    val SpacingTopOffset = 20.dp

    // FontSize
    val FontSize4XS = 10.sp
    val FontSize3XS = 13.sp
    val FontSize2XS = 14.sp
    val FontSizeXS = 16.sp
    val FontSizeS = 18.sp
    val FontSizeM = 20.sp
    val FontSizeL = 22.sp
    val FontSizeXL = 24.sp
    val FontSize2XL = 28.sp

    // Alturas
    val HeightRowS = 30.dp
    val HeightRowM = 40.dp
    val HeightRowL = 50.dp
    val HeightButtonL = 60.dp

    // Componentes específicos
    val FabDrawerWidth = 120.dp
    val FabIconSize = 50.dp
    val HeightCardMonth = 140.dp

    // Borders
    val BorderNormal = 1.dp
    val BorderThin = 0.4.dp
}

