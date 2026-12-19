package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppFABDrawer
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.BotonDrawerEnd
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavDrawerItemModel
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDrawerItems
import kotlinx.coroutines.launch

/**
 * Autor: Fernando Piñón
 * Archivo: ModalDrawer.kt
 * Fecha de creación: 09/07/2025 a las 23:33
 * Fecha de revisión: 19/12/2026
 *
 * Gestiona el menú lateral deslizante de la aplicación. *
 */

/** Cabecera del menú lateral (logo, nombre del conductor, título y subtítulo). */
@Composable
private fun DrawerHeader(userName: String = "") {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MyTheme.colors.background)
                .padding(start = Dimens.SpacingL, end = Dimens.SpacingL, bottom = Dimens.SpacingS),
    ) {
        Column {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.mipmap.ic_logo_round),
                    contentDescription = stringResource(R.string.modal_drawer_flix),
                    modifier =
                        Modifier
                            .padding(top = Dimens.SpacingS)
                            .size(Dimens.Spacing4XL),
                    tint = Color.Unspecified,
                )
                if (userName.isNotBlank()) {
                    Spacer(modifier = Modifier.width(Dimens.SpacingM))
                    MyAppText(
                        text = userName,
                        color = MyTheme.colors.onBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = Dimens.FontSizeM,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(top = Dimens.SpacingS),
                    )
                }
            }
            MyAppText(
                text = stringResource(R.string.modal_drawer_control_horario),
                color = MyTheme.colors.onBackground,
                fontWeight = FontWeight.Normal,
            )
            MyAppText(
                text = stringResource(R.string.modal_drawer_trabajadores_flix),
                color = MyTheme.colors.onTertiary,
                fontWeight = FontWeight.Normal,
                fontSize = Dimens.FontSizeXS,
            )
        }
    }
}

/**
 * Lista de ítems navegables del menú lateral.
 */
@Composable
private fun DrawerContent(
    navController: NavController,
    onItemSelected: (NavDrawerItemModel) -> Unit,
) {
    // Lista de los elementos que se mostrarán en el menú lateral
    val myItems = NavigationDrawerItems.menuItems
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Columna que contiene la lista de opciones del menú lateral
    Column(modifier = Modifier.fillMaxWidth()) {
        // Genera un botón por cada item de la lista y
        // Recorre cada elemento del menú lateral con su índice
        myItems.forEach { drawerItem ->
            val isSelected = currentDestination?.hasRoute(drawerItem.destination::class) ?: false
            NavigationDrawerItem(
                label = {
                    MyAppText(
                        text = stringResource(drawerItem.titleResId),
                        fontWeight = FontWeight.Normal,
                    )
                }, // Muestra el título del elemento
                selected = isSelected, // Indica si el elemento está seleccionado
                // Acción al hacer click: actualiza el índice y cierra el drawer
                onClick = { onItemSelected(drawerItem) },
                modifier = Modifier.padding(end = Dimens.Spacing4XL), // Ajusta el espacio horizontal
                // Icono del elemento
                icon = {
                    Icon(
                        painter = painterResource(id = drawerItem.iconResId),
                        contentDescription = "Ir a ${stringResource(drawerItem.titleResId)}",
                    )
                },
                shape = BotonDrawerEnd,
                colors =
                    NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MyTheme.colors.primary, // Color de fondo del botón seleccionado
                        selectedIconColor = MyTheme.success, // Color del icono del botón seleccionado
                        selectedTextColor = MyTheme.success, // Color del texto del botón seleccionado
                        unselectedContainerColor = MyTheme.colors.secondary, // Color de fondo del botón no seleccionado
                        unselectedIconColor = MyTheme.colors.onSecondary, // Color del icono del botón no seleccionado
                        unselectedTextColor = MyTheme.colors.onSecondary, // Color del texto del botón no seleccionado
                    ),
            )
        }
    }
}

/**
 * Botón flotante (FAB) dentro del Drawer para cerrarlo.
 */
@Composable
fun BoxScope.DrawerFAB(drawerState: DrawerState) {
    MyAppFABDrawer(
        drawerState = drawerState,
        modifier =
            Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = Dimens.Spacing3XL, end = Dimens.SpacingXL),
    )
}

/**
 * Menú lateral principal que envuelve el contenido de la pantalla.
 */
@Composable
fun MyModalDrawer(
    drawerState: DrawerState,
    navController: NavController,
    onNavigate: (route: NavigationDestinations) -> Unit,
    userName: String = "",
    content: @Composable (() -> Unit),
) {
    // Crea un ámbito de corrutinas para manejar la animación del menú lateral
    val scope = rememberCoroutineScope()

    // Contenedor principal del menú lateral
    ModalNavigationDrawer(
        // Estado del menú lateral
        drawerState = drawerState,
        // Contenido del menú lateral
        drawerContent = {
            // Cuerpo del menú lateral
            ModalDrawerSheet(
                drawerShape = MaterialTheme.shapes.small,
                drawerContainerColor = MyTheme.colors.background,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Cabecera del menú lateral
                    DrawerHeader(userName = userName)
                    Spacer(modifier = Modifier.height(Dimens.SpacingS))
                    // Contenido del menú lateral
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MyTheme.colors.secondary),
                    ) {
                        DrawerContent(navController) { selectedItem ->
                            scope.launch { drawerState.close() }
                            onNavigate(selectedItem.destination)
                        }
                        // Botón flotante (FAB) que oculta el menú lateral
                        DrawerFAB(drawerState)
                    }
                }
            }
        },
        scrimColor = Color.Black.copy(alpha = 0.7f), // Color de fondo difuminado cuando el menú está abierto
    ) {
        // Contenido principal de la pantalla (fuera del menú)
        content()
    }
}
