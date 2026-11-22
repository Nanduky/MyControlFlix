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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.ui.components.MyAppTopAppBar
import com.nanduky.mycontrolflix.ui.composables.MyModalDrawer
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import com.nanduky.mycontrolflix.view.core.navigation.NavigationWrapper
import com.nanduky.mycontrolflix.view.core.navigation.navigateToArchive
import com.nanduky.mycontrolflix.view.core.navigation.navigateToDietsYears
import com.nanduky.mycontrolflix.view.core.navigation.navigateToDocument
import com.nanduky.mycontrolflix.view.core.navigation.navigateToHome
import com.nanduky.mycontrolflix.view.core.navigation.navigateToSettings
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyControlFlixTheme {
                val viewModelStoreOwner =
                    checkNotNull(LocalViewModelStoreOwner.current) {
                        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
                    }
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides viewModelStoreOwner,
                ) {
                    // Estado del menú lateral (drawer), inicialmente cerrado
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    // Crea un ámbito de corrutinas para abrir y cerrar el menú lateral
                    val scope = rememberCoroutineScope()
                    // Crea el controlador de navegación
                    val navController = rememberNavController()

                    // --- ESTADOS DE LA UI ---
                    var expandedSettings by remember { mutableStateOf(false) }

                    // Variable para almacenar las acciones de la barra inferior
                    var bottomBar by remember {
                        mutableStateOf<@Composable () -> Unit>({})
                    }

                    // --- NUEVOS ESTADOS PARA LA TOPAPPBAR (EL BUENO) ---
                    var topAppBarTitle by remember { mutableStateOf(getString(R.string.app_name)) }
                    var topAppBarNavIcon by remember {
                        mutableStateOf<(@Composable () -> Unit)?>(
                            null,
                        )
                    }
                    // Variable para almacenar las acciones de la barra superior
                    var topAppBarActions by remember {
                        mutableStateOf<@Composable RowScope.() -> Unit>({})
                    }

                    // Crea el menú lateral deslizante
                    MyModalDrawer(
                        drawerState = drawerState,
                        navController = navController,
                        onNavigate = { route ->
                            /*navController.navigate(route) {
                                // Limpia la pila de navegación hasta el inicio.
                                popUpTo(navController.graph.findStartDestination().id)
                                // Evita crear múltiples copias de la misma pantalla.
                                launchSingleTop = true
                            }*/

                            when (route) {
                                is NavigationDestinations.Home -> navController.navigateToHome()
                                is NavigationDestinations.Document -> navController.navigateToDocument()
                                is NavigationDestinations.Archive -> navController.navigateToArchive()
                                is NavigationDestinations.DietsYears -> navController.navigateToDietsYears()
                                else -> navController.navigate(route) // Para rutas simples
                            }
                            // Cierra el drawer después de navegar.
                            scope.launch {
                                drawerState.close()
                            }
                        },
                    ) {
                        // Crea el andamiaje visual (barra superior, contenido, etc.)
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            // Añade una barra superior personalizada
                            topBar = {
                                MyAppTopAppBar(
                                    title = topAppBarTitle,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    navigationIcon = topAppBarNavIcon,
                                    actions = topAppBarActions,
                                    // Al hacer click en el icono de ajustes, abre el menú de ajustes
                                    onOpenSettings = { expandedSettings = true },
                                    onNavigateToSettings = {
                                        /*navController.navigate(
                                            NavigationDestinations.Settings
                                        )*/
                                        navController.navigateToSettings()
                                    },
                                    expandedSettings = expandedSettings,
                                    onDismissSettings = { expandedSettings = false },
                                )
                            },
                            // Añade una barra inferior personalizada
                            bottomBar = { bottomBar() },
                        ) { innerPadding ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .background(MaterialTheme.colorScheme.background), // Color de mondo del MainActivity
                                contentAlignment = Alignment.Center,
                            ) {
                                // Contenedor de navegación donde están las vistas
                                NavigationWrapper(
                                    navController = navController,
                                    onTitleChange = { newTitle -> topAppBarTitle = newTitle },
                                    onNavIconChange = { newIcon -> topAppBarNavIcon = newIcon },
                                    onActionsChange = { newActions ->
                                        topAppBarActions = newActions
                                    },
                                    onBottomBarChange = { newBottomBar -> bottomBar = newBottomBar },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

