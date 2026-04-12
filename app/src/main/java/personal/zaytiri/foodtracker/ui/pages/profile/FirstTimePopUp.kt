package personal.zaytiri.foodtracker.ui.pages.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White

@Composable
fun FirstTimePopUp(
    onNameSubmitted: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(true) }
    var nameInput by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onNameSubmitted(nameInput)
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Turquoise)
                ) {
                    Text("Confirm")
                }
            },
            title = {
                Text(
                    text = "Welcome!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Turquoise
                )
            },
            text = {
                Column {
                    Text(
                        text = "Please enter your name to get started:",
                        modifier = Modifier.padding(bottom = 8.dp),
                        Black
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Turquoise,
                            focusedLabelColor = Turquoise,
                            focusedTextColor = Black,
                            unfocusedTextColor = Black,
                        )
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = White
        )
    }
}