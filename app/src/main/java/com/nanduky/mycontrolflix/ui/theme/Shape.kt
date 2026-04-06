package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Shape.kt
 * Fecha de creación: 04/10/2025 a las 8:21
 * Fecha de revisión: 06/04/2026
 *
 */

val shapes =
    Shapes(
        small = RoundedCornerShape(5.dp),
        medium = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(32.dp),
        extraSmall = RoundedCornerShape(50.dp),
    )

//  para guardar formas personalizadas
val ShapeLabelStart: RoundedCornerShape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp)
val ShapeLabelEnd: RoundedCornerShape = RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)
val BotonDrawerEnd: RoundedCornerShape = RoundedCornerShape(topEnd = 35.dp, bottomEnd = 35.dp)

