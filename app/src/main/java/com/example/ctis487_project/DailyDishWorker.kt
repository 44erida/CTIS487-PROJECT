package com.example.ctis487_project.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.ctis487_project.DB.AppDatabase
import com.example.ctis487_project.HomePage
import com.example.ctis487_project.R

class DailyDishWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {

    override fun doWork(): Result {
        val meal = AppDatabase.getInstance(applicationContext)
            .mealDao().getDishOfTheDay() ?: return Result.success()

        val hasPermission = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    applicationContext, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return Result.success()

        val channelId = "daily_dish"
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(channelId, "Dish of the day", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val tapIntent = PendingIntent.getActivity(
            applicationContext, 0,
            Intent(applicationContext, HomePage::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Today's safe dish: ${meal.name}")
            .setContentText(meal.swapTip)
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(1, notification)
        return Result.success()
    }
}