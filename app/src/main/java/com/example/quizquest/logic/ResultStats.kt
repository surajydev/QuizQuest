// Pure Kotlin summary of saved results for the admin Results tab (no Android imports, so JUnit can test it).
package com.example.quizquest.logic

import com.example.quizquest.data.Attempt

data class QuizStats(
    val quizTitle: String,
    val attempts: Int,
    val averagePercent: Int,
    val bestPercent: Int
)

object ResultStats {

    fun percent(a: Attempt): Int = QuizLogic.percentage(a.score, a.total)

    // One row per quiz, most-played first; ties are sorted by title.
    fun byQuiz(attempts: List<Attempt>): List<QuizStats> =
        attempts.groupBy { it.quizTitle }
            .map { (title, list) ->
                QuizStats(
                    quizTitle = title,
                    attempts = list.size,
                    averagePercent = list.sumOf { percent(it) } / list.size,
                    bestPercent = list.maxOf { percent(it) }
                )
            }
            .sortedWith(compareByDescending<QuizStats> { it.attempts }.thenBy { it.quizTitle })

    fun newestFirst(attempts: List<Attempt>): List<Attempt> = attempts.sortedByDescending { it.timestamp }
}
