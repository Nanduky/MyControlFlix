package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.Diets
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerArchive
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerDietsAnios
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.DrawerDocument
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.Home
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.OtherActivity
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.SelectedDiets
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.SettingsObj
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveScreen
import com.nanduky.mycontrolflix.view.screens.diets.DietasAniosList
import com.nanduky.mycontrolflix.view.screens.diets.DietsAniosViewModel
import com.nanduky.mycontrolflix.view.screens.diets.DietsScreen
import com.nanduky.mycontrolflix.view.screens.diets.SelectedDietScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentViewModel
import com.nanduky.mycontrolflix.view.screens.home.HomeScreen
import com.nanduky.mycontrolflix.view.screens.home.HomeViewModel
import com.nanduky.mycontrolflix.view.screens.home.OthersActivityScreen
import com.nanduky.mycontrolflix.view.screens.settings.MySettingScreen


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationWrapper.kt
 * Fecha de creación: 26/07/2025 a las 9:37
 *
  */
/**
 * Composable principal que define el grafo de navegación de la aplicación.
 *
 * Este `NavHost` contiene todas las rutas y las asocia con sus respectivas pantallas (Composables).
 * Utiliza la navegación de tipo seguro (`type-safe navigation`) con objetos serializables
 * definidos en [RutasDeNavigation], estableciendo [Home] como la pantalla de inicio.
 *
 * @param navController El controlador de navegación que gestiona el estado y la pila de retroceso.
 */
@Composable
fun NavigationWrapper(navController: NavHostController) {
    // Crea el NavHost que contendrá todas las vistas. Al abrir la app se mostrará la pantalla Home
    NavHost(navController = navController, startDestination = Home) {

        composable<Home> { navBackStackEntry ->
            val homeViewModel: HomeViewModel = hiltViewModel()

            // Escuchar si llega un resultado
            LaunchedEffect(Unit) {
                navBackStackEntry.savedStateHandle.getStateFlow<String?>("selected_diet_name", null)
                    .collect { selectedDietName ->
                        if (selectedDietName != null) {
                            // Si llega un nombre, se lo pasamos al ViewModel
                            homeViewModel.onDietResultReturned(selectedDietName)
                            // Limpiamos el valor para no procesarlo de nuevo
                            navBackStackEntry.savedStateHandle.remove<String>("selected_diet_name")
                        }
                    }
            }

            HomeScreen(
                homeViewModel = homeViewModel,
                navigateToDocuments = { date, adr,
                                        startHour, startMinute, endHour, endMinute,
                                        totalMinutes,
                                        desayuno, comida, cena, dormir,
                                        totalDietas ->
                    navController.navigate(
                        DrawerDocument(
                            date,
                            adr,
                            startHour,
                            startMinute,
                            endHour,
                            endMinute,
                            totalMinutes,
                            desayuno,
                            comida,
                            cena,
                            dormir,
                            totalDietas
                        )
                    )
                },
                navigateToOtherActivity = { navController.navigate(OtherActivity) },
                navigateToSelectedDiet = { enumDieta, adrValue ->
                    // Antes de navegar, le decimos al ViewModel qué fila estamos editando
                    homeViewModel.setDietTypeToUpdate(enumDieta)
                    // Navega a la pantalla de selección de dieta pasando los parámetros de forma segura.
                    val ruta = SelectedDiets(enumDieta, adrValue)
                    navController.navigate(ruta)
                }
            )
        }


        /**
         * Ruta para la pantalla de "Otras Actividades".
         */
        composable<OtherActivity> {
            OthersActivityScreen(navController = navController)
        }

        /**
         * Ruta para la pantalla de documentos (ej. Hoja Mensual).
         */
        composable<DrawerDocument> { navBackStackEntry ->
            val ruta = navBackStackEntry.toRoute<DrawerDocument>()
            val documentViewModel: DocumentViewModel = hiltViewModel()
            val state by documentViewModel.uiState.collectAsState()
            DocumentScreen(
                navController = navController,
                isLoading = state.isLoading,
                date = ruta.date,
                adr = ruta.adr,
                startHour = ruta.startHour,
                startMinute = ruta.startMinute,
                endHour = ruta.endHour,
                endMinute = ruta.endMinute,
                totalMinutes = ruta.totalMinutes,
                desayuno = ruta.desayuno,
                comida = ruta.comida,
                cena = ruta.cena,
                dormir = ruta.dormir,
                totalDietas = ruta.totalDietas,

                )
        }

        /**
         * Ruta para la pantalla de archivo.
         */
        composable<DrawerArchive> {
            ArchiveScreen(navController = navController)
        }

        /**
         * Ruta para la pantalla de "Ajustes".
         */
        composable<SettingsObj> {
            MySettingScreen()
        }

        /**
         * Ruta que muestra la lista de años en los que hay dietas registradas.
         */
        composable<DrawerDietsAnios> {
            // Se utiliza un ViewModelFactory para poder instanciar el ViewModel sin parámetros.
            val aniosViewModel: DietsAniosViewModel = hiltViewModel()
            DietasAniosList(
                dietsAniosViewModel = aniosViewModel,
                navController = navController,
                onClickAnio = { anio ->
                    // Navega a la pantalla que muestra las dietas para el año seleccionado.
                    navController.navigate(Diets(anio))
                }
            )
        }

        /**
         * Ruta para la pantalla que muestra las dietas de un año concreto.
         * Recibe el año como argumento a través de la ruta [Diets].
         */
        composable<Diets> { navBackStackEntry ->
            DietsScreen(navController = navController)
        }

        /**
         * Ruta para la pantalla de selección de una dieta específica.
         * Recibe el tipo de dieta y el valor de ADR como argumentos a través de [SelectedDiets].
         */
        composable<SelectedDiets>
        { navBackStackEntry ->
            SelectedDietScreen(navController = navController)
        }
    }
}



