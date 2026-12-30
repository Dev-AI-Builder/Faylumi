package app.faylumi.bloodlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

private val SampleBackupJson = """
{
  "app": "Faylumi",
  "schemaVersion": 1,
  "lifeCards": [
    { "title": "Morning Routine", "coverColorHex": "#55B9A7" },
    { "title": "Travel Packing", "coverColorHex": "#F4D879" }
  ],
  "checklistItems": [
    { "text": "Drink water", "isChecked": true },
    { "text": "Pack passport", "isChecked": false }
  ],
  "notes": [
    { "title": "Wi-Fi setup", "noteType": "NOTE" }
  ],
  "tasks": [
    { "title": "Check Drive backup", "priority": "HIGH" }
  ],
  "reminders": [
    { "title": "Evening walk", "triggerAtEpochMs": 1798600000000 }
  ],
  "warranties": [
    { "productName": "Phone", "warrantyEndDate": "2028-01-01" }
  ]
}
""".trimIndent()

private val BloodLabColors = lightColorScheme(
    primary = Color(0xFF2D7A6D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EFEA),
    onPrimaryContainer = Color(0xFF252A2B),
    background = Color(0xFFF8F5EC),
    onBackground = Color(0xFF252A2B),
    surface = Color.White,
    onSurface = Color(0xFF252A2B)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = BloodLabColors) {
                BloodLabScreen()
            }
        }
    }
}

@Composable
private fun BloodLabScreen() {
    val context = LocalContext.current
    var jsonText by remember { mutableStateOf(SampleBackupJson) }
    var searchQuery by remember { mutableStateOf("travel") }
    var pathInput by remember { mutableStateOf("att_1234.jpg") }
    var outputText by remember { mutableStateOf("Tap Stats, Search, or Check Path to run native Blood v0.0.27 code.") }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    String(stream.readBytes(), Charsets.UTF_8)
                }
            }.onSuccess { loaded ->
                if (!loaded.isNullOrBlank()) {
                    jsonText = loaded
                    outputText = BloodNative.stats(loaded)
                }
            }.onFailure { err ->
                outputText = "Could not load file: ${err.message}"
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Faylumi Blood", style = MaterialTheme.typography.headlineMedium)
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "Powered natively by Blood v0.0.27 (arm64-v8a libfaylumi_blood.so) • Offline",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Output card
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Native Blood Output", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(outputText, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { outputText = BloodNative.stats(jsonText) },
                    modifier = Modifier.weight(1f)
                ) { Text("Stats (Blood)") }
                OutlinedButton(
                    onClick = { filePicker.launch(arrayOf("application/json", "text/plain")) },
                    modifier = Modifier.weight(1f)
                ) { Text("Open Backup") }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search keyword") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { outputText = BloodNative.search(jsonText, searchQuery) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Search Backup (Blood)") }

            OutlinedTextField(
                value = pathInput,
                onValueChange = { pathInput = it },
                label = { Text("Check filename safety") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    val safe = BloodNative.checkPath(pathInput)
                    outputText = if (safe) "SAFE: $pathInput" else "UNSAFE (blocked path traversal): $pathInput"
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Check Path (Blood)") }

            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text("Faylumi Backup JSON") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
