package com.nanduky.mycontrolflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.view.composables.MyModalDrawer
import com.nanduky.mycontrolflix.ui.components.MyAppTopAppBar
import com.nanduky.mycontrolflix.view.core.navigation.DrawerArchive
import com.nanduky.mycontrolflix.view.core.navigation.DrawerDietsAnios
import com.nanduky.mycontrolflix.view.core.navigation.DrawerDocument
import com.nanduky.mycontrolflix.view.core.navigation.Home
import com.nanduky.mycontrolflix.view.core.navigation.NavigationWrapper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyControlFlixTheme {
                // Estado del menú lateral (drawer), inicialmente cerrado
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                // Crea un ámbito de corrutinas para abrir y cerrar el menú lateral
                val scope = rememberCoroutineScope()
                // Crea el controlador de navegación
                val navController = rememberNavController()
                var expandedSettings by remember { mutableStateOf(false) }


                // Crea el menú lateral deslizante
                MyModalDrawer(
                    drawerState = drawerState,
                    navigateToHome = { navController.navigate(Home) }, // Navega a la vista Home
                    navigateToDocument = { navController.navigate(DrawerDocument) }, // Navega a la vista Document (Hoja Mensual)
                    navigateToArchive = { navController.navigate(DrawerArchive) }, // Navega a la vista Archivo
                    navigateToDiets = { navController.navigate(DrawerDietsAnios) }, // Navega a la vista Dietas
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
                                onDismissSettings = { expandedSettings = false }

                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(MaterialTheme.colorScheme.background), // Color de mondo del MainActivity
                            contentAlignment = Alignment.Center
                        ) {
                            // Contenedor de navegación donde están las vistas
                            NavigationWrapper(navController = navController)
                        }
                    }
                }
            }
        }
    }
}



