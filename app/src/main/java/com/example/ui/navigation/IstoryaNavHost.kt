package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.IstoryaBottomNavBar
import com.example.ui.components.IstoryaNavigationRail
import com.example.ui.components.IstoryaTab
import com.example.ui.screens.ArFloatingOverlayScreen
import com.example.ui.screens.ArViewfinderScreen
import com.example.ui.screens.HeritageKnowledgeCheckScreen
import com.example.ui.screens.HomeDiscoveryHubScreen
import com.example.ui.screens.LandmarkHistoricalDossierScreen
import com.example.ui.screens.SpatialRouteNavigationScreen
import com.example.viewmodel.IstoryaViewModel

object IstoryaRoutes {
    const val EXPLORE = "explore"
    const val AR_VIEWFINDER = "ar_viewfinder"
    const val AR_OVERLAY = "ar_overlay/{landmarkId}"
    const val DOSSIER = "dossier/{landmarkId}"
    const val MAP_ROUTES = "map_routes?landmarkId={landmarkId}"
    const val HERITAGE_QUIZ = "heritage_quiz"

    fun arOverlay(landmarkId: String) = "ar_overlay/$landmarkId"
    fun dossier(landmarkId: String) = "dossier/$landmarkId"
    fun mapRoutes(landmarkId: String? = null) =
        if (landmarkId != null) "map_routes?landmarkId=$landmarkId" else "map_routes"
}

@Composable
fun IstoryaApp(
    viewModel: IstoryaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: IstoryaRoutes.EXPLORE

    val showChrome = currentRoute != IstoryaRoutes.AR_VIEWFINDER
    val activeTab = when {
        currentRoute.startsWith("ar_overlay") || currentRoute == IstoryaRoutes.AR_VIEWFINDER -> IstoryaTab.AR_CAMERA
        currentRoute.startsWith("map_routes") -> IstoryaTab.MAP_ROUTES
        currentRoute == IstoryaRoutes.HERITAGE_QUIZ -> IstoryaTab.HERITAGE_QUIZ
        else -> IstoryaTab.EXPLORE
    }

    val navigateToExplore = {
        navController.navigate(IstoryaRoutes.EXPLORE) {
            popUpTo(IstoryaRoutes.EXPLORE) { inclusive = true }
            launchSingleTop = true
        }
    }
    val navigateToArViewfinder = {
        navController.navigate(IstoryaRoutes.AR_VIEWFINDER) {
            launchSingleTop = true
        }
    }
    val navigateToMapRoutes: (String?) -> Unit = { landmarkId ->
        if (landmarkId != null) {
            viewModel.selectMapLandmark(landmarkId)
        }
        navController.navigate(IstoryaRoutes.mapRoutes(landmarkId)) {
            popUpTo(IstoryaRoutes.EXPLORE) { saveState = true }
            launchSingleTop = true
        }
    }
    val navigateToQuiz: (String?) -> Unit = { landmarkId ->
        if (landmarkId != null) {
            viewModel.focusQuizOnLandmark(landmarkId)
        }
        navController.navigate(IstoryaRoutes.HERITAGE_QUIZ) {
            popUpTo(IstoryaRoutes.EXPLORE) { saveState = true }
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showChrome && useRail) {
                IstoryaNavigationRail(
                    activeTab = activeTab,
                    onSelectExplore = navigateToExplore,
                    onSelectArCamera = navigateToArViewfinder,
                    onSelectMapRoutes = { navigateToMapRoutes(null) },
                    onSelectQuiz = { navigateToQuiz(null) }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = IstoryaRoutes.EXPLORE,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    composable(IstoryaRoutes.EXPLORE) {
                        HomeDiscoveryHubScreen(
                            uiState = uiState,
                            hasBottomBar = showChrome && !useRail,
                            onToggleOfflineMode = viewModel::toggleOfflineMode,
                            onOpenArScanner = navigateToArViewfinder,
                            onOpenLandmarkDossier = { id ->
                                navController.navigate(IstoryaRoutes.dossier(id))
                            },
                            onSelectArLandmarkAndScan = { id ->
                                viewModel.selectArLandmark(id)
                                navController.navigate(IstoryaRoutes.arOverlay(id))
                            }
                        )
                    }

                    composable(IstoryaRoutes.AR_VIEWFINDER) {
                        ArViewfinderScreen(
                            landmarks = uiState.landmarks,
                            activeLandmarkId = uiState.activeArLandmarkId,
                            onSelectLandmark = viewModel::selectArLandmark,
                            onClose = { navController.popBackStack() },
                            onOpenRender = { landmarkId ->
                                navController.navigate(IstoryaRoutes.arOverlay(landmarkId))
                            }
                        )
                    }

                    composable(
                        route = IstoryaRoutes.AR_OVERLAY,
                        arguments = listOf(navArgument("landmarkId") { type = NavType.StringType })
                    ) { entry ->
                        val landmarkId = entry.arguments?.getString("landmarkId") ?: uiState.activeArLandmarkId
                        ArFloatingOverlayScreen(
                            landmarkId = landmarkId,
                            landmarks = uiState.landmarks,
                            visitedPassportIds = uiState.visitedPassportIds,
                            hasBottomBar = showChrome && !useRail,
                            onCycleLandmark = {
                                viewModel.cycleArLandmark()
                                val nextId = viewModel.uiState.value.activeArLandmarkId
                                navController.navigate(IstoryaRoutes.arOverlay(nextId)) {
                                    popUpTo(IstoryaRoutes.AR_OVERLAY) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onTogglePassport = viewModel::togglePassportLandmark,
                            onOpenDossier = { id ->
                                navController.navigate(IstoryaRoutes.dossier(id))
                            },
                            onNavigateHere = { id ->
                                navigateToMapRoutes(id)
                            },
                            onReturnToViewfinder = {
                                navController.popBackStack()
                            },
                            onCloseAr = navigateToExplore
                        )
                    }

                    composable(
                        route = IstoryaRoutes.DOSSIER,
                        arguments = listOf(navArgument("landmarkId") { type = NavType.StringType })
                    ) { entry ->
                        val landmarkId = entry.arguments?.getString("landmarkId")
                        LandmarkHistoricalDossierScreen(
                            landmarkId = landmarkId,
                            isSavedToPassport = uiState.visitedPassportIds.contains(landmarkId),
                            hasBottomBar = showChrome && !useRail,
                            onBack = { navController.popBackStack() },
                            onOpenQuiz = { id -> navigateToQuiz(id) },
                            onTogglePassport = { id -> viewModel.togglePassportLandmark(id) },
                            onOpenMapRoute = { id -> navigateToMapRoutes(id) }
                        )
                    }

                    composable(
                        route = IstoryaRoutes.MAP_ROUTES,
                        arguments = listOf(
                            navArgument("landmarkId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { entry ->
                        val passedId = entry.arguments?.getString("landmarkId")
                        SpatialRouteNavigationScreen(
                            landmarks = uiState.landmarks,
                            selectedLandmarkId = passedId ?: uiState.selectedMapLandmarkId,
                            routePreviewActive = uiState.inAppRoutePreviewActive,
                            hasBottomBar = showChrome && !useRail,
                            onSelectLandmark = viewModel::selectMapLandmark,
                            onToggleRoutePreview = viewModel::toggleInAppRoutePreview,
                            onOpenDossier = { id ->
                                navController.navigate(IstoryaRoutes.dossier(id))
                            }
                        )
                    }

                    composable(IstoryaRoutes.HERITAGE_QUIZ) {
                        HeritageKnowledgeCheckScreen(
                            quizState = uiState.quizState,
                            bestScore = uiState.bestQuizScore,
                            hasBottomBar = showChrome && !useRail,
                            onSelectAnswer = viewModel::selectQuizAnswer,
                            onNextQuestion = viewModel::nextQuizQuestion,
                            onPreviousQuestion = viewModel::previousQuizQuestion,
                            onRestartQuiz = viewModel::restartQuiz,
                            onReviewDossier = { landmarkId ->
                                navController.navigate(IstoryaRoutes.dossier(landmarkId))
                            }
                        )
                    }
                }

                if (showChrome && !useRail) {
                    IstoryaBottomNavBar(
                        activeTab = activeTab,
                        onSelectExplore = navigateToExplore,
                        onSelectArCamera = navigateToArViewfinder,
                        onSelectMapRoutes = { navigateToMapRoutes(null) },
                        onSelectQuiz = { navigateToQuiz(null) },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
