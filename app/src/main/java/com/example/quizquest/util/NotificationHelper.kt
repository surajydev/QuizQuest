// Creates the notification channel and posts the quiz result (Unit VI: permissions, exception handling, Logcat).
package com.example.quizquest.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.quizquest.R

object NotificationHelper {

    const val CHANNEL_ID = "quiz_results"
    private const val NOTIFICATION_ID = 1001
    private const val TAG = "QuizQuest"

    // A channel is required on API 26+; minSdk is 26 so we can always create it.
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        Log.d(TAG, "Notification channel created")
    }

    // MissingPermission is suppressed because the permission is checked right below for API 33+.
    @SuppressLint("MissingPermission")
    fun showResult(context: Context, title: String, score: Int, total: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission not granted; skipping notification")
            return
        }

        // Tapping the notification reopens the app. getLaunchIntentForPackage can return null, so we use ?.let.
        val pendingIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE) }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Quiz complete: $title")
            .setContentText("You scored $score out of $total")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            Log.d(TAG, "Result notification shown: $score/$total")
        } catch (e: SecurityException) {
            Log.e(TAG, "Could not show notification", e)
        }
    }
}
