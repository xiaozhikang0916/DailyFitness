package site.xiaozk.dailyfitness.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Minimal Compose Multiplatform entry point used by the iOS app shell.
 *
 * The database access itself stays in [loadDatabaseSummary]'s platform actual, so this
 * screen can later be reused by the Android app without pulling UIKit into common code.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var summary by remember { mutableStateOf("Opening Room database...") }

            LaunchedEffect(Unit) {
                summary = runCatching { loadDatabaseSummary() }
                    .getOrElse { error ->
                        "Room error: ${error.message ?: error::class.simpleName}"
                    }
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "DailyFitness iOS",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Compose Multiplatform + Room KMP",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

expect suspend fun loadDatabaseSummary(): String
