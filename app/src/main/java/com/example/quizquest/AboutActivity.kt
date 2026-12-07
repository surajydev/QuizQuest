// Second activity, opened with an explicit intent; shows the data received through putExtra (Unit III).
package com.example.quizquest

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizquest.ui.theme.QuizQuestTheme

class AboutActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val categoryCount = intent.getIntExtra(EXTRA_CATEGORY_COUNT, 0)
        val questionCount = intent.getIntExtra(EXTRA_QUESTION_COUNT, 0)
        Log.d(MainActivity.TAG, "AboutActivity received: categories=$categoryCount, questions=$questionCount")

        enableEdgeToEdge()
        setContent {
            QuizQuestTheme {
                AboutScreen(categoryCount, questionCount, onBack = { finish() })
            }
        }
    }

    companion object {
        const val EXTRA_CATEGORY_COUNT = "extra_category_count"
        const val EXTRA_QUESTION_COUNT = "extra_question_count"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutScreen(categoryCount: Int, questionCount: Int, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About QuizQuest") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_quiz_logo),
                contentDescription = "QuizQuest logo",
                modifier = Modifier.size(96.dp)
            )
            Text("QuizQuest", style = MaterialTheme.typography.headlineMedium)
            Text("Version 1.0", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Categories: $categoryCount • Questions: $questionCount",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Built with Kotlin and Jetpack Compose for CSE451: Mobile App Development.",
                textAlign = TextAlign.Center
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "This screen was opened with an explicit intent. The numbers above were sent " +
                        "from MainActivity using putExtra().",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
