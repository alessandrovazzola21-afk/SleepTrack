package com.example.sleeptrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sleeptrack.data.SleepEntry
import com.example.sleeptrack.data.WeeklySummary
import com.example.sleeptrack.util.formatDate
import com.example.sleeptrack.util.formatNumber
import kotlinx.coroutines.launch

/** Schermata unica: inserimento, riepilogo settimanale e storico. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTrackScreen(viewModel: SleepViewModel = viewModel()) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("SleepTrack") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1) Inserimento rapido
            item {
                InputCard(
                    hours = viewModel.hours,
                    quality = viewModel.quality,
                    onHoursChange = viewModel::changeHours,
                    onQualityChange = viewModel::setQuality,
                    onSave = {
                        viewModel.save()
                        scope.launch { snackbarHostState.showSnackbar("Notte salvata") }
                    }
                )
            }

            // 2) Riepilogo ultimi 7 giorni
            item { SummaryCard(summary) }

            // 3) Storico
            item {
                Text("Ultime notti", style = MaterialTheme.typography.titleMedium)
            }
            if (entries.isEmpty()) {
                item { Text("Nessuna notte registrata, per ora.") }
            } else {
                items(entries, key = { it.id }) { EntryRow(it) }
            }
        }
    }
}

@Composable
private fun InputCard(
    hours: Float,
    quality: Int,
    onHoursChange: (Float) -> Unit,
    onQualityChange: (Int) -> Unit,
    onSave: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ore di sonno", style = MaterialTheme.typography.titleMedium)

            // Pulsanti - e + a passi di 0,5 ore
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalButton(onClick = { onHoursChange(-0.5f) }) { Text("−") }
                Text(
                    text = "${formatNumber(hours.toDouble())} h",
                    style = MaterialTheme.typography.headlineMedium
                )
                FilledTonalButton(onClick = { onHoursChange(0.5f) }) { Text("+") }
            }

            Text("Qualità (1 = pessima, 5 = ottima)", style = MaterialTheme.typography.titleMedium)

            // Cinque pulsanti: quello scelto è pieno, gli altri solo con bordo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (n in 1..5) {
                    if (n == quality) {
                        Button(
                            onClick = { onQualityChange(n) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) { Text("$n") }
                    } else {
                        OutlinedButton(
                            onClick = { onQualityChange(n) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) { Text("$n") }
                    }
                }
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Salva notte di oggi")
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: WeeklySummary) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Ultimi 7 giorni", style = MaterialTheme.typography.titleMedium)
            if (summary.count == 0) {
                Text("Nessun dato disponibile")
            } else {
                Text("Media ore: ${formatNumber(summary.avgHours)} h")
                Text("Media qualità: ${formatNumber(summary.avgQuality)} / 5")
                Text(
                    "su ${summary.count} notti registrate",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun EntryRow(entry: SleepEntry) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formatDate(entry.dateEpochDay))
            Text("${formatNumber(entry.hours.toDouble())} h  ·  ${entry.quality}/5")
        }
    }
}
