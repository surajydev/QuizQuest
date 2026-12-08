// JUnit tests for the admin Results summary (Unit VI: testing).
package com.example.quizquest

import com.example.quizquest.data.Attempt
import com.example.quizquest.logic.ResultStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultStatsTest {

    private val attempts = listOf(
        Attempt("Kotlin Basics", 4, 5, 1000),  // 80 %
        Attempt("Kotlin Basics", 2, 5, 3000),  // 40 %
        Attempt("Space Facts", 2, 2, 2000)     // 100 %
    )

    @Test
    fun byQuiz_countsAveragesAndBest() {
        val kotlin = ResultStats.byQuiz(attempts).first { it.quizTitle == "Kotlin Basics" }
        assertEquals(2, kotlin.attempts)
        assertEquals(60, kotlin.averagePercent)
        assertEquals(80, kotlin.bestPercent)
    }

    @Test
    fun byQuiz_mostPlayedFirst() {
        assertEquals(listOf("Kotlin Basics", "Space Facts"), ResultStats.byQuiz(attempts).map { it.quizTitle })
    }

    @Test
    fun newestFirst_sortsByTime() {
        assertEquals(listOf(3000L, 2000L, 1000L), ResultStats.newestFirst(attempts).map { it.timestamp })
    }

    @Test
    fun emptyList_givesNoStats() {
        assertTrue(ResultStats.byQuiz(emptyList()).isEmpty())
    }
}
