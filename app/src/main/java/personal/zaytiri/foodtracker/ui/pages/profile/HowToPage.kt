package personal.zaytiri.foodtracker.ui.pages.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.DarkTurquoise
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.LightTurquoise
import personal.zaytiri.foodtracker.ui.theme.TextColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise


@Composable
fun HowToGuidePage() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {

        PageTitle(
            "How-To",
        )

        Column(
            modifier = Modifier
                .padding(top = 8.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
        ) {

            Text(
                text = "Welcome!\nHere is a quick guide to managing your daily meals and tracking your health goals.",
                fontSize = 15.sp,
                color = TextColor,
                modifier = Modifier
                    .padding(bottom = 15.dp)
            )

            InstructionItem(
                icon = rememberVectorPainter(image = Icons.Default.Edit),
                title = "Edit or Delete Meals",
                description = "Simply press and hold (long click) on any meal card to bring up the edit or delete options."
            )

            InstructionItem(
                icon = rememberVectorPainter(image = Icons.Default.Info),
                title = "Smart Meal Grouping",
                description = "Dishes logged at the exact same hour automatically group together into a single meal timeline."
            )

            InstructionItem(
                icon = painterResource(id = R.drawable.upload_image),
                title = "Upload Meal Photos",
                description = "Upload an image to your dishes to visually track your portions and plating."
            )

            InstructionItem(
                icon = rememberVectorPainter(image = Icons.Default.CheckCircle),
                title = "Understanding Health Scores",
                description = "Your overall health score in the Statistics tab is calculated mathematically based on your individual meal tags:\n" +
                        "• Healthy = 1.0 point\n" +
                        "• Moderately Healthy = 0.5 points\n" +
                        "• Not Healthy = 0.0 points"
            )
        }
    }
}

@Composable
fun InstructionItem(
    icon: Painter,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(color = LightTurquoise, shape = RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painter = icon,
            contentDescription = "",
            modifier = Modifier
                .size(32.dp)
                .padding(end = 8.dp),
            tint = Turquoise
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkTurquoise,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = description,
                fontSize = 14.sp,
                color = TextColor,
                lineHeight = 20.sp
            )
        }
    }
}