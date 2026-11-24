package com.nanduky.mycontrolflix.view.screens.diets

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppGridCell
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.toSpanishEuroFormat
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MostrarDietasPorAnio.kt
 * Fecha de creación: 28/08/2025 a las 11:27
 * Fecha de revisión: 24/11/2026
 * Contenedor para mostrar los precios de las dietas
 *
 */

/**
 * Contenedor para mostrar los precios de las dietas, agrupados por ámbito.
 * @param dietGroups La lista de grupos de dietas (ej: "NACIONAL", "TIR", etc.).
 */
@Composable
fun MostrarDietasPorAnio(
    dietGroups: List<DietGroupUiModel>,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(count = 2),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Dimens.SpacingL),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXS),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXS),
    ) {
        // --- BUCLE PRINCIPAL: Recorremos los grupos de dietas ---
        dietGroups.forEach { dietGroup ->
            // PINTAMOS LA CABECERA DEL GRUPO (Ej: "NACIONAL")
            item(
                // Titulo (ocupa 2 columnas)
                span = { GridItemSpan(currentLineSpan = 2) },
                key = "header_${dietGroup.groupName}",
            ) {
                MyAppBoxHeader(
                    text = dietGroup.groupName.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    backgroundColor = MyTheme.colors.primary,
                    textColor = MyTheme.colors.onPrimary,
                    fontWeight = FontWeight.Bold,
                    applyInternalPadding = false,
                    fontSize = Dimens.FontSize2XL,
                )
            }

            // PINTAMOS CADA DIETA DE ESE GRUPO (USAREMOS 2 CELDAS POR DIETA)
            dietGroup.dietItems.forEach { dietItem ->
                // Celda 1: Nombre descriptivo de la dieta
                item(key = "name_${dietItem.id}") {
                    MyAppGridCell(
                        text = dietItem.nombreDescriptivo,
                        backgroundColor = MyTheme.colors.primary,
                        textColor = MyTheme.colors.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Celda 2: Precio
                item(key = "price_${dietItem.id}") {
                    MyAppGridCell(
                        // Formateamos el precio para que muestre 2 decimales y el símbolo €
                        text = dietItem.precio.toSpanishEuroFormat(),
                        backgroundColor = MyTheme.colors.onPrimary,
                        textColor = MyTheme.colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // 3. LÓGICA DE TOTALES: Si el grupo requiere mostrar total
            if (dietGroup.showTotal) {
                // Espacio en blanco antes del total
                item(
                    span = { GridItemSpan(2) },
                    key = "spacer_total_${dietGroup.groupName}",
                ) {
                    Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                }

                // La etiqueta "Total"
                item(key = "total_label_${dietGroup.groupName}") {
                    MyAppGridCell(
                        text = stringResource(R.string.header_total) + ":",
                        backgroundColor = MyTheme.colors.primary,
                        textColor = MyTheme.colors.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // El valor del total, con otro color para destacarlo
                item(key = "total_value_${dietGroup.groupName}") {
                    MyAppGridCell(
                        text = dietGroup.total.toSpanishEuroFormat(),
                        // Color secundario para destacar
                        backgroundColor = MyTheme.colors.secondary,
                        textColor = MyTheme.colors.onSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Separador de grupo
            item(
                span = { GridItemSpan(2) },
                key = "footer_spacer_${dietGroup.groupName}",
            ) {
                Spacer(modifier = Modifier.height(height = Dimens.HeightRowM))
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = "MostrarDietasPorAnio - Modo Oscuro",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun MostrarDietasPorAnioPreview() {
    val mockPlaza =
        DietGroupUiModel(
            groupName = "PLAZA",
            dietItems =
                listOf(
                    Diet(
                        id = 1,
                        anio = 2026,
                        ambito = "PLAZA",
                        tipoDieta = EnumDietaDetalle.COMIDA.name,
                        esAdr = false,
                        precio = 15.0,
                        nombreDescriptivo = "Comida",
                        ordenEnGrupo = 1,
                    ),
                ),
            showTotal = false,
            total = 0.0,
        )

    val mockNacional =
        DietGroupUiModel(
            groupName = "NACIONAL",
            dietItems =
                listOf(
                    Diet(
                        id = 2,
                        anio = 2026,
                        ambito = "NACIONAL",
                        tipoDieta = EnumDietaDetalle.COMIDA.name,
                        esAdr = false,
                        precio = 35.0,
                        nombreDescriptivo = "Nacional Comida",
                        ordenEnGrupo = 1,
                    ),
                    Diet(
                        id = 3,
                        anio = 2026,
                        ambito = "NACIONAL",
                        tipoDieta = EnumDietaDetalle.CENA.name,
                        esAdr = false,
                        precio = 50.0,
                        nombreDescriptivo = "Nacional Cena",
                        ordenEnGrupo = 2,
                    ),
                ),
            showTotal = true,
            total = 85.0,
        )

    MyControlFlixTheme(darkTheme = true) {
        MostrarDietasPorAnio(
            dietGroups = listOf(mockPlaza, mockNacional),
            modifier = Modifier.background(MyTheme.colors.background),
        )
    }
}

