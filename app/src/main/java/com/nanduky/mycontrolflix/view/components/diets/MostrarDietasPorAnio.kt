package com.nanduky.mycontrolflix.view.components.diets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppGridCell
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MostrarDietasPorAnio
 * Fecha de creación: 28/08/2025 a las 11:27
 * Contenedor para mostrar los precios de las dietas
 *
 * Revisado
 */


@Preview
@Composable
fun MostrarDietasPorAnioPreview() {
    MostrarDietasPorAnio(
        dietasPorAnio = DietasPorAnio(2025, emptyList())
    )
}


@Composable
fun MostrarDietasPorAnio(dietasPorAnio: DietasPorAnio) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = 2),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Año (ocupa 2 columnas)
        item(span = { GridItemSpan(currentLineSpan = 2) }) {
            MyAppBoxHeader(
                text = dietasPorAnio.anio.toString(),
                backgroundColor = MaterialTheme.colorScheme.primary,
                textColor = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                applyInternalPadding = false,
                fontSize = Dimens.FontSizeExtraLarge
            )
        }

        // Separador del año
        item { // Si no quieres animar este spacer, simplemente no lo envuelvas
            Spacer(modifier = Modifier.height(height = 42.dp))
        }

        // Cada dieta
        dietasPorAnio.dietas.forEach { dietaDetalleValor ->
            // Nombre de la dieta (ocupa 2 columnas)
            item(span = { GridItemSpan(2) }
            ) {
                MyAppBoxHeader(
                    text = stringResource(dietaDetalleValor.nombreId),
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    applyInternalPadding = false
                )
            }

            // Conceptos y precios (cada concepto ocupa una celda)
            dietaDetalleValor.detallesValorizados.forEach { detalleValor ->
                item {
                    MyAppGridCell(
                        stringResource(detalleValor.detalleNombreDieta.stringResId),
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        textColor = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item {
                    MyAppGridCell(
                        text = "%.2f €".format(detalleValor.precio),
                        backgroundColor = MaterialTheme.colorScheme.onPrimary,
                        textColor = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Si no es la dieta de Plaza, mostrar el total
            if (dietaDetalleValor.nombreId != R.string.obj_place) {

                // Espacio en blanco antes del total
                item(span = { GridItemSpan(currentLineSpan = 2) }) {
                    // espacio antes del total
                    Spacer(modifier = Modifier.height(height = 6.dp))
                }
                // El total de la dieta
                item {
                    MyAppGridCell(
                        "TOTAL: ",
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        textColor = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    MyAppGridCell(
                        " %.2f €".format(dietaDetalleValor.total),
                        backgroundColor = MaterialTheme.colorScheme.secondary,
                        textColor = MaterialTheme.colorScheme.onSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            // Espacio en blanco después de cada dieta
            item { // Si no quieres animar este spacer, no lo envuelvas
                Spacer(modifier = Modifier.height(height = 50.dp))
            }
        }
    }
}
