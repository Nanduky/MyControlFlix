package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Dimens.kt
 * Fecha de creación: 06/10/2025 a las 8:10
 *
 */


/**
 * Dimensiones estándar de la app para paddings.
 *
 * @param SpacingTiny: 2dp           // Para espacios muy pequeños y ajustes finos
 * @param SpacingSmall: 4dp          // Espaciado base pequeño
 * @param SpacingMedium: 8dp         // Espaciado más común entre elementos
 * @param SpacingNormal: 16dp        // Espaciado para separar secciones
 * @param SpacingLarge: 24dp         // Espaciado amplio para márgenes de pantalla
 * @param SpacingExtraLarge: 32dp    // Para Espaciado grandes
 * @param SpacingBigLarge: 44dp      // Para Espaciado muy grandes
 * @param SpacingBigExtraLarge: 90dp // Para Espaciado gigantes
 *
 *
 *
 * Dimensiones estándar de la app para fontSizes.
 *
 * @param FontSizeExtraSmall: 16sp   // Textos muy pequeños, legal
 * @param FontSizeSmall: 18sp        // Textos de apoyo o secundarios
 * @param FontSizeMedium: 20sp       // Tamaño estándar para cuerpo de texto
 * @param FontSizeNormal: 22sp       // Subtítulos o textos destacados
 * @param FontSizeLarge: 24sp        // Títulos de sección
 * @param FontSizeExtraLarge: 28sp   // Títulos principales de pantalla
 *
 * Dimensiones estándar de la app para alturas.
 *
 * @param HeightRowSmall: 30dp
 * @param HeightRowNormal: 40dp
 * @param HeightRowLarge: 50dp
 *
 * Dimensiones estándar de la app para componentes específicos.
 *
 * @param FabDrawerWidth: 120dp      // Ancho del FAB del drawer (grande para accesibilidad)
 * @param FabIconSize: 50dp          // Tamaño del icono del FAB (grande para accesibilidad)
 *
 * Dimensiones estándar de la app para bordes.
 *@param BorderNormal: 1dp
 *@param BorderThin: 0.4dp
 *
 */

// Definimos un objeto para contener todas las dimensiones estándar de la app.
object Dimens {

    // Padding
    val SpacingTiny = 2.dp
    val SpacingSmall = 4.dp
    val SpacingMedium = 8.dp
    val SpacingSemiNormal = 10.dp
    val SpacingNormal = 16.dp
    val SpacingLarge = 24.dp
    val SpacingExtraLarge = 32.dp
    val SpacingBigLarge = 44.dp
    val SpacingBigExtraLarge = 90.dp


    // FontSize
    val FontSizeExtraSmall = 16.sp
    val FontSizeSmall = 18.sp
    val FontSizeMedium = 20.sp
    val FontSizeNormal = 22.sp
    val FontSizeLarge = 24.sp
    val FontSizeExtraLarge = 28.sp

    // Alturas
    val HeightRowSmall = 30.dp
    val HeightRowNormal = 40.dp
    val HeightRowLarge = 50.dp
    val HeightButtonLarge = 60.dp

    // Componentes específicos
    val FabDrawerWidth = 120.dp
    val FabIconSize = 50.dp

    // Borders
    val BorderNormal = 1.dp
    val BorderThin = 0.4.dp
}

