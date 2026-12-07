// Result screen: score circle, actions and a LazyColumn answer review (Unit IV: Box + CircleShape; Unit V: LazyColumn).
// Uses null safety with ?.let and ?: for unanswered questions (Unit II).
package com.example.quizquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.quizquest.data.Category
import com.example.quizquest.data.Question
import com.example.quizquest.logic.QuizLogic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    category: Category,
    score: Int,
    answers: List<Int?>,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit
) {
    val total = category.questions.size
    Scaffold(
        topBar = { TopAppBar(title = { Text("Your Result") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ScoreSummary(score = score, total = total, categoryTitle = category.title) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f)) {
                            ButtonContent(Icons.Filled.Home, "Home")
                        }
                        Button(onClick = onRetry, modifier = Modifier.weight(1f)) {
                            ButtonContent(Icons.Filled.Refresh, "Retry")
                        }
                    }
                    FilledTonalButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
                        ButtonContent(Icons.Filled.Share, "Share score")
                    }
                }
            }
            item {
                Text("Answer review", style = MaterialTheme.typography.titleMedium)
            }
            itemsIndexed(category.questions) { index, question ->
                ReviewItem(number = index + 1, question = question, selected = answers.getOrNull(index))
            }
        }
    }
}

@Composable
private fun ButtonContent(icon: ImageVector, label: String) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    Text(label)
}

@Composable
private fun ScoreSummary(score: Int, total: Int, categoryTitle: String) {
    val percent = QuizLogic.percentage(score, total)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "$score/$total",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("$percent%", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Text(QuizLogic.feedback(percent), style = MaterialTheme.typography.titleLarge)
        Text("in $categoryTitle", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ReviewItem(number: Int, question: Question, selected: Int?) {
    val isCorrect = selected == question.correctIndex
    // ?.let runs only when an answer exists; ?: supplies the fallback text.
    val yourAnswer = selected?.let { question.options.getOrNull(it) } ?: "Not answered"

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$number. ${question.text}", style = MaterialTheme.typography.titleMedium)
                Text("Your answer: $yourAnswer", style = MaterialTheme.typography.bodyMedium)
                if (!isCorrect) {
                    Text(
                        "Correct answer: ${question.options[question.correctIndex]}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            if (isCorrect) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = MaterialTheme.colorScheme.secondary)
            } else {
                Icon(Icons.Filled.Close, contentDescription = "Wrong", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
