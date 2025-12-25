package com.nanduky.mycontrolflix.view.core.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.MainActivity
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.ui.components.MyAppIconHome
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
import com.nanduky.mycontrolflix.view.screens.home.EnumADRStatus
import com.nanduky.mycontrolflix.view.screens.home.HomeScreen
import com.nanduky.mycontrolflix.view.screens.home.HomeViewEvent
import com.nanduky.mycontrolflix.view.screens.home.HomeViewModel
import com.nanduky.mycontrolflix.view.screens.home.OthersActivityScreen
import com.nanduky.mycontrolflix.view.screens.settings.MySettingScreen
import kotlinx.coroutines.flow.collectLatest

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
fun NavigationWrapper(
    navController: NavHostController,
    onComposing: (@Composable RowScope.() -> Unit) -> Unit,
    onBottomBarChange: (@Composable () -> Unit) -> Unit,
) {

    // Crea el NavHost que contendrá todas las vistas. Al abrir la app se mostrará la pantalla Home
    NavHost(navController = navController, startDestination = Home()) {

        composable<Home> { navBackStackEntry ->
            val homeViewModel: HomeViewModel = hiltViewModel()
            onComposing {} // Esto "limpia" o "resetea" las acciones de la TopAppBar.

            val ruta = navBackStackEntry.toRoute<Home>()
            LaunchedEffect(Unit) {
                // Si dateToEdit no es null, se lo pasamos al viewModel
                ruta.dateToEdit?.let { fecha ->
                    homeViewModel.loadDayToEdit(fecha)
                }
            }

            // Usamos collectAsStateWithLifecycle para observar los cambios de forma segura
            val dietTypeResult by navBackStackEntry.savedStateHandle
                .getStateFlow<EnumDietaDetalle?>("diet_type", null)
                .collectAsStateWithLifecycle()

            val dietNameResult by navBackStackEntry.savedStateHandle
                .getStateFlow<String?>("selected_diet_name", null)
                .collectAsStateWithLifecycle()

            // El LaunchedEffect ahora reacciona a los cambios de estas variables de estado
            LaunchedEffect(dietTypeResult, dietNameResult) {
                val type = dietTypeResult
                val name = dietNameResult
                if (type != null && name != null) {
                    homeViewModel.onDietResultReturned(type, name)

                    // Limpiamos el estado para que no se vuelva a procesar
                    navBackStackEntry.savedStateHandle.remove<EnumDietaDetalle>("diet_type")
                    navBackStackEntry.savedStateHandle.remove<String>("selected_diet_name")
                }
            }

            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

            // Obtener el contexto y el texto de "BORRAR DIETA"
            val context = LocalContext.current
            // Estado del Snackbar.
            val snackBarHostState = remember { SnackbarHostState() }
            val listState = rememberLazyListState() // Mueve estos estados aquí

            val deleteDietText =
                remember { context.getString(R.string.selected_diets_viewmodel_delete_diet) }


            // Recoge los eventos del ViewModel y los procesa
            LaunchedEffect(key1 = homeViewModel) {
                homeViewModel.eventFlow.collectLatest { event -> // ¿este que hago?
                    when (event) {
                        is HomeViewEvent.ShowSnackbar -> {
                            snackBarHostState.currentSnackbarData?.dismiss()
                            snackBarHostState.showSnackbar(
                                message = event.message,
                                duration = event.duration
                            )
                        }

                        is HomeViewEvent.ExitApp -> (context as? MainActivity)?.finishAffinity()
                        is HomeViewEvent.ScrollToTop -> listState.animateScrollToItem(0)
                        is HomeViewEvent.ShowToast -> {
                            Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }


            HomeScreen(
                uiState = uiState,
                snackBarHostState = snackBarHostState,
                listState = listState,
                onAction = homeViewModel::handleAction,
                navigateToOtherActivity = { navController.navigate(OtherActivity) },
                navigateToSelectedDiet = { enumDietaDetalle, adrValue ->
                    val esAdrActivado = (adrValue == EnumADRStatus.SI.name)

                    // Crear la lista de las dietas con el orden específico
                    val dietasOrdenadas = listOf(
                        EnumDietaGeneral.PLAZA,
                        EnumDietaGeneral.NACIONAL,
                        EnumDietaGeneral.ADR,
                        EnumDietaGeneral.TIR,
                        EnumDietaGeneral.ITALIANA,
                        EnumDietaGeneral.ALEMANA,
                    )

                    // Preparamos la lista de nombres SIMPLES que se mostrarán.
                    val dietNamesToShow = mutableListOf<String>()

                    dietasOrdenadas.forEach { enumDietaGeneral ->
                        val dietName = enumDietaGeneral.name

                        when (enumDietaGeneral) {
                            EnumDietaGeneral.PLAZA -> {
                                if (enumDietaDetalle == EnumDietaDetalle.COMIDA) {
                                    dietNamesToShow.add(dietName)
                                }
                            }

                            EnumDietaGeneral.ADR -> {
                                if (esAdrActivado) {
                                    dietNamesToShow.add(dietName)
                                }
                            }

                            EnumDietaGeneral.NACIONAL -> {
                                if (!esAdrActivado) {
                                    dietNamesToShow.add(dietName)
                                }
                            }
                            // El resto (TIR, ITALIANA...) se añaden siempre
                            else -> {
                                dietNamesToShow.add(dietName)
                            }
                        }
                    }

                    // Añadir la opción de borrar la dieta
                    dietNamesToShow.add(deleteDietText)

                    // Navegamos a la pantalla de selección.
                    navController.navigate(
                        SelectedDiets(
                            dietType = enumDietaDetalle,
                            dietNames = dietNamesToShow
                        )
                    )
                }
            )
        }


        /**
         * Ruta para la pantalla de "Otras Actividades".
         */
        composable<OtherActivity> {
            OthersActivityScreen(
                navController = navController,
                onBottomBarChange = onBottomBarChange
            )
        }

        /**
         * Ruta para la pantalla de documentos (ej. Hoja Mensual).
         */
        composable<DrawerDocument> { navBackStackEntry ->
            onComposing { MyAppIconHome(navController = navController) }
            DocumentScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta para la pantalla de archivo.
         */
        composable<DrawerArchive> {
            ArchiveScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta para la pantalla de "Ajustes".
         */
        composable<SettingsObj> {
            MySettingScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta que muestra la lista de años en los que hay dietas registradas.
         */
        composable<DrawerDietsAnios> {
            onComposing { MyAppIconHome(navController = navController) }
            // Se utiliza un ViewModelFactory para poder instanciar el ViewModel sin parámetros.
            val aniosViewModel: DietsAniosViewModel = hiltViewModel()
            DietasAniosList(
                onBottomBarChange = onBottomBarChange,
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
            onComposing { }
            DietsScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta para la pantalla de selección de una dieta específica.
         */
        composable<SelectedDiets> { navBackStackEntry ->
            val ruta = navBackStackEntry.toRoute<SelectedDiets>()

            SelectedDietScreen(
                navController = navController,
                dietType = ruta.dietType,
                dietList = ruta.dietNames,
            )
        }
    }
}



