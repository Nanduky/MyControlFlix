package com.nanduky.mycontrolflix.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.core.navigation.Home
import com.nanduky.mycontrolflix.view.utils.dynamicBrush
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Buttons
 * Fecha de creación: 26/07/2025 a las 23:48
 * Archivo que contiene los botones como el FAB
 *
 * Revisado
 */



// Estilo Box botones grandes
@Composable
fun MyBoxButtonBig(text: String) {

    Text(
        text = text,
        Modifier
            .height(60.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12))
            .border(
                width = 0.4.dp,
                shape = RoundedCornerShape(12),
                brush = dynamicBrush()
            )
            .background(MaterialTheme.colorScheme.primary)
            .wrapContentSize(Alignment.Center),
        color = MaterialTheme.colorScheme.onPrimary,
        fontSize = 20.sp
    )
}

// Estilo Box botones normales
@Composable
fun MyBoxButtonNormal(
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    colorDeFondo: Color = MaterialTheme.colorScheme.primary
) {
    Text(
        text = text,
        Modifier
            .height(40.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12))
            .border(
                width = 0.4.dp,
                shape = RoundedCornerShape(12),
                brush = dynamicBrush()
            )
            .background(colorDeFondo)
            .wrapContentSize(Alignment.Center),
        color = textColor,
        fontSize = 20.sp,
    )
}

@Composable
// Botón flotante (FAB) que lleva a la pantalla de inicio ( desde otras actividades por ejemplo)
fun MyFABHome(modifier: Modifier = Modifier, navController: NavController) {
    FloatingActionButton(
        onClick = {
            navController.navigate(Home) {
                popUpTo(Home) { inclusive = true }// Limpia el backstack
            }
        },
        modifier = modifier.border(
            width = 0.4.dp,
            shape = RoundedCornerShape(50),
            brush = dynamicBrush()
        ),
        shape = RoundedCornerShape(50),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_home),
            contentDescription = stringResource(R.string.icon_home)
        )
    }
}

@Composable
// Botón flotante (FAB) que oculta el menú lateral
fun MyFABDrawer(drawerState: DrawerState, modifier: Modifier = Modifier) {

    // Crea un ámbito de corrutinas para manejar la animación del menú lateral
    val scope = rememberCoroutineScope()

    // Botón flotante (FAB) que oculta el menú lateral
    FloatingActionButton(
        onClick = {
            scope.launch { drawerState.close() }
        },
        modifier = modifier
            .width(120.dp)
            .height(50.dp)
            .border(
                width = 0.4.dp,
                shape = RoundedCornerShape(50),
                brush = dynamicBrush()
            ),
        shape = RoundedCornerShape(50),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary

    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            modifier = Modifier.size(50.dp)
        )
    }

}

//@Composable
// Botón que limpia el form
//fun MyButtonClean(modifier: Modifier = Modifier) {
//
//}