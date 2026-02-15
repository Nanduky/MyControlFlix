package com.nanduky.mycontrolflix.view.core.navigation


import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Diets
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DrawerArchive
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DrawerDietsAnios
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DrawerDocument
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Home
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.OtherActivity
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.SelectedDiets
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.SettingsObj
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveScreen
import com.nanduky.mycontrolflix.view.screens.diets.DietasAniosList
import com.nanduky.mycontrolflix.view.screens.diets.DietsAniosViewModel
import com.nanduky.mycontrolflix.view.screens.diets.DietsScreen
import com.nanduky.mycontrolflix.view.screens.diets.SelectedDietScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentViewModel
import com.nanduky.mycontrolflix.view.screens.home.EnumADRStatus
import com.nanduky.mycontrolflix.view.screens.home.HomeAction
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
 * definidos en [NavigationDestinations], estableciendo [Home] como la pantalla de inicio.
 *
 * @param navController El controlador de navegación que gestiona el estado y la pila de retroceso.
 */
@Composable
fun NavigationWrapper(
    navController: NavHostController,
    onTitleChange: (String) -> Unit,
    onNavIconChange: ((@Composable () -> Unit)?) -> Unit,
    onActionsChange: (@Composable RowScope.() -> Unit) -> Unit,
    onBottomBarChange: (@Composable () -> Unit) -> Unit,
) {

    // Crea el NavHost que contendrá todas las vistas. Al abrir la app se mostrará la pantalla Home
    NavHost(navController = navController, startDestination = Home()) {

        composable<Home> { navBackStackEntry ->

            // Obtener el ViewModel y su estado
            val homeViewModel: HomeViewModel = hiltViewModel()
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

            // Obtener los strings del titulo de la topAppBar
            val appNameTitleNormal = stringResource(R.string.app_name)
            val appNameTitleEditing = stringResource(R.string.edit_name)
            val cancelDescription = stringResource(R.string.edit_cancel)

            // Se ejecuta al entrar el la pantalla Home
            LaunchedEffect(navBackStackEntry, uiState.isEditing) {
                // --- MODO EDICIÓN ---
                if (uiState.isEditing) {
                    onTitleChange(appNameTitleEditing)

                    onNavIconChange {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = cancelDescription,
                            modifier = Modifier
                                .padding(end = 25.dp)
                                .clickable {
                                    homeViewModel.handleAction(HomeAction.OnCancelEdit)
                                }
                        )
                    }
                    // En el modo edición no hay acciones
                    onActionsChange {}
                } else {
                    // --- MODO NORMAL ---
                    onTitleChange(appNameTitleNormal)
                    onNavIconChange(null) // Hamburguesa en Home
                    onActionsChange { } // Sin acciones
                }
            }

            // Si estamos editando, cargamos el día a editar
            LaunchedEffect(Unit) {
                val ruta = navBackStackEntry.toRoute<Home>()
                ruta.dateToEdit?.let { fecha ->
                    //  Le decimos al ViewModel que cargue el día.
                    homeViewModel.loadDayToEdit(fecha)
                }
            }

            // Limpia la barra inferior al entrar en Home
            onBottomBarChange {}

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

            // Oculta la barra inferior
            onBottomBarChange { }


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

                        is HomeViewEvent.NavigateBack -> {
                            // Le decimos a la pantalla anterior ('DocumentScreen') que la edición fue un éxito.
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set("edit_success", true)
                            navController.popBackStack()
                        }
                    }
                }
            }


            HomeScreen(
                uiState = uiState,
                snackBarHostState = snackBarHostState,
                listState = listState,
                onAction = homeViewModel::handleAction,
                navigateToOtherActivity = navController::navigateToOtherActivity,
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
            // Configuración para Otras Actividades
            LaunchedEffect(Unit) {
                onTitleChange("Otras Actividades")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }

                onActionsChange { }
            }

            OthersActivityScreen(
                navController = navController,
                onBottomBarChange = onBottomBarChange
            )
        }

        /**
         * Ruta para la pantalla de documentos (ej. Hoja Mensual).
         */
        composable<DrawerDocument> { navBackStackEntry ->
            //Obtener el viewModel
            val documentViewModel: DocumentViewModel = hiltViewModel()
            // Recogemos el resultado que nos manda la pantalla Home.
            val editSuccess by navBackStackEntry.savedStateHandle
                .getStateFlow("edit_success", false) // Valor inicial 'false'
                .collectAsStateWithLifecycle()


            LaunchedEffect(editSuccess) {
                if (editSuccess) {
                    // Si el resultado es 'true', le decimos al ViewModel que recargue.
                    documentViewModel.loadLastRegisteredMonth()
                    // Y MUY IMPORTANTE: reseteamos el estado para que no se vuelva
                    // a ejecutar si solo hay una recomposición.
                    navBackStackEntry.savedStateHandle["edit_success"] = false
                }
            }

            // Configuración para Documentos
            LaunchedEffect(Unit) {
                onTitleChange("Mes actual")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            DocumentScreen(
                documentViewModel = documentViewModel,
                navController = navController,
                onBottomBarChange = onBottomBarChange
            )
        }

        /**
         * Ruta para la pantalla de archivo.
         */
        composable<DrawerArchive> {
            // Configuración para Archivos
            LaunchedEffect(Unit) {
                onTitleChange("Archivo")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            ArchiveScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta para la pantalla de "Ajustes".
         */
        composable<SettingsObj> {
            // Configuración para Ajustes
            LaunchedEffect(Unit) {
                onTitleChange("Ajustes")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            MySettingScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta que muestra la lista de años en los que hay dietas registradas.
         */
        composable<DrawerDietsAnios> {
            // Configuración para Dietas por Año
            LaunchedEffect(Unit) {
                onTitleChange("Dietas por Año")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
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
            val anio = navBackStackEntry.toRoute<Diets>().anio
            // Configuración para Dietas de un año
            LaunchedEffect(anio) {
                onTitleChange("Dietas $anio")
                onNavIconChange {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        modifier = Modifier
                            .padding(end = 25.dp)
                            .clickable { navController.popBackStack() }
                    )
                }
                onActionsChange { } // Sin acciones
            }
            DietsScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta para la pantalla de selección de una dieta específica.
         */
        composable<SelectedDiets> { navBackStackEntry ->
            val ruta = navBackStackEntry.toRoute<SelectedDiets>()
            //¿aquí no es necesario el LaunchedEffect?
            SelectedDietScreen(
                navController = navController,
                dietType = ruta.dietType,
                dietList = ruta.dietNames,
            )
        }
    }
}



