package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.ui.models.MealModel
import personal.zaytiri.foodtracker.ui.theme.ShadowColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White

@Composable
fun MealComponent(
    mealDataModel: MealModel
){
    Column(
        modifier = Modifier
            .padding(start = 25.dp, end = 20.dp)
            .height(100.dp)
    ) {
        MealCategory(
            mealDataModel
        )
        Spacer(modifier = Modifier.height(10.dp))
        MealCard(
            mealDataModel
        )
    }
}

@Composable
fun MealCard(
    mealDataModel: MealModel
){
    val ingredients = mealDataModel.getIngredientsFormatted()

    Row(
        modifier = Modifier
            .padding(start = 20.dp)
            .fillMaxWidth()
            .height(75.dp)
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
            .background(White),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .width(230.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ){
                Text(
                    text = mealDataModel.title,
                    fontSize = 15.sp,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = ingredients,
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(

            ) {

                IconButton(onClick = {}) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                }
            }

        }


    }
}

@Composable
fun MealCategory(
    mealDataModel: MealModel
){
    Row(
        verticalAlignment = Alignment.CenterVertically
    ){
        Surface(
            color = Turquoise.copy(alpha = 1f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Turquoise)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mealDataModel.getTimeOfMealFormatted(),
                    style = MaterialTheme.typography.labelMedium,
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = mealDataModel.category,
            fontSize = 12.sp,
            style = MaterialTheme.typography.labelLarge
        )
    }
}