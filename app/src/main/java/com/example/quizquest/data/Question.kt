// Data model for the quiz (Unit II: OOP and data classes).
// A data class auto-generates equals(), hashCode(), toString() and copy().
package com.example.quizquest.data

data class Question(val text: String, val options: List<String>, val correctIndex: Int)

data class Category(val id: String, val title: String, val emoji: String, val questions: List<Question>)
