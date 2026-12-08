// Navigation graph: Home, Quiz, Result plus the admin panel routes with string nav arguments (Unit V: Navigation Compose).
// Passing data between screens with route arguments covers Unit III: passing data.
package com.example.quizquest.ui.navigation

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quizquest.data.QuizRepository
import com.example.quizquest.logic.QuizLogic
import com.example.quizquest.ui.screens.AdminScreen
import com.example.quizquest.ui.screens.HomeScreen
import com.example.quizquest.ui.screens.QuizEditorScreen
import com.example.quizquest.ui.screens.QuizScreen
import com.example.quizquest.ui.screens.ResultScreen

object Routes {
    const val HOME = "home"
    const val QUIZ = "quiz/{categoryId}"
    const val RESULT = "result/{categoryId}/{score}/{answers}"
    const val ADMIN = "admin"
    const val EDITOR = "admin/{categoryId}"

    fun quiz(id: String) = "quiz/$id"
    fun result(id: String, score: Int, answersEncoded: String) = "result/$id/$score/$answersEncoded"
    fun editor(id: String) = "admin/$id"
}

private const val TAG = "QuizQuest"

@Composable
fun QuizNavGraph(
    onOpenAbout: () -> Unit,
    onShareScore: (String) -> Unit,
    onQuizFinished: (String, Int, Int) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                categories = QuizRepository.playableCategories,
                onCategoryClick = { category ->
                    Log.d(TAG, "Category picked: ${category.id}")
                    navController.navigate(Routes.quiz(category.id))
                },
                onAboutClick = onOpenAbout,
                onAdminLogin = { navController.navigate(Routes.ADMIN) }
            )
        }

        composable(Routes.ADMIN) {
            AdminScreen(
                onBack = { navController.popBackStack() },
                onEditQuiz = { id -> navController.navigate(Routes.editor(id)) }
            )
        }

        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            val category = QuizRepository.findCategory(categoryId)
            if (category == null || !QuizRepository.isCustom(categoryId)) {
                NotFound(onHome = { navController.popBackStack(Routes.HOME, inclusive = false) })
            } else {
                QuizEditorScreen(category = category, onBack = { navController.popBackStack() })
            }
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            val category = QuizRepository.findCategory(categoryId)
            if (category == null) {
                Log.e(TAG, "Unknown category: $categoryId")
                NotFound(onHome = { navController.popBackStack(Routes.HOME, inclusive = false) })
            } else {
                QuizScreen(
                    category = category,
                    onBack = { navController.popBackStack() },
                    onSubmit = { score, answers ->
                        onQuizFinished(category.title, score, category.questions.size)
                        navController.navigate(
                            Routes.result(category.id, score, QuizLogic.encodeAnswers(answers))
                        ) {
                            popUpTo(Routes.HOME) // the finished quiz is removed from the back stack
                        }
                    }
                )
            }
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument("categoryId") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType },
                navArgument("answers") { type = NavType.StringType }
            )
        ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            val score = entry.arguments?.getInt("score") ?: 0
            val answers = QuizLogic.decodeAnswers(entry.arguments?.getString("answers").orEmpty())
            val category = QuizRepository.findCategory(categoryId)
            if (category == null) {
                NotFound(onHome = { navController.popBackStack(Routes.HOME, inclusive = false) })
            } else {
                ResultScreen(
                    category = category,
                    score = score,
                    answers = answers,
                    onRetry = {
                        navController.navigate(Routes.quiz(category.id)) { popUpTo(Routes.HOME) }
                    },
                    onHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onShare = {
                        val total = category.questions.size
                        onShareScore("I scored $score/$total in ${category.title} on QuizQuest! 🎯")
                    }
                )
            }
        }
    }
}

@Composable
private fun NotFound(onHome: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Category not found")
        Button(onClick = onHome) { Text("Home") }
    }
}
