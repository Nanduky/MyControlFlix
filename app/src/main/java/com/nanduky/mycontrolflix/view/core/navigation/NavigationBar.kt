package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.NavItem
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.Diets
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerArchive
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerDietsAnios
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerDocument
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.Home
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.OtherActivity
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.SelectedDiets
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.SettingsObj

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationBar
 * Fecha de creación: 24/08/2025 a las 19:19
 * Para la barra de navegación de la zona de 
 * abajo  de la pantalla con los precios de las dietas
 *
 * Revisado pero no me ha quedado claro, Si en el futuro se crea un dietsViewModel
 * volver a revisar para re factorizar el código
 */

/**
 * Composable "Inteligente" que gestiona el estado y la lógica de la barra de navegación.
 */

// Barra de navegación inferior de Dietas
@Composable
fun MyNavigationBarDietas_UI(
    items: List<NavItem>,
    currentRoute: RutasDeNavigation?,
    onItemClick: (NavItem) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.secondary) {
        items.forEach { item ->
            val isSelected = item.route == currentRoute
            ControlFlixItem(
                navItem = item,
                isSelected = isSelected,
                onClick = { onItemClick(item) }
            )
        }
    }
}


@Composable
fun MyNavigationBarDietas(navController: NavController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = try {
        navBackStackEntry?.toRoute<RutasDeNavigation>()
    } catch (_: IllegalArgumentException) {
        // Si toRoute falla (p. ej., durante el arranque), tratamos la ruta como nula.
        null
    }


    // Listado con los elementos de la barra de navegación
    val itemsList = listOf(
        NavItem(
            route = DrawerDietsAnios,
            labelResId = R.string.navigation_bar_go_back,
            iconResId = R.drawable.ic_close
        ),
        NavItem(
            route = Home,
            labelResId = R.string.navigation_bar_go_to_home,
            iconResId = R.drawable.ic_home
        )
    )


    MyNavigationBarDietas_UI(
        items = itemsList,
        currentRoute = currentRoute, //...?.toString() redundante
        onItemClick = { clickedItem ->
            // Si se pulsa Home
            when (clickedItem.route) {
                Home -> {
                    navController.navigate(Home) {
                        // Limpia TODA la pila hasta la pantalla de inicio y pon Home como nueva raíz.
                        popUpTo(Home) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }

                // Si se pulsa atrás se vuelve a la lista de años
                DrawerDietsAnios -> {
                    navController.popBackStack()
                }

                DrawerArchive -> TODO()
                DrawerDocument -> TODO()
                OtherActivity -> TODO()
                is SelectedDiets -> TODO()
                SettingsObj -> TODO()
                is Diets -> TODO()
            }
        }
    )
}


@Composable
fun RowScope.ControlFlixItem(
    navItem: NavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Obtenemos los strings reales a partir de los IDs
    val label = stringResource(id = navItem.labelResId)

    NavigationBarItem(
        selected = isSelected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(id = navItem.iconResId),
                contentDescription = label
            )
        },
        label = { MyAppText(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
            indicatorColor = MaterialTheme.colorScheme.secondary,
            unselectedIconColor = MaterialTheme.colorScheme.onPrimary,
            unselectedTextColor = MaterialTheme.colorScheme.onPrimary,

            )
    )
}


@Preview(name = "Barra de Navegación - Otro Seleccionado", showBackground = true)
@Composable
private fun MyNavigationBarDietasOtroPreview() {
    val previewItems = listOf(
        NavItem(Home, R.string.navigation_bar_go_to_home, R.drawable.ic_home),
        NavItem(DrawerDietsAnios, R.string.navigation_bar_go_back, R.drawable.ic_close)
    )

    MyNavigationBarDietas_UI(
        items = previewItems,
        currentRoute = DrawerDietsAnios, // Simula que el otro ítem está seleccionado
        onItemClick = {}
    )
}


