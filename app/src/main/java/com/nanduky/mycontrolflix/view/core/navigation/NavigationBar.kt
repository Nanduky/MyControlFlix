package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.NavItemDietas
import com.nanduky.mycontrolflix.ui.components.MyControlFlixText

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationBar
 * Fecha de creación: 24/08/2025 a las 19:19
 * Para la barra de navegación de la zona de 
 * abajo  de la pantalla con los precios de las dietas
 *
 * Revisado pero no me ha quedado claro, Si en el futuro se crea un dietsViewModel
 * volver a revisar para refactorizar el código
 */



// Barra de navegación inferior de Dietas
@Composable
fun MyNavigationBarDietasUI(
    items: List<NavItemDietas>,
    selectedItemIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.secondary) {
        items.forEachIndexed { index, item ->
            ControlFlixItems(navItemDietas = item, isSelected = index == selectedItemIndex) {
                onItemSelected(index)
            }
        }
    }
}

@Preview
@Composable
fun MyNavigationBarDietasPreview() {
    val fakeNavController = rememberNavController()
    MyNavigationBarDietas(navController = fakeNavController)
}

@Composable
fun MyNavigationBarDietas(navController: NavController) {
    // Strings para la barra de navegación
    val back = stringResource(R.string.back)
    val start = stringResource(R.string.start)
    val goBack = stringResource(R.string.go_back)
    val goToHome = stringResource(R.string.go_to_home)

    // Listado con los elementos de la barra de navegación
    val itemsList = listOf(
        NavItemDietas(back, R.drawable.ic_close, title = goBack),
        NavItemDietas(start, R.drawable.ic_home, title = goToHome)
    )
    // Variable para el index del elemento seleccionado
    var selectedItemIndex by remember { mutableIntStateOf(0) }

    MyNavigationBarDietasUI(
        items = itemsList,
        selectedItemIndex = selectedItemIndex
    ) { index ->
        selectedItemIndex = index
        when (itemsList[index].name) {
            back -> {
                // Navega a la pantalla de selección de años
                navController.navigate(DrawerDietsAnios) {
                    popUpTo(DrawerDietsAnios) { inclusive = true }
                }
            }
            // Navega a la pantalla de inicio y elimina la pantalla actual de la pila de navegación
            start -> navController.navigate(Home) { popUpTo(Home) { inclusive = true } }
        }
    }

}

@Composable
fun RowScope.ControlFlixItems(
    navItemDietas: NavItemDietas,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = isSelected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(id = navItemDietas.iconResId),
                contentDescription = navItemDietas.title
            )
        },
        label = { MyControlFlixText(navItemDietas.name) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
            indicatorColor = MaterialTheme.colorScheme.secondary,
            unselectedIconColor = MaterialTheme.colorScheme.onPrimary,
            unselectedTextColor = MaterialTheme.colorScheme.onPrimary,

            )
    )
}



