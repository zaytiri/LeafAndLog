package personal.zaytiri.foodtracker.ui.pages.profile

import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.BuildConfig
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.database.backup.BackupManager
import personal.zaytiri.foodtracker.database.base.DatabaseManager
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

@Composable
fun DataBackupSection() {
    val context = LocalContext.current
    val viewModel = LocalViewModel.current

    val dbHelper = remember { DatabaseManager(context) }
    val dbName = BuildConfig.DB_NAME

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Data Backup",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        BackupRestoreSection(
            dbHelper = dbHelper,
            dbName = dbName,
            onRestoreComplete = {
                val days = (0..6).map { LocalDate.now().plusDays(it.toLong()) }
                viewModel.loadMeals(days[0], days[6])
            }
        )
    }
}

@Composable
fun BackupRestoreSection(
    dbHelper: SQLiteOpenHelper,
    dbName: String,
    onRestoreComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = BackupManager.createBackupZip(context, dbHelper, dbName, uri)
                Toast.makeText(
                    context,
                    if (result.isSuccess) "Backup saved!" else "Backup failed: ${result.exceptionOrNull()?.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = BackupManager.restoreBackupZip(context, dbHelper, dbName, uri)
                if (result.isSuccess) {
                    onRestoreComplete()
                    Toast.makeText(context, "Backup restored!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        context,
                        "Restore failed: ${result.exceptionOrNull()?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsRow(
            icon = painterResource(id = R.drawable.upload),
            title = "Export Backup",
            iconColor = Turquoise,
            textColor = Gray,
            arrowColor = Turquoise,
            onClick = {
                val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                exportLauncher.launch("LeafAndLog_Backup_$dateStamp.zip")
            }
        )
 
        SettingsRow(
            icon = painterResource(id = R.drawable.download),
            title = "Restore Backup",
            iconColor = Turquoise,
            textColor = Gray,
            arrowColor = Turquoise,
            onClick = {
                importLauncher.launch(arrayOf("application/zip"))
            }
        )
    }
}
