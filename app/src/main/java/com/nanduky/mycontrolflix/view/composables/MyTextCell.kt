package com.nanduky.mycontrolflix.view.composables

import android.R.attr.fontWeight
import android.R.attr.text
import android.R.attr.textColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyTextCell
 * Fecha de creación: 28/08/2025 a las 9:17
 * Composable para las celdas de texto personalizados
 */


@Composable
fun MyTextCell(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    backgroundColor: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    height: Dp = 40.dp
) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(backgroundColor)
            .border(width = 1.dp, color = Color.Black)
            .wrapContentHeight(Alignment.CenterVertically),
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center,
        color = textColor
    )
}