// JUnit tests for the scoring rules in QuizLogic (Unit VI: unit testing).
package com.example.quizquest

import com.example.quizquest.data.Question
import com.example.quizquest.logic.QuizLogic
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizLogicTest {

    // 4 sample questions whose correct answers are at index 0, 1, 2 and 3.
    private val questions = (0..3).map { i ->
        Question("Q$i", listOf("A", "B", "C", "D"), correctIndex = i)
    }

    @Test
    fun allCorrect_givesFullScore() {
        assertEquals(4, QuizLogic.calculateScore(questions, listOf(0, 1, 2, 3)))
    }

    @Test
    fun allWrong_givesZero() {
        assertEquals(0, QuizLogic.calculateScore(questions, listOf(3, 3, 3, 0)))
    }

    @Test
    fun unansweredQuestions_countAsWrong() {
        assertEquals(2, QuizLogic.calculateScore(questions, listOf(0, null, 2, null)))
    }

    @Test
    fun shorterAnswerList_doesNotCrash() {
        assertEquals(2, QuizLogic.calculateScore(questions, listOf(0, 1)))
    }

    @Test
    fun percentage_handlesNormalAndZeroTotal() {
        assertEquals(75, QuizLogic.percentage(3, 4))
        assertEquals(0, QuizLogic.percentage(0, 0))
    }

    @Test
    fun feedback_coversAllBands() {
        assertEquals("Perfect score! 🏆", QuizLogic.feedback(100))
        assertEquals("Great job! 🎉", QuizLogic.feedback(80))
        assertEquals("Good try! 👍", QuizLogic.feedback(40))
        assertEquals("Keep practising! 📚", QuizLogic.feedback(20))
    }

    @Test
    fun encodeDecode_roundTrip() {
        val answers = listOf(1, null, 3, 0)
        val encoded = QuizLogic.encodeAnswers(answers)
        assertEquals("1,-1,3,0", encoded)
        assertEquals(answers, QuizLogic.decodeAnswers(encoded))
    }
}
