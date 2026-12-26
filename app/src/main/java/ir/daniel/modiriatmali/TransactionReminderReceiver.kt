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

object TransactionReminderScheduler {
    private const val CHANNEL_ID = "transaction_registration"
    private const val PREFS = "app_settings"

    fun scheduleForPendingSms(context: Context, smsId: Long, bank: String, type: String, amount: Long, dateText: String) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("transaction_alert_enabled", true)) return
        val count = prefs.getInt("transaction_alert_count", 1).coerceIn(1, 100)
        val interval = prefs.getInt("transaction_alert_interval_minutes", 15).coerceIn(1, 10080)
        val manager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        repeat(count) { index ->
            val number = index + 1
            val id = notificationId(smsId, number)
            val intent = Intent(app, TransactionReminderReceiver::class.java).apply {
                action = "ir.daniel.modiriatmali.PENDING_SMS_REMINDER"
                putExtra("sms_id", smsId)
                putExtra("notification_id", id)
                putExtra("notification_title", "یادآوری ثبت تراکنش بانکی")
                putExtra("notification_message", "$bank - $type - ${java.text.NumberFormat.getInstance(java.util.Locale("fa", "IR")).format(amount)} تومان\\nتاریخ تراکنش: $dateText\\nهنوز این تراکنش را ثبت نکرده‌ای.")
            }
            val pending = PendingIntent.getBroadcast(app, requestCode(smsId, number), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val at = System.currentTimeMillis() + interval.toLong() * 60_000L * number
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    fun cancelForPendingSms(context: Context, smsId: Long) {
        val app = context.applicationContext
        val alarm = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        repeat(100) { index ->
            val number = index + 1
            val intent = Intent(app, TransactionReminderReceiver::class.java).apply {
                action = "ir.daniel.modiriatmali.PENDING_SMS_REMINDER"
            }
            val pending = PendingIntent.getBroadcast(app, requestCode(smsId, number), intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
            manager.cancel(notificationId(smsId, number))
        }
    }

    private fun requestCode(smsId: Long, number: Int) = ((smsId * 101L + number) and 0x7fffffffL).toInt()
    private fun notificationId(smsId: Long, number: Int) = 2_000_000_000 + ((smsId * 101L + number) % 100_000_000L).toInt()

    internal fun show(context: Context, id: Int, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "یادآوری ثبت تراکنش", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "یادآوری تراکنش‌های بانکی ثبت‌نشده"
                enableVibration(true)
            })
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(context, id, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(currentLauncherNotificationIcon(context))
            .setContentTitle(title).setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(openPending).setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_SOUND or Notification.DEFAULT_VIBRATE).build()
        try { manager.notify(id, notification) } catch (_: SecurityException) { }
    }
}
class TransactionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("transaction_alert_enabled", true)) return
        val smsId = intent.getLongExtra("sms_id", -1L)
        if (smsId <= 0L) return
        val db = FinanceDb(context)
        val stillPending = db.getPendingSms().any { it.id == smsId }
        if (!stillPending) {
            TransactionReminderScheduler.cancelForPendingSms(context, smsId)
            return
        }
        val id = intent.getIntExtra("notification_id", 0)
        if (id == 0) return
        val title = intent.getStringExtra("notification_title") ?: "یادآوری ثبت تراکنش بانکی"
        val message = intent.getStringExtra("notification_message") ?: return
        TransactionReminderScheduler.show(context, id, title, message)
    }
}
