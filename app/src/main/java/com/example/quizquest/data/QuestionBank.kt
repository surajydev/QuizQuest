// All quiz content lives in this singleton object (Unit II: objects, collections, lambdas).
package com.example.quizquest.data

object QuestionBank {

    val categories: List<Category> = listOf(
        Category(
            id = "kotlin",
            title = "Kotlin Basics",
            emoji = "🟣",
            questions = listOf(
                Question(
                    "Which keyword declares a read-only variable in Kotlin?",
                    listOf("var", "val", "const", "let"), 1
                ),
                Question(
                    "Which operator calls a method only if the variable is not null?",
                    listOf("!!", "::", "?.", "?:"), 2
                ),
                Question(
                    "What does a data class generate automatically?",
                    listOf(
                        "equals(), hashCode(), toString() and copy()",
                        "Only a constructor",
                        "A database table",
                        "Only getters"
                    ), 0
                ),
                Question(
                    "Which scope function returns the object itself after configuring it?",
                    listOf("let", "run", "with", "apply"), 3
                ),
                Question(
                    "Which function creates a list that cannot be changed?",
                    listOf("mutableListOf()", "listOf()", "arrayListOf()", "ArrayList()"), 1
                )
            )
        ),
        Category(
            id = "android",
            title = "Android Basics",
            emoji = "🤖",
            questions = listOf(
                Question(
                    "Which lifecycle method is called first when an activity is created?",
                    listOf("onStart()", "onResume()", "onCreate()", "onRestart()"), 2
                ),
                Question(
                    "Which type of intent opens a specific activity inside your own app?",
                    listOf("Explicit intent", "Implicit intent", "Sticky intent", "Broadcast intent"), 0
                ),
                Question(
                    "Which file declares an app's activities and permissions?",
                    listOf("build.gradle.kts", "strings.xml", "MainActivity.kt", "AndroidManifest.xml"), 3
                ),
                Question(
                    "In Jetpack Compose, which layout stacks children on top of each other?",
                    listOf("Row", "Box", "Column", "LazyRow"), 1
                ),
                Question(
                    "Which composable efficiently shows a long, scrollable vertical list?",
                    listOf("Column", "Row", "LazyColumn", "Box"), 2
                )
            )
        ),
        Category(
            id = "gk",
            title = "General Knowledge",
            emoji = "🌏",
            questions = listOf(
                Question(
                    "What is the capital of India?",
                    listOf("Mumbai", "Kolkata", "Chennai", "New Delhi"), 3
                ),
                Question(
                    "Which planet is known as the Red Planet?",
                    listOf("Mars", "Venus", "Jupiter", "Mercury"), 0
                ),
                Question(
                    "Who wrote India's national anthem, Jana Gana Mana?",
                    listOf(
                        "Bankim Chandra Chatterjee",
                        "Rabindranath Tagore",
                        "Sarojini Naidu",
                        "Subramania Bharati"
                    ), 1
                ),
                Question(
                    "Which is the largest planet in our solar system?",
                    listOf("Saturn", "Earth", "Jupiter", "Neptune"), 2
                ),
                Question(
                    "At sea level, water boils at what temperature?",
                    listOf("90 °C", "100 °C", "110 °C", "120 °C"), 1
                )
            )
        )
    )

    // Returns null when no category matches (Unit II: null safety).
    fun findCategory(id: String): Category? = categories.find { it.id == id }

    // Adds up the question count of every category with a lambda.
    fun totalQuestions(): Int = categories.sumOf { it.questions.size }
}
