package ir.daniel.modiriatmali

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import java.text.NumberFormat
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import java.security.MessageDigest

internal fun currentLauncherNotificationIcon(context: Context): Int {
    val packageManager = context.packageManager

    fun isAliasEnabled(aliasName: String): Boolean {
        val component = android.content.ComponentName(context, "${context.packageName}.$aliasName")
        return try {
            when (packageManager.getComponentEnabledSetting(component)) {
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> false
                else -> packageManager.getActivityInfo(component, 0).enabled
            }
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            false
        }
    }

    return when {
        isAliasEnabled("CoinIcon") -> R.drawable.ic_launcher_bitcoin
        isAliasEnabled("WalletIcon") -> R.drawable.ic_launcher_coin
        else -> R.mipmap.ic_launcher
    }
}

internal fun normalizeSmsFingerprintBody(messageBody: String): String =
    BankSmsParser.normalizeDigits(messageBody)
        .replace(Regex("\\s+"), " ")
        .trim()

class BankSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val messages =
            Telephony.Sms.Intents.getMessagesFromIntent(intent)
                ?: return

        if (messages.isEmpty()) return

        val sender = messages.firstOrNull()
            ?.originatingAddress
            ?: return

        val messageBody = messages.joinToString("") {
            it.messageBody.orEmpty()
        }

        val preferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        if (!preferences.getBoolean("sms_detection_enabled", true)) return

        val db = FinanceDb(context)
        val rules = db.getSmsBankRules()

val parsed = BankSmsParser.parse(
    sender = sender,
    message = messageBody,
    rules = rules
) ?: return

        val receivedAt = messages.maxOfOrNull { it.timestampMillis }
            ?.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        val normalizedSender = BankSmsParser.normalizeDigits(sender).trim()
        val normalizedBody = normalizeSmsFingerprintBody(messageBody)
        val fingerprintSource = "$normalizedSender|$normalizedBody|$receivedAt"
        val fingerprint = MessageDigest.getInstance("SHA-256")
            .digest(fingerprintSource.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        val transactionAt = parsed.transactionAtMillis ?: receivedAt
        val transactionDateText = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR"))
            .format(Date(transactionAt))
        val smsId = db.addPendingSms(
            bankName = parsed.bankName,
            type = parsed.type,
            amount = parsed.amountToman,
            receivedAt = transactionAt,
            fingerprint = fingerprint
        )

        if (smsId <= 0L) return
db.addNotification(
    title = "تراکنش بانکی جدید",
    message = "${parsed.bankName} - ${parsed.type} - " +
        "${NumberFormat.getInstance(Locale("fa", "IR")).format(parsed.amountToman)} تومان - $transactionDateText",
    targetPage = "پیامک:$smsId",
    showSystemNotification = false
)
        showNotification(
            context = context,
            bankName = parsed.bankName,
            type = parsed.type,
            amount = parsed.amountToman,
            transactionDateText = transactionDateText,
            smsId = smsId
        )
        TransactionReminderScheduler.scheduleForPendingSms(
            context = context,
            smsId = smsId,
            bank = parsed.bankName,
            type = parsed.type,
            amount = parsed.amountToman,
            dateText = transactionDateText
        )
    }

    private fun showNotification(
        context: Context,
        bankName: String,
        type: String,
        amount: Long,
        transactionDateText: String,
        smsId: Long
    ) {
        val channelId = "bank_transactions"

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "پیامک‌های بانکی",
                NotificationManager.IMPORTANCE_HIGH
            )

            channel.description =
                "اعلان تراکنش‌های بانکی دریافت‌شده"

            manager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
    Intent.FLAG_ACTIVITY_CLEAR_TOP or
    Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra("open_pending_sms_id", smsId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            smsId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val formattedAmount =
            NumberFormat.getInstance(
                Locale("fa", "IR")
            ).format(amount)

        val notification = Notification.Builder(
            context,
            channelId
        )
            .setSmallIcon(currentLauncherNotificationIcon(context))
            .setContentTitle("تراکنش بانکی جدید")
            .setContentText(
                "$bankName - $type - $formattedAmount تومان - $transactionDateText"
            )
            .setStyle(
                Notification.BigTextStyle().bigText(
                    "بانک: $bankName\n" +
                        "نوع تراکنش: $type\n" +
                        "مبلغ: $formattedAmount تومان\n" +
                        "تاریخ و ساعت تراکنش: $transactionDateText\n" +
                        "برای ثبت دسته‌بندی وارد برنامه شوید."
                )
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(Notification.PRIORITY_HIGH)
            .build()

        try {
            manager.notify(smsId.toInt(), notification)
        } catch (_: SecurityException) {
            // اگر مجوز اعلان داده نشده باشد،
            // تراکنش در دیتابیس باقی می‌ماند.
        }
    }
}
