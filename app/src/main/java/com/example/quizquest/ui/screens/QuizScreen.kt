// Quiz screen: one question at a time, with state that survives rotation (Unit III: rememberSaveable; Unit IV: state and dynamic UI).
// The LazyRow of question chips and the TopAppBar cover Unit V.
package com.example.quizquest.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quizquest.data.Category
import com.example.quizquest.logic.QuizLogic
import com.example.quizquest.ui.theme.QuizQuestTheme

private const val TAG = "QuizQuest"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    category: Category,
    onBack: () -> Unit,
    onSubmit: (score: Int, answers: List<Int?>) -> Unit
) {
    val questions = category.questions
    // Exception-safe: never index into an empty list.
    if (questions.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("This category has no questions yet.")
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    // rememberSaveable keeps these values when the activity is re-created (e.g. on rotation).
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var answers by rememberSaveable { mutableStateOf(List<Int?>(questions.size) { null }) }
    val selectedAnswer: Int? = answers[currentIndex]
    val total = questions.size
    val question = questions[currentIndex]
    val isLast = currentIndex == total - 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuestionChips(
                total = total,
                currentIndex = currentIndex,
                answers = answers,
                onChipClick = { index -> currentIndex = index }
            )
            LinearProgressIndicator(
                progress = { (currentIndex + 1) / total.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Question ${currentIndex + 1} of $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(question.text, style = MaterialTheme.typography.titleLarge)

            question.options.forEachIndexed { index, option ->
                OptionItem(
                    text = option,
                    selected = selectedAnswer == index,
                    onClick = {
                        answers = answers.toMutableList().also { it[currentIndex] = index }
                        Log.d(TAG, "Q${currentIndex + 1}: selected option $index")
                    }
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { currentIndex-- },
                    enabled = currentIndex > 0
                ) { Text("Previous") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (isLast) {
                            val score = QuizLogic.calculateScore(questions, answers)
                            Log.d(TAG, "Quiz submitted: score $score/$total")
                            onSubmit(score, answers)
                        } else {
                            currentIndex++
                        }
                    },
                    enabled = selectedAnswer != null
                ) { Text(if (isLast) "Submit" else "Next") }
            }
        }
    }
}

@Composable
private fun QuestionChips(
    total: Int,
    currentIndex: Int,
    answers: List<Int?>,
    onChipClick: (Int) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(total) { index ->
            val colors = MaterialTheme.colorScheme
            // `when` picks the chip colour from its state.
            val (background, content) = when {
                index == currentIndex -> colors.primary to colors.onPrimary
                answers[index] != null -> colors.primaryContainer to colors.onPrimaryContainer
                else -> colors.surfaceVariant to colors.onSurfaceVariant
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(background)
                    .clickable { onChipClick(index) }
            ) {
                Text("${index + 1}", color = content, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun OptionItem(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primaryContainer else colors.surface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionItemPreview() {
    QuizQuestTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            OptionItem(text = "val", selected = true, onClick = {})
            OptionItem(text = "var", selected = false, onClick = {})
        }
    }
}
