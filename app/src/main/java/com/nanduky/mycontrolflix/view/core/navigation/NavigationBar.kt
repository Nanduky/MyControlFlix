package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.model.NavItem
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DrawerDietsAnios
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
 * Composable "Inteligente" que gestiona el estado y la lógica de la barra de navegación.
 */

// Barra de navegación inferior de Dietas
@Composable
fun MyNavigationBarDietasContent(
    items: List<NavItem>,
    currentDestination: NavDestination?,
    onItemClick: (NavItem) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.secondary) {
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

@Composable
fun MyNavigationBarDietas(
    currentDestination: NavDestination?,
    onNavigateToHome: () -> Unit,
    onBack: () -> Unit,
) {
    // Listado con los elementos de la barra de navegación
    val itemsList =
        listOf(
            NavItem(
                route = DrawerDietsAnios,
                labelResId = R.string.navigation_bar_go_back,
                iconResId = R.drawable.ic_close,
            ),
            NavItem(
                route = Home(),
                labelResId = R.string.navigation_bar_go_to_home,
                iconResId = R.drawable.ic_home,
            ),
        )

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
                DrawerDietsAnios -> {
                    onBack()
                }

                else -> { /* No hacemos nada con otras rutas */ }
            }
        },
    )
}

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
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.secondary,
                unselectedIconColor = MaterialTheme.colorScheme.onPrimary,
                unselectedTextColor = MaterialTheme.colorScheme.onPrimary,
            ),
    )
}

@Preview(name = "Barra de Navegación - Otro Seleccionado", showBackground = true)
@Composable
private fun MyNavigationBarDietasOtroPreview() {
    val previewItems =
        listOf(
            NavItem(Home(), R.string.navigation_bar_go_to_home, R.drawable.ic_home),
            NavItem(DrawerDietsAnios, R.string.navigation_bar_go_back, R.drawable.ic_close),
        )

    MyNavigationBarDietasContent(
        items = previewItems,
        currentDestination = null, // Simula que el otro ítem está seleccionado
        onItemClick = {},
    )
}

