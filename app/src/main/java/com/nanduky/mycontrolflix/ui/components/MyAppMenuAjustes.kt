package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.nanduky.mycontrolflix.ui.model.MenuItemSettings
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppMenuAjustes.kt
 * Fecha de creación: 04/09/2025 a las 15:11
 * Composable que muestra los ajustes del menú.(tres puntitos)
 *
 * Revisado
 */

/**
 * Muestra un menú desplegable personalizable, normalmente usado para ajustes.
 *
 * @param expandedSettings Controla si el menú está visible o no.
 * @param onDismiss Se invoca cuando el usuario pide cerrar el menú (clic fuera o botón atrás).
 * @param menuList La lista de opciones a mostrar en el menú.
 * @param modifier Modificadores para personalizar el contenedor del DropdownMenu.
 * @param brush El pincel a usar para el borde del menú.
 * @param shape La forma del menú.
 * @param borderWidth El grosor del borde.
 * @param background El color de fondo del menú.
 */
@Composable
fun MyAppMenuAjustes(
    modifier: Modifier = Modifier,
    expandedSettings: Boolean,
    onDismiss: () -> Unit,
    menuList: List<MenuItemSettings>,
    borderWidth: Dp = Dimens.BorderThin,
    shape: Shape = MaterialTheme.shapes.medium,
    brush: Brush = rememberDynamicBrush(),
    background: Color = MyTheme.colors.background,
) {
    DropdownMenu(
        expanded = expandedSettings,
        onDismissRequest = { onDismiss() },
        modifier =
            modifier
                .dynamicBorder(width = borderWidth, shape = shape, brush = brush)
                .background(background),
        shape = shape,
        offset = DpOffset(0.dp, Dimens.SpacingNormal),
        properties =
            PopupProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
            ),
    ) {
        menuList.forEach {
            MyAppDropDownItem(
                option = stringResource(it.textRes),
                icon = it.icon,
                onClick = {
                    onDismiss()
                    it.onClick()
                },
            )
        }
    }
}

