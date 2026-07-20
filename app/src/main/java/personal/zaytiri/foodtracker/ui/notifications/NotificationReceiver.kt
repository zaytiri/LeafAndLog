package personal.zaytiri.foodtracker.ui.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import personal.zaytiri.foodtracker.MainActivity
import personal.zaytiri.foodtracker.PageType
import personal.zaytiri.foodtracker.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "meal_reminders"

        val channel = NotificationChannel(
            channelId, "Meal Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminds you to log your meals"
        }
        notificationManager.createNotificationChannel(channel)


        val mainIntent = Intent(context, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            context, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val addMealIntent = Intent(context, MainActivity::class.java).apply {
            action = "ADD_MEAL"
            putExtra("NAVIGATE_TO", PageType.ADD_MEAL_PAGE.label)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val addMealPendingIntent = PendingIntent.getActivity(
            context,
            1,
            addMealIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val categoryName = intent.getStringExtra("categoryName") ?: ""

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.notification)
            .setContentTitle(categoryName)
            .setContentText("Tap below to quickly log your meal for today.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .addAction(R.drawable.add, "Add Meal", addMealPendingIntent)
            .build()

        notificationManager.notify(1001, notification)
    }
}