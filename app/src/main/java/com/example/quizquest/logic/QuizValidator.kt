// Pure Kotlin checks for the admin panel, kept free of Android imports so JUnit can test them (Units II and VI).
package com.example.quizquest.logic

object QuizValidator {

    const val OPTION_COUNT = 4

    // Returns an error message, or null when the question is valid.
    fun validateQuestion(text: String, options: List<String>, correctIndex: Int?): String? = when {
        text.isBlank() -> "Enter the question text."
        options.size != OPTION_COUNT -> "A question needs exactly $OPTION_COUNT options."
        options.any { it.isBlank() } -> "Fill in all $OPTION_COUNT options."
        options.map { it.trim().lowercase() }.toSet().size != OPTION_COUNT -> "Options must be different from each other."
        correctIndex == null || correctIndex !in options.indices -> "Choose the correct answer."
        else -> null
    }

    // Returns an error message, or null when the quiz title can be used.
    fun validateTitle(title: String, existingTitles: List<String>): String? = when {
        title.isBlank() -> "Enter a quiz title."
        title.trim().length > 30 -> "Keep the title under 30 characters."
        existingTitles.any { it.equals(title.trim(), ignoreCase = true) } -> "A quiz with this title already exists."
        else -> null
    }

    // Builds a route-safe id such as "space-facts" from a title, adding -2, -3 ... if it is taken.
    fun newCategoryId(title: String, existingIds: List<String>): String {
        val base = title.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "quiz" }
        var id = base
        var n = 2
        while (id in existingIds) id = "$base-${n++}"
        return id
    }
}
