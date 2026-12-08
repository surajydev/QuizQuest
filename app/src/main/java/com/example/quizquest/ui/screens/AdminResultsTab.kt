// Admin "Results" tab: per-quiz summary (attempts, average, best) and a list of recent attempts.
package com.example.quizquest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizquest.data.Attempt
import com.example.quizquest.data.ResultsRepository
import com.example.quizquest.logic.QuizStats
import com.example.quizquest.logic.ResultStats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminResultsTab() {
    val attempts = ResultsRepository.attempts
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    if (attempts.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No results yet", style = MaterialTheme.typography.titleMedium)
            Text("Results appear here after a quiz is submitted.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Summary by quiz (${attempts.size} attempts)", style = MaterialTheme.typography.titleMedium)
        }
        items(ResultStats.byQuiz(attempts), key = { "s_" + it.quizTitle }) { stats -> StatsCard(stats) }
        item {
            Text("Recent attempts", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        items(ResultStats.newestFirst(attempts).take(50)) { a -> AttemptRow(a, dateFormat.format(Date(a.timestamp))) }
        item {
            OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("  Clear results")
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all results?") },
            text = { Text("All ${attempts.size} saved attempts will be deleted.") },
            confirmButton = { TextButton(onClick = { ResultsRepository.clear(); confirmClear = false }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StatsCard(stats: QuizStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(stats.quizTitle, style = MaterialTheme.typography.titleSmall)
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Attempts", stats.attempts.toString())
                Stat("Average", "${stats.averagePercent}%")
                Stat("Best", "${stats.bestPercent}%")
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AttemptRow(a: Attempt, time: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(a.quizTitle, style = MaterialTheme.typography.titleSmall)
                Text(time, style = MaterialTheme.typography.bodySmall)
            }
            Text("${a.score}/${a.total}  (${ResultStats.percent(a)}%)", style = MaterialTheme.typography.titleSmall)
        }
    }
}
