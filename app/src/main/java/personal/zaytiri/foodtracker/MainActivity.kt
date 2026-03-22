package personal.zaytiri.foodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.ui.overviewPage.AddMealPage
import personal.zaytiri.foodtracker.ui.overviewPage.CalendarPage
import personal.zaytiri.foodtracker.ui.overviewPage.EditMealPage
import personal.zaytiri.foodtracker.ui.theme.FoodTrackerAppTheme
import personal.zaytiri.foodtracker.ui.viewModels.ViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            val showSnackbar: (String) -> Unit = { message ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message)
                }
            }

            val viewModel: ViewModel = viewModel()
            var currentScreen by remember { mutableStateOf(MealCategory.CALENDAR_PAGE.label) }
            var selectedMealForEdit by remember { mutableStateOf<MealModel?>(null) }

            CompositionLocalProvider(
                LocalViewModel provides viewModel,
                LocalShowSnackbar provides showSnackbar,
            ) {
                MainScaffold(snackbarHostState = snackbarHostState) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                        }
                    ) { targetScreen ->
                        when (targetScreen) {
                            MealCategory.CALENDAR_PAGE.label -> {
                                CalendarPage(
                                    onNavigateToAddMeal = {
                                        currentScreen = MealCategory.ADD_MEAL_PAGE.label
                                    },
                                    onNavigateToEditMeal = {
                                        currentScreen = MealCategory.EDIT_MEAL_PAGE.label
                                        selectedMealForEdit = it
                                    },
                                )
                            }

                            MealCategory.ADD_MEAL_PAGE.label -> {
                                AddMealPage(
                                    onNavigateBack = {
                                        currentScreen = MealCategory.CALENDAR_PAGE.label
                                    },
                                )
                            }

                            MealCategory.EDIT_MEAL_PAGE.label -> {
                                EditMealPage(
                                    selectedMealForEdit!!,
                                    onNavigateBack = {
                                        currentScreen = MealCategory.CALENDAR_PAGE.label
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainScaffold(
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit
) {
    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
            )
        }
    ) { padding ->
        FoodTrackerAppTheme {
            Box(modifier = Modifier.padding(padding)) {
                content()
            }
        }
    }
}

val LocalViewModel = staticCompositionLocalOf<ViewModel> {
    error("No ViewModel provided")
}

val LocalShowSnackbar = staticCompositionLocalOf<(String) -> Unit> {
    { _ -> }
}

enum class MealCategory(val label: String) {
    CALENDAR_PAGE("calendar"),
    ADD_MEAL_PAGE("add_meal"),
    EDIT_MEAL_PAGE("edit_meal"),
}