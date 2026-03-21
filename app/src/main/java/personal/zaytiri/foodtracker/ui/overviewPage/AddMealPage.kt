package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.generateNewId
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime


@Composable
fun AddMealPage(
    selectedDate: LocalDate,
    onUpdateMeals: (MealModel) -> Unit,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onNavigateBack() }

    MealEntryForm(
        onSave = { newMeal ->
            onUpdateMeals(newMeal)
        },
        selectedDate,
        onNavigateBack,
        onShowMessage
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealEntryForm(
    onSave: (MealModel) -> Unit,
    selectedDate: LocalDate,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Breakfast") }
    val ingredients = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Add New Meal", style = MaterialTheme.typography.headlineSmall)

        val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack")

        var checked by remember { mutableStateOf(true) }

        Column() {
            Text("Toggle Favorite Meal", style = MaterialTheme.typography.labelMedium)
            Switch(
                checked = checked,
                onCheckedChange = {
                    checked = it
                }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Name") },
            placeholder = { Text("e.g. Morning Power Bowl") },
            modifier = Modifier.fillMaxWidth()
        )

        IngredientTagInput(
            onAddIngredient = {
                ingredients.add(it)
            },
            onRemoveIngredient = {
                ingredients.remove(it)
            }
        )

        Button(
            onClick = onClick@{

                if (ingredients.isEmpty()) {
                    onShowMessage("Meal have have at least one ingredient.")
                    return@onClick
                }

                val newMeal = MealModel(
                    id = generateNewId(),
                    title = title,
                    category = category,
                    ingredients = ingredients,
                    timeOfMeal = LocalDateTime.of(selectedDate, LocalTime.now()),
                    isFavorite = checked
                )
                onSave(newMeal)
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank()
        ) {
            Text("Save Meal")
        }
    }
}

@Composable
fun IngredientTagInput(
    onAddIngredient: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
) {
    var textFieldValue by remember { mutableStateOf("") }
    val ingredientList = remember { mutableStateListOf<String>() }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { textFieldValue = it },
            label = { Text("Add Ingredient") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (textFieldValue.isNotBlank()) {
                            ingredientList.add(textFieldValue.trim())
                            onAddIngredient(textFieldValue.trim())
                            textFieldValue = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add", tint = Turquoise)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ingredientList.forEach { ingredient ->
                InputChip(
                    selected = false,
                    onClick = { /* Optional: Edit logic */ },
                    label = { Text(ingredient) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Delete",
                            Modifier
                                .size(18.dp)
                                .clickable {
                                    ingredientList.remove(ingredient)
                                    onRemoveIngredient(ingredient)
                                }
                        )
                    }
                )
            }
        }
    }
}