package personal.zaytiri.foodtracker.ui.pages.reusablecomponents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.ui.theme.Turquoise

@Composable
fun ShowFilterChipsRow(
    filterChips: List<String>,
    onSelected: (String) -> Boolean,
    onClick: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        filterChips.forEach { text ->
            FilterChip(
                selected = onSelected(text),
                onClick = { onClick(text) },
                label = {
                    Text(text)
                },
                border = BorderStroke(1.dp, Color.Gray),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Turquoise.copy(alpha = 0.6f),
                    selectedLabelColor = Turquoise,
                )
            )
        }
    }
}