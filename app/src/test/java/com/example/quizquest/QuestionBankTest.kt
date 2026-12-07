// JUnit tests that check the question data is valid (Unit VI: unit testing).
package com.example.quizquest

import com.example.quizquest.data.QuestionBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankTest {

    @Test
    fun everyQuestion_hasFourOptionsAndValidAnswer() {
        QuestionBank.categories.flatMap { it.questions }.forEach { q ->
            assertEquals("Options for: ${q.text}", 4, q.options.size)
            assertTrue("Answer index for: ${q.text}", q.correctIndex in q.options.indices)
        }
    }

    @Test
    fun categoryIds_areUnique() {
        val ids = QuestionBank.categories.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun findCategory_returnsMatchOrNull() {
        assertNotNull(QuestionBank.findCategory("kotlin"))
        assertNull(QuestionBank.findCategory("does-not-exist"))
    }
}
