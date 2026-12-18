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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.LocalFeatureFlagProvider
import personal.zaytiri.foodtracker.LocalShowSnackbar
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.ui.configurations.AiPreferences
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White

@Composable
fun SettingsPage(
    onNavigateToHowTo: () -> Unit,
    onNavigateToNotificationsSettings: () -> Unit,
) {
    val featureFlagProvider = LocalFeatureFlagProvider.current
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
            .background(LightGray)
            .verticalScroll(rememberScrollState())
    ) {

        PageTitle(
            "Settings",
        )
        
        if (featureFlagProvider.areNotificationsEnabled()) {
            SettingsRow(
                icon = rememberVectorPainter(image = Icons.Default.Notifications),
                title = "Notifications",
                iconColor = Turquoise,
                textColor = Gray,
                arrowColor = Turquoise,
                onClick = onNavigateToNotificationsSettings
            )
        }

        SettingsRow(
            icon = painterResource(id = R.drawable.user_guide),
            title = "How-To Guide",
            iconColor = Turquoise,
            textColor = Gray,
            arrowColor = Turquoise,
            onClick = onNavigateToHowTo
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = rememberVectorPainter(image = Icons.Default.Info),
            title = "Source Code on GitHub",
            iconColor = Turquoise,
            textColor = Gray,
            arrowColor = Turquoise,
            trailingIcon = Icons.AutoMirrored.Filled.ExitToApp,
            onClick = {
                uriHandler.openUri("https://github.com/zaytiri/LeafAndLog")
            }
        )

        DataBackupSection()

        AiConfigSection()
    }
}

@Composable
fun SettingsRow(
    icon: Painter,
    title: String,
    iconColor: Color,
    textColor: Color,
    arrowColor: Color,
    isBold: Boolean = false,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                )

                Icon(
                    imageVector = trailingIcon,
                    contentDescription = "Navigate",
                    tint = arrowColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AiConfigSection() {
    val context = LocalContext.current
    val onShowMessage = LocalShowSnackbar.current
    val aiPrefs = remember { AiPreferences(context) }

    var apiKey by remember { mutableStateOf(aiPrefs.getApiKey()) }
    var modelName by remember { mutableStateOf(aiPrefs.getModelName()) }
    var showApiKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "AI Configuration",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("Gemini API Key") },
                placeholder = { Text("Paste your API key") },
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            painter = if (showApiKey) painterResource(id = R.drawable.not_visible) else painterResource(
                                id = R.drawable.visible
                            ),
                            contentDescription = if (showApiKey) "Hide API key" else "Show API key",
                            tint = Turquoise
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Turquoise,
                    focusedLabelColor = Turquoise,
                    cursorColor = Turquoise
                )
            )

            OutlinedTextField(
                value = modelName,
                onValueChange = { modelName = it },
                label = { Text("Model Name") },
                placeholder = { Text(AiPreferences.DEFAULT_MODEL) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    focusedBorderColor = Turquoise,
                    focusedLabelColor = Turquoise,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Turquoise,
                    disabledTextColor = Color.Gray.copy(alpha = 0.4f),
                    disabledBorderColor = Color.Gray.copy(alpha = 0.4f),
                    disabledLabelColor = Color.Gray.copy(alpha = 0.4f),
                    disabledContainerColor = Color.LightGray.copy(alpha = 0.2f)
                ),
                enabled = false
            )

            Button(
                onClick = {
                    aiPrefs.saveApiKey(apiKey)
                    aiPrefs.saveModelName(modelName)
                    onShowMessage("AI settings saved!")
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Turquoise,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save AI Settings")
            }

        }
    }
}