package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppGridCell
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MostrarDietasPorAnio.kt
 * Fecha de creación: 28/08/2025 a las 11:27
 * Contenedor para mostrar los precios de las dietas
 *
 */

/**
 * Contenedor para mostrar los precios de las dietas, agrupados por ámbito.
 * @param dietGroups La lista de grupos de dietas (ej: "NACIONAL", "TIR", etc.).
 */
@Composable
fun MostrarDietasPorAnio(dietGroups: List<DietGroupUiModel>) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = 2),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingTiny)
    ) {
        // --- BUCLE PRINCIPAL: Recorremos los grupos de dietas ---
        dietGroups.forEach { dietGroup ->
            // PINTAMOS LA CABECERA DEL GRUPO (Ej: "NACIONAL")
            item(
                span = { GridItemSpan(currentLineSpan = 2) },// Año (ocupa 2 columnas)
                key = "header_${dietGroup.groupName}"
            ) {
                MyAppBoxHeader(
                    text = dietGroup.groupName.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    backgroundColor = MyTheme.colors.primary,
                    textColor = MyTheme.colors.onPrimary,
                    fontWeight = FontWeight.Bold,
                    applyInternalPadding = false,
                    fontSize = Dimens.FontSizeExtraLarge
                )
            }

            // PINTAMOS CADA DIETA DE ESE GRUPO (USAREMOS 2 CELDAS POR DIETA)
            dietGroup.dietItems.forEach { dietItem ->
                // Celda 1: Nombre descriptivo de la dieta
                item(key = "header_${dietItem.id}") {
                    MyAppGridCell(
                        text = dietItem.nombreDescriptivo,
                        backgroundColor = MyTheme.colors.primary,
                        textColor = MyTheme.colors.onPrimary,
                        fontWeight = FontWeight.Bold,
                        //textAlign = TextAlign.Start <- no ¿implementado?, que no lo añadí
                    )
                }

                // Celda 2: Precio
                item(key = "price_${dietItem.id}") {
                    MyAppGridCell(
                        // Formateamos el precio para que muestre 2 decimales y el símbolo €
                        text = "%,.2f €".format(dietItem.precio),
                        backgroundColor = MyTheme.colors.onPrimary,
                        textColor = MyTheme.colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Separador del año
            item(
                span = { GridItemSpan(2)},
                    key = "footer_spacer_${dietGroup.groupName}"
                ) {
                Spacer(modifier = Modifier.height(height = Dimens.HeightRowNormal))
            }

            /*

                        // Cada dieta
                    dietasPorAnio.listaDeDietasGenerales.forEach { dietaDetalleValor ->
                        // Nombre de la dieta (ocupa 2 columnas)
                        item(
                            span = { GridItemSpan(2) },
                            key = "header_${dietaDetalleValor.nombreDietaGeneralResId}"
                        ) {
                            MyAppBoxHeader(
                                text = stringResource(dietaDetalleValor.nombreDietaGeneralResId),
                                backgroundColor = MyTheme.colors.primary,
                                textColor = MyTheme.colors.onPrimary,
                                fontWeight = FontWeight.Bold,
                                applyInternalPadding = false
                            )
                        }



                    }


                        // Conceptos y precios (cada concepto ocupa una celda)
                        dietaDetalleValor.detallesValorizados.forEach { detalleValor ->
                            item(key = "name_${detalleValor.detalleNombreDieta.stringResId}") {
                                MyAppGridCell(
                                    stringResource(detalleValor.detalleNombreDieta.stringResId),
                                    backgroundColor = MyTheme.colors.primary,
                                    textColor = MyTheme.colors.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            item(key = "price_${detalleValor.detalleNombreDieta.stringResId}") {
                                MyAppGridCell(
                                    text = stringResource(
                                        R.string.mostrar_dietas_por_anio_format_coin,
                                        detalleValor.precio
                                    ),
                                    backgroundColor = MyTheme.colors.onPrimary,
                                    textColor = MyTheme.colors.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        // Si no es la dieta de Plaza, mostrar el total
                        if (dietaDetalleValor.nombreDietaGeneralResId != R.string.mapper_precios_dietas_place) {

                            // Espacio en blanco antes del total
                            item(
                                span = { GridItemSpan(currentLineSpan = 2) },
                                key = "spacer_total_${dietaDetalleValor.nombreDietaGeneralResId}"
                            ) {
                                // espacio antes del total
                                Spacer(modifier = Modifier.height(height = Dimens.SpacingSmall))
                            }
                            // El total de la dieta
                            item(key = "total_label_${dietaDetalleValor.nombreDietaGeneralResId}") {
                                MyAppGridCell(
                                    text = stringResource(R.string.mostrar_dietas_por_anio_grid_total),
                                    backgroundColor = MyTheme.colors.primary,
                                    textColor = MyTheme.colors.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            item(key = "total_value_${dietaDetalleValor.nombreDietaGeneralResId}") {
                                MyAppGridCell(
                                    text = stringResource(
                                        R.string.mostrar_dietas_por_anio_format_coin,
                                        dietaDetalleValor.total
                                    ),
                                    backgroundColor = MyTheme.colors.secondary,
                                    textColor = MyTheme.colors.onSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        // Espacio en blanco después de cada dieta
                        item(
                            span = { GridItemSpan(2) },
                            key = "footer_spacer_${dietaDetalleValor.nombreDietaGeneralResId}"
                        ) {
                            Spacer(modifier = Modifier.height(height = Dimens.HeightRowLarge))
                        }

                        */

        }
    }
}
