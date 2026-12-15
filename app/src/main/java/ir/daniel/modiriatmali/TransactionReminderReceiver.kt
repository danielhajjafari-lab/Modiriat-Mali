package ir.daniel.modiriatmali

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object TransactionReminderScheduler {
    private const val CHANNEL_ID = "transaction_registration"
    private const val PREFS = "app_settings"

    fun notifyForRegisteredTransaction(
        context: Context,
        title: String,
        message: String,
        transactionId: Long
    ) {
        val app = context.applicationContext
        val preferences = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!preferences.getBoolean("transaction_alert_enabled", true)) return

        val count = preferences.getInt("transaction_alert_count", 1).coerceIn(1, 50)
        val intervalMinutes = preferences.getInt("transaction_alert_interval_minutes", 15).coerceIn(1, 1440)
        val notificationBaseId = 1_000_000_000 + (transactionId % 900_000_000L).toInt()

        show(app, notificationBaseId, title, message)

        if (count <= 1) return
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        repeat(count - 1) { index ->
            val repeatNumber = index + 1
            val intent = Intent(app, TransactionReminderReceiver::class.java).apply {
                action = "ir.daniel.modiriatmali.TRANSACTION_REMINDER"
                putExtra("notification_id", notificationBaseId + repeatNumber)
                putExtra("notification_title", title)
                putExtra("notification_message", message)
            }
            val requestCode = ((transactionId * 53L + repeatNumber) and 0x7fffffffL).toInt()
            val pending = PendingIntent.getBroadcast(
                app,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAt = System.currentTimeMillis() + intervalMinutes.toLong() * 60_000L * repeatNumber
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    internal fun show(context: Context, id: Int, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "هشدار ثبت تراکنش",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "اعلان‌های ثبت درآمد و هزینه"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_SOUND or Notification.DEFAULT_VIBRATE)
            .build()
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // The transaction remains saved when notification permission is denied.
        }
    }
}

class TransactionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val preferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        if (!preferences.getBoolean("transaction_alert_enabled", true)) return
        val id = intent.getIntExtra("notification_id", 0)
        if (id == 0) return
        val title = intent.getStringExtra("notification_title") ?: "تراکنش ثبت شد"
        val message = intent.getStringExtra("notification_message") ?: return
        TransactionReminderScheduler.show(context, id, title, message)
    }
}
