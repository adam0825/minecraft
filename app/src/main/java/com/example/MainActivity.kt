package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.di.AppContainer
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModsScreen
import com.example.ui.screens.SandboxScreen
import com.example.ui.screens.SkinsScreen
import com.example.ui.theme.CraftVaultTheme
import com.example.viewmodel.CraftVaultViewModel
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object SkinsRoute
@Serializable object ModsRoute
@Serializable object PlayRoute

private data class NavTab(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CraftVaultTheme(darkTheme = true) {
                val viewModel: CraftVaultViewModel = viewModel(
                    factory = CraftVaultViewModel.Factory(
                        skinRepository = appContainer.skinRepository,
                        modRepository = appContainer.modRepository,
                        preferencesManager = appContainer.preferencesManager
                    )
                )
                CraftVaultApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CraftVaultApp(viewModel: CraftVaultViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sandboxState by viewModel.sandboxState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val tabs = remember {
        listOf(
            NavTab(HomeRoute, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab(SkinsRoute, "Skins", Icons.Filled.Face, Icons.Outlined.Face, "nav_skins"),
            NavTab(ModsRoute, "Mods", Icons.Filled.Extension, Icons.Outlined.Extension, "nav_mods"),
            NavTab(PlayRoute, "Play", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_play")
        )
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<HomeRoute> {
                        HomeScreen(
                            uiState = uiState,
                            onPlaySandbox = { navigateToTab(PlayRoute) },
                            onNavigateToSkins = { navigateToTab(SkinsRoute) },
                            onNavigateToMods = { navigateToTab(ModsRoute) },
                            onEquipSkin = viewModel::equipSkin,
                            onToggleMod = viewModel::toggleSandboxMod
                        )
                    }
                    composable<SkinsRoute> {
                        SkinsScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectSkinCategory,
                            onSearchChange = viewModel::updateSkinSearch,
                            onLookupPlayer = viewModel::lookupMojangPlayer,
                            onDownloadAndEquip = viewModel::downloadAndEquipSkin,
                            onExportToGallery = viewModel::exportSkinToGallery,
                            onShareUri = viewModel::getSkinShareUri,
                            onCreateCustomSkin = viewModel::createCustomSkin,
                            onPlayWithSkin = {
                                navigateToTab(PlayRoute)
                            }
                        )
                    }
                    composable<ModsRoute> {
                        ModsScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectModCategory,
                            onSearchChange = viewModel::updateModSearch,
                            onSearchSubmit = viewModel::refreshMods,
                            onDownloadMod = viewModel::downloadMod,
                            onToggleSandboxMod = viewModel::toggleSandboxMod,
                            onShareModUri = viewModel::getModShareUri,
                            onPlaySandbox = { navigateToTab(PlayRoute) }
                        )
                    }
                    composable<PlayRoute> {
                        SandboxScreen(
                            sandboxState = sandboxState,
                            equippedSkin = uiState.equippedSkin,
                            mods = uiState.mods,
                            activeEffects = uiState.activeSandboxEffects,
                            onStepPhysics = viewModel::stepSandboxPhysics,
                            onRotateCamera = viewModel::rotateSandboxCamera,
                            onSelectBlock = viewModel::selectSandboxBlock,
                            onToggleBreakMode = viewModel::toggleBreakMode,
                            onInteractVoxel = viewModel::interactWithVoxel,
                            onPlaceNearPlayer = viewModel::placeBlockNearPlayer,
                            onLoadPreset = viewModel::loadWorldPreset,
                            onToggleMod = viewModel::toggleSandboxMod
                        )
                    }
                }
            }
        }
    }
}
