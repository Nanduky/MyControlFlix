package com.nanduky.mycontrolflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.ui.components.MyAppTopAppBar
import com.nanduky.mycontrolflix.ui.composables.MyModalDrawer
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavigationWrapper
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyControlFlixTheme {
                val viewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
                    "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
                }
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides viewModelStoreOwner
                ) {

                    // Estado del menú lateral (drawer), inicialmente cerrado
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    // Crea un ámbito de corrutinas para abrir y cerrar el menú lateral
                    val scope = rememberCoroutineScope()
                    // Crea el controlador de navegación
                    val navController = rememberNavController()
                    var expandedSettings by remember { mutableStateOf(false) }

                    // Variable para almacenar las acciones de la barra superior
                    var topAppBarActions by remember {
                        mutableStateOf<@Composable RowScope.() -> Unit>({}) // Un Composable vacío
                    }

                    // Variable para almacenar las acciones de la barra inferior
                    var bottomBar by remember {
                        mutableStateOf<@Composable () -> Unit>({})
                    }

                    // Obtener la entrada actual de la pila de navegación
                    val navBackStackEntry by navController.currentBackStackEntryAsState()

                    //  Este LaunchedEffect se ejecutará CADA VEZ que navBackStackEntry cambie
                    LaunchedEffect(navBackStackEntry) {
                        val currentRoute = try {
                            navBackStackEntry?.toRoute<RutasDeNavigation>()
                        } catch (_: IllegalArgumentException) { null }

                        // Si la ruta actual NO ES DrawerDocument, nos aseguramos de limpiar la barra.
                        if (currentRoute !is RutasDeNavigation.DrawerDocument) {
                            bottomBar = {}
                        }
                    }

                    // Crea el menú lateral deslizante
                    MyModalDrawer(
                        drawerState = drawerState,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                // Limpia la pila de navegación hasta el inicio.
                                popUpTo(navController.graph.findStartDestination().id)
                                // Evita crear múltiples copias de la misma pantalla.
                                launchSingleTop = true
                            }
                            // Cierra el drawer después de navegar.
                            scope.launch {
                                drawerState.close()
                            }
                        }

                    ) {
                        // Crea el andamiaje visual (barra superior, contenido, etc.)
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            // Añade una barra superior personalizada
                            topBar = {
                                MyAppTopAppBar(
                                    navController = navController,
                                    onNavSelected = {
                                        // Al hacer click en el icono del AppBar, lanza una corrutina...
                                        scope.launch {
                                            // ...que abre el menú lateral
                                            drawerState.open()
                                        }
                                    },
                                    // Al hacer click en el icono de ajustes, abre el menú de ajustes
                                    onOpenSettings = { expandedSettings = true },
                                    expandedSettings = expandedSettings,
                                    onDismissSettings = { expandedSettings = false },
                                    actions = topAppBarActions
                                )
                            },
                            // Añade una barra inferior personalizada
                            bottomBar =  bottomBar
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .background(MaterialTheme.colorScheme.background), // Color de mondo del MainActivity
                                contentAlignment = Alignment.Center
                            ) {
                                // Contenedor de navegación donde están las vistas
                                NavigationWrapper(
                                    navController = navController,
                                    onComposing = { newActions ->
                                        topAppBarActions = newActions
                                    },
                                    onBottomBarChange = { newBottomBar ->
                                        bottomBar = newBottomBar
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



