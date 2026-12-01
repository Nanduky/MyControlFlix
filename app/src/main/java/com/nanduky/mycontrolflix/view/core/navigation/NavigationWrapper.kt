package com.nanduky.mycontrolflix.view.core.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.MainActivity
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.MyAppIconHome
import com.nanduky.mycontrolflix.ui.components.icons.MyAppBackNavIcons
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Archive
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Diets
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.DietsYears
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Document
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Home
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.OtherActivity
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.SelectedDiets
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations.Settings
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveMonthDetailScreen
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveMonthDetailViewModel
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveMonthsScreen
import com.nanduky.mycontrolflix.view.screens.archive.ArchiveScreen
import com.nanduky.mycontrolflix.view.screens.diets.DietasAniosList
import com.nanduky.mycontrolflix.view.screens.diets.DietsAniosViewModel
import com.nanduky.mycontrolflix.view.screens.diets.DietsScreen
import com.nanduky.mycontrolflix.view.screens.diets.SelectedDietScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentScreen
import com.nanduky.mycontrolflix.view.screens.documents.DocumentViewModel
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
 * Fecha de revisión 28/11/2026
 *
 * Composable principal que define el grafo de navegación de la aplicación.
 *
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

            // Títulos y descripciones de la topAppBar
            val appNameTitleNormal = stringResource(R.string.app_name)
            val appNameTitleEditing = stringResource(R.string.nav_wrapper_title_edit_day)
            val cancelDescription = stringResource(R.string.nav_wrapper_edit_cancel)

            // Se ejecuta al entrar el la pantalla Home
            LaunchedEffect(uiState.isEditing) {
                // --- MODO EDICIÓN ---
                if (uiState.isEditing) {
                    onTitleChange(appNameTitleEditing)

                    onNavIconChange {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = cancelDescription,
                            modifier =
                                Modifier
                                    .padding(end = Dimens.SpacingXL)
                                    .clickable {
                                        homeViewModel.handleAction(HomeAction.OnCancelEdit)
                                    },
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
                // Limpia la barra inferior al entrar en Home
                onBottomBarChange {}

                val ruta = navBackStackEntry.toRoute<Home>()
                ruta.dateToEdit?.let { fecha ->
                    //  Le decimos al ViewModel que cargue el día.
                    homeViewModel.loadDayToEdit(fecha)
                }
            }

            // Usamos collectAsStateWithLifecycle para observar los cambios de forma segura
            val dietTypeResult by navBackStackEntry.savedStateHandle
                .getStateFlow<EnumDietaDetalle?>(
                    SelectedDiets.KEY_DIET_TYPE,
                    null,
                ).collectAsStateWithLifecycle()

            val dietNameResult by navBackStackEntry.savedStateHandle
                .getStateFlow<String?>(
                    SelectedDiets.KEY_DIET_NAME,
                    null,
                ).collectAsStateWithLifecycle()

            val deleteDietLabel = stringResource(R.string.selected_diets_viewmodel_delete_diet)

            // El LaunchedEffect ahora reacciona a los cambios de estas variables de estado
            LaunchedEffect(dietTypeResult, dietNameResult) {
                val currentType = dietTypeResult
                val currentName = dietNameResult
                if (currentType != null && currentName != null) {
                    val normalizedName =
                        if (currentName == deleteDietLabel) HomeViewModel.DELETE_DIET_OPTION else currentName
                    homeViewModel.onDietResultReturned(currentType, normalizedName)

                    // Limpiamos el estado para que no se vuelva a procesar
                    navBackStackEntry.savedStateHandle.remove<EnumDietaDetalle>(SelectedDiets.KEY_DIET_TYPE)
                    navBackStackEntry.savedStateHandle.remove<String>(SelectedDiets.KEY_DIET_NAME)
                }
            }

            // Obtener el contexto y el texto de "BORRAR DIETA"
            val context = LocalContext.current
            // Estado del Snackbar.
            val snackBarHostState = remember { SnackbarHostState() }
            val listState = rememberLazyListState() // Mueve estos estados aquí

            // Recoge los eventos del ViewModel y los procesa
            LaunchedEffect(key1 = homeViewModel) {
                homeViewModel.eventFlow.collectLatest { event ->
                    when (event) {
                        is HomeViewEvent.ShowSnackbar -> {
                            val resolvedMessage =
                                if (event.args.isEmpty()) {
                                    context.getString(event.messageResId)
                                } else {
                                    context.getString(event.messageResId, *event.args.toTypedArray())
                                }
                            snackBarHostState.currentSnackbarData?.dismiss()
                            snackBarHostState.showSnackbar(
                                message = resolvedMessage,
                                duration = SnackbarDuration.Short,
                            )
                        }

                        is HomeViewEvent.ExitApp -> {
                            (context as? MainActivity)?.finishAffinity()
                        }

                        is HomeViewEvent.ScrollToTop -> {
                            listState.animateScrollToItem(0)
                        }

                        is HomeViewEvent.NavigateBack -> {
                            // Le decimos a la pantalla anterior ('DocumentScreen') que la edición fue un éxito.
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set(Document.KEY_EDIT_SUCCESS, true)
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
                navigateToSelectedDiet = { enumDietaDetalle ->
                    // // Pedir al ViewModel la lista ya filtrada y traducir la opción de borrado en UI
                    val dietNamesToShow =
                        homeViewModel
                            .getDietsNamesForSelection(enumDietaDetalle)
                            .map { option ->
                                if (option == HomeViewModel.DELETE_DIET_OPTION) deleteDietLabel else option
                            }

                    // Navegamos a la pantalla de selección.
                    navController.navigate(
                        SelectedDiets(
                            dietType = enumDietaDetalle,
                            dietNames = dietNamesToShow,
                        ),
                    )
                },
            )
        }

        /**
         * Ruta para la pantalla de "Otras Actividades".
         */
        composable<OtherActivity> {
            // Configuración para Otras Actividades
            val title: String = stringResource(R.string.nav_wrapper_title_other_activities)
            LaunchedEffect(Unit) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }

                onActionsChange { }
            }

            OthersActivityScreen(
                navigateToHome = navController::navigateToHome,
            )
        }

        /**
         * Ruta para la pantalla de documentos (ej. Hoja Mensual).
         */
        composable<Document> { navBackStackEntry ->
            // Obtener el viewModel
            val documentViewModel: DocumentViewModel = hiltViewModel()
            // Recogemos el resultado que nos manda la pantalla Home.
            val editSuccess by navBackStackEntry.savedStateHandle
                .getStateFlow(Document.KEY_EDIT_SUCCESS, false) // Valor inicial 'false'
                .collectAsStateWithLifecycle()

            LaunchedEffect(editSuccess) {
                if (editSuccess) {
                    // Si el resultado es 'true', le decimos al ViewModel que recargue.
                    documentViewModel.loadLastRegisteredMonth()
                    // Y MUY IMPORTANTE: reseteamos el estado para que no se vuelva
                    // a ejecutar si solo hay una recomposición.
                    navBackStackEntry.savedStateHandle[Document.KEY_EDIT_SUCCESS] = false
                }
            }

            // Configuración para Documentos
            val title: String = stringResource(R.string.nav_wrapper_title_current_month)
            LaunchedEffect(Unit) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            DocumentScreen(
                documentViewModel = documentViewModel,
                onNavigateToEditDay = { fechaAEditar ->
                    navController.navigate(Home(dateToEdit = fechaAEditar))
                },
                onBottomBarChange = onBottomBarChange,
            )
        }

        /**
         * Ruta para la pantalla de archivo.
         */
        composable<Archive> {
            val title: String = stringResource(R.string.nav_wrapper_title_archive)
            // Configuración para Archivos
            LaunchedEffect(Unit) {
                onBottomBarChange {}
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            ArchiveScreen(
                onClickAnio = { anio ->
                    navController.navigate(NavigationDestinations.ArchiveMonths(anio))
                },
            )
        }

        /**
         * Ruta para los 12 meses de un año concreto en Archivo.
         */
        composable<NavigationDestinations.ArchiveMonths> { navBackStackEntry ->
            val anio = navBackStackEntry.toRoute<NavigationDestinations.ArchiveMonths>().anio
            val title = stringResource(R.string.nav_wrapper_title_archive_months, anio)
            LaunchedEffect(anio) {
                onBottomBarChange {}
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            ArchiveMonthsScreen(
                onClickMes = { selectedAnio, selectedMes ->
                    navController.navigate(
                        NavigationDestinations.ArchiveMonthDetail(
                            anio = selectedAnio,
                            mes = selectedMes,
                        ),
                    )
                },
            )
        }

        /**
         * Ruta para la hoja mensual (Canvas + PDF) de un mes archivado.
         */
        composable<NavigationDestinations.ArchiveMonthDetail> { navBackStackEntry ->
            val viewModel: ArchiveMonthDetailViewModel = hiltViewModel()
            val editSuccess by navBackStackEntry.savedStateHandle
                .getStateFlow(Document.KEY_EDIT_SUCCESS, false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(editSuccess) {
                if (editSuccess) {
                    viewModel.loadArchivedMonth()
                    navBackStackEntry.savedStateHandle[Document.KEY_EDIT_SUCCESS] = false
                }
            }

            val ruta = navBackStackEntry.toRoute<NavigationDestinations.ArchiveMonthDetail>()
            val title =
                stringResource(
                    R.string.nav_wrapper_title_archive_month_detail,
                    ruta.mes,
                    ruta.anio,
                )
            LaunchedEffect(ruta.anio, ruta.mes) {
                onBottomBarChange {}
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            ArchiveMonthDetailScreen(
                viewModel = viewModel,
                onNavigateToEditDay = { fechaAEditar ->
                    navController.navigate(Home(dateToEdit = fechaAEditar))
                },
                onBottomBarChange = onBottomBarChange,
            )
        }

        /**
         * Ruta para la pantalla de "Ajustes".
         */
        composable<Settings> {
            // Configuración para Ajustes
            val title: String = stringResource(R.string.nav_wrapper_title_settings)
            LaunchedEffect(Unit) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            MySettingScreen(navController = navController, onBottomBarChange = onBottomBarChange)
        }

        /**
         * Ruta que muestra la lista de años en los que hay dietas registradas.
         */
        composable<DietsYears> {
            // Configuración para Dietas por Año
            val title: String = stringResource(R.string.nav_wrapper_title_diets_per_years)
            val aniosViewModel: DietsAniosViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { MyAppIconHome(onClick = navController::navigateToHome) }
            }
            DietasAniosList(
                dietsAniosViewModel = aniosViewModel,
                onClickAnio = { anio ->
                    // Navega a la pantalla que muestra las dietas para el año seleccionado.
                    navController.navigate(Diets(anio))
                },
            )
        }

        /**
         * Ruta para la pantalla que muestra las dietas de un año concreto.
         * Recibe el año como argumento a través de la ruta [Diets].
         */
        composable<Diets> { navBackStackEntry ->
            val anio = navBackStackEntry.toRoute<Diets>().anio
            val title = stringResource(R.string.nav_wrapper_title_diets, anio)
            // Configuración para Dietas de un año
            LaunchedEffect(anio) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { } // Sin acciones
            }
            DietsScreen(navController = navController)
        }

        /**
         * Ruta para la pantalla de selección de una dieta específica.
         */
        composable<SelectedDiets> { navBackStackEntry ->
            val ruta = navBackStackEntry.toRoute<SelectedDiets>()
            val title = stringResource(R.string.nav_wrapper_title_selected_diet)
            LaunchedEffect(Unit) {
                onTitleChange(title)
                onNavIconChange { MyAppBackNavIcons(onClick = navController::popBackStack) }
                onActionsChange { }
            }
            SelectedDietScreen(
                dietType = ruta.dietType,
                dietList = ruta.dietNames,
                onDietSelected = { selectedDietName ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        SelectedDiets.KEY_DIET_TYPE,
                        ruta.dietType,
                    )
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        SelectedDiets.KEY_DIET_NAME,
                        selectedDietName,
                    )
                    navController.popBackStack()
                },
                onNavigateToHome = navController::navigateToHome,
            )
        }
    }
}
