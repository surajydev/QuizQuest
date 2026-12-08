// JUnit tests for the admin panel's input checks (Unit VI: testing).
package com.example.quizquest

import com.example.quizquest.logic.QuizValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class QuizValidatorTest {

    private val goodOptions = listOf("Mars", "Venus", "Earth", "Jupiter")

    @Test
    fun validQuestion_hasNoError() {
        assertNull(QuizValidator.validateQuestion("Which planet is red?", goodOptions, 0))
    }

    @Test
    fun blankTextOrOption_isRejected() {
        assertNotNull(QuizValidator.validateQuestion("  ", goodOptions, 0))
        assertNotNull(QuizValidator.validateQuestion("Q?", listOf("A", "", "C", "D"), 0))
    }

    @Test
    fun duplicateOptions_areRejected() {
        assertNotNull(QuizValidator.validateQuestion("Q?", listOf("A", "a ", "C", "D"), 0))
    }

    @Test
    fun missingOrInvalidCorrectAnswer_isRejected() {
        assertNotNull(QuizValidator.validateQuestion("Q?", goodOptions, null))
        assertNotNull(QuizValidator.validateQuestion("Q?", goodOptions, 4))
    }

    @Test
    fun title_mustBeNonBlankAndUnique() {
        assertNotNull(QuizValidator.validateTitle(" ", emptyList()))
        assertNotNull(QuizValidator.validateTitle("kotlin basics", listOf("Kotlin Basics")))
        assertNull(QuizValidator.validateTitle("Space Facts", listOf("Kotlin Basics")))
    }

    @Test
    fun newCategoryId_isRouteSafeAndUnique() {
        assertEquals("space-facts", QuizValidator.newCategoryId("Space Facts!", emptyList()))
        assertEquals("space-facts-2", QuizValidator.newCategoryId("Space Facts", listOf("space-facts")))
        assertEquals("quiz", QuizValidator.newCategoryId("???", emptyList()))
    }
}
