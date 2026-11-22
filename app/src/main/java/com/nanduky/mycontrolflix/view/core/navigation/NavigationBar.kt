package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.model.NavItem
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DietsYears
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Home

/**
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationBar
 * Fecha de creación: 24/08/2025 a las 19:19
 * Fechas de Revisión: 01/05/2026
 * Para la barra de navegación de la zona de
 * abajo  de la pantalla con los precios de las dietas
 *
 */

/**
 * Composable que dibuja visualmente la barra de navegación.
 *
 * @param items Lista de elementos [NavItem] que se mostrarán.
 * @param currentDestination El destino actual para saber qué icono iluminar.
 * @param onItemClick Callback que recibe el ítem pulsado.
 */
@Composable
fun MyNavigationBarDietasContent(
    items: List<NavItem>,
    currentDestination: NavDestination?,
    onItemClick: (NavItem) -> Unit,
) {
    NavigationBar(containerColor = MyTheme.colors.secondary) {
        items.forEach { item ->
            val isSelected = currentDestination?.hasRoute(item.route::class) ?: false
            ControlFlixItem(
                navItem = item,
                isSelected = isSelected,
                onClick = { onItemClick(item) },
            )
        }
    }
}

/**
 * Gestiona la lógica y las rutas de la barra de navegación de Dietas.
 *
 * @param currentDestination Destino actual obtenido del NavController.
 * @param onNavigateToHome Acción para ir a la pantalla de Inicio.
 * @param onBack Acción para volver al listado de años.
 */
@Composable
fun MyNavigationBarDietas(
    currentDestination: NavDestination?,
    onNavigateToHome: () -> Unit,
    onBack: () -> Unit,
) {
    // Listado con los elementos de la barra de navegación
    val itemsList =
        remember {
            listOf(
                NavItem(
                    route = DietsYears,
                    labelResId = R.string.navigation_bar_go_back,
                    iconResId = R.drawable.ic_close,
                ),
                NavItem(
                    route = Home(),
                    labelResId = R.string.navigation_bar_go_to_home,
                    iconResId = R.drawable.ic_home,
                ),
            )
        }

    MyNavigationBarDietasContent(
        items = itemsList,
        currentDestination = currentDestination,
        onItemClick = { clickedItem ->
            // Si se pulsa Home
            when (clickedItem.route) {
                is Home -> {
                    onNavigateToHome()
                }

                // Si se pulsa atrás se vuelve a la lista de años
                DietsYears -> {
                    onBack()
                }

                else -> { /* No hacemos nada con otras rutas */ }
            }
        },
    )
}

/**
 * Dibuja un elemento individual (botón) dentro de la barra de navegación.
 *
 * @param navItem Datos del ítem (icono, etiqueta, ruta).
 * @param isSelected Indica si este botón es el que está activo actualmente.
 * @param onClick Acción al pulsar el botón.
 */
@Composable
fun RowScope.ControlFlixItem(
    navItem: NavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    // Obtenemos los strings reales a partir de los IDs
    val label = stringResource(id = navItem.labelResId)

    NavigationBarItem(
        selected = isSelected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(id = navItem.iconResId),
                contentDescription = label,
            )
        },
        label = { MyAppText(label) },
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = MyTheme.colors.onPrimary,
                selectedTextColor = MyTheme.colors.onPrimary,
                indicatorColor = MyTheme.colors.secondary,
                unselectedIconColor = MyTheme.colors.onPrimary,
                unselectedTextColor = MyTheme.colors.onPrimary,
            ),
    )
}

@Preview(name = "Barra de Navegación - Otro Seleccionado", showBackground = true)
@Composable
private fun MyNavigationBarDietasOtroPreview() {
    val previewItems =
        listOf(
            NavItem(Home(), R.string.navigation_bar_go_to_home, R.drawable.ic_home),
            NavItem(DietsYears, R.string.navigation_bar_go_back, R.drawable.ic_close),
        )

    MyNavigationBarDietasContent(
        items = previewItems,
        currentDestination = null, // Simula que el otro ítem está seleccionado
        onItemClick = {},
    )
}

