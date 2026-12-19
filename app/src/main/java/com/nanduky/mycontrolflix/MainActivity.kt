package com.nanduky.mycontrolflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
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
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MainActivity.kt
 * Fecha de creación: 26/07/2025 (aprox.)
 * Fecha de revisión: 19/12/2026
 *
 */

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var appUpdateManager: AppUpdateManager
    private var isUpdateDownloaded by mutableStateOf(false)

    private val updateResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { _ ->
            // El usuario canceló la actualización o hubo un error
        }

    private val installStateUpdatedListener =
        InstallStateUpdatedListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) {
                isUpdateDownloaded = true
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appUpdateManager = AppUpdateManagerFactory.create(this)
        appUpdateManager.registerListener(installStateUpdatedListener)
        checkForAppUpdate()

        enableEdgeToEdge()
        setContent {
            MyControlFlixTheme {
                // Estado del menú lateral (drawer), inicialmente cerrado
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                // Crea un ámbito de corrutinas para abrir y cerrar el menú lateral
                val scope = rememberCoroutineScope()
                // Crea el controlador de navegación
                val navController = rememberNavController()
                // Estado para mostrar el Snackbar de actualización descargada
                val snackbarHostState = remember { SnackbarHostState() }

                // Muestra el Snackbar cuando la actualización está lista para instalar
                val updateMessage = stringResource(R.string.in_app_update_downloaded_message)
                val updateAction = stringResource(R.string.in_app_update_downloaded_action)
                LaunchedEffect(isUpdateDownloaded) {
                    if (isUpdateDownloaded) {
                        val result =
                            snackbarHostState.showSnackbar(
                                message = updateMessage,
                                actionLabel = updateAction,
                                duration = SnackbarDuration.Indefinite,
                            )
                        if (result == SnackbarResult.ActionPerformed) {
                            appUpdateManager.completeUpdate()
                        }
                        isUpdateDownloaded = false
                    }
                }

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

                val userName by userPreferencesRepository.userName.collectAsStateWithLifecycle(
                    initialValue = "",
                )

                // Crea el menú lateral deslizante
                MyModalDrawer(
                    drawerState = drawerState,
                    navController = navController,
                    userName = userName,
                    onNavigate = { route ->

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
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        // Añade una barra superior personalizada
                        topBar = {
                            MyAppTopAppBar(
                                title = topAppBarTitle,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                navigationIcon = topAppBarNavIcon,
                                actions = topAppBarActions,
                                // Al hacer clic en el icono de ajustes, abre el menú de ajustes
                                onOpenSettings = { expandedSettings = true },
                                onNavigateToSettings = {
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
                                    .background(MaterialTheme.colorScheme.background), // Color de fondo del MainActivity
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

    private fun checkForAppUpdate() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateResultLauncher,
                    AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE),
                )
            } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                isUpdateDownloaded = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::appUpdateManager.isInitialized) {
            appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    isUpdateDownloaded = true
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::appUpdateManager.isInitialized) {
            appUpdateManager.unregisterListener(installStateUpdatedListener)
        }
    }
}
