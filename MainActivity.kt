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
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.Routes
import com.example.ui.screens.ClubDetailScreen
import com.example.ui.screens.ClubsScreen
import com.example.ui.screens.HomeStudioScreen
import com.example.ui.screens.LiveStudioScreen
import com.example.ui.screens.OverlaysScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StreamSetupWizardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SignalCyan
import com.example.ui.viewmodel.PulseCastViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as PulseCastApp).container

        setContent {
            MyApplicationTheme {
                val studioViewModel: PulseCastViewModel = viewModel(
                    factory = PulseCastViewModel.Factory(
                        repository = appContainer.repository,
                        preferencesRepository = appContainer.preferencesRepository,
                    ),
                )
                PulseCastRoot(viewModel = studioViewModel)
            }
        }
    }
}

private data class NavTabItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val mainNavTabs = listOf(
    NavTabItem(Routes.STUDIO, R.string.nav_studio, Icons.Rounded.LiveTv, Icons.Outlined.LiveTv, "nav_tab_studio"),
    NavTabItem(Routes.CLUBS, R.string.nav_clubs, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_tab_clubs"),
    NavTabItem(Routes.OVERLAYS, R.string.nav_overlays, Icons.Rounded.Layers, Icons.Outlined.Layers, "nav_tab_overlays"),
    NavTabItem(Routes.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_tab_profile"),
)

@Composable
private fun PulseCastRoot(viewModel: PulseCastViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showChrome = currentRoute in mainNavTabs.map { it.route }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val overlays by viewModel.overlays.collectAsStateWithLifecycle()
    val rtmpDestinations by viewModel.rtmpDestinations.collectAsStateWithLifecycle()
    val draft by viewModel.streamDraft.collectAsStateWithLifecycle()
    val liveRuntime by viewModel.liveRuntime.collectAsStateWithLifecycle()
    val activeNotes by viewModel.activeSessionNotes.collectAsStateWithLifecycle()
    val lastCompleted by viewModel.lastCompletedSession.collectAsStateWithLifecycle()

    val activeOverlay = overlays.firstOrNull {
        it.id == (draft.overlayPresetId ?: preferences.activeOverlayId)
    } ?: overlays.firstOrNull()

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        mainNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SignalCyan,
                                    selectedTextColor = SignalCyan,
                                    indicatorColor = SignalCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        mainNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SignalCyan,
                                    selectedTextColor = SignalCyan,
                                    indicatorColor = SignalCyan.copy(alpha = 0.16f),
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.STUDIO,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.STUDIO) {
                        HomeStudioScreen(
                            preferences = preferences,
                            sessions = sessions,
                            clubs = clubs,
                            activeOverlay = activeOverlay,
                            isLiveActive = liveRuntime.isActive,
                            liveElapsedSeconds = liveRuntime.elapsedSeconds,
                            onStartStreamSetup = { navController.navigate(Routes.STREAM_SETUP) },
                            onQuickGameStream = { gameId ->
                                viewModel.selectGame(gameId)
                                navController.navigate(Routes.STREAM_SETUP)
                            },
                            onOpenLiveStudio = { navController.navigate(Routes.LIVE_STUDIO) },
                            onOpenClub = { clubId -> navController.navigate(Routes.clubDetail(clubId)) },
                            onNavigateToClubs = { navigateTopTab(Routes.CLUBS) },
                            onNavigateToOverlays = { navigateTopTab(Routes.OVERLAYS) },
                            onNavigateToProfile = { navigateTopTab(Routes.PROFILE) },
                        )
                    }

                    composable(Routes.CLUBS) {
                        ClubsScreen(
                            clubs = clubs,
                            onOpenClub = { clubId -> navController.navigate(Routes.clubDetail(clubId)) },
                            onCreateClub = viewModel::createClub,
                        )
                    }

                    composable(
                        route = Routes.CLUB_DETAIL,
                        arguments = listOf(navArgument("clubId") { type = NavType.LongType }),
                    ) { entry ->
                        val clubId = entry.arguments?.getLong("clubId") ?: 0L
                        ClubDetailScreen(
                            clubId = clubId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.OVERLAYS) {
                        OverlaysScreen(
                            presets = overlays,
                            activeOverlayId = activeOverlay?.id ?: 0L,
                            onSavePreset = { viewModel.saveOverlayPreset(it, setAsActive = true) },
                            onDeletePreset = viewModel::deleteOverlayPreset,
                            onSelectActive = viewModel::setActiveOverlay,
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            preferences = preferences,
                            sessions = sessions,
                            rtmpDestinations = rtmpDestinations,
                            onUpdateProfile = viewModel::updateProfile,
                            onUpdateEncoderDefaults = viewModel::updateEncoderDefaults,
                            onSaveRtmp = viewModel::saveRtmpDestination,
                            onDeleteRtmp = viewModel::deleteRtmpDestination,
                            onDeleteSession = viewModel::deleteSession,
                        )
                    }

                    composable(Routes.STREAM_SETUP) {
                        StreamSetupWizardScreen(
                            draft = draft,
                            overlays = overlays,
                            viewModel = viewModel,
                            onClose = { navController.popBackStack() },
                            onLaunchLiveStudio = {
                                navController.navigate(Routes.LIVE_STUDIO) {
                                    popUpTo(Routes.STREAM_SETUP) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(Routes.LIVE_STUDIO) {
                        LiveStudioScreen(
                            draft = draft,
                            activeOverlay = activeOverlay,
                            runtime = liveRuntime,
                            notes = activeNotes,
                            summarySession = lastCompleted,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onExitAfterSummary = {
                                navController.popBackStack(Routes.STUDIO, inclusive = false)
                            },
                        )
                    }
                }
            }
        }
    }
}
