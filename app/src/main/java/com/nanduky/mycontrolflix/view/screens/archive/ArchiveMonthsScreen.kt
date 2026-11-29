package com.nanduky.mycontrolflix.view.screens.archive

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppBoxHeader
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthsScreen.kt
 * Fecha de creación: 29/11/2026 a las 22:37
 *
 */

@Composable
fun ArchiveMonthsScreen(
    onClickMes: (anio: Int, mes: Int) -> Unit,
    modifier: Modifier = Modifier,
    archiveMonthsViewModel: ArchiveMonthsViewModel = hiltViewModel(),
) {
    val uiState by archiveMonthsViewModel.uiState.collectAsStateWithLifecycle()

    ArchiveMonthsContent(
        uiState = uiState,
        onClickMes = onClickMes,
        modifier = modifier,
    )
}

@Composable
fun ArchiveMonthsContent(
    uiState: ArchiveMonthsUiState,
    onClickMes: (anio: Int, mes: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val myColors = MaterialTheme.colorScheme

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier =
            modifier
                .fillMaxSize()
                .background(myColors.background),
        contentPadding = PaddingValues(Dimens.SpacingM),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            MyAppBoxHeader(
                text = stringResource(R.string.archive_months_header, uiState.anio),
                fontWeight = FontWeight.Bold,
            )
        }

        items(
            items = uiState.meses,
            key = { it.monthNumber },
        ) { item ->
            val tieneDiasTrabajados = item.workedDaysCount > 0
            val containerColor =
                if (tieneDiasTrabajados) {
                    MyTheme.colors.secondary
                } else {
                    MyTheme.colors.surface.copy(alpha = 0.6f)
                }
            val borderColor =
                if (tieneDiasTrabajados) {
                    MyTheme.colors.primary
                } else {
                    MyTheme.colors.onSurface.copy(alpha = 0.2f)
                }

            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.HeightCardMonth)
                        .clickable { onClickMes(uiState.anio, item.monthNumber) },
                shape = RoundedCornerShape(Dimens.SpacingM),
                colors = CardDefaults.cardColors(containerColor = containerColor),
                border = BorderStroke(1.dp, borderColor),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.HeightCardMonth)
                            .padding(vertical = Dimens.SpacingM, horizontal = Dimens.SpacingXS),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    MyAppText(
                        text = String.format(Locale.ROOT, "%02d", item.monthNumber),
                        fontSize = Dimens.FontSizeXL,
                        fontWeight = FontWeight.Bold,
                        color = if (tieneDiasTrabajados) MyTheme.colors.onSecondary else MyTheme.colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                    MyAppText(
                        text = item.monthName,
                        fontSize = Dimens.FontSize2XS,
                        fontWeight = FontWeight.SemiBold,
                        color = MyTheme.colors.onSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingXS))
                    MyAppText(
                        text =
                            pluralStringResource(
                                id = R.plurals.archive_months_worked_days,
                                count = item.workedDaysCount,
                                item.workedDaysCount,
                            ),
                        fontSize = Dimens.FontSize3XS,
                        color =
                            if (tieneDiasTrabajados) {
                                MyTheme.customColors.success
                            } else {
                                MyTheme.colors.onSurface.copy(alpha = 0.6f)
                            },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ArchiveMonthsContentPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ArchiveMonthsContent(
                uiState =
                    ArchiveMonthsUiState(
                        anio = 2026,
                        meses =
                            listOf(
                                MonthArchiveItem(1, "Enero", 21),
                                MonthArchiveItem(2, "Febrero", 19),
                                MonthArchiveItem(3, "Marzo", 0),
                                MonthArchiveItem(4, "Abril", 1),
                            ),
                    ),
                onClickMes = { _, _ -> },
            )
        }
    }
}
