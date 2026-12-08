package personal.zaytiri.foodtracker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.ui.configurations.FeatureFlagProvider
import personal.zaytiri.foodtracker.ui.pages.homepage.AddMealPage
import personal.zaytiri.foodtracker.ui.pages.homepage.CalendarPage
import personal.zaytiri.foodtracker.ui.pages.homepage.EditMealPage
import personal.zaytiri.foodtracker.ui.pages.profile.HowToGuidePage
import personal.zaytiri.foodtracker.ui.pages.profile.ProfilePage
import personal.zaytiri.foodtracker.ui.pages.profile.SettingsPage
import personal.zaytiri.foodtracker.ui.pages.statistics.StatisticsPage
import personal.zaytiri.foodtracker.ui.theme.FoodTrackerAppTheme
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.LightTurquoise
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.viewModels.ViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val viewModel: ViewModel = viewModel()
            val featureFlagProvider = FeatureFlagProvider()

            val showSnackbar: (String) -> Unit = { message ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message)
                }
            }

            LaunchedEffect(viewModel.user) {
                viewModel.loadUser()
            }

            var selectedMealForEdit by remember { mutableStateOf<MealModel?>(null) }

            CompositionLocalProvider(
                LocalViewModel provides viewModel,
                LocalShowSnackbar provides showSnackbar,
                LocalFeatureFlagProvider provides featureFlagProvider,
            ) {
                MainScaffold(
                    navController = navController,
                    snackbarHostState = snackbarHostState
                ) { innerPadding ->

                    val featureFlagProvider = LocalFeatureFlagProvider.current
                    if (featureFlagProvider.areNotificationsEnabled()) {
                        ListenForNotifications(
                            navController,
                            intent
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = PageType.CALENDAR_PAGE.label,
                        modifier = Modifier.padding(innerPadding),
                        enterTransition = { slideInHorizontally { it } },
                        exitTransition = { slideOutHorizontally { -it } }
                    ) {
                        composable(PageType.CALENDAR_PAGE.label) {
                            CalendarPage(
                                onNavigateToAddMeal = { navController.navigate(PageType.ADD_MEAL_PAGE.label) },
                                onNavigateToEditMeal = { meal ->
                                    selectedMealForEdit = meal
                                    navController.navigate(PageType.EDIT_MEAL_PAGE.label)
                                }
                            )
                        }

                        composable(PageType.ADD_MEAL_PAGE.label) {
                            AddMealPage(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PageType.EDIT_MEAL_PAGE.label) {
                            val meal = selectedMealForEdit
                            if (meal != null) {
                                EditMealPage(
                                    meal,
                                    onNavigateBack = { navController.popBackStack() })
                            }
                        }

                        composable(PageType.STATS_PAGE.label) {
                            StatisticsPage(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PageType.PROFILE_PAGE.label) {
                            ProfilePage(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PageType.SETTINGS_PAGE.label) {
                            SettingsPage(
                                onNavigateToHowTo = { navController.navigate(PageType.HOW_TO_PAGE.label) },
                                onNavigateToNotificationsSettings = { },
                            )
                        }

                        composable(PageType.HOW_TO_PAGE.label) {
                            HowToGuidePage()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListenForNotifications(navController: NavHostController, intent: Intent) {
    LaunchedEffect(intent) {
        intent.getStringExtra("NAVIGATE_TO")?.let { destination ->
            if (destination == PageType.ADD_MEAL_PAGE.label) {
                navController.navigate(PageType.ADD_MEAL_PAGE.label) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
                intent.removeExtra("NAVIGATE_TO")
            }
        }
    }
}

@Composable
fun MainScaffold(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    content: @Composable (PaddingValues) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
            )
        },
        bottomBar = {
            val topLevelScreens = listOf(
                PageType.CALENDAR_PAGE.label,
                PageType.STATS_PAGE.label,
                PageType.PROFILE_PAGE.label,
                PageType.SETTINGS_PAGE.label
            )
            if (currentRoute in topLevelScreens) {
                NavigationBar(
                    containerColor = LightTurquoise,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp, 30.dp))

                ) {
                    NavBarItem(
                        "Statistics",
                        ImageVector.vectorResource(id = R.drawable.statistics),
                        PageType.STATS_PAGE.label,
                        currentRoute,
                        navController,
                    )
                    NavBarItem(
                        "Home",
                        ImageVector.vectorResource(id = R.drawable.home),
                        PageType.CALENDAR_PAGE.label,
                        currentRoute,
                        navController,
                    )
                    NavBarItem(
                        "Profile",
                        ImageVector.vectorResource(id = R.drawable.user),
                        PageType.PROFILE_PAGE.label,
                        currentRoute,
                        navController,
                    )
                    NavBarItem(
                        "Settings",
                        Icons.Default.Settings,
                        PageType.SETTINGS_PAGE.label,
                        currentRoute,
                        navController,
                    )
                }
            }
        },
    ) { padding ->
        FoodTrackerAppTheme {
            content(padding)
        }
    }
}

@Composable
fun RowScope.NavBarItem(
    iconText: String,
    icon: ImageVector,
    screen: String,
    currentRoute: String?,
    navController: NavController
) {
    NavigationBarItem(
        selected = currentRoute == screen,
        onClick = {
            if (currentRoute != screen) navController.navigate(
                screen
            )
        },
        label = { Text(iconText) },
        icon = { Icon(icon, null, modifier = Modifier.size(24.dp)) },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = LightTurquoise,

            selectedIconColor = Gray,
            selectedTextColor = Gray,

            unselectedIconColor = Turquoise,
            unselectedTextColor = Turquoise
        )
    )
}

val LocalViewModel = staticCompositionLocalOf<ViewModel> {
    error("No ViewModel provided")
}

val LocalShowSnackbar = staticCompositionLocalOf<(String) -> Unit> {
    { _ -> }
}

val LocalFeatureFlagProvider = staticCompositionLocalOf<FeatureFlagProvider> {
    error("No FeatureFlagProvider provided")
}

enum class PageType(val label: String) {
    CALENDAR_PAGE("calendar"),
    ADD_MEAL_PAGE("add_meal"),
    EDIT_MEAL_PAGE("edit_meal"),
    STATS_PAGE("stats_meal"),
    PROFILE_PAGE("profile_meal"),
    HOW_TO_PAGE("how_to"),
    SETTINGS_PAGE("settings"),
}