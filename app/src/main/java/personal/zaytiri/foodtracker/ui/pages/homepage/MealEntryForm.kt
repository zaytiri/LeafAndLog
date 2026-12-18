package personal.zaytiri.foodtracker.ui.pages.homepage

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.LocalFeatureFlagProvider
import personal.zaytiri.foodtracker.LocalShowSnackbar
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.domain.ai.analyzeMealTag
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.generateNewId
import personal.zaytiri.foodtracker.domain.models.TagModel
import personal.zaytiri.foodtracker.ui.configurations.AiPreferences
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.ShowFilterChipsRow
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.DarkTurquoise
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.StarGold
import personal.zaytiri.foodtracker.ui.theme.TextColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import personal.zaytiri.foodtracker.ui.viewModels.ViewModel
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime


@Composable
fun MealEntryForm(
    mealModel: MealModel?,
    formText: String,
    onSave: (MealModel) -> Unit,
    selectedDate: LocalDate,
    onNavigateBack: () -> Unit,
) {
    val viewModel = LocalViewModel.current
    val onShowMessage = LocalShowSnackbar.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadFavoriteMeals()
    }

    var id by remember { mutableStateOf(mealModel?.id ?: generateNewId()) }
    var title by remember { mutableStateOf(mealModel?.title.orEmpty()) }
    var notes by remember { mutableStateOf(mealModel?.notes.orEmpty()) }
    var category by remember { mutableStateOf(mealModel?.category ?: viewModel.categories[0].name) }
    var tag by remember { mutableStateOf(mealModel?.tag ?: viewModel.tags[0]) }
    var timeOfMeal by remember { mutableStateOf(mealModel?.timeOfMeal ?: LocalDateTime.now()) }
    val ingredients =
        remember {
            mealModel?.ingredients?.toMutableStateList() ?: mutableStateListOf()
        }
    var photoUri by remember {
        mutableStateOf(
            if (mealModel?.photoPath == null || mealModel.photoPath.isEmpty()) Uri.EMPTY
            else Uri.fromFile(File(mealModel.photoPath))
        )
    }

    var checked by remember { mutableStateOf(mealModel?.isFavorite ?: false) }

    val timePickerState = rememberTimePickerState(
        initialHour = timeOfMeal.hour,
        initialMinute = timeOfMeal.minute,
        is24Hour = false,

        )
    var showTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LightGray,
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                color = LightGray,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightGray)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .fillMaxWidth(),
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Turquoise,
                            contentColor = White,
                            disabledContainerColor = Color.LightGray,
                            disabledContentColor = Color.Gray
                        ),
                        onClick = onClick@{
                            if (ingredients.isEmpty()) {
                                onShowMessage("Meal must have at least one ingredient.")
                                return@onClick
                            }

                            var photoPath = ""
                            if (
                                photoUri != Uri.EMPTY &&
                                mealModel?.photoPath != photoUri.path
                            ) {
                                MealModel.deletePhotoFile(mealModel?.photoPath ?: "")
                                val savedPath =
                                    MealModel.saveImageToInternalStorage(context, photoUri)

                                if (savedPath != null) {
                                    photoPath = savedPath
                                } else {
                                    onShowMessage("Something went wrong with the image upload. Try again")
                                }
                            } else {
                                photoPath = mealModel?.photoPath ?: ""
                            }

                            val selectedTime =
                                LocalTime.of(timePickerState.hour, timePickerState.minute)

                            val newMeal = MealModel(
                                id = id,
                                title = title,
                                category = category,
                                ingredients = ingredients,
                                timeOfMeal = LocalDateTime.of(selectedDate, selectedTime),
                                isFavorite = checked,
                                photoPath = photoPath,
                                tag = tag,
                                notes = notes
                            )
                            onSave(newMeal)
                            onNavigateBack()
                        }
                    ) {
                        Text("Save Meal")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(formText, style = MaterialTheme.typography.headlineSmall)

            QuickFillFromFavorites(
                onQuickFill = { favMeal ->
                    title = favMeal.title
                    category = favMeal.category
                    tag = favMeal.tag
                    notes = favMeal.notes
                    ingredients.clear()
                    ingredients.addAll(favMeal.ingredients)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text("Mark as favorite", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.width(10.dp))
                Switch(
                    checked = checked,
                    onCheckedChange = {
                        checked = it
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = White,
                        checkedTrackColor = Turquoise,
                        checkedBorderColor = Turquoise,

                        uncheckedThumbColor = Turquoise,
                        uncheckedTrackColor = Turquoise.copy(alpha = 0.5f),
                        uncheckedBorderColor = Turquoise
                    )
                )
            }

            // time select
            OutlinedButton(
                onClick = { showTimePicker = true },
                border = BorderStroke(1.dp, Color.Gray)
            ) {
                Text(
                    text = "Select Time: ${timePickerState.hour}:${
                        timePickerState.minute.toString().padStart(2, '0')
                    }",
                    color = Turquoise,
                )
            }

            if (showTimePicker) {
                DatePickerDialog(
                    onDismissRequest = { showTimePicker = false },
                    confirmButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                    }
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        TimePicker(state = timePickerState)
                    }
                }
            }
            //// time select

            ShowFilterChipsRow(
                viewModel.categories.map { it.name },
                onSelected = { category == it },
                onClick = { category = it }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                viewModel.tags.forEach { tg ->
                    val color = tg.getTagColor()

                    FilterChip(
                        selected = tag.name == tg.name,
                        onClick = { tag = tg },
                        label = {
                            Text(tg.name)
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = (tag.name == tg.name),
                            borderColor = color.copy(alpha = 0.1f),
                            selectedBorderColor = color.copy(alpha = 0.1f),
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = color.copy(alpha = 0.3f),
                            labelColor = Gray,

                            selectedContainerColor = color,
                            selectedLabelColor = Black,
                        )
                    )
                }
                MealTagAiAnalysis(
                    ingredients,
                    notes,
                    viewModel,
                    { tag = it },
                    onShowMessage
                )
            }

            val maxChars = 25
            OutlinedTextField(
                value = title,
                onValueChange = { newText ->
                    if (newText.length <= maxChars) {
                        title = newText
                    }
                },
                singleLine = true,
                supportingText = {
                    Text(text = "${title.length} / $maxChars")
                },
                label = { Text("Name") },
                placeholder = { Text("e.g. Morning Power Bowl") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Turquoise,
                    focusedLabelColor = Turquoise
                )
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

            NotesField(
                notes,
                onChange = {
                    notes = it
                }
            )

            ImageUploadScreen(
                photoUri,
                onPickImage = { photoUri = it }
            )
        }
    }
}

@Composable
fun NotesField(
    notes: String,
    onChange: (String) -> Unit,
) {
    var showNotesInfoDialog by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = notes,
        onValueChange = { onChange(it) },
        label = { Text("Notes") },
        modifier = Modifier
            .fillMaxWidth(),
        minLines = 3,
        maxLines = 5,
        trailingIcon = {
            IconButton(onClick = { showNotesInfoDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Notes info",
                    tint = Turquoise
                )
            }
        },
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Start),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Black,
            unfocusedTextColor = Black,
            focusedBorderColor = Turquoise,
            focusedLabelColor = Turquoise
        )
    )

    if (showNotesInfoDialog) {
        AlertDialog(
            onDismissRequest = { showNotesInfoDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Meal Notes Tips",
                    style = MaterialTheme.typography.titleLarge,
                    color = Turquoise,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Add notes about how your meal was prepared, type of ingredients and the quantities used.\n" +
                            "This helps give you a more accurate on the appropriate health tag, if AI analysis is used.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Black
                )
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showNotesInfoDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Turquoise)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun IngredientTagInput(
    ingredients: MutableList<String>,
    onAddIngredient: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
) {
    val viewModel = LocalViewModel.current

    var searchQuery by remember { mutableStateOf("") }
    val filteredIngredients = remember(searchQuery, viewModel.ingredients) {
        if (searchQuery.length < 2) {
            emptyList()
        } else {
            viewModel.ingredients.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column()
    {
        val addIngredientAction = {
            if (searchQuery.isNotBlank()) {
                onAddIngredient(searchQuery.trim())
                searchQuery = ""
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Add an ingredient") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { addIngredientAction() }
            ),
            trailingIcon = {
                IconButton(onClick = addIngredientAction) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add", tint = Turquoise)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = Turquoise,
                focusedLabelColor = Turquoise,
            )
        )

        //show list of ingredients as a search as typing feature
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            filteredIngredients.forEach { ingredient ->
                Text(
                    text = ingredient.name,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth()
                        .clickable {
                            searchQuery = ingredient.name
                        }
                )
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
            }
        }

        if (filteredIngredients.isEmpty() && searchQuery.length > 2) {
            Text(
                text = "No ingredients match '${searchQuery}'",
                modifier = Modifier.padding(16.dp),
                color = Color.Gray
            )
        }
        ////

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ingredients.forEach { ingredient ->
                InputChip(
                    selected = false,
                    onClick = { },
                    label = { Text(ingredient) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Delete",
                            Modifier
                                .size(18.dp)
                                .clickable {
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
    photoUri: Uri,
    onPickImage: (Uri) -> Unit
) {
    var savedImagePath by remember { mutableStateOf(photoUri) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        var tempUri = uri
        if (tempUri == null) {
            tempUri = Uri.EMPTY
        }
        savedImagePath = tempUri
        onPickImage(tempUri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            IconButton(onClick = {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.upload_image),
                    contentDescription = "Upload Image",
                    modifier = Modifier.size(24.dp),
                    tint = Turquoise
                )
            }

            IconButton(onClick = {
                savedImagePath = Uri.EMPTY
                onPickImage(savedImagePath)
            }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove Image",
                    tint = Color.Red
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (savedImagePath != Uri.EMPTY && savedImagePath.path != "") {
            AsyncImage(
                model = savedImagePath,
                contentDescription = "Saved Image",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun QuickFillFromFavorites(
    onQuickFill: (MealModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = LocalViewModel.current

    if (viewModel.favoriteMeals.isNotEmpty()) {
        var expanded by remember { mutableStateOf(false) }
        var selectedTitle by remember { mutableStateOf<String?>(null) }

        Box(modifier = modifier) {
            OutlinedButton(
                onClick = { expanded = true },
                shape = CircleShape,
                border = BorderStroke(1.dp, Gray.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = DarkTurquoise
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedTitle ?: "Quick Fill Favorite",
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = White,
                shape = RoundedCornerShape(12.dp)
            ) {
                viewModel.favoriteMeals.forEach { favMeal ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${favMeal.title} • ${favMeal.category}",
                                fontSize = 14.sp,
                                color = TextColor
                            )
                        },
                        onClick = {
                            onQuickFill(favMeal)
                            selectedTitle = favMeal.title
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MealTagAiAnalysis(
    ingredients: List<String>,
    notes: String,
    viewModel: ViewModel,
    onSetTag: (TagModel) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val featureFlagProvider = LocalFeatureFlagProvider.current
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Turquoise,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = dialogMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Black
                )
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Turquoise)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (featureFlagProvider.isAiAnalysisEnabled()) {
        IconButton(onClick = {
            val aiPrefs = AiPreferences(context)
            val apiKey = aiPrefs.getApiKey()
            val modelName = aiPrefs.getModelName()

            if (apiKey.isBlank()) {
                onShowMessage("Please add your API key in Settings.")
                return@IconButton
            }

            if (ingredients.isEmpty()) {
                onShowMessage("At least one ingredient must be added.")
                return@IconButton
            }

            scope.launch {
                analyzeMealTag(
                    apiKey = apiKey,
                    modelName = modelName,
                    ingredients = ingredients.joinToString(","),
                    notes = notes
                ).onSuccess { analysis ->
                    val matchedTag =
                        viewModel.tags.find {
                            it.name.equals(
                                analysis.category,
                                ignoreCase = true
                            )
                        }
                    if (matchedTag != null) {
                        onSetTag(matchedTag)
                        dialogTitle = "Why ${matchedTag.name}?"
                        dialogMessage = analysis.explanation
                        showDialog = true
                    } else {
                        onShowMessage("Analyzing the tag of the meal didn't work. Try again later.")
                    }
                }
                    .onFailure { error ->
                        val errorMessage = when {
                            error.message?.contains("429") == true ||
                                    error.message?.contains(
                                        "quota",
                                        ignoreCase = true
                                    ) == true ||
                                    error.message?.contains(
                                        "max_tokens",
                                        ignoreCase = true
                                    ) == true ->
                                "Rate limit reached. Try again later depending on reset time for this AI model."

                            error.message?.contains(
                                "API_KEY_INVALID",
                                ignoreCase = true
                            ) == true ||
                                    error.message?.contains("403") == true ->
                                "Invalid API key. Add your key in Settings."

                            else -> error.localizedMessage ?: "AI analysis failed. Try again."
                        }
                        onShowMessage(errorMessage)
                    }
            }
        }) {
            Icon(
                ImageVector.vectorResource(id = R.drawable.ai),
                contentDescription = null,
                tint = Turquoise,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}