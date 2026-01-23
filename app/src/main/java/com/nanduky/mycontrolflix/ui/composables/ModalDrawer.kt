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
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDrawerItem
import com.nanduky.mycontrolflix.ui.components.MyAppFABDrawer
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.botonDrawerEnd
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDrawerItems
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import kotlinx.coroutines.launch

/**
 * Autor: Fernando Piñón
 * Archivo: ModalDrawer
 * Fecha de creación: 09/07/2025 a las 23:33
 * Para hacer el menú lateral deslizante
 *
 * Revisado
 */


/******************************* CABECERA DEL MENU LATERAL ****************************************/

@Composable
private fun DrawerHeader() {
    // Cabecera del menú lateral (logo, título y subtítulo)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MyTheme.colors.background)
            .padding(start = Dimens.SpacingNormal, bottom = Dimens.SpacingMedium),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MyTheme.colors.background),
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    painter = painterResource(R.mipmap.ic_logo_round),
                    contentDescription = stringResource(R.string.modal_drawer_flix),
                    modifier = Modifier
                        .padding(top = Dimens.SpacingMedium)
                        .size(Dimens.SpacingBigExtraLarge),
                    tint = Color.Unspecified
                )
            }
            // Titulo del menú lateral
            MyAppText(
                text = stringResource(R.string.modal_drawer_control_horario),
                color = MyTheme.colors.onBackground,
                fontWeight = FontWeight.Normal
            )
            // Subtitulo del menú lateral
            MyAppText(
                text = stringResource(R.string.modal_drawer_trabajadores_flix),
                color = MyTheme.colors.onTertiary,
                fontWeight = FontWeight.Normal,
                fontSize = Dimens.FontSizeExtraSmall
            )
        }
    }
}

/******************************* LISTA DE ITEMS **************************************************/


@Composable
private fun DrawerContent(selectedIndex: Int, onItemSelected: (NavigationDrawerItem) -> Unit) {

    // Lista de los elementos que se mostrarán en el menú lateral
    val myItems = NavigationDrawerItems.menuItems

    // Columna que contiene la lista de opciones del menú lateral
    Column(modifier = Modifier.fillMaxWidth()) {
        // Genera un botón por cada item de la lista y
        // Recorre cada elemento del menú lateral con su índice
        myItems.forEachIndexed { index, drawerItem ->
            NavigationDrawerItem(
                label = {
                    MyAppText(
                        text = stringResource(drawerItem.titleResId),
                        fontWeight = FontWeight.Normal
                    )
                }, // Muestra el título del elemento
                selected = selectedIndex == index, // Indica si el elemento está seleccionado
                // Acción al hacer click: actualiza el índice y cierra el drawer
                onClick = { onItemSelected(drawerItem) },
                modifier = Modifier.padding(end = Dimens.SpacingBigExtraLarge), // Ajusta el espacio horizontal
                // Icono del elemento
                icon = {
                    Icon(
                        painter = painterResource(id = drawerItem.iconResId),
                        contentDescription = "Ir a ${stringResource(drawerItem.titleResId)}",
                    )
                },
                shape = botonDrawerEnd,
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MyTheme.colors.primary, // Color de fondo del botón seleccionado
                    selectedIconColor = MyTheme.success, // Color del icono del botón seleccionado
                    selectedTextColor = MyTheme.success, // Color del texto del botón seleccionado
                    unselectedContainerColor = MyTheme.colors.secondary, // Color de fondo del botón no seleccionado
                    unselectedIconColor = MyTheme.colors.onPrimary, // Color del icono del botón no seleccionado
                    unselectedTextColor = MyTheme.colors.onPrimary // Color del texto del botón no seleccionado
                ),
            )
        }
    }
}

/******************************* BOTÓN  FLOTANTE **************************************************/

@Composable
fun BoxScope.DrawerFAB(drawerState: DrawerState) {
    MyAppFABDrawer(
        drawerState = drawerState,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(bottom = Dimens.SpacingBigLarge, end = Dimens.SpacingLarge)
    )
}

/******************************* DRAWER PRINCIPAL ************************************************/

@Composable
fun MyModalDrawer(
    drawerState: DrawerState,
    onNavigate: (route: NavigationDestinations) -> Unit,
    content: @Composable (() -> Unit)
) {
    // Índice del elemento seleccionado actualmente
    var selectedIndex by remember { mutableIntStateOf(0) }

    // Crea un ámbito de corrutinas para manejar la animación del menú lateral
    val scope = rememberCoroutineScope()

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    // Contenedor principal del menú lateral
    ModalNavigationDrawer(
        // Estado del menú lateral
        drawerState = drawerState,
        // Contenido del menú lateral
        drawerContent = {
            // Cuerpo del menú lateral
            ModalDrawerSheet(
                drawerShape = MaterialTheme.shapes.small,
                //drawerContentColor = Color.Yellow,
                drawerContainerColor = myColors.background
            ) {

                Column(modifier = Modifier.fillMaxSize()) {
                    // Cabecera del menú lateral
                    DrawerHeader()
                    Spacer(modifier = Modifier.height(Dimens.SpacingMedium))
                    // Contenido del menú lateral
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(myColors.secondary)
                    ) {
                        DrawerContent(selectedIndex) { selectedItem ->
                            selectedIndex = NavigationDrawerItems.menuItems.indexOf(selectedItem)
                            scope.launch { drawerState.close() }
                            onNavigate(selectedItem.destination)
//                            // Navega a la pantalla seleccionada
//                            val routeObject = when (selectedItem.route) {
//                                NavigationRoutes.ROUTE_HOME -> RutasDeNavigation.Home()
//                                NavigationRoutes.ROUTE_DOCUMENT -> RutasDeNavigation.DrawerDocument
//
//
//                                NavigationRoutes.ROUTE_ARCHIVE -> RutasDeNavigation.DrawerArchive
//                                NavigationRoutes.ROUTE_DIETS -> RutasDeNavigation.DrawerDietsAnios
//                                else -> null// Ruta desconocida
//                            }
//                            routeObject?.let { onNavigate(it) }
                        }
                        // Botón flotante (FAB) que oculta el menú lateral

                        DrawerFAB(drawerState)
                    }
                }
            }
        },
        scrimColor = Color.Black.copy(alpha = 0.7f)// Color de fondo difuminado cuando el menú está abierto
    ) {
        // Contenido principal de la pantalla (fuera del menú)
        content()
    }
}
