package com.farmtogether.app.core.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.core.session.SessionState
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.auth.presentation.login.LoginScreen
import com.farmtogether.app.feature.auth.presentation.profile.ProfileScreen
import com.farmtogether.app.feature.auth.presentation.register.RegisterScreen
import com.farmtogether.app.feature.auth.presentation.welcome.WelcomeScreen
import com.farmtogether.app.feature.community.presentation.CommunityScreen
import com.farmtogether.app.feature.community.presentation.form.QuestionFormScreen
import com.farmtogether.app.feature.community.presentation.question.QuestionScreen
import com.farmtogether.app.feature.community.presentation.reply.ReplyFormScreen
import com.farmtogether.app.feature.crop.presentation.activity.ActivityFormScreen
import com.farmtogether.app.feature.crop.presentation.harvest.HarvestFormScreen
import com.farmtogether.app.feature.crop.presentation.list.CropListScreen
import com.farmtogether.app.feature.crop.presentation.planting.PlantingDetailScreen
import com.farmtogether.app.feature.crop.presentation.planting.PlantingFormScreen
import com.farmtogether.app.feature.farm.presentation.detail.FarmDetailScreen
import com.farmtogether.app.feature.farm.presentation.form.FarmFormScreen
import com.farmtogether.app.feature.farm.presentation.home.HomeScreen
import com.farmtogether.app.feature.farm.presentation.home.HomeViewModel
import com.farmtogether.app.feature.farm.presentation.list.FarmListScreen
import com.farmtogether.app.feature.farm.presentation.plot.PlotFormScreen
import com.farmtogether.app.feature.farm.presentation.setup.FarmSetupScreen
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.presentation.LivestockScreen
import com.farmtogether.app.feature.livestock.presentation.animal.AnimalFormScreen
import com.farmtogether.app.feature.livestock.presentation.detail.AnimalDetailScreen
import com.farmtogether.app.feature.livestock.presentation.health.HealthFormScreen
import com.farmtogether.app.feature.livestock.presentation.production.ProductionFormScreen
import com.farmtogether.app.feature.money.presentation.MoneyScreen
import com.farmtogether.app.feature.money.presentation.form.TransactionFormScreen

/** Shows nothing until the session is known; the system splash covers the app until then. */
@Composable
fun AppNavHost(sessionManager: SessionManager) {
    val sessionState by sessionManager.state.collectAsStateWithLifecycle()
    // Kept for the lifetime of the navigation graph: logging in or out later navigates instead
    var startsLoggedIn by rememberSaveable { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(sessionState) {
        if (startsLoggedIn == null && sessionState != SessionState.Unknown) {
            startsLoggedIn = sessionState == SessionState.LoggedIn
        }
    }

    startsLoggedIn?.let { loggedIn ->
        AppNavigation(sessionManager, sessionState, startDestination = if (loggedIn) MainGraph else AuthGraph)
    }
}

/**
 * Opens on [AuthGraph] or [MainGraph] depending on the session.
 * Signing out, or the server ending the session, returns to [AuthGraph] from anywhere.
 */
@Composable
private fun AppNavigation(sessionManager: SessionManager, sessionState: SessionState, startDestination: Any) {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val selectedTab = BottomTab.entries.firstOrNull { destination?.hasRoute(it.route::class) == true }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(sessionState) {
        // Login and register move to the main graph themselves, so only signing out is handled here
        val isInAuthGraph =
            navController.currentDestination?.hierarchy?.any { it.hasRoute(AuthGraph::class) } == true
        if (sessionState == SessionState.LoggedOut && !isInAuthGraph) navController.navigateAsRoot(AuthGraph)
    }

    LaunchedEffect(Unit) {
        sessionManager.sessionExpired.collect {
            snackbarHostState.showSnackbar(
                LanguageManager.getString("Your session ended. Please log in again.", "សូមចូលប្រើប្រាស់ម្តងទៀត។")
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (selectedTab != null) {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = navController::navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            navigation<AuthGraph>(startDestination = WelcomeRoute) {
                composable<WelcomeRoute> {
                    WelcomeScreen(
                        onNavigateToLogin = { navController.navigateSingleTop(LoginRoute) },
                        onNavigateToRegister = { navController.navigateSingleTop(RegisterRoute) }
                    )
                }
                composable<LoginRoute> {
                    LoginScreen(
                        onLoginSuccess = { navController.navigateAsRoot(MainGraph) },
                        onNavigateToRegister = { navController.switchAuthScreen(RegisterRoute) },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<RegisterRoute> {
                    RegisterScreen(
                        onRegisterSuccess = { navController.navigateAsRoot(FarmSetupRoute) },
                        onNavigateToLogin = { navController.switchAuthScreen(LoginRoute) },
                        onBackClick = navController::navigateBack
                    )
                }
            }

            composable<FarmSetupRoute> {
                FarmSetupScreen(
                    onFarmCreated = { navController.navigateAsRoot(MainGraph) },
                    onBackClick = { navController.navigateAsRoot(MainGraph) }
                )
            }

            navigation<MainGraph>(startDestination = HomeRoute) {
                composable<HomeRoute> {
                    val viewModel: HomeViewModel = hiltViewModel()
                    val user by viewModel.user.collectAsStateWithLifecycle()
                    val totals by viewModel.totals.collectAsStateWithLifecycle()
                    val care by viewModel.care.collectAsStateWithLifecycle()
                    val questions by viewModel.questions.collectAsStateWithLifecycle()
                    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }
                    HomeScreen(
                        userName = user?.fullName.orEmpty(),
                        totals = totals,
                        care = care,
                        questions = questions,
                        onRetry = viewModel::load,
                        onMoneyClick = { navController.navigateToTab(BottomTab.MONEY) },
                        onAddMoneyClick = { navController.navigateSingleTop(TransactionFormRoute()) },
                        onCareClick = navController::navigateToCare,
                        onAddCareClick = { navController.navigateSingleTop(HealthFormRoute()) },
                        onQuestionClick = { navController.navigateSingleTop(QuestionRoute(it)) },
                        onAskClick = { navController.navigateSingleTop(QuestionFormRoute()) },
                        onAllQuestionsClick = { navController.navigateToTab(BottomTab.COMMUNITY) },
                        onAllCareClick = { navController.navigateToTab(BottomTab.LIVESTOCK) },
                        onProfileClick = { navController.navigateSingleTop(ProfileRoute) },
                        onFarmsClick = { navController.navigateSingleTop(FarmListRoute) }
                    )
                }
                composable<LivestockRoute> {
                    LivestockScreen(
                        onAnimalClick = { navController.navigateSingleTop(AnimalDetailRoute(it)) },
                        onAddClick = { navController.navigateSingleTop(AnimalFormRoute(farmId = it)) },
                        onCareClick = navController::navigateToCare,
                        onAddFarmClick = { navController.navigateSingleTop(FarmFormRoute()) }
                    )
                }
                composable<AnimalDetailRoute> { entry ->
                    val animalId = entry.toRoute<AnimalDetailRoute>().animalId
                    AnimalDetailScreen(
                        onEditClick = { navController.navigateSingleTop(AnimalFormRoute(animalId = animalId)) },
                        onAddHealthClick = { navController.navigateSingleTop(HealthFormRoute(animalId)) },
                        onHealthClick = { navController.navigateSingleTop(HealthFormRoute(animalId, recordId = it)) },
                        onAddProductionClick = { navController.navigateSingleTop(ProductionFormRoute(animalId)) },
                        onProductionClick = {
                            navController.navigateSingleTop(ProductionFormRoute(animalId, logId = it))
                        },
                        onDeleted = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<AnimalFormRoute> {
                    AnimalFormScreen(
                        onSaved = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<HealthFormRoute> {
                    HealthFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<ProductionFormRoute> {
                    ProductionFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<MoneyRoute> {
                    MoneyScreen(
                        onAddClick = { navController.navigateSingleTop(TransactionFormRoute(farmId = it)) },
                        onTransactionClick = {
                            navController.navigateSingleTop(TransactionFormRoute(transactionId = it))
                        },
                        onAddFarmClick = { navController.navigateSingleTop(FarmFormRoute()) }
                    )
                }
                composable<TransactionFormRoute> {
                    TransactionFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<CommunityRoute> {
                    CommunityScreen(
                        onQuestionClick = { navController.navigateSingleTop(QuestionRoute(it)) },
                        onAskClick = { navController.navigateSingleTop(QuestionFormRoute()) }
                    )
                }
                composable<QuestionRoute> { entry ->
                    val questionId = entry.toRoute<QuestionRoute>().questionId
                    QuestionScreen(
                        onEditClick = { navController.navigateSingleTop(QuestionFormRoute(questionId)) },
                        onReplyClick = navController::navigateSingleTop,
                        onDeleted = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<QuestionFormRoute> {
                    QuestionFormScreen(
                        onSaved = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<ReplyFormRoute> {
                    ReplyFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<ProfileRoute> {
                    ProfileScreen(onBackClick = navController::navigateBack)
                }

                composable<FarmListRoute> {
                    FarmListScreen(
                        onFarmClick = { navController.navigateSingleTop(FarmDetailRoute(it)) },
                        onAddClick = { navController.navigateSingleTop(FarmFormRoute()) },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<FarmDetailRoute> { entry ->
                    val farmId = entry.toRoute<FarmDetailRoute>().farmId
                    FarmDetailScreen(
                        onEditClick = { navController.navigateSingleTop(FarmFormRoute(farmId)) },
                        onAddPlotClick = { navController.navigateSingleTop(PlotFormRoute(farmId)) },
                        onPlotClick = { navController.navigateSingleTop(CropListRoute(farmId, plotId = it)) },
                        onDeleted = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<FarmFormRoute> {
                    FarmFormScreen(
                        onSaved = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<PlotFormRoute> {
                    PlotFormScreen(
                        onSaved = { navController.popBackStack() },
                        // The screen below may show the plot that is gone now
                        onDeleted = { navController.popBackStack<FarmDetailRoute>(inclusive = false) },
                        onBackClick = navController::navigateBack
                    )
                }

                composable<CropListRoute> { entry ->
                    val (farmId, plotId) = entry.toRoute<CropListRoute>()
                    CropListScreen(
                        onEditPlotClick = { navController.navigateSingleTop(PlotFormRoute(farmId, plotId)) },
                        onAddClick = { navController.navigateSingleTop(PlantingFormRoute(plotId = plotId)) },
                        onPlantingClick = { navController.navigateSingleTop(PlantingDetailRoute(it)) },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<PlantingDetailRoute> { entry ->
                    val plantingId = entry.toRoute<PlantingDetailRoute>().plantingId
                    PlantingDetailScreen(
                        onEditClick = { navController.navigateSingleTop(PlantingFormRoute(plantingId = plantingId)) },
                        onAddActivityClick = { navController.navigateSingleTop(ActivityFormRoute(plantingId)) },
                        onActivityClick = {
                            navController.navigateSingleTop(ActivityFormRoute(plantingId, activityId = it))
                        },
                        onAddHarvestClick = { navController.navigateSingleTop(HarvestFormRoute(plantingId)) },
                        onHarvestClick = { navController.navigateSingleTop(HarvestFormRoute(plantingId, harvestId = it)) },
                        onDeleted = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<PlantingFormRoute> {
                    PlantingFormScreen(
                        onSaved = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<ActivityFormRoute> {
                    ActivityFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
                composable<HarvestFormRoute> {
                    HarvestFormScreen(
                        onFinished = { navController.popBackStack() },
                        onBackClick = navController::navigateBack
                    )
                }
            }
        }
    }
}

private fun NavController.navigateToTab(tab: BottomTab) = navigate(tab.route) {
    popUpTo<HomeRoute> { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/** Opens the form that records this care as done. */
private fun NavController.navigateToCare(care: DueCare) =
    navigateSingleTop(HealthFormRoute(care.animalId, care.recordId, isDone = true))

/** Replaces the whole back stack with [route]. */
private fun NavController.navigateAsRoot(route: Any) = navigate(route) {
    popUpTo(graph.id) { inclusive = true }
    launchSingleTop = true
}

/** Ignores a second tap while the first is still closing the screen, which would close the one below too. */
private fun NavController.navigateBack() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}

private fun NavController.navigateSingleTop(route: Any) = navigate(route) { launchSingleTop = true }

/** Swaps login and register, so Back always leads to the welcome screen. */
private fun NavController.switchAuthScreen(route: Any) = navigate(route) {
    popUpTo<WelcomeRoute>()
    launchSingleTop = true
}
