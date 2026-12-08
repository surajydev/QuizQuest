// Holds the built-in quizzes plus quizzes created in the admin panel, and saves the custom ones to a JSON file.
// mutableStateListOf lets Compose screens update automatically when a quiz is added or deleted (Unit IV: state).
package com.example.quizquest.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.example.quizquest.logic.QuizValidator
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

object QuizRepository {

    private const val TAG = "QuizRepository"
    private const val FILE_NAME = "custom_quizzes.json"

    private val custom = mutableStateListOf<Category>()
    private var file: File? = null

    // Built-in quizzes first, then the admin's quizzes.
    val categories: List<Category> get() = QuestionBank.categories + custom

    // Only quizzes that have questions can be played.
    val playableCategories: List<Category> get() = categories.filter { it.questions.isNotEmpty() }

    fun findCategory(id: String): Category? = categories.find { it.id == id }

    fun isCustom(id: String): Boolean = custom.any { it.id == id }

    fun totalQuestions(): Int = categories.sumOf { it.questions.size }

    // Called once from MainActivity.onCreate; later calls do nothing.
    fun init(context: Context) {
        if (file != null) return
        val f = File(context.filesDir, FILE_NAME)
        file = f
        if (!f.exists()) return
        try {
            custom.addAll(fromJson(f.readText()))
            Log.d(TAG, "Loaded ${custom.size} custom quizzes")
        } catch (e: IOException) {
            Log.e(TAG, "Could not read $FILE_NAME", e)
        } catch (e: JSONException) {
            Log.e(TAG, "$FILE_NAME is not valid JSON", e)
        }
    }

    fun addCategory(title: String, emoji: String): Category {
        val id = QuizValidator.newCategoryId(title, categories.map { it.id })
        val category = Category(id, title.trim(), emoji, emptyList())
        custom.add(category)
        save()
        return category
    }

    fun deleteCategory(id: String) {
        custom.removeAll { it.id == id }
        save()
    }

    fun addQuestion(categoryId: String, question: Question) =
        update(categoryId) { it.copy(questions = it.questions + question) }

    fun deleteQuestion(categoryId: String, index: Int) =
        update(categoryId) { c -> c.copy(questions = c.questions.filterIndexed { i, _ -> i != index }) }

    // Data classes are immutable, so a changed quiz is replaced with a copy (Unit II: copy()).
    private fun update(categoryId: String, change: (Category) -> Category) {
        val i = custom.indexOfFirst { it.id == categoryId }
        if (i < 0) return
        custom[i] = change(custom[i])
        save()
    }

    private fun save() {
        val f = file ?: return
        try {
            f.writeText(toJson(custom))
        } catch (e: IOException) {
            Log.e(TAG, "Could not save $FILE_NAME", e)
        }
    }

    private fun toJson(list: List<Category>): String {
        val array = JSONArray()
        list.forEach { c ->
            val questions = JSONArray()
            c.questions.forEach { q ->
                questions.put(
                    JSONObject()
                        .put("text", q.text)
                        .put("options", JSONArray(q.options))
                        .put("correctIndex", q.correctIndex)
                )
            }
            array.put(
                JSONObject().put("id", c.id).put("title", c.title).put("emoji", c.emoji).put("questions", questions)
            )
        }
        return array.toString(2)
    }

    private fun fromJson(json: String): List<Category> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val qs = o.getJSONArray("questions")
            Category(
                id = o.getString("id"),
                title = o.getString("title"),
                emoji = o.optString("emoji", "📝"),
                questions = (0 until qs.length()).map { j ->
                    val q = qs.getJSONObject(j)
                    val opts = q.getJSONArray("options")
                    Question(
                        text = q.getString("text"),
                        options = (0 until opts.length()).map { k -> opts.getString(k) },
                        correctIndex = q.getInt("correctIndex")
                    )
                }
            )
        }
    }
}
