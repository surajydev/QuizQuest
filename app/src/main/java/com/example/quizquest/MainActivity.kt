// Main entry point: hosts the NavHost, logs every lifecycle callback and fires intents (Units I, III, VI).
package com.example.quizquest

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.quizquest.data.QuizRepository
import com.example.quizquest.data.ResultsRepository
import com.example.quizquest.ui.navigation.QuizNavGraph
import com.example.quizquest.ui.theme.QuizQuestTheme
import com.example.quizquest.util.NotificationHelper

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // savedInstanceState is non-null when the activity is re-created, e.g. after rotation.
        Log.d(LIFECYCLE_TAG, "onCreate (re-created after rotation: ${savedInstanceState != null})")

        QuizRepository.init(applicationContext) // loads quizzes created in the admin panel
        ResultsRepository.init(applicationContext) // loads saved results for the admin Results tab
        NotificationHelper.createChannel(this)
        enableEdgeToEdge()

        setContent {
            QuizQuestTheme {
                // Lambdas pass actions from the UI back to the activity (Unit II).
                QuizNavGraph(
                    onOpenAbout = { openAbout() },
                    onShareScore = { message -> shareScore(message) },
                    onQuizFinished = { title, score, total ->
                        ResultsRepository.record(title, score, total)
                        NotificationHelper.showResult(this@MainActivity, title, score, total)
                    }
                )
            }
        }
    }

    // Unit III: activity lifecycle callbacks, visible in Logcat under "QuizQuestLifecycle".
    override fun onStart() {
        super.onStart()
        Log.d(LIFECYCLE_TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(LIFECYCLE_TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(LIFECYCLE_TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(LIFECYCLE_TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(LIFECYCLE_TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(LIFECYCLE_TAG, "onDestroy")
    }

    // Explicit intent: names the exact activity to open and passes data with putExtra.
    private fun openAbout() {
        val intent = Intent(this, AboutActivity::class.java).apply {
            putExtra(AboutActivity.EXTRA_CATEGORY_COUNT, QuizRepository.categories.size)
            putExtra(AboutActivity.EXTRA_QUESTION_COUNT, QuizRepository.totalQuestions())
        }
        Log.d(TAG, "Opening AboutActivity with an explicit intent")
        startActivity(intent)
    }

    // Implicit intent: asks Android for any app that can handle ACTION_SEND.
    private fun shareScore(message: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
            Log.d(TAG, "Share chooser opened")
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No app can handle the share intent", e)
            Toast.makeText(this, R.string.no_share_app, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val TAG = "QuizQuest"
        const val LIFECYCLE_TAG = "QuizQuestLifecycle"
    }
}
