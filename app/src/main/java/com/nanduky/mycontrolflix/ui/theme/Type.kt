package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Type.kt
 * Fecha de revisión: 06/04/2026
 */

// Set of Material typography styles to start with
val Typography =
    Typography(
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
                fontSize = Dimens.FontSizeXS,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp,
            ),
    )
