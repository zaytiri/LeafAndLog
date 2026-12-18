package personal.zaytiri.foodtracker.ui.pages.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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
                .verticalScroll(rememberScrollState())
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
                icon = rememberVectorPainter(image = Icons.Default.Star),
                title = "Favorite Meals",
                description = "Mark frequent meals as favorites to reuse them later via Quick Fill without re-typing their details."
            )

            InstructionItem(
                icon = rememberVectorPainter(image = Icons.Default.CheckCircle),
                title = "Understanding Health Scores",
                description = "Your overall health score in the Statistics tab is calculated mathematically based on your individual meal tags:\n" +
                        "• Healthy: 1.0 point\n" +
                        "• Moderately Healthy: 0.5 points\n" +
                        "• Not Healthy: 0.0 points"
            )

            InstructionItem(
                icon = painterResource(id = R.drawable.ai),
                title = "Smart Meal Tagging",
                description = "It's possible for a model to evaluate each meal when adding a new entry to suggest the most appropriate label (Healthy, Not Healthy or Moderately Healthy).\n" +
                        "Use the notes field to describe how the meal was cooked (e.g., grilled, fried, steamed) and ingredient amounts to give you the most accurate AI analysis."
            )

            InstructionItem(
                icon = rememberVectorPainter(image = ImageVector.vectorResource(id = R.drawable.lunch)),
                title = "How to Label Your Meals",
                description = "Rate your meal based on how fresh, balanced, and minimally processed it is:\n" +
                        "• Healthy: Mostly fresh, whole ingredients cooked simply (grilled, baked, or steamed) without much sugar or heavy fat.\n" +
                        "• Moderately Healthy: A normal everyday meal, which is healthy mixed with white carbs, rich sauces, extra butter or oil, or a small treat.\n" +
                        "• Not Healthy: Fast food, deep-fried dishes, or packaged snacks loaded with sugar, salt, and heavy fats."
            )

            InstructionItem(
                icon = rememberVectorPainter(image = ImageVector.vectorResource(id = R.drawable.idea)),
                title = "Labeling Tips & Tricks",
                description = "• Half-Plate Rule: If at least half your plate is fresh, healthy food, it belongs in Healthy or Moderately Healthy.\n" +
                        "• Watch the Extras: Heavy sauces, toppings, sides, and sweet drinks can drop a Healthy meal down a label.\n" +
                        "• Judge the Main Meal: Don't overthink small ingredients. Label based on what you ate the most of."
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
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(color = LightTurquoise, shape = RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTurquoise,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = DarkTurquoise,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatBulletBoldText(description),
                    fontSize = 14.sp,
                    color = TextColor,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

private fun formatBulletBoldText(text: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = text.split("\n")
        lines.forEachIndexed { index, line ->
            if (line.startsWith("•") && line.contains(":")) {
                val colonIndex = line.indexOf(":")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(line.substring(0, colonIndex + 1))
                }
                append(line.substring(colonIndex + 1))
            } else {
                append(line)
            }
            if (index < lines.lastIndex) {
                append("\n")
            }
        }
    }
}