package personal.zaytiri.foodtracker.ui.pages.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import coil3.compose.AsyncImage
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.calculateColorOfGroupedMeals
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.deletePhotoFile
import personal.zaytiri.foodtracker.ui.theme.LightTurquoise
import personal.zaytiri.foodtracker.ui.theme.ShadowColor
import personal.zaytiri.foodtracker.ui.theme.StarGold
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White

@Composable
fun MealCardGroupComponent(
    meals: List<MealModel>,
    onNavigateToEditMeal: (MealModel) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(start = 35.dp, end = 20.dp)
    ) {
        MealCategory(
            meals
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp)
                .background(
                    color = LightTurquoise,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            meals.forEachIndexed { _, mealDataModel ->
                Spacer(modifier = Modifier.height(5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp)
                ) {
                    MealCardComponentWithImage(
                        mealDataModel,
                        onNavigateToEditMeal,
                        modifier = Modifier.padding(start = 5.dp, end = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
        }
    }
}

@Composable
fun BoxScope.MealCardComponentWithImage(
    mealDataModel: MealModel,
    onNavigateToEditMeal: (MealModel) -> Unit,
    modifier: Modifier = Modifier
) {
    MealCard(
        mealDataModel,
        onNavigateToEditMeal,
        modifier
    )

    if (mealDataModel.isPhotoPathValid()) {
        AsyncImage(
            model = mealDataModel.photoPath,
            contentDescription = "Meal Image",
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = (-20).dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun MealCardComponent(
    mealDataModel: MealModel,
    onNavigateToEditMeal: (MealModel) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(start = 35.dp, end = 20.dp)
    ) {
        MealCategory(
            listOf(mealDataModel)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {

            MealCardComponentWithImage(
                mealDataModel,
                onNavigateToEditMeal,
                modifier = Modifier.padding(start = 20.dp)
            )
        }
    }
}

@Composable
fun MealCard(
    mealDataModel: MealModel,
    onNavigateToEditMeal: (MealModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = LocalViewModel.current

    var showMenu by remember { mutableStateOf(false) }
    var touchPoint by remember { mutableStateOf(Offset.Zero) }

    val ingredients = mealDataModel.getIngredientsFormatted()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(20.dp),
                shadow = Shadow(
                    radius = 3.dp,
                    spread = 1.dp,
                    color = ShadowColor,
                    offset = DpOffset(x = 2.dp, 4.dp)
                )
            )
            .clip(RoundedCornerShape(10.dp))
            .background(White)
            .padding(vertical = 12.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { offset ->
                        touchPoint = offset
                        showMenu = true
                    }
                )
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mealDataModel.isFavorite) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Favorite",
                            tint = StarGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Text(
                        text = mealDataModel.title,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = ingredients,
                    fontSize = 13.sp,
                )
            }
        }
    }

    if (showMenu) {
        Popup(
            offset = IntOffset(touchPoint.x.toInt(), (touchPoint.y - 150f).toInt()),
            onDismissRequest = { showMenu = false }
        ) {
            Surface(
                modifier = Modifier.wrapContentSize(),
                shape = RoundedCornerShape(24.dp),
                color = White,
                tonalElevation = 8.dp,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = {
                        viewModel.markAsFavorite(mealDataModel.id, !mealDataModel.isFavorite)
                        showMenu = false
                    }) {
                        val color = if (mealDataModel.isFavorite) StarGold else Color.Gray
                        Icon(Icons.Default.Star, contentDescription = "Favorite", tint = color)
                    }
                    IconButton(onClick = {
                        onNavigateToEditMeal(mealDataModel)
                        showMenu = false
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Turquoise)
                    }
                    IconButton(onClick = {
                        viewModel.deleteMeal(mealDataModel)
                        deletePhotoFile(mealDataModel.photoPath)
                        showMenu = false
                    }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MealCategory(
    mealDataModel: List<MealModel>
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = calculateColorOfGroupedMeals(mealDataModel.map { it.tag.score }).copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mealDataModel.first().getTimeOfMealFormatted(),
                    style = MaterialTheme.typography.labelMedium,
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = mealDataModel.first().category,
            fontSize = 12.sp,
            style = MaterialTheme.typography.labelLarge
        )
    }
}