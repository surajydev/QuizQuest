// Pure Kotlin quiz rules with no Android imports, so JUnit can test them (Units II and VI).
// Shows functions, null safety, `when` expressions and collection operations.
package com.example.quizquest.logic

import com.example.quizquest.data.Question

object QuizLogic {

    // Counts correct answers. Null (unanswered) counts as wrong; getOrNull avoids crashes on short lists.
    fun calculateScore(questions: List<Question>, answers: List<Int?>): Int =
        questions.indices.count { i -> answers.getOrNull(i) == questions[i].correctIndex }

    // Guards against divide-by-zero.
    fun percentage(score: Int, total: Int): Int =
        if (total <= 0) 0 else score * 100 / total

    fun feedback(percent: Int): String = when {
        percent == 100 -> "Perfect score! 🏆"
        percent >= 70 -> "Great job! 🎉"
        percent >= 40 -> "Good try! 👍"
        else -> "Keep practising! 📚"
    }

    // [1, null, 3] -> "1,-1,3" so the answers can travel as a navigation argument.
    fun encodeAnswers(answers: List<Int?>): String =
        answers.joinToString(",") { (it ?: -1).toString() }

    // "1,-1,3" -> [1, null, 3]. Blank gives an empty list; negative or invalid values become null.
    fun decodeAnswers(encoded: String): List<Int?> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(",").map { part ->
            part.trim().toIntOrNull()?.takeIf { it >= 0 }
        }
    }
}
