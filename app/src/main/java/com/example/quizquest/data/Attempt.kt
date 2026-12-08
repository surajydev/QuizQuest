// One finished quiz, saved so the admin can review results later.
package com.example.quizquest.data

data class Attempt(
    val quizTitle: String,
    val score: Int,
    val total: Int,
    val timestamp: Long // milliseconds since 1970, from System.currentTimeMillis()
)
