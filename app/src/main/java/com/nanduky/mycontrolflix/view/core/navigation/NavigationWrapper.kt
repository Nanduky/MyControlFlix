package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveScreen
import com.nanduky.mycontrolflix.view.screens.diets.DietasAniosList
import com.nanduky.mycontrolflix.view.screens.diets.DietsAniosViewModel
import com.nanduky.mycontrolflix.view.screens.diets.DietsAniosViewModelFactory
import com.nanduky.mycontrolflix.view.screens.diets.DietsScreen
import com.nanduky.mycontrolflix.view.screens.diets.SelectedDietScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentScreen
import com.nanduky.mycontrolflix.view.screens.home.HomeScreen
import com.nanduky.mycontrolflix.view.screens.home.OthersActivityScreen
import com.nanduky.mycontrolflix.view.screens.home.TipoDietaEnum
import com.nanduky.mycontrolflix.view.screens.settings.MySettingScreen

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavigationWrapper
 * Fecha de creación: 26/07/2025 a las 9:37
 *
 * Revisado
 */

@Composable
fun NavigationWrapper(navController: NavHostController) {
    // Crea el controlador de navegación de todas las vistas que tengamos
    //val navController = rememberNavController()


    // Crea el NavHost que contendrá todas las vistas. Al abrir la app se mostrará la pantalla Home
    NavHost(navController = navController, startDestination = Home) {
        // composable de la pantalla Home
        composable<Home> {
            HomeScreen(
                navigateToOtherActivity = { navController.navigate(OtherActivity) },
                navigateToSelectedDiet = { tipoDietaEnum, adrValue ->
                    navController.navigate("selectedDietScreen/${tipoDietaEnum.name}/$adrValue")
                }
            )
        }

        // composable de la pantalla Otras Actividades
        composable<OtherActivity> {
            OthersActivityScreen(navController = navController)
        }

        // composable de la pantalla Hoja Mensual
        composable<DrawerDocument> {
            DocumentScreen(navController = navController)
        }

        // composable de la pantalla Archivo
        composable<DrawerArchive> {
            ArchiveScreen(navController = navController)
        }

        // Composable de la pantalla  de ajustes
        composable<SettingsObj> {
            MySettingScreen(/*navController = navController*/)
        }


        // composable de la pantalla de los años en los que hay dietas
        composable<DrawerDietsAnios> {
            // Crear el factory para la inyección de dependencias
            val factory  = DietsAniosViewModelFactory()
            // Crear el viewModel usando el factory
            val aniosViewModel : DietsAniosViewModel = viewModel(factory = factory)
            DietasAniosList(
                dietsAniosViewModel = aniosViewModel,
                navController = navController,
                onClickAnio = { anio ->
                    navController.navigate(("diets/$anio"))
                }
            )
        }

        //
        composable(
            route = "diets/{anio}",
            arguments = listOf(navArgument("anio") { type = NavType.IntType })
        ) { navBackStackEntry ->
            val datosDietas = getPreciosDietas()
            val anio =
                navBackStackEntry.arguments?.getInt("anio") ?: datosDietas.maxOfOrNull { it.anio }
                ?: 2023
            DietsScreen(anio = anio, navController = navController)

        }


        // composable de la pantalla Seleccionar dieta
        composable(
            route = "selectedDietScreen/{tipoDietaSelected}/{adr}",
            arguments = listOf(
                navArgument("tipoDietaSelected") {
                    type = NavType.StringType
                }, // "Desayuno", "comida", "Cena"...
                navArgument("adr") { type = NavType.StringType } // "Si" o "No"
            )
        ) { navBackStackEntry ->
            val tipoDietaSelected = navBackStackEntry.arguments?.getString("tipoDietaSelected")
                ?: TipoDietaEnum.DESAYUNO.name
            val adrValue = navBackStackEntry.arguments?.getString("adr") ?: "No"

            SelectedDietScreen(
                tipoDietaEnum = TipoDietaEnum.valueOf(tipoDietaSelected),
                adr = adrValue,
                navController = navController
            )
        }
    }
}
