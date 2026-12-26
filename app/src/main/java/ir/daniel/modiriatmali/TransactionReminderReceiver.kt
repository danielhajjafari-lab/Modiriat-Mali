package ir.daniel.modiriatmali

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

object TransactionReminderScheduler {
    fun scheduleForPendingSms(
        context: Context,
        smsId: Long,
        bank: String,
        type: String,
        amount: Long,
        dateText: String
    ) {
        cancelForPendingSms(context, smsId)
    }

    fun cancelForPendingSms(context: Context, smsId: Long) {
        if (smsId <= 0L) return
        val app = context.applicationContext
        val alarm = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val notifications = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        repeat(100) { index ->
            val number = index + 1
            val intent = Intent(app, TransactionReminderReceiver::class.java).apply {
                action = "ir.daniel.modiriatmali.PENDING_SMS_REMINDER"
            }
            val pending = PendingIntent.getBroadcast(
                app,
                requestCode(smsId, number),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
            notifications.cancel(notificationId(smsId, number))
        }
        notifications.cancel(smsId.toInt())
    }

    private fun requestCode(smsId: Long, number: Int): Int =
        ((smsId * 101L + number) and 0x7fffffffL).toInt()

    private fun notificationId(smsId: Long, number: Int): Int =
        2_000_000_000 + ((smsId * 101L + number) % 100_000_000L).toInt()
}

class TransactionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val smsId = intent.getLongExtra("sms_id", -1L)
        if (smsId > 0L) {
            TransactionReminderScheduler.cancelForPendingSms(context, smsId)
        }
    }
}
