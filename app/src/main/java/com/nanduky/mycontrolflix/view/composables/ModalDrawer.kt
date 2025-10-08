package com.nanduky.mycontrolflix.view.composables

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.dataset.DefaultDrawerItems
import com.nanduky.mycontrolflix.ui.components.MyAppFABDrawer
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.botonDrawerEnd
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
    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme
    // Cabecera del menú lateral (logo, título y subtítulo)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(myColors.background)
            .padding(start = Dimens.SpacingNormal, bottom = Dimens.SpacingMedium),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(myColors.background),
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    painter = painterResource(R.mipmap.ic_logo_round),
                    contentDescription = stringResource(R.string.flix),
                    modifier = Modifier
                        .padding(top = Dimens.SpacingMedium)
                        .width(90.dp)
                        .height(90.dp),
                    tint = Color.Unspecified
                )
            }
            // Titulo del menú lateral
            MyAppText(
                text = stringResource(R.string.control_horario),
                color = myColors.onBackground,
                fontWeight = FontWeight.Normal
            )
            // Subtitulo del menú lateral
            MyAppText(
                text = stringResource(R.string.trabajadores_flix),
                color = myColors.onTertiary,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            )
        }
    }
}

/******************************* LISTA DE ITEMS **************************************************/


@Composable
private fun DrawerContent(selectedIndex: Int, onItemSelected: (index: Int) -> Unit) {

    // Lista de los elementos que se mostrarán en el menú lateral
    val myItems = DefaultDrawerItems.mainMenuItems

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    // Columna que contiene la lista de opciones del menú lateral
    Column(modifier = Modifier.fillMaxWidth()) {
        // Genera un botón por cada item de la lista y
        // Recorre cada elemento del menú lateral con su índice
        myItems.forEachIndexed { index, drawerItem ->
            NavigationDrawerItem(
                label = {
                    MyAppText(
                        drawerItem.title,
                        fontWeight = FontWeight.Normal
                    )
                }, // Muestra el título del elemento
                selected = selectedIndex == index, // Indica si el elemento está seleccionado
                // Acción al hacer click: actualiza el índice y cierra el drawer
                onClick = { onItemSelected(index) },
                modifier = Modifier.padding(end = 90.dp), // Ajusta el espacio horizontal
                // Icono del elemento
                icon = {
                    Icon(
                        painter = painterResource(id = drawerItem.iconResId),
                        contentDescription = drawerItem.title,
                    )
                },
                shape = botonDrawerEnd,
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = myColors.primary, // Color de fondo del botón seleccionado
                    selectedIconColor = Color.Green, // Color del icono del botón seleccionado
                    selectedTextColor = Color.Green, // Color del texto del botón seleccionado
                    unselectedContainerColor = myColors.secondary, // Color de fondo del botón no seleccionado
                    unselectedIconColor = myColors.onPrimary, // Color del icono del botón no seleccionado
                    unselectedTextColor = myColors.onPrimary // Color del texto del botón no seleccionado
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
            .padding(bottom = 44.dp, end = 24.dp)
    )
}

/******************************* DRAWER PRINCIPAL ************************************************/

@Composable
fun MyModalDrawer(
    drawerState: DrawerState,
    navigateToHome: () -> Unit,
    navigateToDocument: () -> Unit,
    navigateToArchive: () -> Unit,
    navigateToDiets: () -> Unit,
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
                    Spacer(modifier = Modifier.height(10.dp))
                    // Contenido del menú lateral
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(myColors.secondary)
                    ) {
                        DrawerContent(selectedIndex) { index ->
                            selectedIndex = index
                            scope.launch { drawerState.close() }
                            when (index) {
                                0 -> navigateToHome()
                                1 -> navigateToDocument()
                                2 -> navigateToArchive()
                                3 -> navigateToDiets()
                            }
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
