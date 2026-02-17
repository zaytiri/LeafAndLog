package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.Turquoise

@Composable
fun FloatingButtonComponent(
    onClick: () -> Unit
){
    Box(modifier = Modifier.fillMaxSize()) {
        SmallFloatingActionButton(
            onClick = { onClick() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            containerColor = Turquoise,
            contentColor = LightGray,
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, "Add button.")
        }
    }
}