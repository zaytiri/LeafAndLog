package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.generateNewId
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingButtonComponent(
    selectedDate: LocalDate,
    onUpdateMeals: (MealModel) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var isSheetOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        SmallFloatingActionButton(
            onClick = { isSheetOpen = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            containerColor = Turquoise,
            contentColor = White,
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, "Add button.")
        }
    }

    if (isSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { isSheetOpen = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            MealEntryForm(
                onSave = { newMeal ->
                    onUpdateMeals(newMeal)
                    isSheetOpen = false
                },
                selectedDate
            )
        }
    }
}

@Composable
fun MealEntryForm(
    onSave: (MealModel) -> Unit,
    selectedDate: LocalDate
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Breakfast") }
    val ingredients = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding(),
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
            onClick = {
                val newMeal = MealModel(
                    id = generateNewId(),
                    title = title,
                    category = category,
                    ingredients = ingredients.filter { it.isNotEmpty() },
                    timeOfMeal = LocalDateTime.of(selectedDate, LocalTime.now()),
                    isFavorite = checked
                )
                onSave(newMeal)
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
                                    onRemoveIngredient(textFieldValue.trim())
                                }
                        )
                    }
                )
            }
        }
    }
}