// Admin quiz editor: add questions with four options and a correct answer, or delete existing ones.
package com.example.quizquest.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.quizquest.data.Category
import com.example.quizquest.data.Question
import com.example.quizquest.data.QuizRepository
import com.example.quizquest.logic.QuizValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizEditorScreen(category: Category, onBack: () -> Unit) {
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    var options by rememberSaveable { mutableStateOf(List(QuizValidator.OPTION_COUNT) { "" }) }
    var correct by rememberSaveable { mutableStateOf<Int?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${category.emoji} ${category.title}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Add a question", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it; error = null },
                            label = { Text("Question") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Options (tap the circle to mark the correct answer)", style = MaterialTheme.typography.labelLarge)
                        options.forEachIndexed { i, value ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = correct == i, onClick = { correct = i; error = null })
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { new ->
                                        options = options.toMutableList().also { it[i] = new }
                                        error = null
                                    },
                                    label = { Text("Option ${i + 1}") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(onClick = {
                            error = QuizValidator.validateQuestion(text, options, correct)
                            val answer = correct
                            if (error == null && answer != null) {
                                QuizRepository.addQuestion(
                                    category.id,
                                    Question(text.trim(), options.map { it.trim() }, answer)
                                )
                                text = ""
                                options = List(QuizValidator.OPTION_COUNT) { "" }
                                correct = null
                                Toast.makeText(context, "Question added", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Add question")
                        }
                    }
                }
            }
            item {
                Text(
                    "Questions (${category.questions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                if (category.questions.isEmpty()) {
                    Text("No questions yet. The quiz appears on Home once it has at least one.", style = MaterialTheme.typography.bodySmall)
                }
            }
            itemsIndexed(category.questions) { index, q ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${index + 1}. ${q.text}", style = MaterialTheme.typography.titleSmall)
                            Text("Answer: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { QuizRepository.deleteQuestion(category.id, index) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete question ${index + 1}")
                        }
                    }
                }
            }
        }
    }
}
