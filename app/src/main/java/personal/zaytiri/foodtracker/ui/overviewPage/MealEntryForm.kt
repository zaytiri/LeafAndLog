package personal.zaytiri.foodtracker.ui.overviewPage

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import personal.zaytiri.foodtracker.LocalShowSnackbar
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.generateNewId
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealEntryForm(
    mealModel: MealModel?,
    formText: String,
    onSave: (MealModel) -> Unit,
    selectedDate: LocalDate,
    onNavigateBack: () -> Unit,
) {
    val onShowMessage = LocalShowSnackbar.current

    val categories = listOf(
        "Breakfast",
        "Lunch",
        "Dinner",
        "Snack"
    ) // TODO get from database instead of being hardcoded

    var title by remember { mutableStateOf(mealModel?.title.orEmpty()) }
    var category by remember { mutableStateOf(mealModel?.category ?: "Breakfast") }
    val ingredients =
        remember {
            mealModel?.ingredients?.toMutableStateList() ?: mutableStateListOf()
        }
    var photoPath by remember { mutableStateOf(mealModel?.photoPath.orEmpty()) }
    var checked by remember { mutableStateOf(mealModel?.isFavorite ?: false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(formText, style = MaterialTheme.typography.headlineSmall)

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
            ingredients,
            onAddIngredient = {
                ingredients.add(it)
            },
            onRemoveIngredient = {
                ingredients.remove(it)
            }
        )

        ImageUploadScreen(
            photoPath,
            onPickImage = { photoPath = it }
        )

        Button(
            onClick = onClick@{

                if (ingredients.isEmpty()) {
                    onShowMessage("Meal must have at least one ingredient.")
                    return@onClick
                }

                val newMeal = MealModel(
                    id = generateNewId(),
                    title = title,
                    category = category,
                    ingredients = ingredients,
                    timeOfMeal = LocalDateTime.of(selectedDate, LocalTime.now()),
                    isFavorite = checked,
                    photoPath = photoPath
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
    ingredients: List<String>,
    onAddIngredient: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
) {
    var textFieldValue by remember { mutableStateOf("") }
    val ingredientList =
        remember {
            ingredients.toMutableStateList()
        }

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

@Composable
fun ImageUploadScreen(
    photoPath: String,
    context: Context = LocalContext.current,
    onPickImage: (String) -> Unit
) {
    var savedImagePath by remember { mutableStateOf<String?>(photoPath) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            savedImagePath = MealModel.saveImageToInternalStorage(context, it)

            savedImagePath?.let { onPickImage(savedImagePath!!) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) {
            Text("Upload Photo")
        }

        Spacer(modifier = Modifier.height(20.dp))

        savedImagePath?.let { path ->
            AsyncImage(
                model = path,
                contentDescription = "Saved Image",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

