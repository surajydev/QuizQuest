// Admin panel with two tabs: Quizzes (create, edit, delete) and Results (saved attempts).
package com.example.quizquest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizquest.data.Category
import com.example.quizquest.data.QuizRepository
import com.example.quizquest.logic.QuizValidator

private val EMOJIS = listOf("📝", "🧠", "🔬", "💻", "📐", "🎬", "⚽", "🎵", "🏛️", "🧪")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onBack: () -> Unit, onEditQuiz: (String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var emoji by rememberSaveable { mutableStateOf(EMOJIS.first()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var toDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(0) }
    val categories = QuizRepository.categories

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin panel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
      Column(Modifier.fillMaxSize().padding(innerPadding)) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Quizzes") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Results") })
        }
        if (tab == 1) AdminResultsTab() else
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Create a new quiz", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it; error = null },
                            label = { Text("Quiz title") },
                            singleLine = true,
                            isError = error != null,
                            supportingText = { error?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Icon", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EMOJIS) { e ->
                                FilterChip(selected = e == emoji, onClick = { emoji = e }, label = { Text(e, fontSize = 20.sp) })
                            }
                        }
                        Button(
                            onClick = {
                                error = QuizValidator.validateTitle(title, categories.map { it.title })
                                if (error == null) {
                                    val created = QuizRepository.addCategory(title, emoji)
                                    title = ""
                                    onEditQuiz(created.id)
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Create and add questions")
                        }
                    }
                }
            }
            item { Text("All quizzes", style = MaterialTheme.typography.titleMedium) }
            items(categories, key = { it.id }) { category ->
                AdminQuizRow(
                    category = category,
                    isCustom = QuizRepository.isCustom(category.id),
                    onEdit = { onEditQuiz(category.id) },
                    onDelete = { toDelete = category.id }
                )
            }
        }
      }
    }

    toDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete quiz?") },
            text = { Text("\"${QuizRepository.findCategory(id)?.title}\" and all its questions will be removed.") },
            confirmButton = { TextButton(onClick = { QuizRepository.deleteCategory(id); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminQuizRow(category: Category, isCustom: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(category.emoji, fontSize = 26.sp)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(category.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${category.questions.size} questions • " + if (isCustom) "Custom" else "Built-in (read-only)",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (isCustom) {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit ${category.title}") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete ${category.title}") }
            }
        }
    }
}
