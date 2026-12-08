// Stores every finished quiz in results.json so the admin panel can show results across app restarts.
package com.example.quizquest.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

object ResultsRepository {

    private const val TAG = "ResultsRepository"
    private const val FILE_NAME = "results.json"

    private val _attempts = mutableStateListOf<Attempt>()
    val attempts: List<Attempt> get() = _attempts

    private var file: File? = null

    // Called once from MainActivity.onCreate; later calls do nothing.
    fun init(context: Context) {
        if (file != null) return
        val f = File(context.filesDir, FILE_NAME)
        file = f
        if (!f.exists()) return
        try {
            val array = JSONArray(f.readText())
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                _attempts.add(Attempt(o.getString("quiz"), o.getInt("score"), o.getInt("total"), o.getLong("time")))
            }
            Log.d(TAG, "Loaded ${_attempts.size} results")
        } catch (e: IOException) {
            Log.e(TAG, "Could not read $FILE_NAME", e)
        } catch (e: JSONException) {
            Log.e(TAG, "$FILE_NAME is not valid JSON", e)
        }
    }

    fun record(quizTitle: String, score: Int, total: Int) {
        _attempts.add(Attempt(quizTitle, score, total, System.currentTimeMillis()))
        save()
        Log.d(TAG, "Saved result: $quizTitle $score/$total")
    }

    fun clear() {
        _attempts.clear()
        save()
    }

    private fun save() {
        val f = file ?: return
        val array = JSONArray()
        _attempts.forEach { a ->
            array.put(JSONObject().put("quiz", a.quizTitle).put("score", a.score).put("total", a.total).put("time", a.timestamp))
        }
        try {
            f.writeText(array.toString())
        } catch (e: IOException) {
            Log.e(TAG, "Could not save $FILE_NAME", e)
        }
    }
}
