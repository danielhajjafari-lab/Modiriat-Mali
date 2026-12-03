package ir.daniel.modiriatmali
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Intent
import kotlinx.coroutines.launch
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.delay
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.pdf.PdfDocument
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
private val LocalCurrency = compositionLocalOf { "تومان" }
private val LocalDateFormat = compositionLocalOf { "شمسی" }

private fun formatDisplayDate(
    value: String,
    dateFormat: String
): String {
    return try {
        val parser = SimpleDateFormat(
            "yyyy/MM/dd HH:mm",
            Locale("fa", "IR")
        )
        val date = parser.parse(value) ?: return value

        val locale = if (dateFormat == "شمسی") {
            android.icu.util.ULocale("fa_IR@calendar=persian")
        } else {
            android.icu.util.ULocale("fa_IR@calendar=gregorian")
        }

        val formatter = android.icu.text.SimpleDateFormat(
            "yyyy/MM/dd HH:mm",
            locale
        )
        formatter.format(date)
    } catch (e: Exception) {
        value
    }
}

@Composable
private fun displayDate(value: String): String {
    return formatDisplayDate(value, LocalDateFormat.current)
}

private val Night = Color(0xFF080D18)
private val Panel = Color(0xFF111B2D)
private val Cyan = Color(0xFF27D7F2)
private val Purple = Color(0xFF9B7BFF)
private val Green = Color(0xFF36D399)
private val Red = Color(0xFFFF647C)

data class AppThemePreset(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val secondary: Color
)

/** Shape language shared by cards, fields and controls across all eight presets. */
private fun financeThemeShape(
    theme: AppThemePreset,
    base: Int = 20
): RoundedCornerShape = financeThemeShape(theme.id, base)

private fun financeThemeShape(
    themeId: String,
    base: Int = 20
): RoundedCornerShape {
    val adjustment = when (themeId) {
        "royal" -> -2
        "neon" -> -5
        "light" -> -7
        "glass" -> 7
        "ocean" -> 2
        "purple" -> 9
        "forest" -> -10
        "tech" -> -6
        else -> 0
    }
    return RoundedCornerShape((base + adjustment).coerceAtLeast(6).dp)
}

internal fun financeThemeTextPrimary(theme: AppThemePreset): Color =
    if (theme.id == "light" || theme.id == "ocean") Color(0xFF17252A)
    else Color(0xFFF5F7FF)

internal fun financeThemeTextSecondary(theme: AppThemePreset): Color =
    if (theme.id == "light" || theme.id == "ocean") Color(0xFF52636A)
    else Color(0xFFD0D5E4)

internal fun financeThemeCardText(themeId: String): Color =
    if (themeId == "light" || themeId == "ocean") Color(0xFF26352A)
    else Color.White

internal fun financeThemeOnPrimary(theme: AppThemePreset): Color =
    if (theme.id == "light" || theme.id == "ocean") Color.White
    else Color(0xFF080D18)

internal fun financeThemeOnSecondary(theme: AppThemePreset): Color =
    if (theme.id == "tech") Color.White
    else Color(0xFF080D18)

internal fun financeThemeIncomeColor(theme: AppThemePreset): Color =
    if (theme.id == "light" || theme.id == "ocean") Color(0xFF147A4A)
    else Color(0xFF62E6A5)

internal fun financeThemeExpenseColor(theme: AppThemePreset): Color =
    if (theme.id == "light" || theme.id == "ocean") Color(0xFFC62828)
    else Color(0xFFFF7777)

internal val appThemePresets = listOf(
    AppThemePreset(
        "royal", "لوکس و حرفه‌ای", "مشکی و طلایی لوکس",
        "👑",
        Color(0xFF090806), Color(0xFF21190F),
        Color(0xFFFFC52E), Color(0xFFFFA000)
    ),

    AppThemePreset(
        "neon", "تیره و مدرن", "سرمه‌ای و فیروزه‌ای",
        "💠",
        Color(0xFF070B18), Color(0xFF111B32),
        Color(0xFF20E5D0), Color(0xFF368BFF)
    ),

    AppThemePreset(
        "light", "ساده و مینیمال", "سفید و سبز ملایم",
        "🌿",
        Color(0xFFF4F7F5), Color(0xFFFFFFFF),
        Color(0xFF147A53), Color(0xFF68CFA5)
    ),

    AppThemePreset(
        "glass", "شیشه‌ای و جذاب", "بنفش و آبی شیشه‌ای",
        "💎",
        Color(0xFF11102B), Color(0xFF211D48),
        Color(0xFF9D65FF), Color(0xFF32B9FF)
    ),

    AppThemePreset(
        "ocean", "مدرن و مرتب", "سفید و سبز فیروزه‌ای",
        "🌊",
        Color(0xFFF0F7F7), Color(0xFFFFFFFF),
        Color(0xFF0A7867), Color(0xFF278BDB)
    ),

    AppThemePreset(
        "purple", "رنگی و دوستانه", "بنفش و رنگ‌های شاد",
        "🦋",
        Color(0xFF17102D), Color(0xFF292047),
        Color(0xFFB16BFF), Color(0xFFFF65C3)
    ),

    AppThemePreset(
        "forest", "متفاوت و جسور", "مشکی و زرد طلایی",
        "🪙",
        Color(0xFF080808), Color(0xFF191919),
        Color(0xFFFFD21F), Color(0xFFFFA900)
    ),

    AppThemePreset(
        "tech", "دیجیتال و تکنولوژیک", "آبی نئونی و بنفش",
        "🚀",
        Color(0xFF030817), Color(0xFF0C1530),
        Color(0xFF00D9FF), Color(0xFF963BFF)
    )
)




data class MoneyTransaction(
    val id: Long,
    val type: String,
    val amount: Long,
    val category: String,
    val note: String,
    val date: String
)

data class BudgetAlert(
    val id: Long,
    val percentage: Int,
    val enabled: Boolean,
    val alertType: String,
    val soundUri: String,
    val durationSeconds: Int,
    val vibration: Boolean
)

data class SavingsGoal(
    val id: Long,
    val title: String,
    val target: Long,
    val saved: Long
)
data class DebtItem(
    val id: Long,
    val person: String,
    val type: String,
    val amount: Long,
    val paid: Long,
    val note: String,
    val date: String
) {
    val remaining: Long
        get() = (amount - paid).coerceAtLeast(0L)
}
data class BankItem(
    val id: Long,
    val name: String,
    val accountNumber: String,
    val balance: Long
)
data class PendingBankSms(
    val id: Long,
    val bankName: String,
    val type: String,
    val amount: Long,
    val receivedAt: Long
)
data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val targetPage: String,
    val createdAt: Long,
    val isRead: Boolean
)
data class TransactionAuditLog(
    val id: Long,
    val action: String,
    val transactionType: String,
    val oldAmount: Long?,
    val newAmount: Long?,
    val oldCategory: String,
    val newCategory: String,
    val oldNote: String,
    val newNote: String,
    val transactionDate: String,
    val changedAt: Long
)
data class SmsBankRule(
    val id: Long,
    val bankName: String,
    val senderKeyword: String,
    val incomeKeywords: String,
    val expenseKeywords: String,
    val amountStart: String,
    val amountEnd: String,
    val unit: String,
    val balanceKeyword: String,
    val enabled: Boolean,
    val isDefault: Boolean
)
private fun createPendingBankSmsTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS pending_bank_sms (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            bank_name TEXT NOT NULL,
            type TEXT NOT NULL,
            amount INTEGER NOT NULL,
            received_at INTEGER NOT NULL,
            fingerprint TEXT NOT NULL DEFAULT ''
        )
        """.trimIndent()
    )
}
private fun createNotificationsTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS app_notifications (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            message TEXT NOT NULL,
            target_page TEXT NOT NULL DEFAULT 'خانه',
            created_at INTEGER NOT NULL,
            is_read INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )
}
private fun createTransactionAuditTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS transaction_audit (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            action TEXT NOT NULL,
            transaction_type TEXT NOT NULL,
            old_amount INTEGER,
            new_amount INTEGER,
            old_category TEXT NOT NULL DEFAULT '',
            new_category TEXT NOT NULL DEFAULT '',
            old_note TEXT NOT NULL DEFAULT '',
            new_note TEXT NOT NULL DEFAULT '',
            transaction_date TEXT NOT NULL,
            changed_at INTEGER NOT NULL
        )
        """.trimIndent()
    )
}
class FinanceDb(context: Context) :
    SQLiteOpenHelper(context, "finance.db", null, 13) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, amount INTEGER NOT NULL, " +
                "category TEXT NOT NULL, note TEXT NOT NULL, date TEXT NOT NULL)"
        )
        createCategoriesTable(db)
        createBudgetTables(db)
        createSavingsTable(db)
        createDebtsTable(db)
        createBanksTable(db)
        createPendingBankSmsTable(db)
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_pending_sms_fingerprint ON pending_bank_sms(fingerprint) WHERE fingerprint != ''")
        createSmsBankRulesTable(db)
        createNotificationsTable(db)
        createTransactionAuditTable(db)
    }

 override fun onUpgrade(
    db: SQLiteDatabase,
    oldVersion: Int,
    newVersion: Int
) {
    if (oldVersion < 2) {
        createCategoriesTable(db)
    }

    if (oldVersion < 3) {
        createBudgetTables(db)
    }

    if (oldVersion < 4) {
        db.execSQL(
            "INSERT INTO budget_alerts (percentage) " +
            "SELECT 50 WHERE NOT EXISTS " +
            "(SELECT 1 FROM budget_alerts WHERE percentage = 50)"
        )

        db.execSQL(
            "INSERT INTO budget_alerts (percentage) " +
            "SELECT 75 WHERE NOT EXISTS " +
            "(SELECT 1 FROM budget_alerts WHERE percentage = 75)"
        )
    }

    if (oldVersion < 5) {
        createSavingsTable(db)
    }
    if (oldVersion < 6) {
    createDebtsTable(db)
    }
    if (oldVersion < 7) {
    createBanksTable(db)
}

if (oldVersion < 8) {
    createPendingBankSmsTable(db)
}
if (oldVersion < 9) {
    createSmsBankRulesTable(db)
}
if (oldVersion < 10) {
    db.execSQL("ALTER TABLE sms_bank_rules RENAME TO sms_bank_rules_old")

    db.execSQL(
        """
        CREATE TABLE sms_bank_rules (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            bank_name TEXT NOT NULL,
            sender_keyword TEXT NOT NULL DEFAULT '',
            income_keywords TEXT NOT NULL DEFAULT '',
            expense_keywords TEXT NOT NULL DEFAULT '',
            amount_start TEXT NOT NULL DEFAULT '',
            amount_end TEXT NOT NULL DEFAULT '',
            unit TEXT NOT NULL DEFAULT 'ریال',
            balance_keyword TEXT NOT NULL DEFAULT '',
            enabled INTEGER NOT NULL DEFAULT 1,
            is_default INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )

    db.execSQL(
        """
        INSERT INTO sms_bank_rules (
            id, bank_name, sender_keyword, income_keywords,
            expense_keywords, amount_start, amount_end, unit,
            balance_keyword, enabled, is_default
        )
        SELECT id, bank_name, sender_keyword, income_keywords,
               expense_keywords, amount_start, amount_end, unit,
               balance_keyword, enabled, is_default
        FROM sms_bank_rules_old
        """.trimIndent()
    )

    db.execSQL("DROP TABLE sms_bank_rules_old")
}
if (oldVersion < 11) {
    createNotificationsTable(db)
}
if (oldVersion < 12) {
    createTransactionAuditTable(db)
}
if (oldVersion < 13) {
    db.execSQL("ALTER TABLE pending_bank_sms ADD COLUMN fingerprint TEXT NOT NULL DEFAULT ''")
    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_pending_sms_fingerprint ON pending_bank_sms(fingerprint) WHERE fingerprint != ''")
}
 }
 private fun createSmsBankRulesTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS sms_bank_rules (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            bank_name TEXT NOT NULL,
            sender_keyword TEXT NOT NULL DEFAULT '',
            income_keywords TEXT NOT NULL DEFAULT '',
            expense_keywords TEXT NOT NULL DEFAULT '',
            amount_start TEXT NOT NULL DEFAULT '',
            amount_end TEXT NOT NULL DEFAULT '',
            unit TEXT NOT NULL DEFAULT 'ریال',
            balance_keyword TEXT NOT NULL DEFAULT '',
            enabled INTEGER NOT NULL DEFAULT 1,
            is_default INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )

    val defaults = listOf(
        "ملی",
        "مهر ایران",
        "بلو"
    )

    defaults.forEach { bank ->
        val values = ContentValues().apply {
            put("bank_name", bank)
            put("enabled", 1)
            put("is_default", 1)
            put("unit", "ریال")
        }

        db.insertWithOnConflict(
            "sms_bank_rules",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }
 }
    
private fun createBudgetTables(db: SQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS budget_settings (" +
            "id INTEGER PRIMARY KEY CHECK(id = 1), " +
            "daily_limit INTEGER NOT NULL DEFAULT 0)"
    )

    db.execSQL(
        "INSERT OR IGNORE INTO budget_settings (id, daily_limit) VALUES (1, 0)"
    )

    db.execSQL(
        "CREATE TABLE IF NOT EXISTS budget_alerts (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "percentage INTEGER NOT NULL, " +
            "enabled INTEGER NOT NULL DEFAULT 1, " +
            "alert_type TEXT NOT NULL DEFAULT 'صدا', " +
            "sound_uri TEXT NOT NULL DEFAULT '', " +
            "duration_seconds INTEGER NOT NULL DEFAULT 5, " +
            "vibration INTEGER NOT NULL DEFAULT 1, " +
            "last_triggered_date TEXT NOT NULL DEFAULT '')"
    )
db.execSQL(
    "INSERT OR IGNORE INTO budget_alerts (percentage) VALUES (50)"
)

db.execSQL(
    "INSERT OR IGNORE INTO budget_alerts (percentage) VALUES (75)"
)
    db.execSQL(
        "INSERT OR IGNORE INTO budget_alerts (percentage) VALUES (85)"
    )

    db.execSQL(
        "INSERT OR IGNORE INTO budget_alerts (percentage) VALUES (100)"
    )
}
private fun createDebtsTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS debts (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            person TEXT NOT NULL,
            type TEXT NOT NULL,
            amount INTEGER NOT NULL,
            paid INTEGER NOT NULL DEFAULT 0,
            note TEXT NOT NULL DEFAULT '',
            date TEXT NOT NULL
        )
        """.trimIndent()
    )
}
private fun createBanksTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS banks (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            account_number TEXT NOT NULL DEFAULT '',
            balance INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )
}
    private fun createCategoriesTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "UNIQUE(type, name))"
        )

        val incomeCategories = listOf(
            "حقوق", "پاداش", "فروش", "هدیه", "سود سرمایه‌گذاری", "سایر"
        )

        val expenseCategories = listOf(
            "خوراک", "حمل‌ونقل", "خرید", "قبض و خدمات",
            "درمان", "پوشاک", "تفریح", "آموزش",
            "اجاره و مسکن", "قسط و بدهی", "سایر"
        )

        incomeCategories.forEach {
            insertCategory(db, "درآمد", it)
        }

        expenseCategories.forEach {
            insertCategory(db, "هزینه", it)
        }
    }

    private fun insertCategory(
        db: SQLiteDatabase,
        type: String,
        name: String
    ) {
        val values = ContentValues().apply {
            put("type", type)
            put("name", name)
        }

        db.insertWithOnConflict(
            "categories",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }
        fun getBudgetAlerts(): List<BudgetAlert> {
        val result = mutableListOf<BudgetAlert>()

        readableDatabase.rawQuery(
            "SELECT id, percentage, enabled, alert_type, sound_uri, duration_seconds, vibration FROM budget_alerts ORDER BY percentage ASC, id ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BudgetAlert(
                        id = cursor.getLong(0),
                        percentage = cursor.getInt(1),
                        enabled = cursor.getInt(2) == 1,
                        alertType = cursor.getString(3),
                        soundUri = cursor.getString(4),
                        durationSeconds = cursor.getInt(5),
                        vibration = cursor.getInt(6) == 1
                    )
                )
            }
        }
        return result
    }
fun addBudgetAlert(
    percentage: Int,
    alertType: String = "صدا",
    durationSeconds: Int = 5,
    vibration: Boolean = true,
    soundUri: String = ""
): Boolean {
    if (percentage !in 1..100) return false

    val values = ContentValues().apply {
        put("percentage", percentage)
        put("enabled", 1)
        put("alert_type", alertType)
        put("sound_uri", soundUri)
        put("duration_seconds", durationSeconds.coerceAtLeast(1))
        put("vibration", if (vibration) 1 else 0)
    }

    return writableDatabase.insert(
        "budget_alerts",
        null,
        values
    ) != -1L
}
    

    fun updateBudgetAlert(alert: BudgetAlert): Boolean {
        if (alert.percentage !in 1..100) return false

        val values = ContentValues().apply {
            put("percentage", alert.percentage)
            put("enabled", if (alert.enabled) 1 else 0)
            put("alert_type", alert.alertType)
            put("sound_uri", alert.soundUri)
            put("duration_seconds", alert.durationSeconds.coerceAtLeast(1))
            put("vibration", if (alert.vibration) 1 else 0)
        }

        return writableDatabase.update(
            "budget_alerts", values, "id = ?",
            arrayOf(alert.id.toString())
        ) > 0
    }

    fun deleteBudgetAlert(id: Long): Boolean {
        return writableDatabase.delete(
            "budget_alerts", "id = ?",
            arrayOf(id.toString())
        ) > 0
    }

    fun setBudgetAlertEnabled(id: Long, enabled: Boolean): Boolean {
        val values = ContentValues().apply {
            put("enabled", if (enabled) 1 else 0)
        }

        return writableDatabase.update(
            "budget_alerts", values, "id = ?",
            arrayOf(id.toString())
        ) > 0
    }
    fun markBudgetAlertTriggered(id: Long, date: String): Boolean {
    val values = ContentValues().apply {
        put("last_triggered_date", date)
    }

    return writableDatabase.update(
        "budget_alerts",
        values,
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}

fun getBudgetAlertsNotTriggeredToday(date: String): List<BudgetAlert> {
    val result = mutableListOf<BudgetAlert>()

    readableDatabase.rawQuery(
        """
        SELECT id, percentage, enabled, alert_type,
               sound_uri, duration_seconds, vibration
        FROM budget_alerts
        WHERE enabled = 1 AND last_triggered_date != ?
        ORDER BY percentage ASC
        """.trimIndent(),
        arrayOf(date)
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                BudgetAlert(
                    id = cursor.getLong(0),
                    percentage = cursor.getInt(1),
                    enabled = cursor.getInt(2) == 1,
                    alertType = cursor.getString(3),
                    soundUri = cursor.getString(4),
                    durationSeconds = cursor.getInt(5),
                    vibration = cursor.getInt(6) == 1
                )
            )
        }
    }

    return result
}
fun getBudgetAlertsForPercentage(
    currentPercentage: Int,
    today: String
): List<BudgetAlert> {
    val result = mutableListOf<BudgetAlert>()

    readableDatabase.rawQuery(
        """
        SELECT id, percentage, enabled, alert_type,
               sound_uri, duration_seconds, vibration
        FROM budget_alerts
        WHERE enabled = 1
          AND percentage <= ?
          AND last_triggered_date != ?
        ORDER BY percentage ASC
        """.trimIndent(),
        arrayOf(currentPercentage.toString(), today)
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                BudgetAlert(
                    id = cursor.getLong(0),
                    percentage = cursor.getInt(1),
                    enabled = cursor.getInt(2) == 1,
                    alertType = cursor.getString(3),
                    soundUri = cursor.getString(4),
                    durationSeconds = cursor.getInt(5),
                    vibration = cursor.getInt(6) == 1
                )
            )
        }
    }

    return result
}
fun getDailyLimit(): Long {
    readableDatabase.rawQuery(
        "SELECT daily_limit FROM budget_settings WHERE id = 1",
        null
    ).use { cursor ->
        if (cursor.moveToFirst()) {
            return cursor.getLong(0)
        }
    }
    return 0L
}

fun setDailyLimit(amount: Long) {
    val values = ContentValues().apply {
        put("daily_limit", amount.coerceAtLeast(0L))
    }

    writableDatabase.update(
        "budget_settings",
        values,
        "id = 1",
        null
    )
}
    fun getCategories(type: String): List<String> {
        val result = mutableListOf<String>()

        readableDatabase.rawQuery(
            "SELECT name FROM categories WHERE type = ? ORDER BY id ASC",
            arrayOf(type)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0))
            }
        }

        return result
    }

    fun addCategory(type: String, name: String): Boolean {
        if (name.isBlank()) return false

        val values = ContentValues().apply {
            put("type", type)
            put("name", name.trim())
        }

        return writableDatabase.insertWithOnConflict(
            "categories",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun renameCategory(
        type: String,
        oldName: String,
        newName: String
    ): Boolean {
        val normalizedName = newName.trim()
        if (normalizedName.isBlank()) return false
        if (normalizedName == oldName) return true

        val database = writableDatabase
        database.beginTransaction()
        try {
            val duplicateCount = database.rawQuery(
                "SELECT COUNT(*) FROM categories WHERE type = ? AND name = ?",
                arrayOf(type, normalizedName)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
            if (duplicateCount > 0) return false

            val values = ContentValues().apply {
                put("name", normalizedName)
            }
            val changed = database.update(
                "categories",
                values,
                "type = ? AND name = ?",
                arrayOf(type, oldName)
            )
            if (changed <= 0) return false

            val transactionValues = ContentValues().apply {
                put("category", normalizedName)
            }
            database.update(
                "transactions",
                transactionValues,
                "type = ? AND category = ?",
                arrayOf(type, oldName)
            )
            database.setTransactionSuccessful()
            return true
        } finally {
            database.endTransaction()
        }
    }

    fun deleteCategory(type: String, name: String): Boolean {
        if (name == "سایر") return false

        return writableDatabase.delete(
            "categories",
            "type = ? AND name = ?",
            arrayOf(type, name)
        ) > 0
    }

    fun add(
        type: String,
        amount: Long,
        category: String,
        note: String
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val transactionDate = SimpleDateFormat(
                "yyyy/MM/dd HH:mm",
                Locale("fa", "IR")
            ).format(Date())

            val values = ContentValues().apply {
                put("type", type)
                put("amount", amount)
                put("category", category)
                put("note", note)
                put("date", transactionDate)
            }

            db.insertOrThrow("transactions", null, values)
            recordTransactionAudit(
                action = "ثبت",
                transactionType = type,
                newAmount = amount,
                newCategory = category,
                newNote = note,
                transactionDate = transactionDate
            )

            val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(amount)
            addNotification(
                title = if (type == "درآمد") "درآمد جدید ثبت شد" else "هزینه جدید ثبت شد",
                message = "$amountText تومان در دسته «$category» ثبت شد.",
                targetPage = "جستجو و تاریخچه"
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun update(item: MoneyTransaction) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val previous = all().firstOrNull { it.id == item.id } ?: return
            val values = ContentValues().apply {
                put("amount", item.amount)
                put("category", item.category)
                put("note", item.note)
            }

            val changed = db.update(
                "transactions",
                values,
                "id = ?",
                arrayOf(item.id.toString())
            )
            if (changed > 0) {
                recordTransactionAudit(
                    action = "ویرایش",
                    transactionType = previous.type,
                    oldAmount = previous.amount,
                    newAmount = item.amount,
                    oldCategory = previous.category,
                    newCategory = item.category,
                    oldNote = previous.note,
                    newNote = item.note,
                    transactionDate = previous.date
                )
                val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(item.amount)
                addNotification(
                    title = "تراکنش ویرایش شد",
                    message = "تراکنش ${previous.type} به مبلغ $amountText تومان به‌روزرسانی شد.",
                    targetPage = "جستجو و تاریخچه"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun delete(id: Long) {
        deleteById(id)
    }

    fun delete(item: MoneyTransaction) {
        deleteById(item.id)
    }

    private fun deleteById(id: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val item = all().firstOrNull { it.id == id } ?: return
            val changed = db.delete(
                "transactions",
                "id = ?",
                arrayOf(id.toString())
            )
            if (changed > 0) {
                recordTransactionAudit(
                    action = "حذف",
                    transactionType = item.type,
                    oldAmount = item.amount,
                    oldCategory = item.category,
                    oldNote = item.note,
                    transactionDate = item.date
                )
                val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(item.amount)
                addNotification(
                    title = "تراکنش حذف شد",
                    message = "تراکنش از دسته «${item.category}» به مبلغ $amountText تومان حذف شد.",
                    targetPage = "جستجو و تاریخچه"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

fun createSavingsTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS savings_goals (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            target INTEGER NOT NULL,
            saved INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )
}

fun getSavingsGoals(): List<SavingsGoal> {
    val result = mutableListOf<SavingsGoal>()

    readableDatabase.rawQuery(
        "SELECT id, title, target, saved FROM savings_goals ORDER BY id DESC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                SavingsGoal(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getLong(2),
                    cursor.getLong(3)
                )
            )
        }
    }

    return result
}

fun addSavingsGoal(title: String, target: Long): Boolean {
    if (title.isBlank() || target <= 0) return false

    val values = ContentValues().apply {
        put("title", title.trim())
        put("target", target)
        put("saved", 0L)
    }

    val inserted = writableDatabase.insert("savings_goals", null, values) != -1L
    if (inserted) {
        val targetText = NumberFormat.getInstance(Locale("fa", "IR")).format(target)
        addNotification(
            title = "هدف پس‌انداز جدید",
            message = "هدف «${title.trim()}» با مبلغ هدف $targetText تومان ساخته شد.",
            targetPage = "پس‌انداز"
        )
    }
    return inserted
}

fun updateSavingsAmount(id: Long, amount: Long): Boolean {
    val oldSaved: Long
    val goalTitle: String
    val target: Long
    readableDatabase.rawQuery(
        "SELECT title, target, saved FROM savings_goals WHERE id = ?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) return false
        goalTitle = cursor.getString(0)
        target = cursor.getLong(1)
        oldSaved = cursor.getLong(2)
    }

    val newAmount = amount.coerceAtLeast(0L)
    val updated = writableDatabase.update(
        "savings_goals",
        ContentValues().apply { put("saved", newAmount) },
        "id = ?",
        arrayOf(id.toString())
    ) > 0

    if (updated && newAmount != oldSaved) {
        val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(kotlin.math.abs(newAmount - oldSaved))
        val action = if (newAmount > oldSaved) "به پس‌انداز اضافه شد" else "از پس‌انداز کم شد"
        val completed = oldSaved < target && newAmount >= target
        addNotification(
            title = if (completed) "هدف پس‌انداز تکمیل شد 🎉" else "پس‌انداز به‌روزرسانی شد",
            message = if (completed) "هدف «$goalTitle» به مبلغ موردنظر رسید." else "$amountText تومان $action؛ هدف «$goalTitle».",
            targetPage = "پس‌انداز"
        )
    }
    return updated
}

fun deleteSavingsGoal(id: Long): Boolean {
    return writableDatabase.delete(
        "savings_goals",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}
fun addDebt(
    person: String,
    type: String,
    amount: Long,
    note: String
): Boolean {
    if (person.isBlank() || amount <= 0) return false

    val values = ContentValues().apply {
        put("person", person.trim())
        put("type", type)
        put("amount", amount)
        put("paid", 0L)
        put("note", note.trim())
        put(
            "date",
            SimpleDateFormat(
                "yyyy/MM/dd HH:mm",
                Locale("fa", "IR")
            ).format(Date())
        )
    }

    val inserted = writableDatabase.insert("debts", null, values) != -1L
    if (inserted) {
        val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(amount)
        addNotification(
            title = if (type == "له") "قرض جدید ثبت شد" else "بدهی جدید ثبت شد",
            message = "مبلغ $amountText تومان برای «${person.trim()}» ثبت شد.",
            targetPage = "قرض و بدهی"
        )
    }
    return inserted
}

fun getDebts(): List<DebtItem> {
    val result = mutableListOf<DebtItem>()

    readableDatabase.rawQuery(
        "SELECT id, person, type, amount, paid, note, date FROM debts ORDER BY id DESC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                DebtItem(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getLong(3),
                    cursor.getLong(4),
                    cursor.getString(5),
                    cursor.getString(6)
                )
            )
        }
    }

    return result
}

fun updateDebtPaid(id: Long, paid: Long): Boolean {
    val safePaid = paid.coerceAtLeast(0L)
    var person = ""
    var amount = 0L
    var oldPaid = 0L
    readableDatabase.rawQuery(
        "SELECT person, amount, paid FROM debts WHERE id = ?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) return false
        person = cursor.getString(0)
        amount = cursor.getLong(1)
        oldPaid = cursor.getLong(2)
    }
    if (safePaid > amount) return false

    val updated = writableDatabase.update(
        "debts",
        ContentValues().apply { put("paid", safePaid) },
        "id = ? AND ? <= amount",
        arrayOf(id.toString(), safePaid.toString())
    ) > 0

    if (updated && safePaid != oldPaid) {
        val difference = NumberFormat.getInstance(Locale("fa", "IR"))
            .format(kotlin.math.abs(safePaid - oldPaid))
        val remaining = NumberFormat.getInstance(Locale("fa", "IR"))
            .format((amount - safePaid).coerceAtLeast(0L))
        addNotification(
            title = if (safePaid >= amount) "قرض و بدهی تسویه شد" else "پرداخت بدهی ثبت شد",
            message = "برای «$person» مبلغ $difference تومان تغییر کرد؛ مانده: $remaining تومان.",
            targetPage = "قرض و بدهی"
        )
    }
    return updated
}

fun deleteDebt(id: Long): Boolean {
    return writableDatabase.delete(
        "debts",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}
fun addBank(
    name: String,
    accountNumber: String,
    balance: Long
): Boolean {
    if (name.isBlank() || balance < 0) return false

    val values = ContentValues().apply {
        put("name", name.trim())
        put("account_number", accountNumber.trim())
        put("balance", balance)
    }

    return writableDatabase.insert("banks", null, values) != -1L
}

fun getBanks(): List<BankItem> {
    val result = mutableListOf<BankItem>()

    readableDatabase.rawQuery(
        "SELECT id, name, account_number, balance FROM banks ORDER BY id DESC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                BankItem(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getLong(3)
                )
            )
        }
    }

    return result
}

fun updateBankBalance(id: Long, balance: Long): Boolean {
    if (balance < 0) return false

    var bankName = ""
    var oldBalance = balance
    readableDatabase.rawQuery(
        "SELECT name, balance FROM banks WHERE id = ?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (cursor.moveToFirst()) {
            bankName = cursor.getString(0)
            oldBalance = cursor.getLong(1)
        } else {
            return false
        }
    }

    val values = ContentValues().apply {
        put("balance", balance)
    }

    val changed = writableDatabase.update(
        "banks",
        values,
        "id = ?",
        arrayOf(id.toString())
    ) > 0

    if (changed && oldBalance != balance) {
        val oldText = NumberFormat.getInstance(Locale("fa", "IR")).format(oldBalance)
        val newText = NumberFormat.getInstance(Locale("fa", "IR")).format(balance)
        addNotification(
            title = "موجودی حساب به‌روزرسانی شد",
            message = "موجودی حساب «$bankName» از $oldText به $newText تومان تغییر کرد.",
            targetPage = "مدیریت حساب‌ها"
        )
    }
    return changed
}

fun deleteBank(id: Long): Boolean {
    var bankName = ""
    readableDatabase.rawQuery(
        "SELECT name FROM banks WHERE id = ?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (cursor.moveToFirst()) bankName = cursor.getString(0)
    }

    val deleted = writableDatabase.delete(
        "banks",
        "id = ?",
        arrayOf(id.toString())
    ) > 0

    if (deleted) {
        addNotification(
            title = "حساب بانکی حذف شد",
            message = "حساب «$bankName» از فهرست حساب‌های بانکی حذف شد.",
            targetPage = "مدیریت حساب‌ها"
        )
    }
    return deleted
}
fun addPendingSms(
    bankName: String,
    type: String,
    amount: Long,
    receivedAt: Long,
    fingerprint: String = ""
): Long {
    if (amount <= 0L || type !in listOf("درآمد", "هزینه")) return -1L

    val values = ContentValues().apply {
        put("bank_name", bankName.trim())
        put("type", type)
        put("amount", amount)
        put("received_at", receivedAt)
        put("fingerprint", fingerprint)
    }

    return writableDatabase.insertWithOnConflict(
        "pending_bank_sms",
        null,
        values,
        SQLiteDatabase.CONFLICT_IGNORE
    )
}

fun getPendingSms(): List<PendingBankSms> {
    val result = mutableListOf<PendingBankSms>()

    readableDatabase.rawQuery(
        "SELECT id, bank_name, type, amount, received_at " +
            "FROM pending_bank_sms ORDER BY id DESC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                PendingBankSms(
                    id = cursor.getLong(0),
                    bankName = cursor.getString(1),
                    type = cursor.getString(2),
                    amount = cursor.getLong(3),
                    receivedAt = cursor.getLong(4)
                )
            )
        }
    }

    return result
}

fun deletePendingSms(id: Long): Boolean {
    return writableDatabase.delete(
        "pending_bank_sms",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}fun getSmsBankRules(): List<SmsBankRule> {
    val result = mutableListOf<SmsBankRule>()

    // اطمینان از وجود جدول و قوانین پیش‌فرض
    val database = writableDatabase
    createSmsBankRulesTable(database)

    database.rawQuery(
        """
        SELECT id, bank_name, sender_keyword, income_keywords,
               expense_keywords, amount_start, amount_end,
               unit, balance_keyword, enabled, is_default
        FROM sms_bank_rules
        ORDER BY is_default DESC, bank_name ASC
        """.trimIndent(),
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                SmsBankRule(
                    id = cursor.getLong(0),
                    bankName = cursor.getString(1),
                    senderKeyword = cursor.getString(2),
                    incomeKeywords = cursor.getString(3),
                    expenseKeywords = cursor.getString(4),
                    amountStart = cursor.getString(5),
                    amountEnd = cursor.getString(6),
                    unit = cursor.getString(7),
                    balanceKeyword = cursor.getString(8),
                    enabled = cursor.getInt(9) == 1,
                    isDefault = cursor.getInt(10) == 1
                )
            )
        }
    }

    return result
}

fun saveSmsBankRule(rule: SmsBankRule): Boolean {
    if (rule.bankName.isBlank()) return false

    val values = ContentValues().apply {
        put("bank_name", rule.bankName.trim())
        put("sender_keyword", rule.senderKeyword.trim())
        put("income_keywords", rule.incomeKeywords.trim())
        put("expense_keywords", rule.expenseKeywords.trim())
        put("amount_start", rule.amountStart.trim())
        put("amount_end", rule.amountEnd.trim())
        put("unit", rule.unit)
        put("balance_keyword", rule.balanceKeyword.trim())
        put("enabled", if (rule.enabled) 1 else 0)
        put("is_default", if (rule.isDefault) 1 else 0)
    }

    return if (rule.id > 0L) {
        writableDatabase.update(
            "sms_bank_rules",
            values,
            "id = ?",
            arrayOf(rule.id.toString())
        ) > 0
    } else {
        writableDatabase.insertWithOnConflict(
            "sms_bank_rules",
            null,
            values,
            SQLiteDatabase.CONFLICT_ABORT
        ) != -1L
    }
}

fun deleteSmsBankRule(id: Long): Boolean {
    return writableDatabase.delete(
        "sms_bank_rules",
        "id = ? AND is_default = 0",
        arrayOf(id.toString())
    ) > 0
}

fun setSmsBankRuleEnabled(id: Long, enabled: Boolean): Boolean {
    val values = ContentValues().apply {
        put("enabled", if (enabled) 1 else 0)
    }

    return writableDatabase.update(
        "sms_bank_rules",
        values,
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}

fun addNotification(
    title: String,
    message: String,
    targetPage: String = "خانه"
): Long {
    if (title.isBlank() || message.isBlank()) return -1L

    val values = ContentValues().apply {
        put("title", title.trim())
        put("message", message.trim())
        put("target_page", targetPage)
        put("created_at", System.currentTimeMillis())
        put("is_read", 0)
    }

    return writableDatabase.insert(
        "app_notifications",
        null,
        values
    )
}

fun getNotifications(): List<AppNotification> {
    val result = mutableListOf<AppNotification>()

    readableDatabase.rawQuery(
        """
        SELECT id, title, message, target_page, created_at, is_read
        FROM app_notifications
        ORDER BY id DESC
        """.trimIndent(),
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                AppNotification(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    message = cursor.getString(2),
                    targetPage = cursor.getString(3),
                    createdAt = cursor.getLong(4),
                    isRead = cursor.getInt(5) == 1
                )
            )
        }
    }

    return result
}

fun getUnreadNotificationCount(): Int {
    readableDatabase.rawQuery(
        "SELECT COUNT(*) FROM app_notifications WHERE is_read = 0",
        null
    ).use { cursor ->
        return if (cursor.moveToFirst()) cursor.getInt(0) else 0
    }
}

fun markNotificationAsRead(id: Long): Boolean {
    val values = ContentValues().apply {
        put("is_read", 1)
    }

    return writableDatabase.update(
        "app_notifications",
        values,
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}

fun markAllNotificationsAsRead(): Boolean {
    val values = ContentValues().apply {
        put("is_read", 1)
    }

    writableDatabase.update(
        "app_notifications",
        values,
        "is_read = 0",
        null
    )

    return true
}

fun deleteNotification(id: Long): Boolean {
    return writableDatabase.delete(
        "app_notifications",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}

fun deleteReadNotifications(): Int {
    return writableDatabase.delete(
        "app_notifications",
        "is_read = 1",
        null
    )
}

    private fun recordTransactionAudit(
        action: String,
        transactionType: String,
        oldAmount: Long? = null,
        newAmount: Long? = null,
        oldCategory: String = "",
        newCategory: String = "",
        oldNote: String = "",
        newNote: String = "",
        transactionDate: String
    ) {
        val values = ContentValues().apply {
            put("action", action)
            put("transaction_type", transactionType)
            if (oldAmount != null) put("old_amount", oldAmount) else putNull("old_amount")
            if (newAmount != null) put("new_amount", newAmount) else putNull("new_amount")
            put("old_category", oldCategory)
            put("new_category", newCategory)
            put("old_note", oldNote)
            put("new_note", newNote)
            put("transaction_date", transactionDate)
            put("changed_at", System.currentTimeMillis())
        }
        writableDatabase.insert("transaction_audit", null, values)
    }

    fun getTransactionAuditLogs(): List<TransactionAuditLog> {
        val result = mutableListOf<TransactionAuditLog>()
        readableDatabase.rawQuery(
            "SELECT id, action, transaction_type, old_amount, new_amount, " +
                "old_category, new_category, old_note, new_note, transaction_date, changed_at " +
                "FROM transaction_audit ORDER BY changed_at DESC, id DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    TransactionAuditLog(
                        id = cursor.getLong(0),
                        action = cursor.getString(1),
                        transactionType = cursor.getString(2),
                        oldAmount = if (cursor.isNull(3)) null else cursor.getLong(3),
                        newAmount = if (cursor.isNull(4)) null else cursor.getLong(4),
                        oldCategory = cursor.getString(5),
                        newCategory = cursor.getString(6),
                        oldNote = cursor.getString(7),
                        newNote = cursor.getString(8),
                        transactionDate = cursor.getString(9),
                        changedAt = cursor.getLong(10)
                    )
                )
            }
        }
        return result
    }

    fun all(): List<MoneyTransaction> {
        val result = mutableListOf<MoneyTransaction>()

        readableDatabase.rawQuery(
            "SELECT id,type,amount,category,note,date " +
                "FROM transactions ORDER BY id DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    MoneyTransaction(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getLong(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                    )
                )
            }
        }

        return result
    }
}

class MainActivity : ComponentActivity() {

    private var pendingSmsId by mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        val splashStartTime = android.os.SystemClock.elapsedRealtime()

        splashScreen.setKeepOnScreenCondition {
            android.os.SystemClock.elapsedRealtime() - splashStartTime < 500
        }

        super.onCreate(savedInstanceState)

        pendingSmsId = intent.getLongExtra(
            "open_pending_sms_id",
            -1L
        )

        val db = FinanceDb(this)

        setContent {
            FinanceApp(
                db = db,
                pendingSmsId = pendingSmsId
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        pendingSmsId = intent.getLongExtra(
            "open_pending_sms_id",
            -1L
        )
    }
}
private suspend fun playBudgetAlert(
    context: Context,
    alert: BudgetAlert
) {
    val duration = alert.durationSeconds.coerceIn(1, 60)

    var ringtone: android.media.Ringtone? = null
    var vibrator: Vibrator? = null

    try {
        if (alert.alertType == "صدا") {
            val soundUri = if (alert.soundUri.isNotBlank()) {
                Uri.parse(alert.soundUri)
            } else {
                RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_NOTIFICATION
                )
            }

            ringtone = RingtoneManager.getRingtone(
                context,
                soundUri
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }

            ringtone?.play()
        }

        if (alert.vibration) {
            vibrator = if (Build.VERSION.SDK_INT >= 31) {
                context.getSystemService(
                    VibratorManager::class.java
                ).defaultVibrator
            } else {
                context.getSystemService(
                    Context.VIBRATOR_SERVICE
                ) as Vibrator
            }

            if (vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 500, 300, 500),
                        0
                    )
                )
            }
        }

        delay(duration * 1000L)

    } finally {
        ringtone?.stop()
        vibrator?.cancel()
    }
}
class BudgetAlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val alertId = inputData.getLong("alert_id", -1L)

        if (alertId <= 0L) {
            return Result.failure()
        }

        val alert = BudgetAlert(
            id = alertId,
            percentage = inputData.getInt("percentage", 0),
            enabled = true,
            alertType = inputData.getString("alert_type") ?: "صدا",
            soundUri = inputData.getString("sound_uri") ?: "",
            durationSeconds = inputData.getInt("duration", 5),
            vibration = inputData.getBoolean("vibration", true)
        )

        return try {
            playBudgetAlert(applicationContext, alert)

val today = SimpleDateFormat(
    "yyyy/MM/dd",
    Locale("fa", "IR")
).format(Date())

val notificationDb = FinanceDb(applicationContext)

notificationDb.addNotification(
    title = "هشدار بودجه",
    message = "مصرف هزینه روزانه به آستانه ${alert.percentage}٪ رسیده است.",
    targetPage = "بودجه‌بندی"
)

notificationDb.markBudgetAlertTriggered(alertId, today)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
private fun money(value: Long, currency: String = "تومان"): String =
    NumberFormat.getInstance(Locale("fa", "IR")).format(value) + " " + currency

@Composable
private fun displayMoney(value: Long): String {
    return money(value, LocalCurrency.current)
}
private fun toEnglishDigits(value: String): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    return value.map { ch ->
        when {
            persian.indexOf(ch) >= 0 -> ('0'.code + persian.indexOf(ch)).toChar()
            arabic.indexOf(ch) >= 0 -> ('0'.code + arabic.indexOf(ch)).toChar()
            else -> ch
        }
    }.joinToString("")
}
private fun applyLauncherIcon(context: Context, iconId: String) {
    val aliases = mapOf(
    "wallet" to ".WalletIcon",
    "chart" to ".ChartIcon",
    "coin" to ".CoinIcon",
    "bank" to ".BankIcon",
    "savings" to ".SavingsIcon",
    "receipt" to ".ReceiptIcon",
    "calculator" to ".CalculatorIcon",
    "card" to ".CardIcon"
)
    

    val selectedAlias = aliases[iconId] ?: ".WalletIcon"

    val packageManager = context.packageManager

    packageManager.setComponentEnabledSetting(
        android.content.ComponentName(
            context.packageName,
            context.packageName + selectedAlias
        ),
        android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        android.content.pm.PackageManager.DONT_KILL_APP
    )

    aliases.values
        .filter { it != selectedAlias }
        .forEach { alias ->
            packageManager.setComponentEnabledSetting(
                android.content.ComponentName(
                    context.packageName,
                    context.packageName + alias
                ),
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                android.content.pm.PackageManager.DONT_KILL_APP
            )
        }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceApp(
    db: FinanceDb,
    pendingSmsId: Long
) {
    
    var transactionFilter by remember { mutableStateOf("همه") }
var refresh by remember { mutableIntStateOf(0) }
val context = LocalContext.current

val smsPermissionLauncher =
    rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

var showSmsPermissionDialog by remember {
    mutableStateOf(false)
}

LaunchedEffect(Unit) {
    val smsGranted = context.checkSelfPermission(
        android.Manifest.permission.RECEIVE_SMS
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    val notificationGranted =
        Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    if (!smsGranted || !notificationGranted) {
        showSmsPermissionDialog = true
    }
}

val themePreferences = remember {
    context.getSharedPreferences(
        "app_settings",
        Context.MODE_PRIVATE
    )
}
val currency = themePreferences.getString("currency", "تومان") ?: "تومان"
    val dateFormat = themePreferences.getString("date_format", "شمسی") ?: "شمسی"

var selectedThemeId by remember {
    mutableStateOf(
        themePreferences.getString("theme_id", "neon") ?: "neon"
    )
}

val activeTheme = appThemePresets.firstOrNull {
    it.id == selectedThemeId
} ?: appThemePresets.first()

if (showSmsPermissionDialog) {
    AlertDialog(
        onDismissRequest = {
            showSmsPermissionDialog = false
        },
        title = {
            Text("فعال‌سازی پیامک بانکی")
        },
        text = {
            Text(
                "برای تشخیص و ثبت خودکار تراکنش‌های بانکی، " +
                    "اجازه دریافت پیامک لازم است. " +
                    "برای نمایش اعلان تراکنش جدید نیز به مجوز اعلان نیاز داریم. " +
                    "متن خام پیامک در دیتابیس ذخیره نمی‌شود."
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showSmsPermissionDialog = false

                    val permissions = mutableListOf(
                        android.Manifest.permission.RECEIVE_SMS
                    )

                    if (Build.VERSION.SDK_INT >= 33) {
                        permissions.add(
                            android.Manifest.permission.POST_NOTIFICATIONS
                        )
                    }

                    smsPermissionLauncher.launch(
                        permissions.toTypedArray()
                    )
                }
            ) {
                Text("اجازه می‌دهم", color = financeThemeTextPrimary(activeTheme))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    showSmsPermissionDialog = false
                }
            ) {
                Text("فعلاً نه", color = financeThemeTextSecondary(activeTheme))
            }
        },
        containerColor = activeTheme.surface,
        titleContentColor = financeThemeTextPrimary(activeTheme),
        textContentColor = financeThemeTextSecondary(activeTheme)
    )
}

var page by remember {
    mutableStateOf("خانه")
}
val bellRotation = remember {
    Animatable(0f)
}
var pageHistory by remember {
    mutableStateOf(listOf<String>())
}
var pendingSmsToCategorize by remember {
    mutableStateOf<PendingBankSms?>(null)
}

LaunchedEffect(pendingSmsId) {
    if (pendingSmsId > 0L) {
        pendingSmsToCategorize = db.getPendingSms()
            .firstOrNull { it.id == pendingSmsId }
    }
}

if (pendingSmsToCategorize != null) {

    val sms = pendingSmsToCategorize!!
    val categories = db.getCategories(sms.type)
    var customSmsCategory by remember(sms.id) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {
            pendingSmsToCategorize = null
        },
        title = {
            Text("ثبت تراکنش بانکی")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("بانک: ${sms.bankName}")
                Text("نوع تراکنش: ${sms.type}")
                Text(
                    "مبلغ: ${NumberFormat.getInstance(Locale("fa", "IR")).format(sms.amount)} تومان",
                    fontWeight = FontWeight.Bold
                )
                Divider()
                Text(
                    "این تراکنش را در کدام دسته ثبت کنم؟",
                    fontWeight = FontWeight.Bold
                )

                if (categories.isEmpty()) {
                    Text("برای این نوع تراکنش دسته‌ای تعریف نشده؛ می‌توانی همین‌جا دسته جدید بسازی.")
                }

                categories.forEach { category ->
                    OutlinedButton(
                        onClick = {
                            db.add(
                                type = sms.type,
                                amount = sms.amount,
                                category = category,
                                note = "ثبت خودکار از پیامک بانک ${sms.bankName}"
                            )
                            db.deletePendingSms(sms.id)
                            refresh++
                            pendingSmsToCategorize = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(category)
                    }
                }

                Divider()
                OutlinedTextField(
                    value = customSmsCategory,
                    onValueChange = { customSmsCategory = it },
                    label = { Text("نام دسته جدید") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )
                Button(
                    onClick = {
                        val categoryName = customSmsCategory.trim()
                        if (categoryName.isBlank()) {
                            Toast.makeText(context, "نام دسته را وارد کن", Toast.LENGTH_SHORT).show()
                        } else {
                            val alreadyExists = categories.any {
                                it.equals(categoryName, ignoreCase = true)
                            }
                            val categoryReady = alreadyExists ||
                                db.addCategory(sms.type, categoryName)
                            if (categoryReady) {
                                db.add(
                                    type = sms.type,
                                    amount = sms.amount,
                                    category = categoryName,
                                    note = "ثبت خودکار از پیامک بانک ${sms.bankName}"
                                )
                                db.deletePendingSms(sms.id)
                                refresh++
                                pendingSmsToCategorize = null
                            } else {
                                Toast.makeText(context, "ساخت دسته انجام نشد؛ شاید این نام تکراری باشد", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = customSmsCategory.isNotBlank()
                ) {
                    Text("ساخت دسته و ثبت تراکنش")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    pendingSmsToCategorize = null
                }
            ) {
                Text("بعداً ثبت می‌کنم", color = financeThemeTextPrimary(activeTheme))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    db.deletePendingSms(sms.id)
                    refresh++
                    pendingSmsToCategorize = null
                    Toast.makeText(context, "پیامک نادیده گرفته شد", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("نادیده گرفتن", color = financeThemeTextSecondary(activeTheme))
            }
        },
        containerColor = activeTheme.surface,
        titleContentColor = financeThemeTextPrimary(activeTheme),
        textContentColor = financeThemeTextSecondary(activeTheme)
    )
}

val navigateTo: (String) -> Unit = { target ->
    if (target == "خانه") {
        pageHistory = emptyList()
        page = "خانه"
    } else if (target != page) {
        pageHistory = pageHistory + page
        page = target
    }
}

BackHandler(enabled = pageHistory.isNotEmpty()) {
    page = pageHistory.last()
    pageHistory = pageHistory.dropLast(1)
}
var pendingPrivatePage by remember {
    mutableStateOf<String?>(null)
}

var privatePinInput by remember {
    mutableStateOf("")
}

var privatePinError by remember {
    mutableStateOf("")
}
LaunchedEffect(Unit) {
    val startPage = themePreferences.getString(
        "start_page",
        "خانه"
    ) ?: "خانه"

    val startLockKey = when (startPage) {
        "گزارش‌ها و PDF" -> "lock_reports"
        "قرض و بدهی" -> "lock_debts"
        "جستجو و تاریخچه" -> "lock_history"
        "سوابق تغییرات" -> "lock_audit"
        "پس‌انداز" -> "lock_savings"
        "مدیریت بانک‌ها" -> "lock_banks"
        "ماشین‌حساب" -> "lock_calculator"
        else -> null
    }

    if (
        startLockKey != null &&
        themePreferences.getBoolean(startLockKey, false)
    ) {
        pendingPrivatePage = startPage
    } else {
    pageHistory = emptyList()
    page = startPage
    }
}

val confirmDelete = themePreferences.getBoolean("confirm_delete", true)
val personalizationPrefs = remember {
    context.getSharedPreferences("finance_personalization", Context.MODE_PRIVATE)
}
val homeLayoutPreference = personalizationPrefs.getString("home_layout", "کارت‌های بزرگ") ?: "کارت‌های بزرگ"
val textScalePreference = personalizationPrefs.getString("text_scale", "معمولی") ?: "معمولی"
val cardStylePreference = personalizationPrefs.getString("card_style", "متوسط") ?: "متوسط"
val appFontScale = when (textScalePreference) {
    "کوچک" -> 0.90f
    "بزرگ" -> 1.12f
    else -> 1f
}
val compactHome = homeLayoutPreference == "فشرده"
val homeCardPadding = when (cardStylePreference) {
    "جمع‌وجور" -> 10.dp
    "باز" -> 22.dp
    else -> 16.dp
}
val appSectionSpacing = when (cardStylePreference) {
    "جمع‌وجور" -> 8.dp
    "باز" -> 18.dp
    else -> 12.dp
}

val savedIconId = themePreferences.getString("icon_id", null)

var selectedIconId by remember {
    mutableStateOf(
        savedIconId?.takeIf { it in setOf("coin", "wallet", "bank", "savings", "chart") } ?: "coin"
    )
}

LaunchedEffect(selectedIconId) {
    applyLauncherIcon(context, selectedIconId)
}


val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
val scope = rememberCoroutineScope() 
BackHandler(enabled = drawerState.isOpen) {
    scope.launch {
        drawerState.close()
    }
}

var expandedDrawerGroups by remember {
    mutableStateOf(setOf<String>())
}


    var editing by remember { mutableStateOf<MoneyTransaction?>(null) }
    var deleting by remember { mutableStateOf<MoneyTransaction?>(null) }
    var editAmount by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("") }
    var editNote by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf("") }

    val transactions = remember(refresh) { db.all() }
    val income = transactions.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == "هزینه" }.sumOf { it.amount }
    val currentMonth = SimpleDateFormat(
    "yyyy/MM",
    Locale("fa", "IR")
).format(Date())

val monthlyTransactions = transactions.filter {
    it.date.startsWith(currentMonth)
}

val monthlyIncome = monthlyTransactions
    .filter { it.type == "درآمد" }
    .sumOf { it.amount }

val monthlyExpenses = monthlyTransactions
    .filter { it.type == "هزینه" }
    .sumOf { it.amount }

val monthlyBalance = monthlyIncome - monthlyExpenses
    val pdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf")
) { uri ->
    if (uri != null) {
                createMonthlyPdf(
            context,
            uri,
            monthlyTransactions,
            currentMonth,
            currency,
            dateFormat
        )
    }
    }
    
var backupMessage by remember { mutableStateOf("") }

val backupLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/zip")
) { uri ->
    if (uri != null) {
        try {
            createFinanceBackup(context, db, themePreferences, uri)
            backupMessage = "پشتیبان‌گیری با موفقیت انجام شد."
        } catch (e: Exception) {
            backupMessage = "خطا در پشتیبان‌گیری: ${e.message}"
        }
    }
}

val restoreLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument()
) { uri ->
    if (uri != null) {
        try {
            restoreFinanceBackup(context, db, themePreferences, uri)
            backupMessage = "بازیابی اطلاعات با موفقیت انجام شد."
            refresh++
        } catch (e: Exception) {
            backupMessage = "خطا در بازیابی: ${e.message}"
        }
    }
}

    
val drawerGroups = listOf(
    "خانه" to emptyList(),

    "تراکنش‌ها" to listOf(
        "ثبت درآمد",
        "ثبت هزینه",
        "دسته‌بندی‌ها",
        "جستجو و تاریخچه",
        "سوابق تغییرات",
        "قرض و بدهی",
        "پس‌انداز"
    ),

    "حساب‌ها و بانک‌ها" to listOf(
    "مدیریت بانک‌ها",
    "تنظیم پیامک بانک‌ها"
),

    "بودجه و هشدارها" to listOf(
    "مرکز اعلان‌ها",
    "بودجه‌بندی",
    "تنظیم هشدارها"
),

    "ابزارها" to listOf(
        "گزارش‌ها و PDF",
        "ماشین‌حساب",
        "پشتیبانی هوشمند"
    ),

    "تنظیمات" to listOf(
        "قفل بخش‌های خصوصی",
        "شخصی‌سازی",
        "پشتیبان‌گیری",
        "تنظیمات"
    )
)
val unreadNotificationCount = db.getUnreadNotificationCount()
val todayDate = SimpleDateFormat(
    "yyyy/MM/dd",
    Locale("fa", "IR")
).format(Date())

val dailyBudgetLimit = db.getDailyLimit()

val todayExpenses = transactions
    .filter {
        it.type == "هزینه" &&
        it.date.startsWith(todayDate)
    }
    .sumOf { it.amount }

val budgetPercentage = if (dailyBudgetLimit > 0L) {
    (todayExpenses.toDouble() / dailyBudgetLimit * 100).toInt()
} else {
    0
}

val budgetProgress = if (dailyBudgetLimit > 0L) {
    (todayExpenses.toFloat() / dailyBudgetLimit.toFloat())
        .coerceIn(0f, 1f)
} else {
    0f
}

val budgetColor = when {
    budgetPercentage >= 100 -> Red
    budgetPercentage >= 85 -> Color(0xFFFF9800)
    else -> Green
}
    

val appColorScheme = if (selectedThemeId == "light" || selectedThemeId == "ocean") {
    lightColorScheme(
        primary = activeTheme.primary,
        onPrimary = financeThemeOnPrimary(activeTheme),
        secondary = activeTheme.secondary,
        onSecondary = financeThemeOnPrimary(activeTheme),
        tertiary = activeTheme.secondary,
        background = activeTheme.background,
        onBackground = financeThemeTextPrimary(activeTheme),
        surface = activeTheme.surface,
        onSurface = financeThemeTextPrimary(activeTheme),
        surfaceVariant = activeTheme.secondary.copy(alpha = 0.09f),
        onSurfaceVariant = financeThemeTextSecondary(activeTheme),
        outline = activeTheme.primary.copy(alpha = 0.48f),
        error = Red,
        onError = Color.White
    )
} else {
    darkColorScheme(
        primary = activeTheme.primary,
        onPrimary = financeThemeOnPrimary(activeTheme),
        primaryContainer = activeTheme.primary.copy(alpha = 0.19f),
        onPrimaryContainer = financeThemeTextPrimary(activeTheme),
        secondary = activeTheme.secondary,
        onSecondary = financeThemeOnPrimary(activeTheme),
        secondaryContainer = activeTheme.secondary.copy(alpha = 0.19f),
        onSecondaryContainer = financeThemeTextPrimary(activeTheme),
        tertiary = activeTheme.secondary,
        onTertiary = financeThemeOnPrimary(activeTheme),
        background = activeTheme.background,
        onBackground = financeThemeTextPrimary(activeTheme),
        surface = activeTheme.surface,
        onSurface = financeThemeTextPrimary(activeTheme),
        surfaceVariant = activeTheme.secondary.copy(alpha = 0.12f),
        onSurfaceVariant = financeThemeTextSecondary(activeTheme),
        outline = activeTheme.primary.copy(alpha = 0.52f),
        error = Red,
        onError = financeThemeOnPrimary(activeTheme)
    )
}

CompositionLocalProvider(
    LocalCurrency provides currency,
    LocalDateFormat provides dateFormat,
    LocalDensity provides androidx.compose.ui.unit.Density(
        density = LocalDensity.current.density,
        fontScale = appFontScale
    )
) {
    MaterialTheme(
        colorScheme = appColorScheme,
        shapes = androidx.compose.material3.Shapes(
            small = financeThemeShape(activeTheme, 10),
            medium = financeThemeShape(activeTheme, 18),
            large = financeThemeShape(activeTheme, 26)
        )
    ) {

if (pendingPrivatePage != null) {
    AlertDialog(
        onDismissRequest = {
            pendingPrivatePage = null
            privatePinInput = ""
            privatePinError = ""
        },
        title = {
            Text("قفل بخش خصوصی")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("برای ورود، رمز چهاررقمی را وارد کن.")

                OutlinedTextField(
                    value = privatePinInput,
                    onValueChange = {
                        if (
                            it.length <= 4 &&
                            it.all(Char::isDigit)
                        ) {
                            privatePinInput = it
                            privatePinError = ""
                        }
                    },
                    label = { Text("رمز ورود") },
                    singleLine = true,
                    visualTransformation =
                        androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions =
                        androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType =
                                androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                if (privatePinError.isNotEmpty()) {
                    Text(
                        privatePinError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val salt = themePreferences.getString(
                        "private_pin_salt",
                        ""
                    ) ?: ""

                    val savedHash = themePreferences.getString(
                        "private_pin_hash",
                        ""
                    ) ?: ""

                    val enteredHash = if (
                        privatePinInput.length == 4 &&
                        salt.isNotBlank()
                    ) {
                        hashPrivatePin(privatePinInput, salt)
                    } else {
                        ""
                    }

                    if (
                        enteredHash.isNotEmpty() &&
                        enteredHash == savedHash
                    ) {
                        val targetPage = pendingPrivatePage

                        if (targetPage != null) {
    navigateTo(targetPage)
                        }

                        pendingPrivatePage = null
                        privatePinInput = ""
                        privatePinError = ""
                    } else {
                        privatePinInput = ""
                        privatePinError = "رمز واردشده اشتباه است."
                    }
                }
            ) {
                Text("ورود", color = financeThemeTextPrimary(activeTheme))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    pendingPrivatePage = null
                    privatePinInput = ""
                    privatePinError = ""
                }
            ) {
                Text("انصراف", color = financeThemeTextSecondary(activeTheme))
            }
        },
        containerColor = activeTheme.surface,
        titleContentColor = financeThemeTextPrimary(activeTheme),
        textContentColor = financeThemeTextSecondary(activeTheme)
    )
}

ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
        ModalDrawerSheet(
            modifier = Modifier
                .fillMaxHeight()
                .width(280.dp),
            drawerContainerColor = activeTheme.surface,
            drawerContentColor = activeTheme.secondary
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .background(
                            Brush.linearGradient(
                                colors = when (activeTheme.id) {
                                    "royal" -> listOf(Color(0xFFFFC52E), Color(0xFF8A5A12), Color(0xFF21190F))
                                    "neon" -> listOf(Color(0xFF20E5D0), Color(0xFF176B91), Color(0xFF111B32))
                                    "light" -> listOf(Color(0xFFE9F8F0), Color(0xFFBDEBD4), Color(0xFF7BCDA8))
                                    "glass" -> listOf(Color(0xFF7048B8), Color(0xFF34306E), Color(0xFF1B1A42))
                                    "ocean" -> listOf(Color(0xFF147D8A), Color(0xFF10516A), Color(0xFF09283D))
                                    "purple" -> listOf(Color(0xFF70439A), Color(0xFF41265F), Color(0xFF211637))
                                    "forest" -> listOf(Color(0xFF596B18), Color(0xFF2C3918), Color(0xFF151D12))
                                    "tech" -> listOf(Color(0xFF2456B5), Color(0xFF29236F), Color(0xFF11152F))
                                    else -> listOf(activeTheme.primary, activeTheme.secondary)
                                }
                            ),
                            when (activeTheme.id) {
                                "royal" -> RoundedCornerShape(16.dp)
                                "neon" -> RoundedCornerShape(26.dp)
                                "light" -> RoundedCornerShape(18.dp)
                                "glass" -> RoundedCornerShape(30.dp)
                                "ocean" -> RoundedCornerShape(26.dp)
                                "purple" -> RoundedCornerShape(32.dp)
                                "forest" -> RoundedCornerShape(12.dp)
                                "tech" -> RoundedCornerShape(8.dp)
                                else -> RoundedCornerShape(20.dp)
                            }
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "مدیریت مالی",
                            color = financeThemeTextPrimary(activeTheme),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "همه ابزارهای مالی شما",
                            color = financeThemeTextSecondary(activeTheme),
                            fontSize = 12.sp
                        )
                    }
                }

                drawerGroups.forEach { (groupTitle, groupPages) ->
                    val isExpanded =
                        groupTitle != "خانه" && groupTitle in expandedDrawerGroups

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .background(
                                when {
                                    isExpanded && activeTheme.id == "royal" -> Color(0xFF392A0D)
                                    isExpanded && activeTheme.id == "neon" -> Color(0xFF103B45)
                                    isExpanded && activeTheme.id == "glass" -> Color(0xFF30265C)
                                    isExpanded && activeTheme.id == "ocean" -> Color(0xFFDAF3F0)
                                    isExpanded && activeTheme.id == "purple" -> Color(0xFF3B285B)
                                    isExpanded && activeTheme.id == "forest" -> Color(0xFF30310E)
                                    isExpanded && activeTheme.id == "tech" -> Color(0xFF182A59)
                                    isExpanded -> activeTheme.primary.copy(alpha = 0.12f)
                                    activeTheme.id == "royal" -> Color(0xFF17130D)
                                    activeTheme.id == "neon" -> Color(0xFF111B32)
                                    else -> activeTheme.secondary.copy(alpha = 0.08f)
                                },
                                when (activeTheme.id) {
                                    "royal" -> RoundedCornerShape(14.dp)
                                    "neon" -> RoundedCornerShape(20.dp)
                                    "light" -> RoundedCornerShape(14.dp)
                                    "glass" -> RoundedCornerShape(26.dp)
                                    "ocean" -> RoundedCornerShape(24.dp)
                                    "purple" -> RoundedCornerShape(28.dp)
                                    "forest" -> RoundedCornerShape(12.dp)
                                    "tech" -> RoundedCornerShape(7.dp)
                                    else -> RoundedCornerShape(16.dp)
                                }
                            )
                            .then(
                                if (activeTheme.id in setOf("royal", "neon", "glass", "ocean", "purple", "forest", "tech")) {
                                    Modifier.border(
                                        1.dp,
                                        activeTheme.primary.copy(alpha = if (isExpanded) 0.8f else 0.25f),
                                        when (activeTheme.id) {
                                            "royal" -> RoundedCornerShape(14.dp)
                                            "neon" -> RoundedCornerShape(20.dp)
                                            "glass" -> RoundedCornerShape(26.dp)
                                            "ocean" -> RoundedCornerShape(24.dp)
                                            "purple" -> RoundedCornerShape(28.dp)
                                            "forest" -> RoundedCornerShape(12.dp)
                                            "tech" -> RoundedCornerShape(7.dp)
                                            else -> RoundedCornerShape(16.dp)
                                        }
                                    )
                                } else Modifier
                            )
                            .clickable {
                                if (groupTitle == "خانه") {
                                    navigateTo("خانه")
                                    scope.launch {
                                        drawerState.close()
                                    }
                                } else {
                                    expandedDrawerGroups =
                                        if (isExpanded) {
                                            expandedDrawerGroups - groupTitle
                                        } else {
                                            expandedDrawerGroups + groupTitle
                                        }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (groupTitle) {
                                "خانه" -> Icons.Default.Home
                                "تراکنش‌ها" -> Icons.Default.SwapHoriz
                                "حساب‌ها و بانک‌ها" -> Icons.Default.AccountBalance
                                "قرض و بدهی" -> Icons.Default.Favorite
                                "پس‌انداز" -> Icons.Default.Savings
                                "بودجه و هشدارها" -> Icons.Default.PieChart
                                "گزارش‌ها" -> Icons.Default.Assessment
                                "ابزارها" -> Icons.Default.Calculate
                                else -> Icons.Default.Settings
                            },
                            contentDescription = null,
                            tint = if (isExpanded || groupTitle == "خانه") {
                                activeTheme.primary
                            } else {
                                activeTheme.secondary
                            },
                            modifier = Modifier.size(
                                if (activeTheme.id == "royal" || activeTheme.id == "neon") 27.dp else 25.dp
                            )
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = groupTitle,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = if (isExpanded || groupTitle == "خانه") {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.SemiBold
                            },
                            color = if (isExpanded || groupTitle == "خانه") {
                                activeTheme.primary
                            } else {
                                activeTheme.secondary
                            }
                        )

                        if (groupTitle != "خانه") {
                            Icon(
                                imageVector = if (isExpanded) {
                                    Icons.Default.ExpandLess
                                } else {
                                    Icons.Default.ExpandMore
                                },
                                contentDescription = null,
                                tint = if (isExpanded) {
                                    activeTheme.primary
                                } else {
                                    activeTheme.secondary
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        thickness = 0.7.dp,
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    if (isExpanded) {
                        groupPages.forEach { item ->
                            NavigationDrawerItem(
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item,
                                            fontSize = 13.sp,
                                            fontWeight = if (page == item) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            color = if (page == item) {
                                                activeTheme.primary
                                            } else {
                                                activeTheme.secondary
                                            },
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (
                                            item == "مرکز اعلان‌ها" &&
                                            unreadNotificationCount > 0
                                        ) {
                                            Text(
                                                text = unreadNotificationCount.toString(),
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.error,
                                                        RoundedCornerShape(20.dp)
                                                    )
                                                    .padding(
                                                        horizontal = 8.dp,
                                                        vertical = 3.dp
                                                    )
                                            )
                                        }
                                    }
                                },
                                selected = page == item,
                                onClick = {
                                    val lockKey = when (item) {
                                        "گزارش‌ها و PDF" -> "lock_reports"
                                        "قرض و بدهی" -> "lock_debts"
                                        "جستجو و تاریخچه" -> "lock_history"
                                        "سوابق تغییرات" -> "lock_audit"
                                        "پس‌انداز" -> "lock_savings"
                                        "مدیریت بانک‌ها" -> "lock_banks"
                                        "ماشین‌حساب" -> "lock_calculator"
                                        else -> null
                                    }

                                    if (
                                        lockKey != null &&
                                        themePreferences.getBoolean(lockKey, false)
                                    ) {
                                        pendingPrivatePage = item
                                        privatePinInput = ""
                                        privatePinError = ""
                                    } else {
                                        navigateTo(item)
                                        scope.launch {
                                            drawerState.close()
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = when (item) {
                                            "ثبت درآمد" -> Icons.Default.AddCircle
                                            "ثبت هزینه" -> Icons.Default.RemoveCircle
                                            "جستجو و تاریخچه" -> Icons.Default.ReceiptLong
                                            "قرض و بدهی" -> Icons.Default.Favorite
                                            "پس‌انداز" -> Icons.Default.Savings
                                            "مدیریت بانک‌ها" -> Icons.Default.AccountBalance
                                            "بودجه‌بندی" -> Icons.Default.BarChart
                                            "تنظیم هشدارها" -> Icons.Default.Paid
                                            "گزارش‌ها و PDF" -> Icons.Default.Assessment
                                            "ماشین‌حساب" -> Icons.Default.Calculate
                                            "قفل بخش‌های خصوصی" -> Icons.Default.CreditCard
                                            "شخصی‌سازی" -> Icons.Default.AccountBalanceWallet
                                            "پشتیبانی هوشمند" -> Icons.Default.CheckCircle
                                            "پشتیبان‌گیری" -> Icons.Default.ArrowDropDown
                                            "تنظیمات" -> Icons.Default.Settings
                                            else -> Icons.Default.Circle
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(
                                            if (activeTheme.id == "royal" || activeTheme.id == "neon") 24.dp
                                            else 21.dp
                                        ),
                                        tint = if (page == item) {
                                            activeTheme.primary
                                        } else {
                                            activeTheme.secondary
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .padding(
                                        start = 24.dp,
                                        end = 10.dp,
                                        top = 3.dp,
                                        bottom = 3.dp
                                    )
                                    .heightIn(min = 52.dp),
                                shape = when (activeTheme.id) {
                                    "royal" -> RoundedCornerShape(12.dp)
                                    "neon" -> RoundedCornerShape(18.dp)
                                    "light" -> RoundedCornerShape(12.dp)
                                    "glass" -> RoundedCornerShape(22.dp)
                                    "ocean" -> RoundedCornerShape(20.dp)
                                    "purple" -> RoundedCornerShape(24.dp)
                                    "forest" -> RoundedCornerShape(10.dp)
                                    "tech" -> RoundedCornerShape(6.dp)
                                    else -> RoundedCornerShape(12.dp)
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = when (activeTheme.id) {
                                        "royal" -> Color(0xFF392A0D)
                                        "neon" -> Color(0xFF103B45)
                                        "glass" -> Color(0xFF30265C)
                                        "ocean" -> Color(0xFFDAF3F0)
                                        "purple" -> Color(0xFF3B285B)
                                        "forest" -> Color(0xFF30310E)
                                        "tech" -> Color(0xFF182A59)
                                        else -> activeTheme.primary.copy(alpha = 0.15f)
                                    },
                                    unselectedContainerColor = Color.Transparent,
                                    selectedIconColor = activeTheme.primary,
                                    unselectedIconColor = activeTheme.secondary,
                                    selectedTextColor = activeTheme.primary,
                                    unselectedTextColor = activeTheme.secondary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
) {
    
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
    if (page == "خانه") {
        Text(
            "مدیریت مالی",
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )
    }
},
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier
                                .padding(3.dp)
                                .background(
                                    when (activeTheme.id) {
                                        "royal" -> Color(0xFF21190F)
                                        "neon" -> Color(0xFF111B32)
                                        else -> Color.Transparent
                                    },
                                    when (activeTheme.id) {
                                        "royal" -> RoundedCornerShape(12.dp)
                                        "neon" -> RoundedCornerShape(16.dp)
                                        else -> CircleShape
                                    }
                                )
                                .then(
                                    if (activeTheme.id == "royal" || activeTheme.id == "neon") {
                                        Modifier.border(
                                            1.dp,
                                            activeTheme.primary.copy(alpha = 0.65f),
                                            if (activeTheme.id == "royal") RoundedCornerShape(12.dp)
                                            else RoundedCornerShape(16.dp)
                                        )
                                    } else Modifier
                                )
                        ) {
                                                        Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Box(
                                    Modifier
                                        .width(24.dp)
                                        .height(3.dp)
                                        .background(activeTheme.primary, RoundedCornerShape(2.dp))
                                )
                                Box(
                                    Modifier
                                        .width(17.dp)
                                        .height(3.dp)
                                        .background(activeTheme.primary, RoundedCornerShape(2.dp))
                                )
                                Box(
                                    Modifier
                                        .width(10.dp)
                                        .height(3.dp)
                                        .background(activeTheme.primary, RoundedCornerShape(2.dp))
                                )
                                                        }
                        }
                    },
                    
                    colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent
)
                )
            },
            floatingActionButton = {
                if (page == "خانه") {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 10.dp, end = 2.dp)
                            .size(58.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = CircleShape,
                                ambientColor = activeTheme.primary.copy(alpha = 0.35f),
                                spotColor = activeTheme.primary.copy(alpha = 0.55f)
                            )
                            .clip(CircleShape)
                            .background(
                                when (activeTheme.id) {
                                    "royal" -> Color(0xFF21190F)
                                    "neon" -> Color(0xFF10283A)
                                    "light" -> Color(0xFFE7F5EC)
                                    "glass" -> Color(0xFF292044)
                                    "ocean" -> Color(0xFFE0F7F5)
                                    "purple" -> Color(0xFF38234F)
                                    "forest" -> Color(0xFF25290D)
                                    "tech" -> Color(0xFF17264D)
                                    else -> activeTheme.surface
                                }
                            )
                            .border(
                                width = 1.5.dp,
                                color = activeTheme.primary.copy(alpha = 0.9f),
                                shape = CircleShape
                            )
                            .clickable { navigateTo("پشتیبانی هوشمند") },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_support_robot),
                            contentDescription = "باز کردن پشتیبانی هوشمند",
                            modifier = Modifier.size(43.dp)
                        )
                    }
                }
            }
        ) { padding ->
            

            Column(Modifier
    .padding(padding)
    .fillMaxSize()
    .background(
    Brush.verticalGradient(
        colors = listOf(
            activeTheme.background,
            activeTheme.surface,
            activeTheme.background
        )
    )
)
    .then(
        if (page == "ماشین‌حساب") Modifier
        else Modifier.verticalScroll(rememberScrollState())
    )
    .padding(if (compactHome) 10.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactHome) 9.dp else 14.dp)
            ) {
                if (page == "خانه") {
                
Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
) {
    Box(contentAlignment = Alignment.TopEnd) {
    Text(
        "🔔",
        modifier = Modifier
            .clip(
                when (activeTheme.id) {
                    "royal" -> RoundedCornerShape(12.dp)
                    "neon" -> RoundedCornerShape(16.dp)
                    else -> CircleShape
                }
            )
            .background(
                when (activeTheme.id) {
                    "royal" -> Color(0xFF2A210F)
                    "neon" -> Color(0xFF10283A)
                    else -> activeTheme.primary.copy(alpha = 0.10f)
                }
            )
            .then(
                if (activeTheme.id == "royal" || activeTheme.id == "neon") {
                    Modifier.border(
                        1.dp,
                        activeTheme.primary.copy(alpha = 0.75f),
                        if (activeTheme.id == "royal") RoundedCornerShape(12.dp)
                        else RoundedCornerShape(16.dp)
                    )
                } else Modifier
            )
            .clickable {
                scope.launch {
                    repeat(4) {
                        bellRotation.animateTo(
                            25f,
                            animationSpec = tween(100)
                        )
                        bellRotation.animateTo(
                            -25f,
                            animationSpec = tween(100)
                        )
                    }

                    bellRotation.animateTo(
                        0f,
                        animationSpec = tween(100)
                    )

                    navigateTo("مرکز اعلان‌ها")
                }
            }
            .graphicsLayer {
                rotationZ = bellRotation.value
            },
        fontSize = 27.sp
    )

    if (unreadNotificationCount > 0) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    MaterialTheme.colorScheme.error,
                    CircleShape
                )
        )
    }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 10.dp)
    ) {
        Text(
            " ",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

                val bankIcon = when (activeTheme.id) {
            "royal" -> Icons.Default.AccountBalance
            "neon" -> Icons.Default.CreditCard
            "light" -> Icons.Default.AccountBalanceWallet
            "glass" -> Icons.Default.AccountBalance
            "ocean" -> Icons.Default.CreditCard
            "purple" -> Icons.Default.AccountBalanceWallet
            "forest" -> Icons.Default.AccountBalance
            "tech" -> Icons.Default.CreditCard
            else -> Icons.Default.AccountBalanceWallet
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(
                    when (activeTheme.id) {
                        "royal" -> RoundedCornerShape(14.dp)
                        "neon" -> RoundedCornerShape(18.dp)
                        else -> CircleShape
                    }
                )
                .background(activeTheme.primary.copy(alpha = 0.14f))
                .clickable {
                    val lockKey = "lock_banks"

                    if (themePreferences.getBoolean(lockKey, false)) {
                        pendingPrivatePage = "مدیریت بانک‌ها"
                        privatePinInput = ""
                        privatePinError = ""
                    } else {
                        navigateTo("مدیریت بانک‌ها")
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = bankIcon,
                contentDescription = "مدیریت بانک‌ها",
                tint = activeTheme.primary,
                modifier = Modifier.size(27.dp)
            )
        }
    }
}

if (dailyBudgetLimit > 0L) {
    val budgetRoyal = activeTheme.id == "royal"
    val budgetNeon = activeTheme.id == "neon"

    val budgetShape = when {
        budgetRoyal -> RoundedCornerShape(18.dp)
        budgetNeon -> RoundedCornerShape(28.dp)
        else -> RoundedCornerShape(20.dp)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (budgetNeon) 14.dp else 6.dp,
                shape = budgetShape,
                ambientColor = activeTheme.primary.copy(
                    alpha = if (budgetNeon) 0.45f else 0.20f
                ),
                spotColor = activeTheme.secondary.copy(alpha = 0.30f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = activeTheme.surface
        ),
        shape = budgetShape,
        border = BorderStroke(
            width = if (budgetRoyal || budgetNeon) 2.dp else 1.dp,
            color = financeThemeTextPrimary(activeTheme).copy(
                alpha = if (budgetRoyal || budgetNeon) 0.75f else 0.35f
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = when {
                            budgetRoyal -> listOf(
                                Color(0xFF38290B),
                                Color(0xFF21190F),
                                Color(0xFF100D08)
                            )
                            budgetNeon -> listOf(
                                Color(0xFF12364A),
                                Color(0xFF111B32),
                                Color(0xFF070B18)
                            )
                            else -> listOf(
                                activeTheme.surface,
                                activeTheme.background
                            )
                        }
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactHome) 8.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        budgetRoyal -> Icons.Default.AccountBalance
                        budgetNeon -> Icons.Default.Speed
                        else -> Icons.Default.PieChart
                    },
                    contentDescription = "بودجه روزانه",
                    tint = activeTheme.primary,
                    modifier = Modifier.size(27.dp)
                )

                Text(
                    "بودجه روزانه",
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "مصرف‌شده: ${budgetPercentage}٪",
                    color = budgetColor,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "سقف: ${displayMoney(dailyBudgetLimit)}",
                    color = financeThemeTextPrimary(activeTheme)
                )
            }

            LinearProgressIndicator(
                progress = { budgetProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (budgetNeon) 13.dp else 10.dp),
                color = budgetColor,
                trackColor = activeTheme.secondary.copy(alpha = 0.22f)
            )

            Text(
                if (todayExpenses >= dailyBudgetLimit) {
                    "بودجه امروز به پایان رسیده است."
                } else {
                    "مانده بودجه: ${displayMoney(dailyBudgetLimit - todayExpenses)}"
                },
                color = if (budgetPercentage >= 100) {
                    MaterialTheme.colorScheme.error
                } else {
                    financeThemeTextPrimary(activeTheme)
                },
                fontWeight = FontWeight.Medium
            )
        }
    }
}

val isRoyalTheme = activeTheme.id == "royal"
val isNeonTheme = activeTheme.id == "neon"

val balanceCardShape = when {
    isRoyalTheme -> RoundedCornerShape(18.dp)
    isNeonTheme -> RoundedCornerShape(28.dp)
    else -> RoundedCornerShape(24.dp)
}

Card(
    modifier = Modifier
        .fillMaxWidth()
        .shadow(
            elevation = if (isNeonTheme) 18.dp else 12.dp,
            shape = balanceCardShape,
            ambientColor = activeTheme.primary.copy(
                alpha = if (isNeonTheme) 0.65f else 0.40f
            ),
            spotColor = activeTheme.secondary.copy(alpha = 0.55f)
        ),
    colors = CardDefaults.cardColors(
        containerColor = Color.Transparent
    ),
    shape = balanceCardShape,
    border = BorderStroke(
        width = if (isRoyalTheme || isNeonTheme) 2.dp else 1.5.dp,
        color = financeThemeTextPrimary(activeTheme)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = when {
                        isRoyalTheme -> listOf(
                            Color(0xFF49350D),
                            Color(0xFF21190F),
                            Color(0xFF090806)
                        )
                        isNeonTheme -> listOf(
                            Color(0xFF123C50),
                            Color(0xFF10243C),
                            Color(0xFF070B18)
                        )
                        else -> listOf(
                            activeTheme.primary.copy(alpha = 0.45f),
                            activeTheme.background,
                            activeTheme.secondary.copy(alpha = 0.45f)
                        )
                    }
                )
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            when {
                                isRoyalTheme -> 62.dp
                                isNeonTheme -> 66.dp
                                else -> 58.dp
                            }
                        )
                        .background(
                            color = financeThemeTextPrimary(activeTheme).copy(
                                alpha = if (isNeonTheme) 0.22f else 0.18f
                            ),
                            shape = when {
                                isRoyalTheme -> RoundedCornerShape(16.dp)
                                isNeonTheme -> RoundedCornerShape(20.dp)
                                else -> CircleShape
                            }
                        )
                        .then(
                            if (isNeonTheme) {
                                Modifier.border(
                                    1.5.dp,
                                    activeTheme.primary.copy(alpha = 0.85f),
                                    RoundedCornerShape(20.dp)
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRoyalTheme) {
                            Icons.Default.AccountBalance
                        } else {
                            Icons.Default.AccountBalanceWallet
                        },
                        contentDescription = "کیف پول",
                        tint = activeTheme.primary,
                        modifier = Modifier.size(
                            if (isRoyalTheme || isNeonTheme) 40.dp else 36.dp
                        )
                    )
                }

                Text(
                    "موجودی کل",
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                NumberFormat.getInstance(Locale("fa", "IR"))
                    .format(income - expenses),
                color = financeThemeTextPrimary(activeTheme),
                fontSize = if (isRoyalTheme || isNeonTheme) 31.sp else 29.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "تومان",
                color = financeThemeTextPrimary(activeTheme),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

           Row(horizontalArrangement = Arrangement.spacedBy(if (compactHome) 6.dp else 10.dp)) {
    SummaryCard(
        "مجموع درآمد",
        NumberFormat.getInstance(Locale("fa", "IR")).format(income),
        activeTheme.primary,
        Modifier.weight(1f),
        activeTheme.id,
        homeCardPadding
    )

    SummaryCard(
        "مجموع هزینه",
        NumberFormat.getInstance(Locale("fa", "IR")).format(expenses),
        activeTheme.secondary,
        Modifier.weight(1f),
        activeTheme.id,
        homeCardPadding
    )
           }
                    
    
Card(
    modifier = Modifier
        .fillMaxWidth()
        .shadow(
            elevation = when {
                isNeonTheme -> 16.dp
                isRoyalTheme -> 12.dp
                else -> 5.dp
            },
            shape = when {
                isRoyalTheme -> RoundedCornerShape(18.dp)
                isNeonTheme -> RoundedCornerShape(28.dp)
                else -> RoundedCornerShape(24.dp)
            },
            ambientColor = activeTheme.primary.copy(
                alpha = if (isNeonTheme) 0.55f else 0.25f
            ),
            spotColor = activeTheme.secondary.copy(alpha = 0.35f)
        ),
    colors = CardDefaults.cardColors(
        containerColor = activeTheme.surface
    ),
    shape = when {
        isRoyalTheme -> RoundedCornerShape(18.dp)
        isNeonTheme -> RoundedCornerShape(28.dp)
        else -> RoundedCornerShape(24.dp)
    },
    border = BorderStroke(
        width = if (isRoyalTheme || isNeonTheme) 2.dp else 1.dp,
        color = financeThemeTextPrimary(activeTheme).copy(
            alpha = if (isRoyalTheme || isNeonTheme) 0.75f else 0.30f
        )
    ),
    elevation = CardDefaults.cardElevation(
        defaultElevation = 5.dp
    )
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(homeCardPadding),
        verticalArrangement = Arrangement.spacedBy(if (compactHome) 10.dp else 16.dp)
    ) {
                val performanceIcon = when (activeTheme.id) {
            "royal" -> Icons.Default.AccountBalance
            "neon" -> Icons.Default.BarChart
            "light" -> Icons.Default.TrendingUp
            "glass" -> Icons.Default.BarChart
            "ocean" -> Icons.Default.TrendingUp
            "purple" -> Icons.Default.BarChart
            "forest" -> Icons.Default.AccountBalance
            "tech" -> Icons.Default.TrendingUp
            else -> Icons.Default.BarChart
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(
                        if (compactHome) 34.dp else if (isRoyalTheme || isNeonTheme) 44.dp else 38.dp
                    )
                    .shadow(
                        elevation = if (isNeonTheme) 10.dp else if (isRoyalTheme) 6.dp else 0.dp,
                        shape = if (isRoyalTheme) RoundedCornerShape(12.dp)
                        else if (isNeonTheme) RoundedCornerShape(15.dp) else RoundedCornerShape(11.dp),
                        ambientColor = activeTheme.primary.copy(alpha = 0.45f)
                    )
                    .clip(
                        when {
                            isRoyalTheme -> RoundedCornerShape(12.dp)
                            isNeonTheme -> RoundedCornerShape(15.dp)
                            else -> RoundedCornerShape(11.dp)
                        }
                    )
                    .background(
                        when {
                            isRoyalTheme -> Color(0xFF2A210F)
                            isNeonTheme -> Color(0xFF10283A)
                            else -> activeTheme.primary.copy(alpha = 0.15f)
                        }
                    )
                    .then(
                        if (isRoyalTheme || isNeonTheme) {
                            Modifier.border(
                                1.dp,
                                activeTheme.primary.copy(alpha = 0.75f),
                                if (isRoyalTheme) RoundedCornerShape(12.dp)
                                else RoundedCornerShape(15.dp)
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = performanceIcon,
                    contentDescription = "عملکرد ماهانه",
                    tint = activeTheme.primary,
                    modifier = Modifier.size(23.dp)
                )
            }

            Text(
                "عملکرد این ماه",
                color = financeThemeTextPrimary(activeTheme),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "درآمد ماه",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 12.sp
                )

                Text(
                    NumberFormat.getInstance(Locale("fa", "IR"))
                        .format(monthlyIncome),
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "تومان",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 11.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "هزینه ماه",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 12.sp
                )

                Text(
                    NumberFormat.getInstance(Locale("fa", "IR"))
                        .format(monthlyExpenses),
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "تومان",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 11.sp
                )
            }
        }

        HorizontalDivider(
            color = financeThemeTextPrimary(activeTheme)
        )

        val maxMonthlyValue = maxOf(
            monthlyIncome,
            monthlyExpenses,
            1L
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (compactHome) 9.dp else 14.dp)
        ) {
            Text(
                "نمودار درآمد و هزینه",
                modifier = Modifier
                    .clip(
                        when (activeTheme.id) {
                            "royal" -> RoundedCornerShape(10.dp)
                            "neon" -> RoundedCornerShape(14.dp)
                            else -> RoundedCornerShape(10.dp)
                        }
                    )
                    .background(
                        when (activeTheme.id) {
                            "royal" -> Color(0xFF21190F)
                            "neon" -> Color(0xFF111B32)
                            else -> activeTheme.primary.copy(alpha = 0.08f)
                        }
                    )
                    .padding(horizontal = if (compactHome) 7.dp else 10.dp, vertical = if (compactHome) 5.dp else 7.dp),
                color = financeThemeTextPrimary(activeTheme),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "درآمد",
                        color = financeThemeTextPrimary(activeTheme),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        NumberFormat.getInstance(Locale("fa", "IR"))
                            .format(monthlyIncome) + " تومان",
                        color = financeThemeTextPrimary(activeTheme),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        (monthlyIncome.toFloat() / maxMonthlyValue.toFloat())
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            if (activeTheme.id == "royal" || activeTheme.id == "neon") 14.dp
                            else 12.dp
                        ),
                    color = activeTheme.primary,
                    trackColor = activeTheme.primary.copy(
                        alpha = if (activeTheme.id == "royal" || activeTheme.id == "neon") 0.24f else 0.12f
                    )
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "هزینه",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        NumberFormat.getInstance(Locale("fa", "IR"))
                            .format(monthlyExpenses) + " تومان",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        (monthlyExpenses.toFloat() / maxMonthlyValue.toFloat())
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            if (activeTheme.id == "royal" || activeTheme.id == "neon") 14.dp
                            else 12.dp
                        ),
                    color = activeTheme.secondary,
                    trackColor = activeTheme.secondary.copy(
                        alpha = if (activeTheme.id == "royal" || activeTheme.id == "neon") 0.24f else 0.12f
                    )
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 2.dp),
            thickness = if (isRoyalTheme || isNeonTheme) 1.2.dp else 1.dp,
            color = financeThemeTextPrimary(activeTheme).copy(
                alpha = if (isRoyalTheme || isNeonTheme) 0.48f else 0.25f
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                    .background(
                        when (activeTheme.id) {
                            "royal" -> Color(0xFF21190F)
                            "neon" -> Color(0xFF111B32)
                            else -> activeTheme.primary.copy(alpha = 0.08f)
                        },
                        when (activeTheme.id) {
                            "royal" -> RoundedCornerShape(14.dp)
                            "neon" -> RoundedCornerShape(20.dp)
                            else -> RoundedCornerShape(16.dp)
                        }
                    )
                    .then(
                        if (activeTheme.id == "royal" || activeTheme.id == "neon") {
                            Modifier.border(
                                1.dp,
                                activeTheme.primary.copy(alpha = 0.65f),
                                if (activeTheme.id == "royal") RoundedCornerShape(14.dp)
                                else RoundedCornerShape(20.dp)
                            )
                        } else Modifier
                    )
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "خالص این ماه",
                color = financeThemeTextSecondary(activeTheme),
                fontSize = 13.sp
            )

            Text(
                NumberFormat.getInstance(Locale("fa", "IR"))
                    .format(monthlyBalance) + " تومان",
                color = if (monthlyBalance >= 0) activeTheme.primary else activeTheme.secondary,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
    }
                    Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 10.dp)
) {
    val homeActions = listOf(
        Triple("ثبت درآمد", Icons.Default.AddCircle, activeTheme.primary),
        Triple("ثبت هزینه", Icons.Default.RemoveCircle, activeTheme.secondary),
        Triple("گزارش‌ها", Icons.Default.Assessment, activeTheme.primary),
        Triple("پس‌انداز", Icons.Default.Savings, activeTheme.secondary),
        Triple("ماشین‌حساب", Icons.Default.Calculate, activeTheme.primary)
    )
    homeActions.chunked(3).forEach { actionRow ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compactHome) 6.dp else 10.dp)
        ) {
            actionRow.forEach { action ->
                QuickAction(
                    action.first,
                    action.second,
                    action.third,
                    Modifier.weight(1f),
                    activeTheme.id,
                    if (compactHome) 10.dp else 13.dp
                ) {
                    navigateTo(
                        when (action.first) {
                            "گزارش‌ها" -> "گزارش‌ها و PDF"
                            else -> action.first
                        }
                    )
                }
            }
            repeat(3 - actionRow.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(if (compactHome) 7.dp else 10.dp)
) {
    val recentIcon = when (activeTheme.id) {
        "royal" -> Icons.Default.ReceiptLong
        "neon" -> Icons.Default.History
        "light" -> Icons.Default.ListAlt
        "glass" -> Icons.Default.AutoGraph
        "ocean" -> Icons.Default.Receipt
        "purple" -> Icons.Default.History
        "forest" -> Icons.Default.AccountBalanceWallet
        "tech" -> Icons.Default.Analytics
        else -> Icons.Default.ReceiptLong
    }

    val recentIconShape = when (activeTheme.id) {
        "royal" -> RoundedCornerShape(12.dp)
        "neon" -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(11.dp)
    }

    Box(
        modifier = Modifier
            .size(
                if (compactHome) 34.dp else when (activeTheme.id) {
                    "royal" -> 42.dp
                    "neon" -> 44.dp
                    else -> 38.dp
                }
            )
            .shadow(
                elevation = when (activeTheme.id) {
                    "royal" -> 8.dp
                    "neon" -> 12.dp
                    else -> 0.dp
                },
                shape = recentIconShape,
                ambientColor = activeTheme.primary.copy(alpha = 0.55f),
                spotColor = activeTheme.secondary.copy(alpha = 0.45f)
            )
            .clip(recentIconShape)
            .background(
                when (activeTheme.id) {
                    "royal" -> Color(0xFF2A210F)
                    "neon" -> Color(0xFF10283A)
                    else -> activeTheme.primary.copy(alpha = 0.15f)
                }
            )
            .then(
                if (activeTheme.id == "neon" || activeTheme.id == "royal") {
                    Modifier.border(
                        width = 1.3.dp,
                        color = financeThemeTextPrimary(activeTheme),
                        shape = recentIconShape
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = recentIcon,
            contentDescription = "تراکنش‌های اخیر",
            tint = activeTheme.primary,
            modifier = Modifier.size(
                if (compactHome) 20.dp else if (activeTheme.id == "royal" || activeTheme.id == "neon") 25.dp else 23.dp
            )
        )
    }

    Text(
        "تراکنش‌های اخیر",
        modifier = Modifier
            .clip(
                when (activeTheme.id) {
                    "royal" -> RoundedCornerShape(10.dp)
                    "neon" -> RoundedCornerShape(14.dp)
                    else -> RoundedCornerShape(10.dp)
                }
            )
            .background(
                when (activeTheme.id) {
                    "royal" -> Color(0xFF21190F)
                    "neon" -> Color(0xFF111B32)
                    else -> activeTheme.primary.copy(alpha = 0.07f)
                }
            )
            .padding(horizontal = if (compactHome) 7.dp else 10.dp, vertical = if (compactHome) 5.dp else 7.dp),
        color = financeThemeTextPrimary(activeTheme),
        fontWeight = FontWeight.Bold,
        fontSize = if (compactHome) 16.sp else 18.sp
    )
}
                    Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    listOf("همه", "درآمد", "هزینه").forEach { type ->

        val selected = transactionFilter == type

        val chipColor = when (type) {
    "درآمد" -> activeTheme.primary
    "هزینه" -> activeTheme.secondary
    else -> activeTheme.primary
        }

        FilterChip(
            selected = selected,
            onClick = {
                transactionFilter = type
            },
            label = {
                Text(
                    type,
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier.heightIn(min = if (compactHome) 36.dp else 42.dp),
            shape = when (activeTheme.id) {
                "royal" -> RoundedCornerShape(12.dp)
                "neon" -> RoundedCornerShape(16.dp)
                else -> FilterChipDefaults.shape
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = when (activeTheme.id) {
                    "royal" -> Color(0xFF49350D)
                    "neon" -> Color(0xFF103C49)
                    else -> chipColor.copy(alpha = 0.18f)
                },
                selectedLabelColor = chipColor,
                containerColor = when (activeTheme.id) {
                    "royal" -> Color(0xFF21190F)
                    "neon" -> Color(0xFF111B32)
                    else -> activeTheme.surface
                },
                labelColor = activeTheme.secondary
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = when {
                    selected && (activeTheme.id == "royal" || activeTheme.id == "neon") -> 2.dp
                    activeTheme.id == "royal" || activeTheme.id == "neon" -> 1.2.dp
                    else -> 1.dp
                },
                color = if (selected) {
                    chipColor
                } else {
                    activeTheme.primary.copy(alpha = 0.35f)
                }
            )
        )
    }
                    }
                    val filteredTransactions = transactions.filter {
    transactionFilter == "همه" || it.type == transactionFilter
}


if (transactions.isEmpty()) {
    EmptyCard(
        message = "هنوز تراکنشی ثبت نشده است.",
        activeTheme = activeTheme
    )
} else if (filteredTransactions.isEmpty()) {
    EmptyCard(
        message = if (transactionFilter == "درآمد") {
            "هنوز درآمدی ثبت نشده است."
        } else {
            "هنوز هزینه‌ای ثبت نشده است."
        },
        activeTheme = activeTheme
    )
} else {
    filteredTransactions
        .take(10)
        .forEach { item ->
            TransactionRow(
                item = item,
                activeTheme = activeTheme,
                onEdit = {
                    editing = item
                    editAmount = item.amount.toString()
                    editCategory = item.category
                    editNote = item.note
                    editError = ""
                },
                onDelete = {
                    if (confirmDelete) {
                        deleting = item
                    } else {
                        db.delete(item)
                        refresh++
                    }
                }
            )
        }
}

                } else if (page == "ثبت درآمد" || page == "ثبت هزینه") {
                    Text(page, color = financeThemeTextPrimary(activeTheme), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    TransactionForm(
    page = page,
    categories = db.getCategories(
        if (page == "ثبت درآمد") "درآمد" else "هزینه"
    ),
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onSave = { amount, category, note ->
    val transactionType =
        if (page == "ثبت درآمد") "درآمد" else "هزینه"

    db.add(transactionType, amount, category, note)
refresh++
    if (transactionType == "هزینه") {
        val today = SimpleDateFormat(
            "yyyy/MM/dd",
            Locale("fa", "IR")
        ).format(Date())

        val dailyLimit = db.getDailyLimit()

        if (dailyLimit > 0L) {
            val todayExpenses = db.all()
                .filter {
                    it.type == "هزینه" &&
                    it.date.startsWith(today)
                }
                .sumOf { it.amount }

            val percentage = (
                todayExpenses.toDouble() /
                dailyLimit.toDouble() * 100
            ).toInt().coerceAtLeast(0)

            
val alerts = db.getBudgetAlertsForPercentage(
    percentage,
    today
)

alerts.forEach { alert ->
    val data = Data.Builder()
        .putLong("alert_id", alert.id)
        .putInt("percentage", alert.percentage)
        .putString("alert_type", alert.alertType)
        .putString("sound_uri", alert.soundUri)
        .putInt("duration", alert.durationSeconds)
        .putBoolean("vibration", alert.vibration)
        .build()

    val request = OneTimeWorkRequestBuilder<BudgetAlertWorker>()
        .setInputData(data)
        .build()

    WorkManager.getInstance(context).enqueueUniqueWork(
        "budget-alert-${alert.id}-$today",
        ExistingWorkPolicy.KEEP,
        request
    )
}

        }
    }

        
    navigateTo("خانه")
})
                } else {
                   Text(page, color = financeThemeTextPrimary(activeTheme), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    when (page) {
                        "گزارش‌ها و PDF" -> {
    ReportScreen(
    transactions = monthlyTransactions,
    month = currentMonth,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onExport = {
        pdfLauncher.launch("گزارش مالی $currentMonth.pdf")
    }
)
                        }
                                                "پس‌انداز" -> {
                            SavingsScreen(db, refresh, activeTheme, cardStylePreference) {
                                refresh++
                            }
                        }
                        "قرض و بدهی" -> {
                            DebtScreen(db, refresh, activeTheme, cardStylePreference) {
                                refresh++
                            }
                        }
                        "مدیریت بانک‌ها" -> {
    BankManagementScreen(db, refresh, activeTheme, cardStylePreference) {
    refresh++
    }
                        }
                        "تنظیم پیامک بانک‌ها" -> {
    SmsBankRulesScreen(db, refresh, activeTheme) {
    refresh++
    }
                        }"ماشین‌حساب" -> {
    FinanceCalculator(
            activeTheme = activeTheme,
            cardStylePreference = cardStylePreference
        )
                        }
                                                "جستجو و تاریخچه" -> {
                            AdvancedTransactionSearch(
    transactions = transactions,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onEdit = { item ->
                                    editing = item
                                    editAmount = item.amount.toString()
                                    editCategory = item.category
                                    editNote = item.note
                                    editError = ""
                                },
                                onDelete = { item ->
                                    if (confirmDelete) {
                                        deleting = item
                                    } else {
                                        db.delete(item)
                                        refresh++
                                    }
                                }
                            )
                                                }
                        "دسته‌بندی‌ها" -> {
    CategoryManager(
    db = db,
    activeTheme = activeTheme
) {
    refresh++
    }
}
                        "سوابق تغییرات" -> {
                            TransactionAuditScreen(
                                logs = remember(refresh) { db.getTransactionAuditLogs() },
                                activeTheme = activeTheme
                            )
                        }
                        "مرکز اعلان‌ها" -> {
    val appNotifications = db.getNotifications()
    var notificationSearch by remember { mutableStateOf("") }
    var notificationFilter by remember { mutableStateOf("همه") }
    val filteredNotifications = appNotifications.filter { notification ->
        val matchesFilter = when (notificationFilter) {
            "خوانده‌نشده" -> !notification.isRead
            "خوانده‌شده" -> notification.isRead
            else -> true
        }
        val query = notificationSearch.trim()
        val matchesSearch = query.isBlank() ||
            notification.title.contains(query, ignoreCase = true) ||
            notification.message.contains(query, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy((appSectionSpacing - 2.dp).coerceAtLeast(6.dp))
){
        Text(
            "مرکز اعلان‌ها",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        val unreadCount = appNotifications.count { !it.isRead }

        Text(
            "تعداد اعلان‌ها: ${appNotifications.size} | خوانده‌نشده: $unreadCount",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = notificationSearch,
            onValueChange = { notificationSearch = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("جستجو در اعلان‌ها", color = financeThemeTextSecondary(activeTheme)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary) },
            colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("همه", "خوانده‌نشده", "خوانده‌شده").forEach { filter ->
                FilterChip(
                    selected = notificationFilter == filter,
                    onClick = { notificationFilter = filter },
                    label = { Text(filter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (unreadCount > 0) {
                OutlinedButton(
                    onClick = {
                        db.markAllNotificationsAsRead()
                        refresh++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("خواندن همه")
                }
            }
            if (appNotifications.any { it.isRead }) {
                OutlinedButton(
                    onClick = {
                        db.deleteReadNotifications()
                        refresh++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("حذف خوانده‌شده‌ها")
                }
            }
        }

        Text(
            "نمایش ${filteredNotifications.size} از ${appNotifications.size} اعلان",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )

if (appNotifications.isEmpty()) {
    EmptyCard(
        message = "هنوز اعلانی ثبت نشده است.",
        activeTheme = activeTheme
    )
} else if (filteredNotifications.isEmpty()) {
    EmptyCard(
        message = "اعلانی با این جستجو یا فیلتر پیدا نشد.",
        activeTheme = activeTheme
    )
} else {
    filteredNotifications.forEach { notification ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (activeTheme.id == "neon") 12.dp else 5.dp,
                    shape = financeThemeShape(
                        activeTheme,
                        when (cardStylePreference) {
                            "جمع‌وجور" -> 14
                            "باز" -> 24
                            else -> 19
                        }
                    ),
                    ambientColor = activeTheme.primary.copy(alpha = 0.22f)
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (activeTheme.id == "royal" || activeTheme.id == "neon") {
                    Color.Transparent
                } else activeTheme.surface
            ),
            shape = financeThemeShape(
                activeTheme,
                when (cardStylePreference) {
                    "جمع‌وجور" -> 14
                    "باز" -> 24
                    else -> 19
                }
            ),
            border = BorderStroke(
                if (activeTheme.id == "royal" || activeTheme.id == "neon") 1.5.dp else 1.dp,
                activeTheme.primary.copy(
                    alpha = if (activeTheme.id == "royal" || activeTheme.id == "neon") 0.75f else 0.30f
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        when (activeTheme.id) {
                            "royal" -> Brush.linearGradient(
                                listOf(Color(0xFF30240E), Color(0xFF17130D))
                            )
                            "neon" -> Brush.linearGradient(
                                listOf(Color(0xFF123747), Color(0xFF111B32))
                            )
                            else -> Brush.linearGradient(listOf(activeTheme.surface, activeTheme.surface))
                        }
                    )
                    .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy((appSectionSpacing - 4.dp).coerceAtLeast(4.dp))
            ) {
                Text(
                    notification.title,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Text(
                    notification.message,
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale("fa", "IR"))
                        .format(Date(notification.createdAt)),
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 11.sp
                )

                Text(
                    if (notification.isRead) {
                        "خوانده‌شده"
                    } else {
                        "خوانده‌نشده"
                    },
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 12.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            if (!notification.isRead) {
                                db.markNotificationAsRead(notification.id)
                                refresh++
                            }
                            navigateTo(notification.targetPage.ifBlank { "خانه" })
                        }
                    ) {
                        Text(
                            "مشاهده بخش",
                            color = financeThemeTextPrimary(activeTheme)
                        )
                    }

                    if (!notification.isRead) {
                        TextButton(
                            onClick = {
                                db.markNotificationAsRead(notification.id)
                                refresh++
                            }
                        ) {
                            Text(
                                "خواندم",
                                color = financeThemeTextPrimary(activeTheme)
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            db.deleteNotification(notification.id)
                            refresh++
                        }
                    ) {
                        Text(
                            "حذف",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }
                }
            }
        }
    }
}

                        }
                        }

"بودجه‌بندی" -> {
    BudgetScreen(
        db = db,
        transactions = transactions,
        activeTheme = activeTheme
    )
}

"تنظیم هشدارها" -> {
    BudgetAlertsScreen(
    db = db,
    activeTheme = activeTheme
)
}
"قفل بخش‌های خصوصی" -> {
    PrivateSectionLockScreen(
    preferences = themePreferences,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference
)
}

"تنظیمات" -> {
    SettingsScreen(
    preferences = themePreferences,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference
)
}

"شخصی‌سازی" -> {
    
AppThemeScreen(
    selectedThemeId = selectedThemeId,
    onThemeSelected = { themeId ->
        selectedThemeId = themeId
        themePreferences.edit()
            .putString("theme_id", themeId)
            .apply()
    },
    selectedIconId = selectedIconId,
    onIconSelected = { iconId ->
        selectedIconId = iconId
        themePreferences.edit()
            .putString("icon_id", iconId)
            .apply()
        applyLauncherIcon(context, iconId)
    },
    activeTheme = activeTheme
)

}
"پشتیبانی هوشمند" -> {
    SmartSupportScreen(
        activeTheme = activeTheme,
        onNavigate = navigateTo
    )
}
"پشتیبان‌گیری" -> {
    BackupScreen(
    message = backupMessage,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onCreateBackup = {
        backupMessage = ""
        backupLauncher.launch("ModiriatMali_Backup.zip")
    },
    onRestore = {
        backupMessage = ""
        restoreLauncher.launch(
            arrayOf("*/*")
        )
    }
)
}

else -> EmptyCard(
    message = "این بخش هنوز در دست ساخت است. اطلاعات مالی شما در این نسخه در بخش ثبت تراکنش‌ها ذخیره می‌شود.",
    activeTheme = activeTheme
)                  
    
                    }
                }
            }

            
editing?.let { item ->
    AlertDialog(
        onDismissRequest = { editing = null },
        title = {
            Text(
                "ویرایش تراکنش",
                color = financeThemeTextPrimary(activeTheme)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (item.type == "درآمد") "نوع: درآمد" else "نوع: هزینه",
                    color = financeThemeTextSecondary(activeTheme)
                )

                OutlinedTextField(
                    value = editAmount,
                    onValueChange = {
                        editAmount = toEnglishDigits(it).filter(Char::isDigit)
                        editError = ""
                    },
                    label = { Text("مبلغ به تومان") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                OutlinedTextField(
                    value = editCategory,
                    onValueChange = {
                        editCategory = it
                        editError = ""
                    },
                    label = { Text("دسته یا دلیل") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                OutlinedTextField(
                    value = editNote,
                    onValueChange = { editNote = it },
                    label = { Text("توضیحات") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                if (editError.isNotBlank()) {
                    Text(editError, color = Red)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = editAmount.toLongOrNull()
                    when {
                        amount == null || amount <= 0 ->
                            editError = "مبلغ معتبر وارد کن."

                        editCategory.isBlank() ->
                            editError = "دسته یا دلیل را وارد کن."

                        else -> {
                            db.update(
                                item.copy(
                                    amount = amount,
                                    category = editCategory.trim(),
                                    note = editNote.trim()
                                )
                            )
                            refresh++
                            editing = null
                        }
                    }
                }
            ) {
                Text("ذخیره تغییرات", color = financeThemeTextPrimary(activeTheme))
            }
        },
        dismissButton = {
            TextButton(onClick = { editing = null }) {
                Text("انصراف", color = financeThemeTextSecondary(activeTheme))
            }
        },
        containerColor = activeTheme.surface,
        titleContentColor = financeThemeTextPrimary(activeTheme),
        textContentColor = financeThemeTextSecondary(activeTheme),
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(24.dp)
    )
}

deleting?.let { item ->
    AlertDialog(
        onDismissRequest = { deleting = null },
        title = {
            Text("حذف تراکنش", color = Red)
        },
        text = {
            Text(
                "از حذف این ${item.type} به مبلغ ${displayMoney(item.amount)} مطمئنی؟ این کار قابل بازگشت نیست.",
                color = financeThemeTextSecondary(activeTheme)
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    db.delete(item)
                    refresh++
                    deleting = null
                }
            ) {
                Text("بله، حذف شود", color = Red)
            }
        },
        dismissButton = {
            TextButton(onClick = { deleting = null }) {
                Text("انصراف", color = financeThemeTextPrimary(activeTheme))
            }
        },
        containerColor = activeTheme.surface,
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(24.dp)
    )
}
        }
    }
}
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionForm(
    page: String,
    categories: List<String>,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onSave: (Long, String, String) -> Unit
) {
    val formSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 12.dp
    }
    val formInnerPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 6.dp
        "باز" -> 14.dp
        else -> 10.dp
    }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    OutlinedTextField(
        value = amountText,
        onValueChange = {
            amountText = toEnglishDigits(it).filter(Char::isDigit)
            error = ""
        },
        label = {
            Text("مبلغ به تومان", color = financeThemeTextSecondary(activeTheme))
        },
        modifier = Modifier.fillMaxWidth().padding(bottom = formSpacing - 4.dp),
        shape = financeThemeShape(activeTheme, 16),
        colors = fieldColors,
        singleLine = true
    )

    Box(Modifier.fillMaxWidth().padding(bottom = formSpacing - 4.dp)) {
        OutlinedTextField(
            value = category,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(
                    if (page == "ثبت درآمد") "دسته درآمد" else "دسته هزینه",
                    color = financeThemeTextSecondary(activeTheme)
                )
            },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = "انتخاب دسته",
                        tint = activeTheme.primary
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = financeThemeShape(activeTheme, 16),
            colors = fieldColors,
            singleLine = true
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = activeTheme.surface
        ) {
            categories.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            item,
                            color = financeThemeTextPrimary(activeTheme)
                        )
                    },
                    onClick = {
                        category = item
                        customCategory = ""
                        expanded = false
                        error = ""
                    }
                )
            }
        }
    }

    if (category == "سایر") {
        OutlinedTextField(
            value = customCategory,
            onValueChange = {
                customCategory = it
                error = ""
            },
            label = {
                Text("نام دسته دلخواه", color = financeThemeTextSecondary(activeTheme))
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = formSpacing - 4.dp),
            colors = fieldColors,
            singleLine = true
        )
    }

    OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = {
            Text("توضیحات (اختیاری)", color = financeThemeTextSecondary(activeTheme))
        },
        modifier = Modifier.fillMaxWidth().padding(bottom = formSpacing - 4.dp),
        shape = financeThemeShape(activeTheme, 16),
        colors = fieldColors
    )

    if (error.isNotBlank()) {
        Text(error, color = Red)
    }

    Button(
        onClick = {
            val amount = amountText.toLongOrNull()
            val finalCategory =
                if (category == "سایر") customCategory.trim() else category

            when {
                amount == null || amount <= 0 ->
                    error = "مبلغ معتبر وارد کن."

                category.isBlank() ->
                    error = "لطفاً یک دسته انتخاب کن."

                finalCategory.isBlank() ->
                    error = "نام دسته دلخواه را وارد کن."

                else -> onSave(amount, finalCategory, note.trim())
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = financeThemeShape(activeTheme, 18),
        colors = ButtonDefaults.buttonColors(
            containerColor = activeTheme.primary,
            contentColor = financeThemeOnPrimary(activeTheme)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 5.dp
        )
    ) {
        Text(
            "ذخیره تراکنش",
            fontWeight = FontWeight.Bold
        )
    }

    Text(
        "مبلغ‌ها به تومان ثبت می‌شوند و روی همین گوشی ذخیره می‌مانند.",
        color = financeThemeTextSecondary(activeTheme),
        fontSize = 12.sp
    )
}

@Composable
private fun TransactionAuditScreen(
    logs: List<TransactionAuditLog>,
    activeTheme: AppThemePreset
) {
    var searchText by remember { mutableStateOf("") }
    var selectedAction by remember { mutableStateOf("همه") }
    val visibleLogs = logs.filter { log ->
        val matchesAction = selectedAction == "همه" || log.action == selectedAction
        val query = searchText.trim()
        val matchesSearch = query.isBlank() ||
            log.transactionType.contains(query, ignoreCase = true) ||
            log.oldCategory.contains(query, ignoreCase = true) ||
            log.newCategory.contains(query, ignoreCase = true) ||
            log.oldNote.contains(query, ignoreCase = true) ||
            log.newNote.contains(query, ignoreCase = true) ||
            log.transactionDate.contains(query)
        matchesAction && matchesSearch
    }
    val formatter = NumberFormat.getInstance(Locale("fa", "IR"))
    val dateFormatter = remember {
        SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale("fa", "IR"))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "سوابق تغییرات تراکنش‌ها",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "ثبت، ویرایش و حذف تراکنش‌ها به‌صورت محلی روی گوشی نگهداری می‌شود.",
            color = financeThemeTextSecondary(activeTheme),
            fontSize = 12.sp
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("کل رویدادها", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(formatter.format(logs.size), color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("نتایج فیلتر", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(formatter.format(visibleLogs.size), color = activeTheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("جست‌وجو در دسته، توضیحات یا تاریخ", color = financeThemeTextSecondary(activeTheme)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary) },
            colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("همه", "ثبت", "ویرایش", "حذف").forEach { action ->
                FilterChip(
                    selected = selectedAction == action,
                    onClick = { selectedAction = action },
                    label = { Text(action) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }
        if (visibleLogs.isEmpty()) {
            EmptyCard(
                message = if (logs.isEmpty()) "هنوز سابقه‌ای برای تراکنش‌ها ثبت نشده است." else "موردی با این فیلتر پیدا نشد.",
                activeTheme = activeTheme
            )
        } else {
            visibleLogs.forEach { log ->
                val actionColor = when (log.action) {
                    "حذف" -> financeThemeExpenseColor(activeTheme)
                    "ثبت" -> financeThemeIncomeColor(activeTheme)
                    else -> activeTheme.primary
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                    shape = financeThemeShape(activeTheme, 16),
                    border = androidx.compose.foundation.BorderStroke(1.dp, actionColor.copy(alpha = 0.35f))
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${log.action} تراکنش ${log.transactionType}",
                                color = actionColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                dateFormatter.format(Date(log.changedAt)),
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 11.sp
                            )
                        }
                        if (log.action == "ویرایش") {
                            Text(
                                "${formatter.format(log.oldAmount ?: 0L)} ← ${formatter.format(log.newAmount ?: 0L)} تومان",
                                color = financeThemeTextPrimary(activeTheme)
                            )
                            Text(
                                "دسته: ${log.oldCategory} ← ${log.newCategory}",
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 12.sp
                            )
                            if (log.oldNote != log.newNote) {
                                Text(
                                    "توضیحات قبلی: ${log.oldNote.ifBlank { "بدون توضیح" }}",
                                    color = financeThemeTextSecondary(activeTheme),
                                    fontSize = 12.sp
                                )
                                Text(
                                    "توضیحات جدید: ${log.newNote.ifBlank { "بدون توضیح" }}",
                                    color = financeThemeTextSecondary(activeTheme),
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            val amount = log.newAmount ?: log.oldAmount ?: 0L
                            val category = log.newCategory.ifBlank { log.oldCategory }
                            Text(
                                "${formatter.format(amount)} تومان • دسته: $category",
                                color = financeThemeTextPrimary(activeTheme)
                            )
                            val note = log.newNote.ifBlank { log.oldNote }
                            if (note.isNotBlank()) {
                                Text(note, color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                            }
                        }
                        Text(
                            "تاریخ تراکنش: ${log.transactionDate}",
                            color = financeThemeTextSecondary(activeTheme),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryManager(
    db: FinanceDb,
    activeTheme: AppThemePreset,
    onChanged: () -> Unit
) {
    var type by remember { mutableStateOf("هزینه") }
    var refresh by remember { mutableIntStateOf(0) }
    var newName by remember { mutableStateOf("") }
    var editingName by remember { mutableStateOf<String?>(null) }
    var editText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var categorySearch by remember { mutableStateOf("") }
    var categorySort by remember { mutableStateOf("الفبایی") }

    val categories = remember(type, refresh) { db.getCategories(type) }
    val categoryTransactions = remember(type, refresh) {
        db.all().filter { it.type == type }
    }
    val categoryUsage = remember(categoryTransactions) {
        categoryTransactions.groupBy { it.category }.mapValues { (_, items) ->
            items.size to items.sumOf { it.amount }
        }
    }
    val totalCategoryTransactions = categoryTransactions.size
    val totalCategoryAmount = categoryTransactions.sumOf { it.amount }
    val visibleCategories = remember(categories, categorySearch, categorySort, categoryUsage) {
        val filtered = categories.filter {
            categorySearch.isBlank() || it.contains(categorySearch.trim(), ignoreCase = true)
        }
        when (categorySort) {
            "پراستفاده‌ترین" -> filtered.sortedByDescending { categoryUsage[it]?.first ?: 0 }
            "بیشترین مبلغ" -> filtered.sortedByDescending { categoryUsage[it]?.second ?: 0L }
            else -> filtered.sortedBy { it }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("هزینه", "درآمد").forEach { itemType ->
                Button(
                    onClick = {
                        type = itemType
                        message = ""
                        categorySearch = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (type == itemType) activeTheme.primary else activeTheme.surface,
                        contentColor = if (type == itemType) financeThemeOnPrimary(activeTheme) else financeThemeTextSecondary(activeTheme)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("دسته‌های $itemType")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("خلاصه دسته‌های $type", color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                Text(
                    "${categories.size} دسته  •  $totalCategoryTransactions تراکنش",
                    color = financeThemeTextSecondary(activeTheme)
                )
                Text(
                    "${NumberFormat.getInstance(Locale("fa", "IR")).format(totalCategoryAmount)} تومان گردش ثبت‌شده",
                    color = activeTheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it; message = "" },
            label = { Text("نام دسته جدید", color = financeThemeTextSecondary(activeTheme)) },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            singleLine = true
        )

        Button(
            onClick = {
                if (newName.isBlank()) {
                    message = "نام دسته را وارد کن."
                } else if (db.addCategory(type, newName.trim())) {
                    newName = ""
                    refresh++
                    onChanged()
                    message = "دسته جدید اضافه شد."
                } else {
                    message = "این دسته قبلاً وجود دارد."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeTheme.primary,
                contentColor = financeThemeOnPrimary(activeTheme)
            )
        ) {
            Text("افزودن دسته")
        }

        OutlinedTextField(
            value = categorySearch,
            onValueChange = { categorySearch = it },
            label = { Text("جست‌وجوی دسته‌ها", color = financeThemeTextSecondary(activeTheme)) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            singleLine = true
        )

        Text("مرتب‌سازی دسته‌ها", color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("الفبایی", "پراستفاده‌ترین", "بیشترین مبلغ").forEach { sort ->
                FilterChip(
                    selected = categorySort == sort,
                    onClick = { categorySort = sort },
                    label = { Text(sort) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        if (message.isNotBlank()) {
            Text(message, color = financeThemeTextPrimary(activeTheme))
        }

        Text(
            "فهرست دسته‌های $type (${visibleCategories.size})",
            color = financeThemeTextPrimary(activeTheme),
            fontWeight = FontWeight.Bold
        )

        if (visibleCategories.isEmpty()) {
            Text("دسته‌ای با این نام پیدا نشد.", color = financeThemeTextSecondary(activeTheme))
        }

        visibleCategories.forEach { name ->
            val usage = categoryUsage[name]?.first ?: 0
            val amount = categoryUsage[name]?.second ?: 0L
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 18),
                border = androidx.compose.foundation.BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                            Text(
                                "$usage تراکنش ثبت‌شده",
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = {
                            editingName = name
                            editText = name
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "ویرایش", tint = activeTheme.primary)
                        }
                        IconButton(onClick = {
                            if (name == "سایر") {
                                message = "دسته «سایر» قابل حذف نیست."
                            } else if (usage > 0) {
                                message = "این دسته در $usage تراکنش استفاده شده؛ برای حفظ سوابق، ابتدا آن را تغییر نام بده."
                            } else if (db.deleteCategory(type, name)) {
                                refresh++
                                onChanged()
                                message = "دسته حذف شد."
                            } else {
                                message = "حذف دسته انجام نشد."
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = financeThemeExpenseColor(activeTheme))
                        }
                    }
                    if (usage > 0) {
                        Text(
                            "${NumberFormat.getInstance(Locale("fa", "IR")).format(amount)} تومان",
                            color = activeTheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    editingName?.let { oldName ->
        AlertDialog(
            onDismissRequest = { editingName = null },
            title = { Text("تغییر نام دسته", color = financeThemeTextPrimary(activeTheme)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("نام جدید", color = financeThemeTextSecondary(activeTheme)) },
                        colors = fieldColors,
                        singleLine = true
                    )
                    Text(
                        "با تغییر نام، دسته تراکنش‌های قبلی هم به‌روزرسانی می‌شود.",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editText.isBlank()) {
                        message = "نام جدید را وارد کن."
                    } else if (db.renameCategory(type, oldName, editText.trim())) {
                        refresh++
                        onChanged()
                        message = "نام دسته و تراکنش‌های مرتبط تغییر کرد."
                        editingName = null
                    } else {
                        message = "تغییر نام انجام نشد؛ شاید نام تکراری باشد."
                    }
                }) {
                    Text("ذخیره", color = financeThemeTextPrimary(activeTheme))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingName = null }) {
                    Text("انصراف", color = financeThemeTextSecondary(activeTheme))
                }
            },
            containerColor = activeTheme.surface
        )
    }
}

@Composable
private fun AdvancedTransactionSearch(
    transactions: List<MoneyTransaction>,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onEdit: (MoneyTransaction) -> Unit,
    onDelete: (MoneyTransaction) -> Unit
 ) {
    val searchSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 12.dp
    }
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var categoryText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    var minAmount by remember { mutableStateOf("") }
    var maxAmount by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("همه") }
    var selectedPeriod by remember { mutableStateOf("همه زمان‌ها") }
    var selectedSort by remember { mutableStateOf("جدیدترین") }
    val todayForSearch = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR")).format(Date())
    val currentMonthForSearch = todayForSearch.substringBeforeLast("/")

    val filtered = transactions.filter { item ->
        val query = searchText.trim()
        val categoryQuery = categoryText.trim()
        val dateQuery = dateText.trim()

        val min = toEnglishDigits(minAmount).toLongOrNull()
        val max = toEnglishDigits(maxAmount).toLongOrNull()

        val matchesType =
            selectedType == "همه" || item.type == selectedType

        val matchesSearch =
            query.isBlank() ||
            item.category.contains(query, ignoreCase = true) ||
            item.note.contains(query, ignoreCase = true) ||
            item.amount.toString().contains(toEnglishDigits(query)) ||
            item.date.contains(query)

        val matchesCategory =
            categoryQuery.isBlank() ||
            item.category.contains(categoryQuery, ignoreCase = true)

        val matchesDate =
            dateQuery.isBlank() || item.date.contains(dateQuery)
        val matchesPeriod = when (selectedPeriod) {
            "امروز" -> item.date.startsWith(todayForSearch)
            "ماه جاری" -> item.date.startsWith(currentMonthForSearch)
            else -> true
        }

        val matchesMin = min == null || item.amount >= min
        val matchesMax = max == null || item.amount <= max

        matchesType && matchesSearch &&
            matchesCategory && matchesDate && matchesPeriod &&
            matchesMin && matchesMax
    }.let { result ->
        when (selectedSort) {
            "قدیمی‌ترین" -> result.sortedBy { it.date }
            "بیشترین مبلغ" -> result.sortedByDescending { it.amount }
            "کمترین مبلغ" -> result.sortedBy { it.amount }
            else -> result.sortedByDescending { it.date }
        }
    }

    val filteredIncome = filtered.filter { it.type == "درآمد" }.sumOf { it.amount }
    val filteredExpenses = filtered.filter { it.type == "هزینه" }.sumOf { it.amount }
    val filteredBalance = filteredIncome - filteredExpenses
    val filteredCategoryTotals = filtered
        .groupBy { it.category }
        .mapValues { (_, items) ->
            items.sumOf { it.amount }
        }
        .toList()
        .sortedByDescending { it.second }
        .take(5)
    val filteredCategoryMaximum = filteredCategoryTotals.maxOfOrNull { it.second } ?: 0L

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(searchSpacing)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = {
                Text(
                    "جست‌وجو در مبلغ، توضیحات و دسته",
                    color = financeThemeTextSecondary(activeTheme)
                )
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = searchSpacing - 4.dp),
            singleLine = true,
            colors = fieldColors
        )

        Text(
            "نوع تراکنش",
            color = financeThemeTextPrimary(activeTheme),
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy((searchSpacing - 4.dp).coerceAtLeast(4.dp))
        ) {
            listOf("همه", "درآمد", "هزینه").forEach { type ->
                Button(
                    onClick = { selectedType = type },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedType == type)
                            activeTheme.primary
                        else
                            activeTheme.surface,
                        contentColor = if (selectedType == type)
                            financeThemeOnPrimary(activeTheme)
                        else
                            financeThemeTextSecondary(activeTheme)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(type)
                }
            }
        }

        OutlinedTextField(
            value = categoryText,
            onValueChange = { categoryText = it },
            label = {
                Text("فیلتر دسته‌بندی", color = financeThemeTextSecondary(activeTheme))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors
        )

        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = {
                Text(
                    "تاریخ (مثلاً ۱۴۰۵/۰۸)",
                    color = financeThemeTextSecondary(activeTheme)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors
        )

        Text("فیلتر سریع تاریخ", color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("همه زمان‌ها", "امروز", "ماه جاری").forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { selectedPeriod = period },
                    label = { Text(period) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy((searchSpacing - 4.dp).coerceAtLeast(4.dp))
        ) {
            OutlinedTextField(
                value = minAmount,
                onValueChange = {
                    minAmount = toEnglishDigits(it).filter(Char::isDigit)
                },
                label = {
                    Text("حداقل مبلغ", color = financeThemeTextSecondary(activeTheme))
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = fieldColors
            )

            OutlinedTextField(
                value = maxAmount,
                onValueChange = {
                    maxAmount = toEnglishDigits(it).filter(Char::isDigit)
                },
                label = {
                    Text("حداکثر مبلغ", color = financeThemeTextSecondary(activeTheme))
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = fieldColors
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "ترتیب نمایش",
                color = financeThemeTextPrimary(activeTheme),
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = {
                    searchText = ""
                    categoryText = ""
                    dateText = ""
                    minAmount = ""
                    maxAmount = ""
                    selectedType = "همه"
                    selectedPeriod = "همه زمان‌ها"
                    selectedSort = "جدیدترین"
                }
            ) {
                Text("پاک‌کردن فیلترها", color = activeTheme.primary)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf("جدیدترین", "قدیمی‌ترین", "بیشترین مبلغ", "کمترین مبلغ").forEach { sort ->
                FilterChip(
                    selected = selectedSort == sort,
                    onClick = { selectedSort = sort },
                    label = { Text(sort) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 18),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "خلاصه نتایج فیلترشده",
                    color = financeThemeTextPrimary(activeTheme),
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("درآمد", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                        Text(
                            NumberFormat.getInstance(Locale("fa", "IR")).format(filteredIncome),
                            color = financeThemeIncomeColor(activeTheme),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("هزینه", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                        Text(
                            NumberFormat.getInstance(Locale("fa", "IR")).format(filteredExpenses),
                            color = financeThemeExpenseColor(activeTheme),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(color = financeThemeTextSecondary(activeTheme).copy(alpha = 0.25f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مانده", color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                    Text(
                        NumberFormat.getInstance(Locale("fa", "IR")).format(filteredBalance) + " تومان",
                        color = if (filteredBalance >= 0) financeThemeIncomeColor(activeTheme) else financeThemeExpenseColor(activeTheme),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (filteredCategoryTotals.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 18),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "پنج دسته پرتکرار در نتایج",
                        color = financeThemeTextPrimary(activeTheme),
                        fontWeight = FontWeight.Bold
                    )
                    filteredCategoryTotals.forEachIndexed { index, entry ->
                        val share = if (filteredCategoryMaximum > 0L) {
                            (entry.second.toFloat() / filteredCategoryMaximum.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${index + 1}. ${entry.first}", color = financeThemeTextPrimary(activeTheme))
                                Text(
                                    NumberFormat.getInstance(Locale("fa", "IR")).format(entry.second) + " تومان",
                                    color = financeThemeTextSecondary(activeTheme),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { share },
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                color = activeTheme.primary,
                                trackColor = activeTheme.secondary.copy(alpha = 0.16f)
                            )
                        }
                    }
                }
            }
        }

        Text(
            "تعداد نتایج: ${filtered.size}",
            color = financeThemeTextPrimary(activeTheme),
            fontWeight = FontWeight.Bold
        )

        if (filtered.isEmpty()) {
            EmptyCard(
                message = "تراکنشی با این مشخصات پیدا نشد.",
                activeTheme = activeTheme
            )
        } else {
            filtered.forEach { item ->
                TransactionRow(
                    item = item,
                    activeTheme = activeTheme,
                    cardStylePreference = cardStylePreference,
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}
@Composable
private fun SummaryCard(
    title: String,
    amount: String,
    color: Color,
    modifier: Modifier,
    themeId: String,
    cardPadding: Dp = 16.dp
) {
    val isIncome = title.contains("درآمد")
    val isRoyal = themeId == "royal"
    val isNeon = themeId == "neon"
    val isLight = themeId == "light" || themeId == "ocean"
    val isGlass = themeId == "glass"
    val isOcean = themeId == "ocean"
    val isPurple = themeId == "purple"
    val isForest = themeId == "forest"
    val isTech = themeId == "tech"
    val isExpressive = isOcean || isPurple || isForest || isTech
    val cardShape = when {
        isRoyal -> financeThemeShape(themeId, 18)
        isNeon -> financeThemeShape(themeId, 28)
        isLight -> financeThemeShape(themeId, 16)
        isGlass -> financeThemeShape(themeId, 30)
        isOcean -> financeThemeShape(themeId, 26)
        isPurple -> financeThemeShape(themeId, 32)
        isForest -> financeThemeShape(themeId, 14)
        isTech -> financeThemeShape(themeId, 8)
        else -> financeThemeShape(themeId, 24)
    }

    Card(
        modifier = modifier.shadow(
            elevation = when {
                isNeon -> 16.dp
                isGlass -> 18.dp
                isOcean -> 14.dp
                isPurple -> 20.dp
                isForest -> 7.dp
                isTech -> 17.dp
                isLight -> 3.dp
                else -> 10.dp
            },
            shape = cardShape,
            ambientColor = color.copy(alpha = if (isNeon || isGlass) 0.45f else 0.20f),
            spotColor = color.copy(alpha = if (isGlass) 0.55f else 0.35f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = cardShape,
        border = BorderStroke(
            width = when {
                isRoyal || isNeon -> 2.dp
                isGlass -> 1.5.dp
                isExpressive -> 1.8.dp
                else -> 1.dp
            },
            color = color.copy(alpha = if (isRoyal || isNeon || isGlass) 0.90f else 0.45f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        if (isRoyal) {
                            listOf(
                                Color(0xFF3A2A0A),
                                Color(0xFF17120A),
                                Color(0xFF090806)
                            )
                        } else if (isNeon) {
                            listOf(
                                Color(0xFF12364A),
                                Color(0xFF101D35),
                                Color(0xFF070B18)
                            )
                        } else if (isLight) {
                            listOf(Color(0xFFFFFFFF), Color(0xFFF2F8F3), Color(0xFFE7F2E9))
                        } else if (isGlass) {
                            listOf(
                                Color(0xFF40336D).copy(alpha = 0.96f),
                                Color(0xFF29264F).copy(alpha = 0.98f),
                                Color(0xFF171D3C)
                            )
                        } else if (isExpressive) {
                            when {
                                isOcean -> listOf(Color(0xFF147D8A), Color(0xFF10516A), Color(0xFF09283D))
                                isPurple -> listOf(Color(0xFF70439A), Color(0xFF41265F), Color(0xFF211637))
                                isForest -> listOf(Color(0xFF596B18), Color(0xFF2C3918), Color(0xFF151D12))
                                else -> listOf(Color(0xFF2456B5), Color(0xFF29236F), Color(0xFF11152F))
                            }
                        } else {
                            listOf(
                                color.copy(alpha = 0.80f),
                                color.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        }
                    )
                )
                .padding(cardPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isRoyal || isNeon) 44.dp else 38.dp)
                        .clip(
                            when {
                                isRoyal -> financeThemeShape(themeId, 12)
                                isNeon -> financeThemeShape(themeId, 15)
                                else -> CircleShape
                            }
                        )
                        .background(
                            when {
                                isRoyal -> Color(0xFF2A210F)
                                isNeon -> Color(0xFF10283A)
                                else -> color.copy(alpha = 0.16f)
                            }
                        )
                        .then(
                            if (isRoyal || isNeon) {
                                Modifier.border(
                                    1.dp,
                                    color.copy(alpha = 0.80f),
                                    if (isRoyal) financeThemeShape(themeId, 12)
                                    else financeThemeShape(themeId, 15)
                                )
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) {
                            Icons.Default.TrendingUp
                        } else {
                            Icons.Default.TrendingDown
                        },
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(if (isRoyal || isNeon) 28.dp else 25.dp)
                    )
                }

                Text(
                    title,
                    color = financeThemeCardText(themeId),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    amount,
                    color = financeThemeCardText(themeId),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "تومان",
                    color = color,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier,
    themeId: String,
    cardPadding: Dp = 16.dp,
    onClick: () -> Unit
) {
    val isIncome = label.contains("درآمد")
    val isRoyal = themeId == "royal"
    val isNeon = themeId == "neon"
    val isLight = themeId == "light" || themeId == "ocean"
    val isGlass = themeId == "glass"
    val isOcean = themeId == "ocean"
    val isPurple = themeId == "purple"
    val isForest = themeId == "forest"
    val isTech = themeId == "tech"
    val isExpressive = isOcean || isPurple || isForest || isTech

    val displayIcon = when {
        isRoyal && isIncome -> Icons.Default.AccountBalance
        isRoyal && !isIncome -> Icons.Default.ReceiptLong
        isNeon && isIncome -> Icons.Default.Paid
        isNeon && !isIncome -> Icons.Default.CreditCard
        isLight && isIncome -> Icons.Default.Savings
        isLight && !isIncome -> Icons.Default.ShoppingCart
        isGlass && isIncome -> Icons.Default.AutoAwesome
        isGlass && !isIncome -> Icons.Default.Diamond
        isOcean && isIncome -> Icons.Default.Sailing
        isOcean -> Icons.Default.Waves
        isPurple && isIncome -> Icons.Default.Favorite
        isPurple -> Icons.Default.Palette
        isForest && isIncome -> Icons.Default.Eco
        isForest -> Icons.Default.Park
        isTech && isIncome -> Icons.Default.Memory
        isTech -> Icons.Default.DeveloperBoard
        else -> icon
    }

    val cardShape = when {
        isRoyal -> financeThemeShape(themeId, 18)
        isNeon -> financeThemeShape(themeId, 28)
        isLight -> financeThemeShape(themeId, 16)
        isGlass -> financeThemeShape(themeId, 30)
        isOcean -> financeThemeShape(themeId, 26)
        isPurple -> financeThemeShape(themeId, 32)
        isForest -> financeThemeShape(themeId, 14)
        isTech -> financeThemeShape(themeId, 8)
        else -> financeThemeShape(themeId, 24)
    }

    val backgroundColors = when {
        isRoyal -> listOf(
            Color(0xFF49350D),
            Color(0xFF21190F),
            Color(0xFF100D08)
        )
        isNeon -> listOf(
            Color(0xFF123C50),
            Color(0xFF10243C),
            Color(0xFF081326)
        )
        isLight -> listOf(Color(0xFFFFFFFF), Color(0xFFF0F7F1), Color(0xFFE5F0E7))
        isGlass -> listOf(Color(0xFF44366F), Color(0xFF29264F), Color(0xFF182044))
        isOcean -> listOf(Color(0xFF147D8A), Color(0xFF10516A), Color(0xFF09283D))
        isPurple -> listOf(Color(0xFF70439A), Color(0xFF41265F), Color(0xFF211637))
        isForest -> listOf(Color(0xFF596B18), Color(0xFF2C3918), Color(0xFF151D12))
        isTech -> listOf(Color(0xFF2456B5), Color(0xFF29236F), Color(0xFF11152F))
        else -> listOf(
            tint.copy(alpha = 0.80f),
            tint.copy(alpha = 0.55f),
            tint.copy(alpha = 0.80f)
        )
    }

    Card(
        modifier = modifier
            .shadow(
                elevation = when {
                    isNeon -> 16.dp
                    isGlass -> 17.dp
                    isOcean -> 14.dp
                    isPurple -> 19.dp
                    isForest -> 7.dp
                    isTech -> 17.dp
                    isLight -> 3.dp
                    else -> 10.dp
                },
                shape = cardShape,
                ambientColor = tint.copy(alpha = if (isLight) 0.12f else 0.40f),
                spotColor = tint
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = cardShape,
        border = BorderStroke(
            if (isRoyal || isNeon || isGlass || isExpressive) 1.8.dp else 1.dp,
            tint.copy(alpha = if (isLight) 0.35f else 0.9f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(backgroundColors)
                )
                .padding(
                    vertical = (cardPadding + 4.dp).coerceIn(12.dp, 26.dp),
                    horizontal = (cardPadding * 0.75f).coerceIn(8.dp, 18.dp)
                )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isRoyal || isNeon || isExpressive) 54.dp else 48.dp)
                        .background(
                            if (isRoyal) Color(0xFF3B2C0D)
                            else if (isNeon) Color(0xFF103C49)
                            else tint.copy(alpha = 0.18f),
                            when {
                                isRoyal -> financeThemeShape(themeId, 16)
                                isNeon -> financeThemeShape(themeId, 22)
                                isOcean -> financeThemeShape(themeId, 24)
                                isPurple -> CircleShape
                                isForest -> financeThemeShape(themeId, 12)
                                isTech -> financeThemeShape(themeId, 6)
                                else -> CircleShape
                            }
                        )
                        .then(
                            if (isNeon || isExpressive) {
                                Modifier.border(
                                    1.5.dp,
                                    tint.copy(alpha = 0.85f),
                                    when {
                                        isTech -> financeThemeShape(themeId, 6)
                                        isForest -> financeThemeShape(themeId, 12)
                                        isOcean -> financeThemeShape(themeId, 24)
                                        else -> CircleShape
                                    }
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = displayIcon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(
                            if (isRoyal || isNeon || isExpressive) 36.dp else 30.dp
                        )
                    )
                }

                Text(
                    label,
                    color = financeThemeCardText(themeId),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TransactionRow(
    item: MoneyTransaction,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onEdit: () -> Unit,
    onDelete: () -> Unit
 ) {
    val rowPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 9.dp
        "باز" -> 20.dp
        else -> 14.dp
    }
    val rowSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 4.dp
        "باز" -> 11.dp
        else -> 7.dp
    }
    val isIncome = item.type == "درآمد"
    val isRoyal = activeTheme.id == "royal"
    val isNeon = activeTheme.id == "neon"
    val isLight = activeTheme.id == "light"
    val isGlass = activeTheme.id == "glass"
    val isOcean = activeTheme.id == "ocean"
    val isPurple = activeTheme.id == "purple"
    val isForest = activeTheme.id == "forest"
    val isTech = activeTheme.id == "tech"
    val isExpressive = isOcean || isPurple || isForest || isTech

    val accent = if (isIncome) activeTheme.primary else activeTheme.secondary
    val accentBackground = when {
        isRoyal && isIncome -> Color(0xFF3B2C0D)
        isRoyal -> Color(0xFF302018)
        isNeon && isIncome -> Color(0xFF103C49)
        isNeon -> Color(0xFF302044)
        isLight -> accent.copy(alpha = 0.10f)
        isGlass -> accent.copy(alpha = 0.24f)
        isOcean -> accent.copy(alpha = 0.22f)
        isPurple -> accent.copy(alpha = 0.25f)
        isForest -> accent.copy(alpha = 0.16f)
        isTech -> accent.copy(alpha = 0.24f)
        else -> accent.copy(alpha = 0.12f)
    }
    val cardShape = when {
        isRoyal -> financeThemeShape(activeTheme, 16)
        isNeon -> financeThemeShape(activeTheme, 22)
        isLight -> financeThemeShape(activeTheme, 14)
        isGlass -> financeThemeShape(activeTheme, 26)
        isOcean -> financeThemeShape(activeTheme, 24)
        isPurple -> financeThemeShape(activeTheme, 30)
        isForest -> financeThemeShape(activeTheme, 13)
        isTech -> financeThemeShape(activeTheme, 8)
        else -> financeThemeShape(activeTheme, 20)
    }
    val transactionIcon = when {
        isRoyal && isIncome -> Icons.Default.AccountBalance
        isRoyal -> Icons.Default.ReceiptLong
        isNeon && isIncome -> Icons.Default.Paid
        isNeon -> Icons.Default.CreditCard
        isLight && isIncome -> Icons.Default.Savings
        isLight -> Icons.Default.ShoppingCart
        isGlass && isIncome -> Icons.Default.AutoAwesome
        isGlass -> Icons.Default.Diamond
        isOcean && isIncome -> Icons.Default.Sailing
        isOcean -> Icons.Default.Waves
        isPurple && isIncome -> Icons.Default.Favorite
        isPurple -> Icons.Default.Palette
        isForest && isIncome -> Icons.Default.Eco
        isForest -> Icons.Default.Park
        isTech && isIncome -> Icons.Default.Memory
        isTech -> Icons.Default.DeveloperBoard
        else -> if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp)
            .shadow(
                elevation = when {
                    isRoyal -> 9.dp
                    isNeon -> 14.dp
                    isGlass -> 12.dp
                    isLight -> 2.dp
                    isOcean -> 13.dp
                    isPurple -> 16.dp
                    isForest -> 6.dp
                    isTech -> 15.dp
                    else -> 5.dp
                },
                shape = cardShape,
                ambientColor = accent.copy(alpha = if (isNeon) 0.35f else 0.18f),
                spotColor = accent.copy(alpha = 0.30f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isRoyal || isNeon || isGlass || isExpressive) Color.Transparent else activeTheme.surface
        ),
        shape = cardShape,
        border = BorderStroke(
            width = if (isRoyal || isNeon || isGlass || isExpressive) 1.6.dp else 1.dp,
            color = accent.copy(alpha = if (isRoyal || isNeon || isGlass || isExpressive) 0.8f else 0.35f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isRoyal) {
                        Brush.linearGradient(
                            listOf(Color(0xFF30240E), Color(0xFF17130D), Color(0xFF100E0B))
                        )
                    } else if (isNeon) {
                        Brush.linearGradient(
                            listOf(Color(0xFF123747), Color(0xFF111B32), Color(0xFF0B1020))
                        )
                    } else if (isGlass) {
                        Brush.linearGradient(
                            listOf(Color(0xFF44366F), Color(0xFF20284C))
                        )
                    } else if (isExpressive) {
                        Brush.linearGradient(
                            when {
                                isOcean -> listOf(Color(0xFF147D8A), Color(0xFF0A3045))
                                isPurple -> listOf(Color(0xFF70439A), Color(0xFF241738))
                                isForest -> listOf(Color(0xFF596B18), Color(0xFF172012))
                                else -> listOf(Color(0xFF2456B5), Color(0xFF11152F))
                            }
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(activeTheme.surface, activeTheme.surface)
                        )
                    }
                )
                .padding(rowPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "ویرایش",
                            tint = activeTheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = activeTheme.secondary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(rowSpacing)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((rowSpacing + 1.dp).coerceAtLeast(5.dp))
                    ) {
                        Text(
                            item.category,
                            color = financeThemeTextPrimary(activeTheme),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(if (isRoyal || isNeon || isExpressive) 36.dp else 32.dp)
                                .background(
                                    accentBackground,
                                    when {
                                        isRoyal -> financeThemeShape(activeTheme, 11)
                                        isTech -> financeThemeShape(activeTheme, 7)
                                        isForest -> financeThemeShape(activeTheme, 10)
                                        isOcean -> financeThemeShape(activeTheme, 14)
                                        else -> CircleShape
                                    }
                                )
                                .then(
                                    if (isNeon || isExpressive) Modifier.border(
                                        1.dp,
                                        accent.copy(alpha = 0.8f),
                                        when {
                                            isTech -> financeThemeShape(activeTheme, 7)
                                            isForest -> financeThemeShape(activeTheme, 10)
                                            isOcean -> financeThemeShape(activeTheme, 14)
                                            else -> CircleShape
                                        }
                                    ) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                transactionIcon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Text(
                        displayDate(item.date),
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 11.sp
                    )

                    if (item.note.isNotBlank()) {
                        Text(
                            item.note,
                            color = financeThemeTextSecondary(activeTheme),
                            fontSize = 12.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(accentBackground, RoundedCornerShape(if (isRoyal) 8.dp else 12.dp))
                            .then(
                                if (isRoyal || isNeon) Modifier.border(
                                    1.dp,
                                    accent.copy(alpha = 0.55f),
                                    RoundedCornerShape(if (isRoyal) 8.dp else 12.dp)
                                ) else Modifier
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            (if (isIncome) "+" else "−") + displayMoney(item.amount),
                            color = accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }

                    Text(
                        if (isIncome) "درآمد" else "هزینه",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
private fun BudgetScreen(
    db: FinanceDb,
    transactions: List<MoneyTransaction>,
    activeTheme: AppThemePreset
) {
    var limitText by remember {
        mutableStateOf(
            db.getDailyLimit().takeIf { it > 0 }?.toString() ?: ""
        )
    }
    var message by remember { mutableStateOf("") }

    val today = SimpleDateFormat(
        "yyyy/MM/dd",
        Locale("fa", "IR")
    ).format(Date())

    val todayExpenseTransactions = transactions.filter {
        it.type == "هزینه" && it.date.startsWith(today)
    }
    val todayExpenses = todayExpenseTransactions.sumOf { it.amount }
    val monthPrefix = today.substringBeforeLast("/")
    val monthExpenses = transactions
        .filter { it.type == "هزینه" && it.date.startsWith(monthPrefix) }
        .sumOf { it.amount }
    val todayExpenseCount = todayExpenseTransactions.size
    val largestTodayExpense = todayExpenseTransactions.maxByOrNull { it.amount }
    val topTodayCategory = todayExpenseTransactions
        .groupBy { it.category.ifBlank { "بدون دسته‌بندی" } }
        .maxByOrNull { entry -> entry.value.sumOf { it.amount } }
    val overrun = (todayExpenses - (limitText.toLongOrNull() ?: 0L)).coerceAtLeast(0L)

    val dailyLimit = limitText.toLongOrNull() ?: 0L
    val remaining = (dailyLimit - todayExpenses).coerceAtLeast(0L)

    val progress = if (dailyLimit > 0) {
        (todayExpenses.toFloat() / dailyLimit.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    val overBudget = dailyLimit > 0 && todayExpenses > dailyLimit

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            shape = financeThemeShape(activeTheme, 24)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "سقف هزینه روزانه",
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = limitText,
                    onValueChange = {
                        limitText = toEnglishDigits(it).filter(Char::isDigit)
                        message = ""
                    },
                    label = {
                        Text(
                            "مبلغ به تومان",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = activeTheme.primary,
                        unfocusedLabelColor = activeTheme.secondary,
                        cursorColor = activeTheme.primary
                    )
                )

                Button(
                    onClick = {
                        val amount = limitText.toLongOrNull()
                        if (amount == null || amount <= 0L) {
                            message = "یک مبلغ معتبر وارد کن."
                        } else {
                            db.setDailyLimit(amount)
                            message = "سقف هزینه روزانه ذخیره شد."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.primary,
                        contentColor = financeThemeOnPrimary(activeTheme)
                    )
                ) {
                    Text("ذخیره سقف روزانه")
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            shape = financeThemeShape(activeTheme, 24)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "وضعیت هزینه‌های امروز",
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "مجموع هزینه امروز",
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    displayMoney(todayExpenses),
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تعداد تراکنش‌های هزینه امروز", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(todayExpenseCount.toString(), color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مجموع هزینه این ماه", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(displayMoney(monthExpenses), color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                }
                if (largestTodayExpense != null) {
                    Text(
                        "بیشترین هزینه امروز: ${largestTodayExpense.category} — ${displayMoney(largestTodayExpense.amount)}",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
                if (topTodayCategory != null) {
                    Text(
                        "پرهزینه‌ترین دسته امروز: ${topTodayCategory.key} — ${displayMoney(topTodayCategory.value.sumOf { it.amount })}",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }

                Text(
                    "باقی‌مانده بودجه",
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    if (dailyLimit > 0) {
                        displayMoney(remaining)
                    } else {
                        "سقف بودجه تعیین نشده"
                    },
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (dailyLimit > 0) {
                        "درصد مصرف: ${
                            (todayExpenses.toDouble() / dailyLimit * 100).toInt()
                        }٪"
                    } else {
                        "درصد مصرف: نامشخص"
                    },
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (activeTheme.id == "royal" || activeTheme.id == "neon") 13.dp else 10.dp),
                    color = if (overBudget) {
                        activeTheme.secondary
                    } else {
                        activeTheme.primary
                    },
                    trackColor = activeTheme.secondary.copy(
                        alpha = if (activeTheme.id == "royal" || activeTheme.id == "neon") 0.24f else 0.15f
                    )
                )

                if (overBudget) {
                    Text(
                        "میزان عبور از سقف: ${displayMoney(overrun)}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                financeThemeExpenseColor(activeTheme).copy(alpha = 0.13f),
                                financeThemeShape(activeTheme, 12)
                            )
                            .padding(12.dp),
                        color = financeThemeExpenseColor(activeTheme),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "هشدار: از سقف هزینه روزانه عبور کرده‌ای!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                activeTheme.secondary.copy(alpha = 0.15f),
                                financeThemeShape(activeTheme, 12)
                            )
                            .padding(12.dp),
                        color = financeThemeTextSecondary(activeTheme),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
 
@Composable
private fun BudgetAlertsScreen(
    db: FinanceDb,
    activeTheme: AppThemePreset
) {
    var refresh by remember { mutableIntStateOf(0) }
    var percentageText by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf("صدا") }
    var durationText by remember { mutableStateOf("5") }
    var vibration by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }

    val alerts = remember(refresh) {
        db.getBudgetAlerts()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            shape = financeThemeShape(activeTheme, 20)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "افزودن هشدار بودجه",
                    color = financeThemeTextPrimary(activeTheme),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = percentageText,
                    onValueChange = {
                        percentageText = toEnglishDigits(it).filter(Char::isDigit)
                        message = ""
                    },
                    label = { Text("درصد هشدار (۱ تا ۱۰۰)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = alertType,
                    onValueChange = { alertType = it },
                    label = { Text("نوع هشدار") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = {
                        durationText = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("مدت هشدار صوتی به ثانیه") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("لرزش گوشی", color = financeThemeTextSecondary(activeTheme))
                    Switch(
                        checked = vibration,
                        onCheckedChange = { vibration = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = financeThemeOnPrimary(activeTheme),
                            checkedTrackColor = activeTheme.primary,
                            uncheckedThumbColor = activeTheme.secondary,
                            uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                        )
                    )
                }

                Button(
                    onClick = {
                        val percentage = percentageText.toIntOrNull()
                        val duration = durationText.toIntOrNull() ?: 5

                        if (percentage == null || percentage !in 1..100) {
                            message = "درصد باید بین ۱ تا ۱۰۰ باشد."
                        } else if (alertType.isBlank()) {
                            message = "نوع هشدار را وارد کن."
                        } else {
                            val added = db.addBudgetAlert(
                                percentage = percentage,
                                alertType = alertType.trim(),
                                durationSeconds = duration.coerceAtLeast(1),
                                vibration = vibration
                            )

                            message = if (added) {
                                percentageText = ""
                                "هشدار اضافه شد."
                            } else {
                                "ثبت هشدار انجام نشد."
                            }

                            if (added) refresh++
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.primary,
                        contentColor = financeThemeOnPrimary(activeTheme)
                    )
                ) {
                    Text("ثبت هشدار")
                }

                if (message.isNotBlank()) {
                    Text(message, color = financeThemeTextSecondary(activeTheme))
                }
            }
        }

        Text(
            "هشدارهای ثبت‌شده",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        if (alerts.isEmpty()) {
            Text(
                "هنوز هشداری ثبت نشده است.",
                color = financeThemeTextSecondary(activeTheme)
            )
        }

        alerts.forEach { alert ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                shape = financeThemeShape(activeTheme, 16)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${alert.percentage}٪ مصرف بودجه",
                            color = financeThemeTextPrimary(activeTheme),
                            fontWeight = FontWeight.Bold
                        )

                        Switch(
                            checked = alert.enabled,
                            onCheckedChange = {
                                db.setBudgetAlertEnabled(alert.id, it)
                                refresh++
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = financeThemeOnPrimary(activeTheme),
                                checkedTrackColor = activeTheme.primary,
                                uncheckedThumbColor = activeTheme.secondary,
                                uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                            )
                        )
                    }

                    Text(
                        "نوع هشدار: ${alert.alertType}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "مدت: ${alert.durationSeconds} ثانیه",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        if (alert.vibration) "لرزش فعال" else "لرزش غیرفعال",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    TextButton(
                        onClick = {
                            db.deleteBudgetAlert(alert.id)
                            refresh++
                        }
                    ) {
                        Text(
                            "حذف هشدار",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }
                }
            }
        }
    }
}

private fun createPrivatePinSalt(): String {
    val bytes = ByteArray(16)
    java.security.SecureRandom().nextBytes(bytes)
    return android.util.Base64.encodeToString(
        bytes,
        android.util.Base64.NO_WRAP
    )
}

private fun hashPrivatePin(pin: String, salt: String): String {
    val saltBytes = android.util.Base64.decode(
        salt,
        android.util.Base64.NO_WRAP
    )

    val spec = javax.crypto.spec.PBEKeySpec(
        pin.toCharArray(),
        saltBytes,
        120000,
        256
    )

    val hash = javax.crypto.SecretKeyFactory
        .getInstance("PBKDF2WithHmacSHA1")
        .generateSecret(spec)
        .encoded

    spec.clearPassword()

    return android.util.Base64.encodeToString(
        hash,
        android.util.Base64.NO_WRAP
    )
}

@Composable
private fun PrivateSectionLockScreen(
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط"
) {
    val lockPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 10.dp
        "باز" -> 22.dp
        else -> 16.dp
    }
    val lockSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 14.dp
    }
    val sections = listOf(
        "گزارش‌ها و PDF" to "lock_reports",
        "قرض و بدهی" to "lock_debts",
        "جستجو و تاریخچه" to "lock_history",
        "سوابق تغییرات" to "lock_audit",
        "پس‌انداز" to "lock_savings",
        "مدیریت بانک‌ها" to "lock_banks",
        "ماشین‌حساب" to "lock_calculator"
    )

    var pinConfigured by remember {
        mutableStateOf(
            !preferences.getString("private_pin_hash", "").isNullOrBlank() &&
            !preferences.getString("private_pin_salt", "").isNullOrBlank()
        )
    }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var messageIsSuccess by remember { mutableStateOf(false) }

    var lockStates by remember {
        mutableStateOf(
            sections.associate { (_, key) ->
                key to preferences.getBoolean(key, false)
            }
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = activeTheme.primary,
    unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
    focusedLabelColor = activeTheme.primary,
    unfocusedLabelColor = activeTheme.secondary,
    cursorColor = activeTheme.primary,
    focusedTextColor = financeThemeTextPrimary(activeTheme),
    unfocusedTextColor = financeThemeTextPrimary(activeTheme),
    focusedContainerColor = activeTheme.surface,
    unfocusedContainerColor = activeTheme.surface
)

    Column(
        modifier = Modifier
            .fillMaxWidth()
             .padding(lockPadding),
        verticalArrangement = Arrangement.spacedBy(lockSpacing)
    ) {
        Text(
            "قفل بخش‌های خصوصی",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        Text(
            if (pinConfigured)
                "رمز چهاررقمی شما تنظیم شده است."
            else
                "برای فعال‌کردن قفل، ابتدا یک رمز چهاررقمی بسازید.",
            color = financeThemeTextSecondary(activeTheme)
        )

        if (pinConfigured) {
            OutlinedTextField(
                value = currentPin,
                onValueChange = {
                    if (it.length <= 4 && it.all(Char::isDigit)) {
                        currentPin = it
                        message = ""
                    }
                },
                label = { Text("رمز فعلی") },
                singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )
        }

        OutlinedTextField(
            value = newPin,
            onValueChange = {
                if (it.length <= 4 && it.all(Char::isDigit)) {
                    newPin = it
                    message = ""
                }
            },
            label = {
                Text(if (pinConfigured) "رمز جدید" else "رمز چهاررقمی")
            },
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        OutlinedTextField(
            value = confirmPin,
            onValueChange = {
                if (it.length <= 4 && it.all(Char::isDigit)) {
                    confirmPin = it
                    message = ""
                }
            },
            label = { Text("تکرار رمز") },
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Button(
            onClick = {
                val savedSalt = preferences.getString(
                    "private_pin_salt", ""
                ) ?: ""

                val savedHash = preferences.getString(
                    "private_pin_hash", ""
                ) ?: ""

                when {
                    pinConfigured && currentPin.length != 4 -> {
                        message = "رمز فعلی باید چهار رقم باشد."
                        messageIsSuccess = false
                    }

                    pinConfigured &&
                        hashPrivatePin(currentPin, savedSalt) != savedHash -> {
                        message = "رمز فعلی اشتباه است."
                        messageIsSuccess = false
                    }

                    newPin.length != 4 -> {
                        message = "رمز جدید باید دقیقاً چهار رقم باشد."
                        messageIsSuccess = false
                    }

                    newPin != confirmPin -> {
                        message = "تکرار رمز با رمز جدید مطابقت ندارد."
                        messageIsSuccess = false
                    }

                    else -> {
                        val salt = createPrivatePinSalt()

                        preferences.edit()
                            .putString("private_pin_salt", salt)
                            .putString(
                                "private_pin_hash",
                                hashPrivatePin(newPin, salt)
                            )
                            .apply()

                        pinConfigured = true
                        currentPin = ""
                        newPin = ""
                        confirmPin = ""
                        message = "رمز با موفقیت ذخیره شد."
                        messageIsSuccess = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 16),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeTheme.primary,
                contentColor = financeThemeOnPrimary(activeTheme)
            )
        ) {
            Text(
                if (pinConfigured) "تغییر رمز" else "ذخیره رمز",
                fontWeight = FontWeight.Bold
            )
        }

        if (message.isNotBlank()) {
            Text(
                message,
                color = if (messageIsSuccess)
                    financeThemeIncomeColor(activeTheme)
                else
                    financeThemeExpenseColor(activeTheme)
            )
        }

        HorizontalDivider(
            color = financeThemeTextSecondary(activeTheme)
        )

        Text(
            "انتخاب بخش‌های قفل‌شونده",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = financeThemeTextPrimary(activeTheme)
        )

        Text(
            "بخش‌هایی را که می‌خواهی با رمز محافظت شوند فعال کن.",
            color = financeThemeTextSecondary(activeTheme)
        )

        sections.forEach { (name, key) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                shape = financeThemeShape(activeTheme, 18),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    activeTheme.primary.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(lockPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
    name,
    color = financeThemeTextSecondary(activeTheme),
    fontWeight = FontWeight.Medium
)

                    Switch(
                        checked = lockStates[key] == true,
                        enabled = pinConfigured,
                        onCheckedChange = { enabled ->
                            preferences.edit()
                                .putBoolean(key, enabled)
                                .apply()

                            lockStates = lockStates.toMutableMap().apply {
                                put(key, enabled)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = financeThemeOnPrimary(activeTheme),
                            checkedTrackColor = activeTheme.primary,
                            uncheckedThumbColor = activeTheme.secondary,
                            uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                        )
                    )
                }
            }
        }

        if (!pinConfigured) {
            Text(
                "ابتدا رمز چهاررقمی بساز تا کلیدهای قفل فعال شوند.",
                color = financeThemeTextSecondary(activeTheme)
            )
        }
    }
}


@Composable
private fun EmptyCard(
    message: String,
    activeTheme: AppThemePreset
) {
    val isRoyal = activeTheme.id == "royal"
    val isNeon = activeTheme.id == "neon"
    val isLight = activeTheme.id == "light" || activeTheme.id == "ocean"
    val isGlass = activeTheme.id == "glass"
    val isPurple = activeTheme.id == "purple"
    val isForest = activeTheme.id == "forest"
    val isTech = activeTheme.id == "tech"
    val emptyIcon = when (activeTheme.id) {
        "royal" -> Icons.Default.AccountBalance
        "neon" -> Icons.Default.Search
        "light" -> Icons.Default.Inbox
        "glass" -> Icons.Default.AutoAwesome
        "ocean" -> Icons.Default.Waves
        "purple" -> Icons.Default.FavoriteBorder
        "forest" -> Icons.Default.Eco
        "tech" -> Icons.Default.Memory
        else -> Icons.Default.ReceiptLong
    }
    val cardShape = when {
        isRoyal -> financeThemeShape(activeTheme, 18)
        isNeon -> financeThemeShape(activeTheme, 26)
        isLight -> financeThemeShape(activeTheme, 16)
        isGlass -> financeThemeShape(activeTheme, 30)
        isPurple -> financeThemeShape(activeTheme, 32)
        isForest -> financeThemeShape(activeTheme, 14)
        isTech -> financeThemeShape(activeTheme, 9)
        else -> financeThemeShape(activeTheme, 24)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRoyal || isNeon || isGlass) Color.Transparent else activeTheme.surface
        ),
        shape = cardShape,
        border = BorderStroke(
            if (isRoyal || isNeon || isGlass) 1.6.dp else 1.dp,
            activeTheme.primary.copy(alpha = if (isRoyal || isNeon || isGlass) 0.75f else 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isRoyal) Brush.linearGradient(
                        listOf(Color(0xFF30240E), Color(0xFF17130D), Color(0xFF100E0B))
                    ) else if (isNeon) Brush.linearGradient(
                        listOf(Color(0xFF123747), Color(0xFF111B32), Color(0xFF0B1020))
                    ) else if (isGlass) Brush.linearGradient(
                        listOf(Color(0xFF44366F), Color(0xFF20284C))
                    ) else if (isPurple) Brush.linearGradient(
                        listOf(Color(0xFF70439A), Color(0xFF41265F), Color(0xFF211637))
                    ) else if (isForest) Brush.linearGradient(
                        listOf(Color(0xFF596B18), Color(0xFF2C3918), Color(0xFF151D12))
                    ) else if (isTech) Brush.linearGradient(
                        listOf(Color(0xFF2456B5), Color(0xFF29236F), Color(0xFF11152F))
                    ) else Brush.linearGradient(
                        listOf(activeTheme.surface, if (isLight) Color(0xFFF1F8F2) else activeTheme.surface)
                    )
                )
                .padding(vertical = 30.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isRoyal || isNeon || isGlass) 64.dp else 58.dp)
                    .background(
                        activeTheme.primary.copy(alpha = if (isRoyal || isGlass) 0.20f else 0.12f),
                        when {
                            isRoyal -> financeThemeShape(activeTheme, 16)
                            isGlass -> financeThemeShape(activeTheme, 20)
                            else -> CircleShape
                        }
                    )
                    .then(
                        if (isNeon) Modifier.border(1.5.dp, activeTheme.primary.copy(alpha = 0.8f), CircleShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    emptyIcon,
                    contentDescription = null,
                    tint = activeTheme.primary,
                    modifier = Modifier.size(if (isRoyal || isNeon) 32.dp else 30.dp)
                )
            }
            Text(
                message,
                color = financeThemeTextSecondary(activeTheme),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط"
) {
    val settingsOuterPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 10.dp
        "باز" -> 22.dp
        else -> 16.dp
    }
    val settingsInnerPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 10.dp
        "باز" -> 22.dp
        else -> 16.dp
    }
    val settingsSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 12.dp
    }
    var currency by remember {
        mutableStateOf(preferences.getString("currency", "تومان") ?: "تومان")
    }

    var startPage by remember {
        mutableStateOf(preferences.getString("start_page", "خانه") ?: "خانه")
    }

    var confirmDelete by remember {
        mutableStateOf(preferences.getBoolean("confirm_delete", true))
    }

    var dateFormat by remember {
        mutableStateOf(preferences.getString("date_format", "شمسی") ?: "شمسی")
    }

    var showResetDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val startPages = listOf(
        "خانه",
        "ثبت درآمد",
        "ثبت هزینه",
        "مدیریت بانک‌ها",
        "قرض و بدهی",
        "پس‌انداز"
    )

    val fieldCardColors = CardDefaults.cardColors(
        containerColor = activeTheme.surface
    )

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = activeTheme.primary,
        selectedLabelColor = financeThemeOnPrimary(activeTheme),
        containerColor = activeTheme.surface,
        labelColor = activeTheme.secondary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
             .padding(settingsOuterPadding),
        verticalArrangement = Arrangement.spacedBy(settingsSpacing)
    ) {
        Text(
            "تنظیمات عمومی",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        Card(
            colors = fieldCardColors,
            shape = financeThemeShape(activeTheme, 20),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                activeTheme.primary.copy(alpha = 0.35f)
            )
        ) {
            Column(
                modifier = Modifier.padding(settingsInnerPadding),
                verticalArrangement = Arrangement.spacedBy(settingsSpacing)
            ) {
                Text(
                    "واحد پول",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currency == "تومان",
                        onClick = {
                            currency = "تومان"
                            preferences.edit()
                                .putString("currency", currency)
                                .apply()
                        },
                        label = { Text("تومان") },
                        colors = chipColors
                    )

                    FilterChip(
                        selected = currency == "ریال",
                        onClick = {
                            currency = "ریال"
                            preferences.edit()
                                .putString("currency", currency)
                                .apply()
                        },
                        label = { Text("ریال") },
                        colors = chipColors
                    )
                }

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    "صفحه شروع برنامه",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                startPages.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = startPage == item,
                            onClick = {
                                startPage = item
                                preferences.edit()
                                    .putString("start_page", item)
                                    .apply()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = activeTheme.primary,
                                unselectedColor = activeTheme.secondary
                            )
                        )

                        Text(
    item,
    color = financeThemeTextSecondary(activeTheme)
)
                    }
                }

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    "تأیید قبل از حذف اطلاعات",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (confirmDelete) "فعال" else "غیرفعال",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Switch(
                        checked = confirmDelete,
                        onCheckedChange = {
                            confirmDelete = it
                            preferences.edit()
                                .putBoolean("confirm_delete", it)
                                .apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = financeThemeOnPrimary(activeTheme),
                            checkedTrackColor = activeTheme.primary,
                            uncheckedThumbColor = activeTheme.secondary,
                            uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                        )
                    )
                }

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    "فرمت تاریخ",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = dateFormat == "شمسی",
                        onClick = {
                            dateFormat = "شمسی"
                            preferences.edit()
                                .putString("date_format", dateFormat)
                                .apply()
                        },
                        label = { Text("شمسی") },
                        colors = chipColors
                    )

                    FilterChip(
                        selected = dateFormat == "میلادی",
                        onClick = {
                            dateFormat = "میلادی"
                            preferences.edit()
                                .putString("date_format", dateFormat)
                                .apply()
                        },
                        label = { Text("میلادی") },
                        colors = chipColors
                    )
                }

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Button(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = financeThemeShape(activeTheme, 16),
                    colors = ButtonDefaults.buttonColors(
    containerColor = activeTheme.secondary,
    contentColor = financeThemeOnSecondary(activeTheme)
)
                ) {
                    Text("بازنشانی تنظیمات")
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            title = {
                Text(
                    "بازنشانی تنظیمات",
                    color = financeThemeTextPrimary(activeTheme)
                )
            },
            text = {
                Text(
                    "تنظیمات عمومی به حالت پیش‌فرض برگردند؟ اطلاعات مالی حذف نمی‌شوند.",
                    color = financeThemeTextSecondary(activeTheme)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferences.edit()
                            .remove("currency")
                            .remove("start_page")
                            .remove("confirm_delete")
                            .remove("date_format")
                            .apply()

                        currency = "تومان"
                        startPage = "خانه"
                        confirmDelete = true
                        dateFormat = "شمسی"
                        message = "تنظیمات بازنشانی شدند."
                        showResetDialog = false
                    }
                ) {
                    Text(
                        "بله، بازنشانی کن",
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {
                    Text(
                        "انصراف",
                        color = financeThemeTextSecondary(activeTheme)
                    )
                }
            },
            containerColor = activeTheme.surface
        )
    }
}

@Composable
private fun AppThemeScreen(
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit,
    selectedIconId: String,
    onIconSelected: (String) -> Unit,
    activeTheme: AppThemePreset
) {
    val context = LocalContext.current
    val personalizationPrefs = remember {
        context.getSharedPreferences("finance_personalization", Context.MODE_PRIVATE)
    }
    var homeLayout by remember {
        mutableStateOf(personalizationPrefs.getString("home_layout", "کارت‌های بزرگ") ?: "کارت‌های بزرگ")
    }
    var textScale by remember {
        mutableStateOf(personalizationPrefs.getString("text_scale", "معمولی") ?: "معمولی")
    }
    var cardStyle by remember {
        mutableStateOf(personalizationPrefs.getString("card_style", "متوسط") ?: "متوسط")
    }
    fun savePersonalization(key: String, value: String) {
        personalizationPrefs.edit().putString(key, value).apply()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "شخصی‌سازی ظاهر برنامه",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "قالب مورد علاقه‌ات رو انتخاب کن.",
            color = financeThemeTextSecondary(activeTheme)
        )

        Text(
            "انتخاب آیکون برنامه",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        val launcherIcons = listOf(
            Triple("coin", "سکه", Icons.Default.Paid),
            Triple("wallet", "کیف پول", Icons.Default.AccountBalanceWallet),
            Triple("bank", "بانک", Icons.Default.AccountBalance),
            Triple("savings", "پس‌انداز", Icons.Default.Savings),
            Triple("chart", "گزارش مالی", Icons.Default.BarChart)
        )

        launcherIcons.chunked(3).forEach { iconRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                iconRow.forEach { item ->
                    val selected = selectedIconId == item.first
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(122.dp)
                            .clickable { onIconSelected(item.first) },
                        border = if (selected) {
                            androidx.compose.foundation.BorderStroke(
                                2.dp,
                                activeTheme.primary
                            )
                        } else {
                            androidx.compose.foundation.BorderStroke(
                                1.dp,
                                activeTheme.secondary.copy(alpha = 0.22f)
                            )
                        },
                        shape = financeThemeShape(activeTheme, 18),
                        colors = CardDefaults.cardColors(
                            containerColor = activeTheme.surface
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(financeThemeShape(activeTheme, 15))
                                        .background(activeTheme.background),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        item.third,
                                        contentDescription = item.second,
                                        tint = activeTheme.primary,
                                        modifier = Modifier.size(43.dp)
                                    )
                                }
                                Text(
                                    item.second,
                                    color = financeThemeTextPrimary(activeTheme),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                            if (selected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "آیکون انتخاب‌شده",
                                    tint = activeTheme.primary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(19.dp)
                                )
                            }
                        }
                    }
                }
                repeat(3 - iconRow.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Text(
            "انتخاب تم برنامه",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        appThemePresets.chunked(2).forEach { themeRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                themeRow.forEach { preset ->
                    val selected = selectedThemeId == preset.id

                    val descriptionColor = financeThemeTextSecondary(preset)

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onThemeSelected(preset.id)
                            },
                        shape = financeThemeShape(activeTheme, 18),
                        colors = CardDefaults.cardColors(
                            containerColor = preset.surface
                        ),
                        border = if (selected) {
                            androidx.compose.foundation.BorderStroke(
                                2.dp,
                                activeTheme.primary
                            )
                        } else null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(85.dp)
                                    .background(
                                        preset.background,
                                        financeThemeShape(activeTheme, 12)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    preset.icon,
                                    fontSize = 42.sp
                                )

                                if (selected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "تم انتخاب‌شده",
                                        tint = preset.primary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                    )
                                }
                            }

                            Text(
                                preset.name,
                                color = preset.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                preset.description,
                                color = descriptionColor,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            preset.primary,
                                            financeThemeShape(activeTheme, 8)
                                        )
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            preset.secondary,
                                            financeThemeShape(activeTheme, 8)
                                        )
                                )
                            }
                        }
                    }
                }

                if (themeRow.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        HorizontalDivider(color = activeTheme.secondary.copy(alpha = 0.35f))

        Text(
            "تنظیم صفحه اصلی",
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text("چیدمان کارت‌ها", color = financeThemeTextSecondary(activeTheme))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("کارت‌های بزرگ", "فشرده").forEach { option ->
                FilterChip(
                    selected = homeLayout == option,
                    onClick = {
                        homeLayout = option
                        savePersonalization("home_layout", option)
                    },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Text("اندازه نوشته‌ها", color = financeThemeTextSecondary(activeTheme))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("کوچک", "معمولی", "بزرگ").forEach { option ->
                FilterChip(
                    selected = textScale == option,
                    onClick = {
                        textScale = option
                        savePersonalization("text_scale", option)
                    },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Text("اندازه و فاصله کارت‌ها", color = financeThemeTextSecondary(activeTheme))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("جمع‌وجور", "متوسط", "باز").forEach { option ->
                FilterChip(
                    selected = cardStyle == option,
                    onClick = {
                        cardStyle = option
                        savePersonalization("card_style", option)
                    },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        OutlinedButton(
            onClick = {
                homeLayout = "کارت‌های بزرگ"
                textScale = "معمولی"
                cardStyle = "متوسط"
                personalizationPrefs.edit()
                    .putString("home_layout", homeLayout)
                    .putString("text_scale", textScale)
                    .putString("card_style", cardStyle)
                    .apply()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = activeTheme.primary)
        ) {
            Text("بازگردانی تنظیمات شخصی‌سازی")
        }
        Text(
            "این تنظیمات جدا از اطلاعات مالی ذخیره می‌شوند و با تغییر تم یا بستن برنامه باقی می‌مانند.",
            color = financeThemeTextSecondary(activeTheme),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun FinanceCalculator(
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط"
) {
    val calculatorOuterPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 12.dp
    }
    val calculatorSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 5.dp
        "باز" -> 12.dp
        else -> 8.dp
    }
    val calculatorKeyRadius = when (cardStylePreference) {
        "جمع‌وجور" -> 18.dp
        "باز" -> 12.dp
        else -> 24.dp
    }
    val calculatorDisplayPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 12.dp
        "باز" -> 22.dp
        else -> 18.dp
    }
    val calculatorKeyFontSize = when (cardStylePreference) {
        "جمع‌وجور" -> 22.sp
        "باز" -> 28.sp
        else -> 25.sp
    }
    val calculatorPrefs = LocalContext.current.getSharedPreferences(
        "calculator_history",
        Context.MODE_PRIVATE
    )

    val scope = rememberCoroutineScope()
    val handleOffset = remember { Animatable(0f) }
    var handleDragOffset by remember { mutableStateOf(0f) }
    var isHandleDragging by remember { mutableStateOf(false) }
    val dragThreshold = with(LocalDensity.current) { 64.dp.toPx() }

    var calculationHistory by remember {
        mutableStateOf(
            runCatching {
                val array = org.json.JSONArray(
                    calculatorPrefs.getString("history", "[]") ?: "[]"
                )
                List(array.length()) { index ->
                    val item = array.getJSONObject(index)
                    item.getString("expression") to item.getString("result")
                }
            }.getOrDefault(emptyList())
        )
    }

    var historyStage by remember { mutableStateOf(0) }
    var memoryExpanded by remember { mutableStateOf(false) }
    var display by remember { mutableStateOf("0") }
    var memoryValue by remember {
        mutableStateOf(
            calculatorPrefs.getString("memory_value", "0")?.toDoubleOrNull() ?: 0.0
        )
    }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var startNewNumber by remember { mutableStateOf(false) }

    fun formatNumber(value: Double): String {
        if (!value.isFinite()) return "خطا"
        if (kotlin.math.abs(value) < 0.00000001) return "0"

        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.8f", value)
                .trimEnd('0')
                .trimEnd('.')
        }
    }

    fun calculate(a: Double, b: Double, op: String): Double? {
        return CalculatorMath.calculate(a, b, op)
    }

    fun saveHistory() {
        val array = org.json.JSONArray()
        calculationHistory.forEach { item ->
            array.put(
                org.json.JSONObject()
                    .put("expression", item.first)
                    .put("result", item.second)
            )
        }
        calculatorPrefs.edit()
            .putString("history", array.toString())
            .apply()
    }

    fun press(key: String) {
        when (key) {
            "AC" -> {
                display = "0"
                storedValue = null
                pendingOperator = null
                startNewNumber = false
            }

            "⌫" -> {
                if (!startNewNumber && display != "خطا") {
                    display = if (
                        display.length <= 1 ||
                        (display.length == 2 && display.startsWith("-"))
                    ) {
                        "0"
                    } else {
                        display.dropLast(1)
                    }
                }
            }

            "+/−" -> {
                if (display != "0" && display != "خطا") {
                    display = if (display.startsWith("-")) {
                        display.drop(1)
                    } else {
                        "-$display"
                    }
                }
            }

            "%" -> {
                val value = display.toDoubleOrNull() ?: return
                display = formatNumber(value / 100.0)
            }

            "+", "−", "×", "÷" -> {
                val current = display.toDoubleOrNull() ?: return

                if (
                    storedValue != null &&
                    pendingOperator != null &&
                    !startNewNumber
                ) {
                    val result = calculate(
                        storedValue!!,
                        current,
                        pendingOperator!!
                    )

                    if (result == null) {
                        display = "خطا"
                        storedValue = null
                        pendingOperator = null
                        return
                    }

                    storedValue = result
                    display = formatNumber(result)
                } else {
                    storedValue = current
                }

                pendingOperator = key
                startNewNumber = true
            }

            "=" -> {
                val first = storedValue
                val op = pendingOperator
                val second = display.toDoubleOrNull()

                if (first != null && op != null && second != null) {
                    val result = calculate(first, second, op)

                    if (result != null) {
                        val expression =
                            "${formatNumber(first)} $op ${formatNumber(second)}"
                        val resultText = formatNumber(result)

                        calculationHistory =
                            (listOf(expression to resultText) +
                                calculationHistory).take(100)

                        saveHistory()
                        display = resultText
                    } else {
                        display = "خطا"
                    }

                    storedValue = null
                    pendingOperator = null
                    startNewNumber = true
                }
            }

            "." -> {
                if (startNewNumber || display == "خطا") {
                    display = "0."
                    startNewNumber = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }

            else -> {
                if (key.all { it.isDigit() }) {
                    if (startNewNumber || display == "0" || display == "خطا") {
                        display = key
                        startNewNumber = false
                    } else if (display.length < 15) {
                        display += key
                    }
                }
            }
        }
    }

    val rows = listOf(
        listOf("AC", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("+/−", "0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = 160,
                    easing = LinearOutSlowInEasing
                )
            )
            .padding(calculatorOuterPadding),
        verticalArrangement = Arrangement.spacedBy(calculatorSpacing)
    ) {

        // نمایشگر و تاریخچه در یک پنل یکپارچه؛ تاریخچه از بالای نمایشگر باز می‌شود
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (historyStage == 2) Modifier.weight(1f) else Modifier.wrapContentHeight())
                .animateContentSize(
                    animationSpec = tween(
                        durationMillis = 350,
                        easing = FastOutSlowInEasing
                    )
                ),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (historyStage > 0) {
                    if (historyStage == 1) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .padding(horizontal = calculatorDisplayPadding, vertical = calculatorSpacing),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (calculationHistory.isNotEmpty()) {
                                Text(
                                    calculationHistory.first().first,
                                    fontSize = 13.sp,
                                    color = financeThemeTextSecondary(activeTheme)
                                )
                                Text(
                                    "= ${calculationHistory.first().second}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = financeThemeTextPrimary(activeTheme)
                                )
                            } else {
                                Text(
                                    "هنوز محاسبه‌ای ثبت نشده است",
                                    color = financeThemeTextSecondary(activeTheme)
                                )
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = calculatorOuterPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "تاریخچه محاسبات",
                                    color = financeThemeTextPrimary(activeTheme),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        calculationHistory = emptyList()
                                        saveHistory()
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "پاک کردن تاریخچه",
                                        tint = activeTheme.secondary
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = calculatorOuterPadding, vertical = calculatorSpacing / 2),
                                horizontalAlignment = Alignment.End
                            ) {
                                if (calculationHistory.isEmpty()) {
                                    Text(
                                        "هنوز محاسبه‌ای ثبت نشده است",
                                        color = financeThemeTextSecondary(activeTheme)
                                    )
                                }
                                calculationHistory.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                display = item.second
                                                storedValue = null
                                                pendingOperator = null
                                                startNewNumber = true
                                                historyStage = 0
                                            }
                                            .padding(vertical = calculatorSpacing),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "×",
                                            modifier = Modifier
                                                .clickable {
                                                    calculationHistory =
                                                        calculationHistory.filterIndexed { i, _ -> i != index }
                                                    saveHistory()
                                                }
                                                .padding(horizontal = 12.dp),
                                            fontSize = 24.sp,
                                            color = financeThemeTextSecondary(activeTheme)
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                item.first,
                                                fontSize = 14.sp,
                                                color = financeThemeTextSecondary(activeTheme)
                                            )
                                            Text(
                                                "= ${item.second}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = financeThemeTextPrimary(activeTheme)
                                            )
                                        }
                                    }
                                    if (index < calculationHistory.lastIndex) {
                                        HorizontalDivider(
                                            color = financeThemeTextSecondary(activeTheme).copy(alpha = 0.25f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (historyStage < 2) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = calculatorDisplayPadding,
                                vertical = calculatorDisplayPadding
                            ),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            if (storedValue != null && pendingOperator != null) {
                                "${formatNumber(storedValue!!)} $pendingOperator " +
                                    if (startNewNumber) "" else display
                            } else {
                                ""
                            },
                            fontSize = 20.sp,
                            color = financeThemeTextSecondary(activeTheme),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(calculatorSpacing + 4.dp))
                        Text(
                            display,
                            fontSize = when {
                                display.length > 12 -> 30.sp
                                display.length > 9 -> 36.sp
                                display.length > 6 -> 42.sp
                                else -> 48.sp
                            },
                            fontWeight = FontWeight.Bold,
                            color = financeThemeTextPrimary(activeTheme),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnimatedVisibility(visible = memoryExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(calculatorSpacing)) {
                        Spacer(modifier = Modifier.height(calculatorSpacing))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(calculatorSpacing)
                        ) {
                            listOf("MC", "MR", "M+", "M−").forEach { memoryKey ->
                                OutlinedButton(
                                    onClick = {
                                        val current = display.toDoubleOrNull()
                                        when (memoryKey) {
                                            "MC" -> {
                                                memoryValue = 0.0
                                                calculatorPrefs.edit().putString("memory_value", "0").apply()
                                            }
                                            "MR" -> {
                                                display = formatNumber(memoryValue)
                                                storedValue = null
                                                pendingOperator = null
                                                startNewNumber = true
                                            }
                                            "M+" -> if (current != null) {
                                                memoryValue += current
                                                calculatorPrefs.edit().putString("memory_value", memoryValue.toString()).apply()
                                            }
                                            "M−" -> if (current != null) {
                                                memoryValue -= current
                                                calculatorPrefs.edit().putString("memory_value", memoryValue.toString()).apply()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    shape = financeThemeShape(activeTheme, 10),
                                    border = BorderStroke(
                                        1.dp,
                                        activeTheme.primary.copy(alpha = 0.45f)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = activeTheme.primary
                                    )
                                ) {
                                    Text(memoryKey, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (memoryValue != 0.0) "حافظه: ${formatNumber(memoryValue)}" else "حافظه خالی",
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 11.sp
                            )
                            Text(
                                "MC پاک‌کردن • MR فراخوانی • M+/M− افزودن و کسر",
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 10.sp
                            )
                            }
                        }
                        }
                    }
                }
            }
        }

        // دستگیره کشویی؛ تغییر مرحله هم‌زمان با حرکت انگشت
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .clickable { memoryExpanded = !memoryExpanded }
                .graphicsLayer {
                    translationY = if (isHandleDragging) {
                        handleDragOffset
                    } else {
                        handleOffset.value
                    }
                }
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                            isHandleDragging = true
                            scope.launch { handleOffset.snapTo(0f) }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount

                            // کشیدن رو به پایین حافظه را باز و کشیدن رو به بالا آن را می‌بندد.
                            if (kotlin.math.abs(totalDrag) >= dragThreshold) {
                                memoryExpanded = totalDrag > 0f
                            }
                            handleDragOffset = totalDrag.coerceIn(-120f, 120f)
                        },
                        onDragEnd = {
                            isHandleDragging = false
                            val releaseOffset = handleDragOffset
                            handleDragOffset = 0f

                            scope.launch {
                                handleOffset.snapTo(releaseOffset)
                                handleOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(
                                        durationMillis = 180,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        },
                        onDragCancel = {
                            isHandleDragging = false
                            val releaseOffset = handleDragOffset
                            handleDragOffset = 0f

                            scope.launch {
                                handleOffset.snapTo(releaseOffset)
                                handleOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(
                                        durationMillis = 180,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(6.dp)
                        .background(
                            activeTheme.primary,
                            RoundedCornerShape(50)
                        )
                )
                Text(
                    if (memoryExpanded) "⌃ حافظه" else "⌄ حافظه",
                    fontSize = 9.sp,
                    color = financeThemeTextSecondary(activeTheme),
                    lineHeight = 10.sp
                )
            }
        }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(calculatorSpacing)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(calculatorSpacing)
                    ) {
                        row.forEach { key ->
                            Button(
                                onClick = { press(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentPadding = PaddingValues(
                                    horizontal = 2.dp,
                                    vertical = 4.dp
                                ),
                                shape = RoundedCornerShape(calculatorKeyRadius),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (key) {
                                        "+", "−", "×", "÷", "=" ->
                                            activeTheme.primary

                                        "AC" ->
                                            activeTheme.secondary

                                        else ->
                                            activeTheme.surface
                                    },
                                    contentColor = financeThemeOnPrimary(activeTheme)
                                )
                            ) {
                                Text(
                                    key,
                                    fontSize = calculatorKeyFontSize,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
}

@Composable
private fun DebtScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onChanged: () -> Unit
) {
    var person by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("طلب از دیگران") }
    var message by remember { mutableStateOf("") }
    var debtSearch by remember { mutableStateOf("") }
    var debtFilter by remember { mutableStateOf("همه") }
    var debtSort by remember { mutableStateOf("جدیدترین") }

    val debts = remember(refresh) {
        db.getDebts()
    }
    val totalClaimRemaining = debts.filter { it.type == "طلب از دیگران" }.sumOf { it.remaining }
    val totalOwedRemaining = debts.filter { it.type == "بدهی به دیگران" }.sumOf { it.remaining }
    val filteredDebts = remember(debts, debtSearch, debtFilter, debtSort) {
        val filtered = debts.filter { debt ->
            val matchesSearch = debt.person.contains(debtSearch.trim(), ignoreCase = true) ||
                debt.note.contains(debtSearch.trim(), ignoreCase = true)
            val matchesType = when (debtFilter) {
                "طلب‌ها" -> debt.type == "طلب از دیگران"
                "بدهی‌ها" -> debt.type == "بدهی به دیگران"
                "تسویه‌شده" -> debt.remaining == 0L
                "مانده‌دار" -> debt.remaining > 0L
                else -> true
            }
            matchesSearch && matchesType
        }
        when (debtSort) {
            "بیشترین مانده" -> filtered.sortedByDescending { it.remaining }
            "نام شخص" -> filtered.sortedBy { it.person }
            else -> filtered.sortedByDescending { it.id }
        }
    }

    var paidInputs by remember(refresh) {
        mutableStateOf(
            debts.associate { it.id to it.paid.toString() }
        )
    }

    val totalRemaining = debts.sumOf { it.remaining }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 8.dp else if (cardStylePreference == "باز") 18.dp else 14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20)
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 7.dp else if (cardStylePreference == "باز") 15.dp else 12.dp)
            ) {
                Text(
                    "ثبت قرض و بدهی",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Text("نوع حساب", color = financeThemeTextSecondary(activeTheme))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
                ) {
                    FilterChip(
                        selected = type == "طلب از دیگران",
                        onClick = { type = "طلب از دیگران" },
                        label = { Text("طلب از دیگران") },
                        colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                    )

                    FilterChip(
                        selected = type == "بدهی به دیگران",
                        onClick = { type = "بدهی به دیگران" },
                        label = { Text("بدهی به دیگران") },
                        colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                    )
                }

                OutlinedTextField(
                    value = person,
                    onValueChange = { person = it },
                    label = { Text("نام شخص") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("مبلغ به تومان") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.primary,
                        contentColor = financeThemeOnPrimary(activeTheme)
                    ),
                    onClick = {
                        val value = amount.toLongOrNull()

                        if (person.isBlank() || value == null || value <= 0L) {
                            message = "نام شخص و مبلغ معتبر وارد کن."
                        } else if (db.addDebt(person, type, value, note)) {
                            person = ""
                            amount = ""
                            note = ""
                            message = "با موفقیت ثبت شد."
                            onChanged()
                        } else {
                            message = "ثبت اطلاعات انجام نشد."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ثبت اطلاعات")
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 18)
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
            ) {
                Text(
                    "مجموع مانده حساب‌ها",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    displayMoney(totalRemaining),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Text(
                    "تعداد حساب‌ها: ${debts.size}",
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
        }

        Text(
            "خلاصه قرض و بدهی",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 14)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("طلب باقی‌مانده", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(displayMoney(totalClaimRemaining), color = financeThemeIncomeColor(activeTheme), fontWeight = FontWeight.Bold)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 14)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("بدهی باقی‌مانده", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    Text(displayMoney(totalOwedRemaining), color = financeThemeExpenseColor(activeTheme), fontWeight = FontWeight.Bold)
                }
            }
        }

        Text(
            "فهرست قرض و بدهی‌ها",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )
        OutlinedTextField(
            value = debtSearch,
            onValueChange = { debtSearch = it },
            label = { Text("جست‌وجوی نام یا توضیحات") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("همه", "طلب‌ها", "بدهی‌ها", "مانده‌دار", "تسویه‌شده").forEach { option ->
                FilterChip(
                    selected = debtFilter == option,
                    onClick = { debtFilter = option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("جدیدترین", "بیشترین مانده", "نام شخص").forEach { option ->
                FilterChip(
                    selected = debtSort == option,
                    onClick = { debtSort = option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }
        Text(
            "نمایش ${filteredDebts.size} مورد از ${debts.size}",
            color = financeThemeTextSecondary(activeTheme),
            fontSize = 12.sp
        )

        if (debts.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Text(
                    "هنوز هیچ قرض یا بدهی ثبت نکرده‌ای.",
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 12.dp else if (cardStylePreference == "باز") 22.dp else 18.dp),
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
        }

        if (debts.isNotEmpty() && filteredDebts.isEmpty()) {
            Text("موردی با این جست‌وجو یا فیلتر پیدا نشد.", color = financeThemeTextSecondary(activeTheme))
        }

        filteredDebts.forEach { debt ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 18)
            ) {
                Column(
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 6.dp else if (cardStylePreference == "باز") 12.dp else 9.dp)
                ) {
                    Text(
                        debt.person,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = financeThemeTextPrimary(activeTheme)
                    )

                    Text(
                        debt.type,
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "مبلغ اولیه: ${displayMoney(debt.amount)}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "پرداخت‌شده: ${displayMoney(debt.paid)}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "مانده: ${displayMoney(debt.remaining)}",
                        fontWeight = FontWeight.Bold,
                        color = financeThemeTextPrimary(activeTheme)
                    )

                    if (debt.note.isNotBlank()) {
                        Text(
                            "توضیحات: ${debt.note}",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }

                    Text(
                        "تاریخ ثبت: ${debt.date}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    HorizontalDivider()

                    OutlinedTextField(
                        value = paidInputs[debt.id] ?: debt.paid.toString(),
                        onValueChange = {
                            paidInputs = paidInputs.toMutableMap().apply {
                                put(
                                    debt.id,
                                    toEnglishDigits(it).filter(Char::isDigit)
                                )
                            }
                        },
                        label = { Text("مجموع پرداخت یا دریافت‌شده") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = fieldColors
                    )

                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeTheme.primary,
                            contentColor = financeThemeOnPrimary(activeTheme)
                        ),
                        onClick = {
                            val paid = paidInputs[debt.id]?.toLongOrNull()

                            if (paid == null || paid < 0L || paid > debt.amount) {
                                message = "مبلغ باید بین صفر و مبلغ اولیه باشد."
                            } else if (db.updateDebtPaid(debt.id, paid)) {
                                message = "مبلغ به‌روزرسانی شد."
                                onChanged()
                            } else {
                                message = "به‌روزرسانی انجام نشد."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ذخیره پرداخت")
                    }

                    TextButton(
                        onClick = {
                            db.deleteDebt(debt.id)
                            message = "حساب حذف شد."
                            onChanged()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "حذف این حساب",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BankManagementScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onChanged: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val banks = remember(refresh) {
        db.getBanks()
    }
    var bankSearch by remember { mutableStateOf("") }
    var bankSort by remember { mutableStateOf("نام") }
    val totalBankBalance = banks.sumOf { it.balance }
    val largestBankBalance = banks.maxOfOrNull { it.balance } ?: 0L
    val filteredBanks = remember(banks, bankSearch, bankSort) {
        val filtered = banks.filter {
            it.name.contains(bankSearch.trim(), ignoreCase = true) ||
                it.accountNumber.contains(bankSearch.trim(), ignoreCase = true)
        }
        when (bankSort) {
            "بیشترین موجودی" -> filtered.sortedByDescending { it.balance }
            "کمترین موجودی" -> filtered.sortedBy { it.balance }
            else -> filtered.sortedBy { it.name }
        }
    }

    var balanceInputs by remember(refresh) {
        mutableStateOf(
            banks.associate { it.id to it.balance.toString() }
        )
    }
    var actualBalanceInputs by remember(refresh) {
        mutableStateOf(emptyMap<Long, String>())
    }
    val reconciliationEntries = banks.mapNotNull { bank ->
        actualBalanceInputs[bank.id]?.toLongOrNull()?.let { actual ->
            bank to (actual - bank.balance)
        }
    }
    val reconciliationMismatchCount = reconciliationEntries.count { it.second != 0L }
    val totalReconciliationDifference = reconciliationEntries.sumOf { it.second }

    val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = financeThemeTextPrimary(activeTheme),
    unfocusedTextColor = financeThemeTextPrimary(activeTheme),
    focusedContainerColor = activeTheme.surface,
    unfocusedContainerColor = activeTheme.surface,
    focusedBorderColor = activeTheme.primary,
    unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
    focusedLabelColor = activeTheme.primary,
    unfocusedLabelColor = activeTheme.secondary,
    cursorColor = activeTheme.primary
)

    val buttonColors = ButtonDefaults.buttonColors(
    containerColor = activeTheme.primary,
    contentColor = financeThemeOnPrimary(activeTheme)
)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 8.dp else if (cardStylePreference == "باز") 18.dp else 14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 7.dp else if (cardStylePreference == "باز") 15.dp else 12.dp)
            ) {
                Text(
                    "افزودن حساب بانکی",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام بانک") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("شماره حساب یا کارت (اختیاری)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = balance,
                    onValueChange = {
                        balance = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("موجودی اولیه به تومان") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                Button(
                    onClick = {
                        val amount = balance.toLongOrNull() ?: 0L

                        if (name.isBlank()) {
                            message = "نام بانک را وارد کن."
                        } else if (db.addBank(name, accountNumber, amount)) {
                            name = ""
                            accountNumber = ""
                            balance = ""
                            message = "حساب بانکی اضافه شد."
                            onChanged()
                        } else {
                            message = "ثبت حساب انجام نشد."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = buttonColors
                ) {
                    Text("افزودن بانک")
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 18),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "جمع موجودی حساب‌ها",
                    color = financeThemeTextSecondary(activeTheme)
                )
                Text(
                    displayMoney(totalBankBalance),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )
                Text(
                    "تعداد حساب‌ها: ${banks.size}",
                    color = financeThemeTextSecondary(activeTheme)
                )
                if (largestBankBalance > 0L) {
                    Text(
                        "بیشترین موجودی در یک حساب: ${displayMoney(largestBankBalance)}",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
                Divider(color = activeTheme.secondary.copy(alpha = 0.18f))
                Text(
                    "وضعیت تطبیق موجودی",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )
                Text(
                    "حساب‌های بررسی‌شده: ${reconciliationEntries.size} از ${banks.size}",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 12.sp
                )
                Text(
                    if (reconciliationMismatchCount == 0 && reconciliationEntries.isNotEmpty()) {
                        "همه حساب‌های بررسی‌شده با موجودی واقعی برابرند."
                    } else {
                        "حساب‌های دارای اختلاف: $reconciliationMismatchCount"
                    },
                    color = if (reconciliationMismatchCount == 0) financeThemeIncomeColor(activeTheme)
                    else financeThemeExpenseColor(activeTheme),
                    fontWeight = FontWeight.SemiBold
                )
                if (reconciliationEntries.isNotEmpty()) {
                    Text(
                        "جمع اختلاف حساب‌های بررسی‌شده: ${displayMoney(totalReconciliationDifference)}",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Text(
            "حساب‌های بانکی",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        OutlinedTextField(
            value = bankSearch,
            onValueChange = { bankSearch = it },
            label = { Text("جست‌وجوی بانک یا شماره حساب") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("نام", "بیشترین موجودی", "کمترین موجودی").forEach { option ->
                FilterChip(
                    selected = bankSort == option,
                    onClick = { bankSort = option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        if (banks.isEmpty()) {
            Text(
                "هنوز حساب بانکی ثبت نشده است.",
                color = financeThemeTextSecondary(activeTheme)
            )
        } else if (filteredBanks.isEmpty()) {
            Text(
                "حسابی با این عبارت پیدا نشد.",
                color = financeThemeTextSecondary(activeTheme)
            )
        }

        filteredBanks.forEach { bank ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 16),
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 6.dp else if (cardStylePreference == "باز") 13.dp else 10.dp)
                ) {
                    Text(
                        bank.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = financeThemeTextPrimary(activeTheme)
                    )

                    val share = if (totalBankBalance > 0L) {
                        (bank.balance.toFloat() / totalBankBalance.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Text(
                        "سهم از مجموع موجودی: ${(share * 100).toInt()}٪",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                    LinearProgressIndicator(
                        progress = { share },
                        modifier = Modifier.fillMaxWidth(),
                        color = activeTheme.primary,
                        trackColor = activeTheme.secondary.copy(alpha = 0.18f)
                    )

                    if (bank.accountNumber.isNotBlank()) {
                        Text(
                            "شماره حساب: ${bank.accountNumber}",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }

                    OutlinedTextField(
                        value = balanceInputs[bank.id] ?: bank.balance.toString(),
                        onValueChange = {
                            balanceInputs = balanceInputs.toMutableMap().apply {
                                put(
                                    bank.id,
                                    toEnglishDigits(it).filter(Char::isDigit)
                                )
                            }
                        },
                        label = { Text("موجودی ثبت‌شده به تومان") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = actualBalanceInputs[bank.id] ?: "",
                        onValueChange = {
                            actualBalanceInputs = actualBalanceInputs.toMutableMap().apply {
                                put(bank.id, toEnglishDigits(it).filter(Char::isDigit))
                            }
                        },
                        label = { Text("موجودی واقعی از اپ بانک یا کارت‌خوان") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = fieldColors
                    )

                    val actualBalance = actualBalanceInputs[bank.id]?.toLongOrNull()
                    if (actualBalance != null) {
                        val difference = actualBalance - bank.balance
                        Text(
                            when {
                                difference > 0L -> "موجودی واقعی ${displayMoney(difference)} بیشتر است."
                                difference < 0L -> "موجودی واقعی ${displayMoney(kotlin.math.abs(difference))} کمتر است."
                                else -> "موجودی ثبت‌شده و واقعی برابرند."
                            },
                            color = if (difference == 0L) financeThemeIncomeColor(activeTheme)
                            else financeThemeExpenseColor(activeTheme),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val actual = actualBalanceInputs[bank.id]?.toLongOrNull()
                            if (actual == null) {
                                message = "ابتدا موجودی واقعی حساب را وارد کن."
                            } else if (db.updateBankBalance(bank.id, actual)) {
                                balanceInputs = balanceInputs.toMutableMap().apply {
                                    put(bank.id, actual.toString())
                                }
                                message = "موجودی واقعی با موفقیت تطبیق و ذخیره شد."
                                onChanged()
                            } else {
                                message = "ذخیره موجودی واقعی انجام نشد."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تطبیق و ذخیره موجودی واقعی")
                    }

                    Button(
                        onClick = {
                            val amount = balanceInputs[bank.id]?.toLongOrNull()

                            if (amount == null) {
                                message = "موجودی معتبر وارد کن."
                            } else if (db.updateBankBalance(bank.id, amount)) {
                                message = "موجودی به‌روزرسانی شد."
                                onChanged()
                            } else {
                                message = "به‌روزرسانی انجام نشد."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = buttonColors
                    ) {
                        Text("ذخیره موجودی")
                    }

                    TextButton(
                        onClick = {
                            db.deleteBank(bank.id)
                            message = "حساب بانکی حذف شد."
                            onChanged()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "حذف حساب بانکی",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onChanged: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var savedAmount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var goalSearch by remember { mutableStateOf("") }
    var goalSort by remember { mutableStateOf("پیشرفت بیشتر") }

    val goals = remember(refresh) {
        db.getSavingsGoals()
    }
    val totalGoalTarget = goals.sumOf { it.target }
    val totalGoalSaved = goals.sumOf { it.saved }
    val totalGoalRemaining = (totalGoalTarget - totalGoalSaved).coerceAtLeast(0L)
    val filteredGoals = remember(goals, goalSearch, goalSort) {
        val filtered = goals.filter { it.title.contains(goalSearch.trim(), ignoreCase = true) }
        when (goalSort) {
            "بیشترین مبلغ باقی‌مانده" -> filtered.sortedByDescending { (it.target - it.saved).coerceAtLeast(0L) }
            "نام هدف" -> filtered.sortedBy { it.title }
            "جدیدترین" -> filtered.sortedByDescending { it.id }
            else -> filtered.sortedByDescending {
                if (it.target > 0L) it.saved.toDouble() / it.target.toDouble() else 0.0
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = activeTheme.secondary,
        cursorColor = activeTheme.primary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 8.dp else if (cardStylePreference == "باز") 18.dp else 14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20)
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 7.dp else if (cardStylePreference == "باز") 15.dp else 12.dp)
            ) {
                Text(
                    "ایجاد هدف پس‌انداز",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان هدف؛ مثلاً خرید گوشی") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = target,
                    onValueChange = {
                        target = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("مبلغ هدف به تومان") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.primary,
                        contentColor = financeThemeOnPrimary(activeTheme)
                    ),
                    onClick = {
                        val amount = target.toLongOrNull()

                        if (title.isBlank() || amount == null || amount <= 0L) {
                            message = "عنوان و مبلغ معتبر وارد کن."
                        } else if (db.addSavingsGoal(title, amount)) {
                            title = ""
                            target = ""
                            message = "هدف پس‌انداز اضافه شد."
                            onChanged()
                        } else {
                            message = "ثبت هدف انجام نشد."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("افزودن هدف")
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("نمای کلی پس‌انداز", color = financeThemeTextSecondary(activeTheme), fontWeight = FontWeight.Bold)
                Text("مجموع هدف‌ها: ${displayMoney(totalGoalTarget)}", color = financeThemeTextPrimary(activeTheme))
                Text("مجموع پس‌اندازشده: ${displayMoney(totalGoalSaved)}", color = financeThemeIncomeColor(activeTheme), fontWeight = FontWeight.Bold)
                Text("مبلغ باقی‌مانده تا همه هدف‌ها: ${displayMoney(totalGoalRemaining)}", color = financeThemeTextSecondary(activeTheme))
                val overallProgress = if (totalGoalTarget > 0L) (totalGoalSaved.toFloat() / totalGoalTarget.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = overallProgress,
                    modifier = Modifier.fillMaxWidth(),
                    color = activeTheme.primary,
                    trackColor = activeTheme.secondary.copy(alpha = 0.18f)
                )
                Text("پیشرفت کلی: ${(overallProgress * 100).toInt()}٪", color = financeThemeTextPrimary(activeTheme), fontSize = 12.sp)
            }
        }

        Text(
            "هدف‌های پس‌انداز من",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )
        OutlinedTextField(
            value = goalSearch,
            onValueChange = { goalSearch = it },
            label = { Text("جست‌وجوی عنوان هدف") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("پیشرفت بیشتر", "بیشترین مبلغ باقی‌مانده", "نام هدف", "جدیدترین").forEach { option ->
                FilterChip(
                    selected = goalSort == option,
                    onClick = { goalSort = option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }
        Text(
            "نمایش ${filteredGoals.size} هدف از ${goals.size}",
            color = financeThemeTextSecondary(activeTheme),
            fontSize = 12.sp
        )

        if (goals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Text(
                    "هنوز هدفی ثبت نکرده‌ای.",
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 12.dp else if (cardStylePreference == "باز") 22.dp else 18.dp),
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
        }

        if (goals.isNotEmpty() && filteredGoals.isEmpty()) {
            Text("هدفی با این عنوان پیدا نشد.", color = financeThemeTextSecondary(activeTheme))
        }

        filteredGoals.forEach { goal ->
            val progress = (
                goal.saved.toFloat() / goal.target.toFloat()
            ).coerceIn(0f, 1f)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 18)
            ) {
                Column(
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 6.dp else if (cardStylePreference == "باز") 13.dp else 10.dp)
                ) {
                    Text(
                        goal.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = financeThemeTextPrimary(activeTheme)
                    )

                    Text(
                        "مبلغ هدف: ${displayMoney(goal.target)}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "پس‌انداز شده: ${displayMoney(goal.saved)}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Text(
                        "مانده تا هدف: ${displayMoney((goal.target - goal.saved).coerceAtLeast(0L))}",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (activeTheme.id == "royal" || activeTheme.id == "neon") 13.dp else 10.dp),
                        color = activeTheme.primary,
                        trackColor = activeTheme.secondary.copy(
                            alpha = if (activeTheme.id == "royal" || activeTheme.id == "neon") 0.24f else 0.20f
                        )
                    )

                    Text(
                        "پیشرفت: ${(progress * 100).toInt()}٪",
                        color = financeThemeTextPrimary(activeTheme)
                    )

                    OutlinedTextField(
                        value = if (editingId == goal.id) savedAmount else "",
                        onValueChange = {
                            savedAmount = toEnglishDigits(it).filter(Char::isDigit)
                        },
                        label = { Text("مبلغ پس‌انداز فعلی به تومان") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = fieldColors
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
                    ) {
                        Button(
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeTheme.primary,
                                contentColor = financeThemeOnPrimary(activeTheme)
                            ),
                            onClick = {
                                editingId = goal.id
                                val amount = savedAmount.toLongOrNull()
                                if (amount == null) {
                                    savedAmount = goal.saved.toString()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ویرایش مبلغ")
                        }

                        Button(
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeTheme.primary,
                                contentColor = financeThemeOnPrimary(activeTheme)
                            ),
                            onClick = {
                                val amount = savedAmount.toLongOrNull()

                                if (editingId != goal.id || amount == null) {
                                    message = "ابتدا مبلغ را وارد کن و ویرایش را بزن."
                                } else if (db.updateSavingsAmount(goal.id, amount)) {
                                    editingId = null
                                    savedAmount = ""
                                    message = "مبلغ پس‌انداز به‌روزرسانی شد."
                                    onChanged()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ذخیره مبلغ")
                        }
                    }

                    TextButton(
                        onClick = {
                            db.deleteSavingsGoal(goal.id)
                            editingId = null
                            savedAmount = ""
                            onChanged()
                        }
                    ) {
                        Text(
                            "حذف این هدف",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportScreen(
    transactions: List<MoneyTransaction>,
    month: String,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onExport: () -> Unit
) {
    val reportPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 10.dp
        "باز" -> 22.dp
        else -> 16.dp
    }
    val reportSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 20.dp
        else -> 14.dp
    }
    val income = transactions
        .filter { it.type == "درآمد" }
        .sumOf { it.amount }

    val expenses = transactions
        .filter { it.type == "هزینه" }
        .sumOf { it.amount }

    val balance = income - expenses
    val expenseTransactions = transactions.filter { it.type == "هزینه" }
    val incomeTransactions = transactions.filter { it.type == "درآمد" }
    val averageExpense = if (expenseTransactions.isNotEmpty()) expenses / expenseTransactions.size else 0L
    val highestExpense = expenseTransactions.maxByOrNull { it.amount }
    val categoryTotals = expenseTransactions
        .groupBy { it.category.ifBlank { "بدون دسته" } }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }
        .take(5)
    var detailFilter by remember { mutableStateOf("همه") }
    var detailSort by remember { mutableStateOf("جدیدترین") }
    val visibleTransactions = transactions
        .filter { detailFilter == "همه" || it.type == detailFilter }
        .let { list ->
            when (detailSort) {
                "بیشترین مبلغ" -> list.sortedByDescending { it.amount }
                "کمترین مبلغ" -> list.sortedBy { it.amount }
                else -> list.sortedByDescending { it.date }
            }
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(reportPadding),
        verticalArrangement = Arrangement.spacedBy(reportSpacing)
    ) {
        Text(
            "گزارش مالی ماه $month",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            color = financeThemeTextPrimary(activeTheme)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(reportPadding),
                verticalArrangement = Arrangement.spacedBy(reportSpacing - 2.dp)
            ) {
                Text(
                    "خلاصه عملکرد ماه",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                Text(
                    "مجموع درآمد: ${displayMoney(income)}",
                    color = financeThemeIncomeColor(activeTheme)
                )
                Text(
                    "مجموع هزینه: ${displayMoney(expenses)}",
                    color = financeThemeExpenseColor(activeTheme)
                )

                HorizontalDivider(color = financeThemeTextSecondary(activeTheme))

                Text(
                    "مانده نهایی: ${displayMoney(balance)}",
                    fontWeight = FontWeight.Bold,
                    color = if (balance >= 0) {
                        financeThemeIncomeColor(activeTheme)
                    } else {
                        financeThemeExpenseColor(activeTheme)
                    }
                )

                Text(
                    "تعداد تراکنش‌ها: ${transactions.size}",
                    color = financeThemeTextSecondary(activeTheme)
                )
                Text(
                    "میانگین هر هزینه: ${displayMoney(averageExpense)}",
                    color = financeThemeTextSecondary(activeTheme)
                )
                Text(
                    "تعداد درآمدها: ${incomeTransactions.size}  |  تعداد هزینه‌ها: ${expenseTransactions.size}",
                    color = financeThemeTextSecondary(activeTheme)
                )
                if (highestExpense != null) {
                    HorizontalDivider(color = financeThemeTextSecondary(activeTheme).copy(alpha = 0.25f))
                    Text(
                        "بیشترین هزینه: ${highestExpense.category} — ${displayMoney(highestExpense.amount)}",
                        color = financeThemeExpenseColor(activeTheme),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (categoryTotals.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 20),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(reportPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "پنج دسته پرهزینه ماه",
                        color = financeThemeTextPrimary(activeTheme),
                        fontWeight = FontWeight.Bold
                    )
                    categoryTotals.forEachIndexed { index, pair ->
                        val share = if (expenses > 0L) (pair.second.toFloat() / expenses).coerceIn(0f, 1f) else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${index + 1}. ${pair.first}",
                                    color = financeThemeTextPrimary(activeTheme),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    displayMoney(pair.second),
                                    color = financeThemeExpenseColor(activeTheme),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { share },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                                color = financeThemeExpenseColor(activeTheme),
                                trackColor = financeThemeExpenseColor(activeTheme).copy(alpha = 0.14f)
                            )
                            Text(
                                "${(share * 100).toInt()}٪ از کل هزینه‌های ماه",
                                color = financeThemeTextSecondary(activeTheme),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onExport,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeTheme.primary
            )
        ) {
            Text("ذخیره گزارش به صورت PDF")
        }

        Text(
            "جزئیات تراکنش‌های این ماه",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf("همه", "درآمد", "هزینه").forEach { type ->
                FilterChip(
                    selected = detailFilter == type,
                    onClick = { detailFilter = type },
                    label = { Text(type) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf("جدیدترین", "بیشترین مبلغ", "کمترین مبلغ").forEach { sort ->
                FilterChip(
                    selected = detailSort == sort,
                    onClick = { detailSort = sort },
                    label = { Text(sort, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.secondary,
                        selectedLabelColor = financeThemeOnSecondary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        Text(
            "نمایش ${visibleTransactions.size} از ${transactions.size} تراکنش",
            color = financeThemeTextSecondary(activeTheme),
            fontSize = 12.sp
        )

        if (transactions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Text(
                    "هنوز تراکنشی در این ماه ثبت نشده است.",
                    modifier = Modifier.padding(reportPadding),
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
        } else {
            if (visibleTransactions.isEmpty()) {
                EmptyCard(
                    message = "برای این نوع تراکنش موردی در این ماه ثبت نشده است.",
                    activeTheme = activeTheme
                )
            }
            visibleTransactions.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                        containerColor = activeTheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(reportPadding - 2.dp),
                        verticalArrangement = Arrangement.spacedBy((reportSpacing / 2).coerceAtLeast(4.dp))
                    ) {
                        Text(
                            item.type,
                            fontWeight = FontWeight.Bold,
                            color = if (item.type == "درآمد") Green else Red
                        )

                        Text(
                            "مبلغ: ${displayMoney(item.amount)}",
                            color = financeThemeTextPrimary(activeTheme)
                        )
                        Text(
                            "دسته‌بندی: ${item.category}",
                            color = financeThemeTextSecondary(activeTheme)
                        )

                        if (item.note.isNotBlank()) {
                            Text(
                                "توضیحات: ${item.note}",
                                color = financeThemeTextSecondary(activeTheme)
                            )
                        }

                        Text(
                            "تاریخ: ${displayDate(item.date)}",
                            color = financeThemeTextSecondary(activeTheme)
                        )
                    }
                }
            }
        }
    }
}

private fun buildPdfLayout(
    text: String,
    width: Int,
    textSize: Float,
    bold: Boolean
): StaticLayout {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        this.textSize = textSize
        typeface = Typeface.create(
            "sans-serif",
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
    }

    return StaticLayout.Builder.obtain(
        text,
        0,
        text.length,
        paint,
        width
    )
        .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
        .setTextDirection(TextDirectionHeuristics.RTL)
        .setIncludePad(false)
        .build()
}

private fun createMonthlyPdf(
    context: Context,
    uri: Uri,
    transactions: List<MoneyTransaction>,
    month: String,
    currency: String,
    dateFormat: String
) {
    val document = PdfDocument()

    var pageNumber = 0
    var currentPage: PdfDocument.Page? = null
    var canvas: Canvas? = null
    var y = 0f

    val income = transactions
        .filter { it.type == "درآمد" }
        .sumOf { it.amount }

    val expenses = transactions
        .filter { it.type == "هزینه" }
        .sumOf { it.amount }

    val balance = income - expenses
    val incomeTransactions = transactions.filter { it.type == "درآمد" }
    val expenseTransactions = transactions.filter { it.type == "هزینه" }
    val averageExpense = if (expenseTransactions.isNotEmpty()) {
        expenses / expenseTransactions.size
    } else 0L
    val largestExpense = expenseTransactions.maxByOrNull { it.amount }
    val categoryTotals = expenseTransactions
        .groupBy { it.category }
        .mapValues { (_, items) -> items.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    fun startPage() {
        currentPage?.let { document.finishPage(it) }

        pageNumber++

        val info = PdfDocument.PageInfo.Builder(
            595,
            842,
            pageNumber
        ).create()

        currentPage = document.startPage(info)
        canvas = currentPage!!.canvas
        y = 45f

        val titleLayout = buildPdfLayout(
            "گزارش مالی ماه $month",
            515,
            21f,
            true
        )

        canvas!!.save()
        canvas!!.translate(40f, y)
        titleLayout.draw(canvas!!)
        canvas!!.restore()

        y += titleLayout.height + 25f
    }

    fun writeLine(
        text: String,
        size: Float = 14f,
        bold: Boolean = false
    ) {
        val layout = buildPdfLayout(text, 515, size, bold)

        if (y + layout.height > 790f) {
            startPage()
        }

        canvas!!.save()
        canvas!!.translate(40f, y)
        layout.draw(canvas!!)
        canvas!!.restore()

        y += layout.height + 12f
    }

    try {
        startPage()

        writeLine("خلاصه عملکرد ماه", 17f, true)
        writeLine("مجموع درآمد: ${money(income, currency)}")
        writeLine("مجموع هزینه: ${money(expenses, currency)}")
        writeLine("مانده نهایی: ${money(balance, currency)}", 15f, true)
        writeLine("تعداد تراکنش‌ها: ${transactions.size}")
        writeLine("تعداد درآمدها: ${incomeTransactions.size}")
        writeLine("تعداد هزینه‌ها: ${expenseTransactions.size}")
        writeLine("میانگین هر هزینه: ${money(averageExpense, currency)}")
        largestExpense?.let {
            writeLine("بیشترین هزینه: ${money(it.amount, currency)} - ${it.category}")
        }
        writeLine("----------------------------------------")

        writeLine("هزینه‌ها به تفکیک دسته‌بندی", 17f, true)
        if (categoryTotals.isEmpty()) {
            writeLine("هزینه‌ای برای دسته‌بندی وجود ندارد.")
        } else {
            categoryTotals.forEachIndexed { index, entry ->
                val (category, amount) = entry
                val share = if (expenses > 0L) amount * 100.0 / expenses else 0.0
                writeLine("${index + 1}. $category: ${money(amount, currency)} (${"%.1f".format(Locale.US, share)}٪)")
            }
        }
        writeLine("----------------------------------------")

        writeLine("جزئیات تراکنش‌ها", 17f, true)

        if (transactions.isEmpty()) {
            writeLine("در این ماه هیچ تراکنشی ثبت نشده است.")
        } else {
            transactions.sortedByDescending { it.date }.forEach { item ->
                writeLine(
                    "${item.type} - ${money(item.amount, currency)}",
                    14f,
                    true
                )
                writeLine("دسته‌بندی: ${item.category}")

                if (item.note.isNotBlank()) {
                    writeLine("توضیحات: ${item.note}")
                }

                writeLine("تاریخ: ${formatDisplayDate(item.date, dateFormat)}")
                writeLine("----------------------------------------")
            }
        }

        currentPage?.let {
            document.finishPage(it)
            currentPage = null
        }

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw Exception("امکان باز کردن فایل وجود ندارد.")

        output.use {
            document.writeTo(it)
        }

    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        currentPage?.let {
            document.finishPage(it)
        }
        document.close()
    }
}
@Composable
private fun BackupScreen(
    message: String,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onCreateBackup: () -> Unit,
    onRestore: () -> Unit
) {
    val backupPadding = when (cardStylePreference) {
        "جمع‌وجور" -> 10.dp
        "باز" -> 22.dp
        else -> 16.dp
    }
    val backupSpacing = when (cardStylePreference) {
        "جمع‌وجور" -> 8.dp
        "باز" -> 18.dp
        else -> 16.dp
    }
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
             .padding(backupPadding),
        verticalArrangement = Arrangement.spacedBy(backupSpacing)
    ) {
        Text(
            "پشتیبان‌گیری اطلاعات",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(backupPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "از اطلاعات مالی و تنظیمات برنامه یک فایل پشتیبان تهیه کن.",
                    color = financeThemeTextPrimary(activeTheme),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "فایل شامل تراکنش‌ها، حساب‌ها، دسته‌بندی‌ها، پس‌انداز، قرض و بدهی و تنظیمات شخصی‌سازی است.",
                    color = financeThemeTextSecondary(activeTheme)
                )
                Text(
                    "پشتیبان فقط با انتخاب خودت ذخیره می‌شود. فایل را در محل امن نگه دار؛ ممکن است اطلاعات مالی خصوصی داشته باشد.",
                    color = financeThemeTextSecondary(activeTheme),
                    fontSize = 12.sp
                )
            }
        }

        Button(
            onClick = onCreateBackup,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeTheme.primary
            )
        ) {
            Text("ایجاد فایل پشتیبان")
        }

        OutlinedButton(
            onClick = { showConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = activeTheme.primary
            ),
            border = BorderStroke(
                1.dp,
                activeTheme.primary
            )
        ) {
            Text("بازیابی اطلاعات از فایل")
        }

        if (message.isNotBlank()) {
            Text(
                message,
                color = financeThemeTextPrimary(activeTheme)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Text(
                "مهم: بازیابی، اطلاعات فعلی را جایگزین می‌کند. قبل از ادامه، تاریخ و نام فایل را بررسی کن و اگر اطلاعات فعلی برایت مهم است، ابتدا یک نسخه پشتیبان جداگانه بگیر.",
                modifier = Modifier.padding(16.dp),
                color = financeThemeTextSecondary(activeTheme)
            )
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = activeTheme.surface,
            title = {
                Text(
                    "تأیید بازیابی",
                    color = financeThemeTextPrimary(activeTheme)
                )
            },
            text = {
                Text(
                    "با انتخاب فایل، ابتدا اعتبار و سلامت پایگاه داده بررسی می‌شود. اگر فایل معتبر باشد، اطلاعات مالی فعلی با نسخه داخل فایل جایگزین خواهد شد. مطمئنی؟",
                    color = financeThemeTextSecondary(activeTheme)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        onRestore()
                    }
                ) {
                    Text(
                        "ادامه",
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirm = false }
                ) {
                    Text(
                        "انصراف",
                        color = financeThemeTextSecondary(activeTheme)
                    )
                }
            },
            titleContentColor = financeThemeTextPrimary(activeTheme),
            textContentColor = financeThemeTextSecondary(activeTheme)
        )
    }
}
private fun createFinanceBackup(
    context: Context,
    db: FinanceDb,
    preferences: android.content.SharedPreferences,
    uri: Uri
) {
    val databaseFile = context.getDatabasePath("finance.db")

    db.writableDatabase.rawQuery(
    "PRAGMA wal_checkpoint(FULL)",
    null
).use { cursor ->
    cursor.moveToFirst()
    }
    db.close()

    try {
        if (!databaseFile.exists() || databaseFile.length() == 0L) {
            throw Exception("فایل اطلاعات برنامه پیدا نشد.")
        }

        val settings = Properties()

        preferences.all.forEach { (key, value) ->
            when (value) {
                is String -> settings.setProperty(key, "S|$value")
                is Boolean -> settings.setProperty(key, "B|$value")
                is Int -> settings.setProperty(key, "I|$value")
                is Long -> settings.setProperty(key, "L|$value")
                is Float -> settings.setProperty(key, "F|$value")
            }
        }

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw Exception("فایل قابل ذخیره نیست.")

        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("finance.db"))

            FileInputStream(databaseFile).use { input ->
                input.copyTo(zip)
            }

            zip.closeEntry()

            zip.putNextEntry(ZipEntry("settings.properties"))
            settings.store(zip, "Finance App Backup")
            zip.closeEntry()

            val backupInfo = Properties().apply {
                setProperty("format", "1")
                setProperty("app", "مدیریت مالی")
                setProperty("createdAt", System.currentTimeMillis().toString())
                setProperty("database", "finance.db")
            }
            zip.putNextEntry(ZipEntry("backup-info.properties"))
            backupInfo.store(zip, "Finance App Backup Information")
            zip.closeEntry()
        }
    } finally {
        db.writableDatabase
    }
}

private fun restoreFinanceBackup(
    context: Context,
    db: FinanceDb,
    preferences: android.content.SharedPreferences,
    uri: Uri
) {
    val tempDatabase = File(context.cacheDir, "restore_finance.db")
    val settings = Properties()
    val backupInfo = Properties()
    var databaseFound = false
    var settingsFound = false
    val seenEntries = mutableSetOf<String>()
    val maxDatabaseBytes = 100L * 1024L * 1024L
    val maxSettingsBytes = 2L * 1024L * 1024L

    val input = context.contentResolver.openInputStream(uri)
        ?: throw Exception("فایل قابل خواندن نیست.")

    try {
        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry

            while (entry != null) {
                if (!seenEntries.add(entry.name)) {
                    throw Exception("فایل پشتیبان ورودی تکراری دارد.")
                }

                when (entry.name) {
                    "finance.db" -> {
                        var copied = 0L
                        FileOutputStream(tempDatabase).use { output ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                val count = zip.read(buffer)
                                if (count < 0) break
                                copied += count
                                if (copied > maxDatabaseBytes) {
                                    throw Exception("حجم پایگاه داده داخل فایل بیش از حد مجاز است.")
                                }
                                output.write(buffer, 0, count)
                            }
                            output.fd.sync()
                        }
                        databaseFound = true
                    }

                    "settings.properties" -> {
                        val bytes = zip.readBytes()
                        if (bytes.size.toLong() > maxSettingsBytes) {
                            throw Exception("حجم تنظیمات داخل فایل بیش از حد مجاز است.")
                        }
                        settings.load(java.io.ByteArrayInputStream(bytes))
                        settingsFound = true
                    }

                    "backup-info.properties" -> {
                        val bytes = zip.readBytes()
                        if (bytes.size.toLong() > 64L * 1024L) {
                            throw Exception("اطلاعات شناسنامه فایل معتبر نیست.")
                        }
                        backupInfo.load(java.io.ByteArrayInputStream(bytes))
                    }
                }

                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
    } catch (e: Exception) {
        tempDatabase.delete()
        throw e
    }

    if (!backupInfo.isEmpty) {
        if (backupInfo.getProperty("app") != "مدیریت مالی" ||
            backupInfo.getProperty("format") != "1" ||
            backupInfo.getProperty("database") != "finance.db"
        ) {
            tempDatabase.delete()
            throw Exception("این فایل متعلق به نسخه پشتیبان قابل پشتیبانی برنامه نیست.")
        }
    }

    if (!databaseFound || tempDatabase.length() == 0L) {
    tempDatabase.delete()
    throw Exception("فایل پشتیبان معتبر نیست.")
}

val checkDatabase = SQLiteDatabase.openDatabase(
    tempDatabase.absolutePath,
    null,
    SQLiteDatabase.OPEN_READONLY
)
val databaseIsHealthy = checkDatabase.rawQuery(
    "PRAGMA quick_check",
    null
).use { cursor ->
    cursor.moveToFirst() && cursor.getString(0) == "ok"
}

if (!databaseIsHealthy) {
    checkDatabase.close()
    tempDatabase.delete()
    throw Exception("فایل پشتیبان خراب است و قابل بازیابی نیست.")
}
val hasTransactionsTable = checkDatabase.rawQuery(
    "SELECT name FROM sqlite_master WHERE type='table' AND name='transactions'",
    null
).use { cursor ->
    cursor.moveToFirst()
}

checkDatabase.close()

if (!hasTransactionsTable) {
    tempDatabase.delete()
    throw Exception("ساختار فایل پشتیبان معتبر نیست.")
}

if (!settingsFound || settings.isEmpty) {
    tempDatabase.delete()
    throw Exception("تنظیمات داخل فایل پشتیبان پیدا نشد.")
}

db.close()

    val databaseFile = context.getDatabasePath("finance.db")
databaseFile.parentFile?.mkdirs()

val newDatabaseFile = File(databaseFile.parentFile, "finance_restore.db")

FileInputStream(tempDatabase).use { inputStream ->
    FileOutputStream(newDatabaseFile).use { output ->
        inputStream.copyTo(output)
        output.fd.sync()
    }
}

File(databaseFile.path + "-wal").delete()
File(databaseFile.path + "-shm").delete()

val oldDatabaseFile = File(
    databaseFile.parentFile,
    "finance_before_restore.db"
)

oldDatabaseFile.delete()

if (databaseFile.exists() && !databaseFile.renameTo(oldDatabaseFile)) {
    newDatabaseFile.delete()
    throw Exception("ذخیره اطلاعات قبلی ناموفق بود.")
}

if (!newDatabaseFile.renameTo(databaseFile)) {
    if (oldDatabaseFile.exists()) {
        oldDatabaseFile.renameTo(databaseFile)
    }
    newDatabaseFile.delete()
    throw Exception("بازیابی انجام نشد؛ اطلاعات قبلی حفظ شدند.")
}

oldDatabaseFile.delete()

tempDatabase.delete()

    db.writableDatabase

    val editor = preferences.edit().clear()

    settings.stringPropertyNames().forEach { key ->
        val value = settings.getProperty(key) ?: return@forEach
        val separator = value.indexOf('|')

        if (separator < 0) return@forEach

        val type = value.substring(0, separator)
        val content = value.substring(separator + 1)

        when (type) {
            "S" -> editor.putString(key, content)
            "B" -> editor.putBoolean(key, content.toBoolean())
            "I" -> editor.putInt(key, content.toInt())
            "L" -> editor.putLong(key, content.toLong())
            "F" -> editor.putFloat(key, content.toFloat())
        }
    }

    editor.apply()
}
internal fun smartSupportDestination(question: String): String? {
    val normalized = question
        .trim()
        .lowercase()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace("‌", " ")
        .replace(Regex("[ًٌٍَُِّْٰـ؟?!،,؛;:.]+"), " ")
        .replace(Regex("\\s+"), " ")

    if (normalized.isBlank()) return null

    fun hasAny(vararg phrases: String): Boolean =
        phrases.any { normalized.contains(it) }

    return when {
        hasAny("پشتیبانی هوشمند", "راهنمای پشتیبانی", "چطور از پشتیبانی استفاده کنم", "این ربات چیکار می کند") -> "پشتیبانی هوشمند"
        hasAny("خانه", "صفحه اصلی", "داشبورد", "برگشت به صفحه اول", "صفحه اول برنامه") -> "خانه"
        hasAny("تنظیمات برنامه", "تنظیمات عمومی", "تنظیمات کجاست", "تنظیمات برنامه کجاست") -> "تنظیمات"
        hasAny("تغییر نام برنامه", "اسم برنامه", "نام برنامه") -> "شخصی‌سازی"
        hasAny(
            "ماشین حساب", "ماشین‌حساب", "حسابگر", "محاسبه کن", "ماشین حساب کجاست",
            "جمع و تفریق", "ضرب و تقسیم", "حساب کتاب", "با چی حساب کنم", "ماشین حسابو باز کن",
            "حافظه ماشین حساب", "ذخیره عدد در ماشین حساب", "ام سی", "ام آر", "m+", "m-",
            "محاسبه مبلغ", "درصد حساب کن", "درصد بگیر", "ماشین حساب باز شه", "ماشین حساب گوشی برنامه"
        ) -> "ماشین‌حساب"

        hasAny(
            "پس انداز", "پس‌انداز", "هدف مالی", "جمع کردن پول", "پس انداز بسازم",
            "قلک", "پول کنار بذارم", "پول پس انداز کنم", "چجوری پس انداز کنم",
            "برای آینده پول جمع", "هدف پس انداز", "میخوام پول جمع کنم",
            "موجودی پس انداز", "برداشت از پس انداز", "واریز به پس انداز", "چقدر تا هدفم مونده",
            "هدفم چقدر پیشرفت کرده", "پس اندازم چقدره", "از قلکم پول بردارم",
            "به هدفم پول اضافه کنم", "پس انداز ماهانه", "هدف پس انداز جدید",
            "پول جمع شده برای هدف", "چقدر دیگه باید پس انداز کنم"
        ) -> "پس‌انداز"

        hasAny(
            "قرض", "بدهی", "وام", "طلب", "پول قرض دادم", "قرض ثبت کنم",
            "پول قرض گرفتم", "بدهکار", "طلبکار", "به کسی پول دادم",
            "از کسی پول گرفتم", "پول دستی دادم", "پول دستی گرفتم",
            "باید بهش پول پس بدم", "یکی بهم بدهکاره", "پولمو پس داد", "قرضمو تسویه کنم",
            "قسط بدهی", "تسویه قرض", "بدهی من چقدره", "طلب من چقدره",
            "پول قرضی رو پس گرفتم", "قرض جدید", "بدهی جدید", "ثبت طلب",
            "کی باید پولمو پس بده", "به کی بدهکارم", "پرداخت بدهی", "دریافت طلب"
        ) -> "قرض و بدهی"

        hasAny(
            "پیامک ثبت نمی شود", "پیامک ثبت نمیشه", "پیامک بانکی ثبت",
            "ریال به تومان", "تومان به ریال", "موجودی به جای مبلغ",
            "موجودی بجای مبلغ", "مبلغ تراکنش", "خرید اینترنت بلو",
            "بسته اینترنت", "شارژ اینترنت", "پیامک بانک نمیاد",
            "پیامک بانک نمیاد تو برنامه", "پیامک رو نمی خونه",
            "پیامک نمی خونه", "اس ام اس نمی خونه", "پیامک نمیاد",
            "پول واریز شد ولی ثبت نشد", "برداشت ثبت نشده",
            "پیامک بانکی کار نمی کنه", "تراکنش خودکار ثبت نمیشه", "پیامک رو دریافت نمی کنه",
            "مبلغ پیامک اشتباهه", "پیامک تکراری ثبت شد", "چرا پیامک دوبار ثبت شد"
        ) -> "تنظیم پیامک بانک‌ها"

        hasAny(
            "پیامک", "اس ام اس", "sms", "قانون بانک", "تشخیص بانک",
            "پیام بانک", "ثبت خودکار پیامک", "پیامک بانکی"
        ) -> "تنظیم پیامک بانک‌ها"

        hasAny(
            "دسته بندی", "دسته‌بندی", "گروه هزینه", "گروه درآمد",
            "دسته جدید", "دسته سفارشی", "دسته بندی جدید", "دسته هزینه جدید", "دسته درآمد جدید", "آیکون دسته", "گروه درآمد جدید", "گروه هزینه جدید", "دسته درآمد بسازم", "دسته هزینه بسازم",
            "رنگ دسته", "ویرایش دسته", "حذف دسته"
        ) -> "دسته‌بندی‌ها"

        hasAny(
            "تطبیق موجودی", "موجودی واقعی", "موجودی ثبت شده", "موجودی ثبت‌شده",
            "موجودی با بانک یکی نیست", "موجودی حساب اشتباه", "اختلاف موجودی",
            "موجودی کیف پول", "مانده حساب", "موجودی بانکمو اصلاح کنم",
            "بانک", "حساب بانکی", "موجودی حساب", "اضافه کردن حساب",
            "افزودن حساب", "شماره حساب", "حساب جدید", "کارت بانکی", "حساب نقدی"
        ) -> "مدیریت بانک‌ها"

        hasAny(
            "مرکز اعلان", "اعلان های برنامه", "اعلان‌های برنامه", "اعلان های خوانده نشده", "اعلان‌های خوانده نشده", "پیام های برنامه",
            "پیام‌های برنامه", "اعلان خوانده نشده", "اعلان ها کجاست", "زنگوله",
            "اعلان جدید", "پیام جدید برنامه"
        ) -> "مرکز اعلان‌ها"

        hasAny(
            "هشدار", "اعلان بودجه", "درصد هشدار", "آلارم",
            "اعلان مالی", "اخطار هزینه", "وقتی خرج زیاد شد",
            "خبرم کن", "هشدار مصرف", "هشدار نزدیک سقف", "هشدار صد درصد",
            "هشدار هشتاد درصد", "صدای هشدار", "هشدار با لرزش", "اعلان بی صدا"
        ) -> "تنظیم هشدارها"

        hasAny(
            "بودجه", "سقف هزینه", "محدودیت خرج", "برنامه ریزی خرج",
            "حد خرج", "بودجه ماهانه", "چقدر برای خرج کنار بذارم",
            "سقف مخارج", "بودجه هر دسته", "بودجه خوراک", "بودجه ماه جاری",
            "چقدر از بودجه مونده", "مصرف بودجه", "بودجه بندی دسته ها",
            "بودجه این ماه تموم شد", "چقدر دیگه میتونم خرج کنم",
            "برای هر دسته چقدر تعیین کنم", "بودجه جدید بسازم",
            "بودجه ماه بعد", "هزینه از سقف بودجه رد شد",
            "باقی مانده بودجه", "میزان مصرف دسته", "سقف خرج ماهانه"
        ) -> "بودجه‌بندی"

        hasAny(
            "گزارش", "pdf", "پی دی اف", "خروجی گرفتن",
            "فایل گزارش", "چاپ گزارش", "گزارش ماهانه", "گزارش هزینه ها",
            "گزارش درآمدها", "گزارش روزانه", "گزارش هفتگی", "ذخیره گزارش در گوشی"
        ) -> "گزارش‌ها و PDF"

        hasAny(
            "پشتیبان", "بکاپ", "backup", "بازیابی اطلاعات",
            "نسخه پشتیبان", "انتقال اطلاعات", "برگرداندن اطلاعات",
            "بکاپ گرفتن", "بازیابی بکاپ", "اطلاعاتمو منتقل کنم", "فایل پشتیبان کجاست", "برگردوندن نسخه پشتیبان", "بازیابی فایل پشتیبان", "اطلاعات قبلی رو برگردونم"
        ) -> "پشتیبان‌گیری"

        hasAny(
            "رمز", "قفل", "امنیت", "محافظت", "قفل کردن بخش",
            "رمز چهار رقمی", "رمز چهاررقمی", "بخش خصوصی",
            "قفل گزارش", "قفل پس انداز", "قفل تاریخچه", "رمز بخش ها", "رمز ماشین حساب"
        ) -> "قفل بخش‌های خصوصی"

        hasAny(
            "شخصی سازی", "شخصی‌سازی", "تم", "قالب", "آیکون",
            "ظاهر برنامه", "رنگ برنامه", "تغییر شکل", "اندازه نوشته",
            "فونت برنامه", "چیدمان صفحه", "تم عوض کنم", "رنگ نوشته",
            "نوشته ها خوانا نیست", "متن ها دیده نمیشن", "ظاهر برنامه رو عوض کنم",
            "تم روشن", "تم تاریک", "رنگ نوشته ها", "آیکون شناور", "آیکون ربات", "اندازه متن ها"
        ) -> "شخصی‌سازی"

        hasAny(
            "جستجو", "تاریخچه", "تراکنش های قبلی", "سوابق",
            "تراکنش قبلی", "پیدا کردن تراکنش", "فیلتر تراکنش",
            "تراکنش تکراری", "تراکنش اشتباه", "پیدا کردن پرداخت", "پیدا کردن واریز",
            "ویرایش تراکنش", "حذف تراکنش", "پاک کردن تراکنش",
            "تراکنشم کجاست", "تراکنش امروز", "تراکنش دیروز", "تراکنش با مبلغ مشخص",
            "تراکنش های یک بانک", "تراکنش اشتباه ثبت شده"
        ) -> "جستجو و تاریخچه"

        hasAny(
            "درآمد", "حقوق", "واریزی", "پول گرفتم", "ثبت پول",
            "دریافت پول", "پول واریز شد", "پول وارد برنامه کنم",
            "ثبت دریافتی", "درآمد جدید", "حقوقم", "درآمد نقدی", "پول نقد گرفتم",
            "کارت هدیه گرفتم", "هدیه نقدی", "ثبت حقوق ماهانه", "پاداش گرفتم", "درآمد متفرقه"
        ) -> "ثبت درآمد"

        hasAny(
            "هزینه", "خرج", "خرید", "پرداخت کردم", "ثبت پرداخت",
            "پول خرج کردم", "برداشت پول", "ثبت مخارج",
            "هزینه روزانه", "پول از حسابم کم شد", "پرداخت جدید",
            "خرید روزانه", "هزینه نقدی", "خرج نقدی", "پرداخت با کارت", "هزینه متفرقه", "پول خرج کردم"
        ) -> "ثبت هزینه"

        else -> null
    }
}

private fun smartSupportAnswer(destination: String): String = when (destination) {
    "خانه" -> "برای دیدن نمای کلی و میانبرهای اصلی، گزینه «خانه» را از منوی کناری انتخاب کن. از کارت‌های صفحه اصلی یا منوی کناری می‌توانی به بخش‌های مختلف بروی."
    "تنظیمات" -> "از منوی کناری، بخش «تنظیمات» را باز کن. برای تغییر ظاهر و آیکون برنامه، وارد «شخصی‌سازی» شو؛ نام برنامه ثابت است."
    "پشتیبانی هوشمند" -> "این بخش راهنمای آفلاین و جست‌وجوی موضوعی دارد. سؤال را با نام صفحه یا کار موردنظر بنویس و برای بازکردن صفحه مربوط، دکمه «رفتن به بخش مرتبط» را بزن. پاسخگوی آنلاین در آپدیت‌های بعدی فعال می‌شود."
    "ماشین‌حساب" -> "از صفحه اصلی یا منوی کناری ماشین‌حساب را باز کن. عددها و عملگرها را وارد کن؛ محاسبات و تاریخچه محاسبه‌ها در همان بخش در دسترس‌اند."
    "پس‌انداز" -> "برای شروع، در بخش پس‌انداز هدفی با نام و مبلغ موردنظر بساز. برای افزایش موجودی، واریز و برای کم‌کردن آن، برداشت ثبت کن. در صفحه همان هدف، موجودی فعلی، مبلغ باقی‌مانده تا رسیدن به هدف و تاریخچه واریزها و برداشت‌ها را بررسی کن."
    "قرض و بدهی" -> "در بخش قرض و بدهی، مورد جدید بساز و مشخص کن پول را قرض داده‌ای یا گرفته‌ای. مبلغ، شخص و توضیحات را ثبت کن؛ هنگام پس‌دادن یا دریافت پول، پرداخت یا دریافت مربوط را ثبت کن تا مانده و سوابق هر مورد قابل پیگیری باشد."
    "تنظیم پیامک بانک‌ها" -> "در تنظیم پیامک بانک‌ها، قانون بانک را فعال و تطابق نام بانک یا کلیدواژه فرستنده را بررسی کن. کلیدواژه‌های واریز و برداشت، واحد ریال/تومان و در صورت نیاز الگوی شروع و پایان مبلغ را تنظیم کن. کلیدواژه موجودی کمک می‌کند خط موجودی از مبلغ تراکنش جدا بماند. برای اطمینان، پیامک نمونه را آزمایش کن؛ برنامه فقط اطلاعات استخراج‌شده تراکنش را نگه می‌دارد، نه متن خام پیامک."
    "مرکز اعلان‌ها" -> "از مرکز اعلان‌ها، پیام‌های برنامه و هشدارهای مالی را ببین. اعلان‌های خوانده‌نشده مشخص‌اند؛ با بازکردن هر اعلان می‌توانی به بخش مرتبط بروی و وضعیت خوانده‌شدن آن را مدیریت کنی."
    "دسته‌بندی‌ها" -> "در بخش دسته‌بندی‌ها می‌توانی گروه‌های درآمد و هزینه را ببینی، دسته جدید بسازی و برای دسته‌های سفارشی نام، رنگ و آیکون انتخاب کنی. برای اصلاح یا حذف، دسته موردنظر را باز کن."
    "مدیریت بانک‌ها" -> "از منوی برنامه وارد مدیریت بانک‌ها شو. برای افزودن حساب، گزینه افزودن را بزن و نام بانک یا حساب نقدی و اطلاعات خواسته‌شده را ثبت کن. برای اصلاح، حساب را باز کن و ویرایش را بزن. اگر موجودی برنامه با موجودی واقعی بانک یا پول نقدت فرق دارد، موجودی واقعی را بررسی و مانده ثبت‌شده را اصلاح کن؛ قبل از اصلاح، تراکنش‌های اخیر همان حساب را هم مرور کن تا اختلاف دوباره ایجاد نشود."
    "تنظیم هشدارها" -> "در تنظیم هشدارها، آستانه و نوع اعلان موردنظرت را انتخاب کن تا هشدارها مطابق تنظیماتت نمایش داده شوند."
    "بودجه‌بندی" -> "در بخش بودجه‌بندی، دسته هزینه و ماه موردنظر را انتخاب کن و سقف بودجه را ثبت کن. در ادامه مقدار خرج‌شده و باقی‌مانده هر دسته را بررسی کن؛ هشدارهای نزدیک‌شدن به سقف را نیز از تنظیم هشدارها مدیریت کن."
    "گزارش‌ها و PDF" -> "بازه و اطلاعات گزارش را انتخاب کن و خروجی PDF بگیر. هنگام ذخیره، پوشه مقصد را مشخص کن."
    "پشتیبان‌گیری" -> "از بخش پشتیبان‌گیری، نسخه پشتیبان دستی تهیه کن و فایل را در محل امن نگه دار. پیش از بازیابی، مطمئن شو فایل متعلق به همین برنامه و نسخه قابل پشتیبانی است."
    "قفل بخش‌های خصوصی" -> "ابتدا رمز چهاررقمی بخش‌های خصوصی را تنظیم کن؛ سپس فقط بخش‌هایی را که می‌خواهی محافظت شوند انتخاب کن."
    "شخصی‌سازی" -> "از بخش شخصی‌سازی، یکی از هشت تم را انتخاب کن و پیش‌نمایش آن را ببین. تغییر تم باید فقط ظاهر را عوض کند و نوشته‌ها و آیکون‌ها همچنان خوانا بمانند. اگر متنی کم‌رنگ یا ناخوانا بود، تم دیگری را انتخاب کن و از تنظیم اندازه نوشته‌ها هم کمک بگیر. چیدمان صفحه اصلی و آیکون برنامه نیز از همین بخش قابل تنظیم‌اند؛ نام برنامه ثابت است."
    "جستجو و تاریخچه" -> "در جستجو و تاریخچه، تراکنش‌ها را با فیلترهایی مثل نوع، مبلغ، تاریخ، بانک و دسته‌بندی محدود کن و سوابق را بررسی کن."
    "ثبت درآمد" -> "ثبت درآمد را باز کن، مبلغ و دسته‌بندی را وارد کن، تاریخ و توضیحات لازم را مشخص کن و ذخیره بزن."
    "ثبت هزینه" -> "ثبت هزینه را باز کن، مبلغ و دسته‌بندی مناسب را انتخاب کن و پس از بررسی تاریخ و توضیحات، تراکنش را ذخیره کن."
    else -> "موضوع موردنظر را از آموزش‌های پایین انتخاب کن تا راهنمای مرحله‌به‌مرحله آن را ببینی."
}

@Composable
private fun SmartSupportScreen(
    activeTheme: AppThemePreset,
    onNavigate: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("همه") }
    var showFaq by remember { mutableStateOf(false) }
    var selectedFaqCategory by remember { mutableStateOf("همه") }
    var faqSearchText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<Pair<String, String>>() }
    val messageScrollState = rememberScrollState()

    LaunchedEffect(messages.size) {
        messageScrollState.animateScrollTo(messageScrollState.maxValue)
    }

    data class HelpItem(
        val category: String,
        val title: String,
        val answer: String
    )

    val helpItems = listOf(
        HelpItem("تراکنش‌ها", "ثبت درآمد", "۱. وارد ثبت درآمد شو.\n۲. مبلغ درآمد را وارد کن.\n۳. دسته‌بندی و تاریخ را انتخاب کن.\n۴. اطلاعات را ذخیره کن."),
        HelpItem("تراکنش‌ها", "ثبت هزینه", "۱. وارد ثبت هزینه شو.\n۲. مبلغ هزینه را وارد کن.\n۳. دسته‌بندی مناسب را انتخاب کن.\n۴. تراکنش را ذخیره کن."),
        HelpItem("تراکنش‌ها", "جستجو و تاریخچه", "برای پیدا کردن تراکنش، از فیلترهای تاریخ، مبلغ، نوع، بانک یا دسته‌بندی استفاده کن. برای اصلاح یا حذف، تراکنش را باز کن و گزینه مربوط را انتخاب کن."),
        HelpItem("حساب‌ها", "مدیریت بانک‌ها", "از منوی برنامه وارد «مدیریت بانک‌ها» شو. حساب یا بانک موردنظر را انتخاب کن؛ برای افزودن حساب، گزینه افزودن را بزن و مشخصات خواسته‌شده را وارد و ذخیره کن. برای اصلاح اطلاعات نیز همان حساب را باز کن و ویرایش را بزن."),
        HelpItem("حساب‌ها", "تنظیم پیامک بانک‌ها", "وارد «تنظیم پیامک بانک‌ها» شو. بانک موردنظر را فعال کن. برای بانک جدید، نام بانک، کلیدواژه فرستنده، کلمات واریز و برداشت و الگوی مبلغ را وارد کن. واحد ریال یا تومان و کلیدواژه موجودی را مشخص کن؛ سپس یک پیامک نمونه وارد و آزمایش کن و در پایان ذخیره بزن."),
        HelpItem("حساب‌ها", "چرا پیامک بانکی ثبت نمی‌شود؟", "۱. مجوز دریافت پیامک برنامه را بررسی کن.\n۲. قانون بانک و کلیدواژه فرستنده باید فعال و مطابق پیامک باشد.\n۳. کلمات واریز و برداشت را با متن واقعی پیامک تطبیق بده.\n۴. الگوی مبلغ و واحد ریال/تومان را بررسی کن.\n۵. پیامک نمونه را در صفحه تنظیم پیامک آزمایش کن."),
        HelpItem("حساب‌ها", "چرا مبلغ ریال به‌جای تومان ثبت می‌شود؟", "واحد قانون بانک را بررسی کن. اگر پیامک مبلغ را به ریال می‌فرستد، واحد «ریال» را انتخاب کن تا مبلغ به تومان تبدیل شود؛ اگر از ابتدا تومان است، «تومان» را انتخاب کن."),
        HelpItem("حساب‌ها", "چرا موجودی حساب به‌جای مبلغ تراکنش ثبت می‌شود؟", "در قانون بانک، عبارت موجودی مانند «موجودی:» یا «مانده:» را در فیلد کلیدواژه موجودی وارد کن. برنامه متن بعد از این عبارت را از خط کنار می‌گذارد و مبلغ تراکنش قبل از آن را نگه می‌دارد. سپس پیامک نمونه را آزمایش کن."),
        HelpItem("حساب‌ها", "چرا خرید اینترنت بلو هزینه تشخیص داده نمی‌شود؟", "در قانون بلو، کلیدواژه «خرید» باید در کلمات هزینه باشد. اگر کلمات هزینه را دستی تغییر داده‌ای، «خرید» را هم در فهرست قرار بده. واحد مبلغ پیامک بلو را مطابق متن پیامک روی «ریال» بگذار و نمونه را آزمایش کن."),
        HelpItem("حساب‌ها", "قرض و بدهی", "از منوی برنامه وارد «قرض و بدهی» شو. برای ثبت مورد جدید، گزینه افزودن را انتخاب کن، نوع دریافت یا پرداخت، مبلغ، عنوان/شخص و توضیحات لازم را وارد و ذخیره کن. سوابق هر مورد را از همان بخش بررسی کن."),
        HelpItem("برنامه‌ریزی", "پس‌انداز", "۱. وارد بخش پس‌انداز شو.\n۲. هدف جدید بساز و نام و مبلغ هدف را وارد کن.\n۳. برای افزایش یا کاهش موجودی هدف، واریز یا برداشت ثبت کن.\n۴. پیشرفت و تاریخچه را بررسی کن."),
        HelpItem("برنامه‌ریزی", "بودجه‌بندی", "دسته هزینه را انتخاب کن، سقف ماهانه را وارد و ذخیره کن. در طول ماه مقدار مصرف‌شده و باقی‌مانده را بررسی کن. برای هر دسته می‌توانی سقف جداگانه داشته باشی."),
        HelpItem("برنامه‌ریزی", "تنظیم هشدارها", "از بخش هشدارها، حد یا درصد موردنظر و نوع اعلان را انتخاب کن و تنظیمات را ذخیره کن. مقادیر را متناسب با بودجه خودت تعیین کن."),
        HelpItem("ابزارها", "گزارش‌ها و PDF", "وارد بخش گزارش‌ها شو و بازه زمانی و اطلاعات موردنظر را انتخاب کن. برای خروجی، گزینه ذخیره یا دریافت PDF را بزن و پوشه مقصد را انتخاب کن. فایل خروجی باید با پسوند PDF ذخیره شود."),
        HelpItem("امنیت", "قفل بخش‌های خصوصی", "وارد تنظیم قفل بخش‌های خصوصی شو. ابتدا رمز چهاررقمی را تنظیم کن؛ سپس بخش‌هایی را که می‌خواهی محافظت شوند انتخاب و ذخیره کن. رمز را در جای امن نگه دار."),
        HelpItem("امنیت", "پشتیبان‌گیری", "از بخش پشتیبان‌گیری، نسخه پشتیبان دستی تهیه کن و فایل را در محل امن نگه دار. پیش از بازیابی، فایل درست را انتخاب کن؛ بازیابی ممکن است اطلاعات فعلی را جایگزین کند."),
        HelpItem("ابزارها", "شخصی‌سازی", "از بخش شخصی‌سازی یکی از هشت تم را انتخاب کن. اندازه نوشته‌ها، چیدمان صفحه اصلی، تراکم کارت‌ها و آیکون برنامه نیز قابل تنظیم‌اند. نام برنامه ثابت است."),
        HelpItem("ابزارها", "ماشین‌حساب", "از منوی برنامه وارد ماشین‌حساب شو. عملیات را با صفحه‌کلید انجام بده؛ کلیدهای حافظه MC، MR، M+ و M− برای پاک‌کردن، فراخوانی، افزودن و کم‌کردن مقدار حافظه هستند."),
        HelpItem("تراکنش‌ها", "ویرایش یا حذف تراکنش", "وارد جستجو و تاریخچه شو، تراکنش موردنظر را با تاریخ، مبلغ یا دسته پیدا کن و آن را باز کن. گزینه ویرایش را برای اصلاح اطلاعات و گزینه حذف را برای پاک‌کردن انتخاب کن. قبل از حذف، مبلغ و تاریخ را دوباره بررسی کن."),
        HelpItem("تراکنش‌ها", "ثبت درآمد نقدی", "در صفحه ثبت درآمد، نوع یا حساب دریافت را روی نقدی قرار بده، مبلغ و دسته درآمد را وارد کن و در صورت نیاز شخص یا دلیل دریافت را بنویس؛ سپس ذخیره کن."),
        HelpItem("تراکنش‌ها", "ساخت دسته‌بندی سفارشی", "از بخش دسته‌بندی‌ها، افزودن دسته را انتخاب کن. نوع درآمد یا هزینه، نام، رنگ و آیکون را مشخص و ذخیره کن. دسته جدید پس از ذخیره در فرم ثبت تراکنش قابل انتخاب خواهد بود."),
        HelpItem("حساب‌ها", "افزودن حساب نقدی", "از مدیریت بانک‌ها گزینه افزودن حساب را بزن و نوع حساب را نقدی انتخاب کن. نام دلخواه و موجودی اولیه را وارد و ذخیره کن؛ سپس هنگام ثبت درآمد یا هزینه، حساب نقدی را انتخاب کن."),
        HelpItem("برنامه‌ریزی", "برداشت از پس‌انداز", "وارد بخش پس‌انداز شو، هدف موردنظر را انتخاب کن و گزینه برداشت را بزن. مبلغ برداشت و توضیح را وارد و ثبت کن. پس از ثبت، موجودی و درصد پیشرفت هدف به‌روزرسانی می‌شود."),
        HelpItem("برنامه‌ریزی", "سوابق قرض و بدهی", "در بخش قرض و بدهی، مورد موردنظر را باز کن تا مبلغ اولیه، پرداخت‌ها یا دریافت‌های ثبت‌شده و مانده باقی‌مانده را ببینی. برای تسویه، عملیات پرداخت یا دریافت را از همان پرونده ثبت کن."),
        HelpItem("امنیت", "بازیابی نسخه پشتیبان", "از بخش پشتیبان‌گیری گزینه بازیابی را انتخاب کن و فایل پشتیبان معتبر را مشخص کن. پیش از تأیید، مطمئن شو فایل درست است؛ بازیابی ممکن است اطلاعات فعلی را جایگزین کند. بهتر است ابتدا از اطلاعات فعلی هم نسخه پشتیبان بگیری."),
        HelpItem("ابزارها", "مرکز اعلان‌ها", "از منوی برنامه وارد مرکز اعلان‌ها شو تا هشدارها و پیام‌های برنامه را ببینی. اعلان را باز کن تا جزئیات و در صورت وجود، مسیر رفتن به بخش مرتبط را مشاهده کنی."),
        HelpItem("شروع کار", "خانه و داشبورد", "صفحه خانه نمای کلی برنامه و میانبرهای اصلی را نشان می‌دهد. برای رفتن به هر بخش از کارت‌های صفحه اصلی یا منوی کناری استفاده کن. برای برگشت به خانه، گزینه «خانه» را از منو انتخاب کن."),
        HelpItem("تنظیمات", "تنظیمات برنامه", "از منوی کناری وارد «تنظیمات» شو تا تنظیمات عمومی و گزینه‌های قابل پیکربندی برنامه را ببینی. ظاهر و آیکون در بخش جداگانه «شخصی‌سازی» تنظیم می‌شوند."),
        HelpItem("ابزارها", "راهنمای پشتیبانی هوشمند", "این نسخه از راهنمای آفلاین استفاده می‌کند: سؤال را فارسی و با نام بخش یا کاری که می‌خواهی انجام بدهی بنویس، یا از جست‌وجو و دسته‌بندی سؤالات پرتکرار استفاده کن. برای پاسخ‌های مرتبط، دکمه «رفتن به بخش مرتبط» را بزن. این راهنما فعلاً بر اساس مطالب داخلی برنامه پاسخ می‌دهد و پاسخگوی آنلاین در آپدیت‌های بعدی فعال می‌شود."),
        HelpItem("تنظیمات", "تغییر آیکون برنامه", "از منوی کناری وارد «شخصی‌سازی» شو و از قسمت آیکون‌ها، طرح دلخواه را انتخاب کن. تغییر آیکون فقط ظاهر میانبر برنامه را عوض می‌کند."),
        HelpItem("تنظیمات", "تغییر نام برنامه", "نام برنامه در این نسخه ثابت و «مدیریت مالی» است و گزینه‌ای برای تغییر نام در برنامه وجود ندارد. برای شخصی‌سازی ظاهر، می‌توانی آیکون برنامه و تم را تغییر بدهی."),
        HelpItem("تنظیمات", "خوانایی نوشته‌ها در تم‌ها", "اگر نوشته‌ای در یک تم کم‌رنگ یا ناخواناست، تم دیگری را از شخصی‌سازی انتخاب کن. در طراحی تم‌ها باید رنگ متن اصلی، متن فرعی، پس‌زمینه و کارت‌ها کنتراست کافی داشته باشند؛ گزارش مورد خاص را همراه نام تم و صفحه بررسی کن."),
        HelpItem("حساب‌ها", "مجوز پیامک بانکی", "برای ثبت خودکار پیامک، مجوز پیامک برنامه باید در تنظیمات اندروید فعال باشد. سپس قانون بانک و کلیدواژه فرستنده را در تنظیم پیامک بررسی کن. اگر اندروید یا سازنده گوشی دریافت پیامک در پس‌زمینه را محدود کرده باشد، رفتار ممکن است متفاوت باشد؛ نیازی نیست بدون بررسی، سرویس دائمی یا تغییر بهینه‌سازی باتری را فعال کنی."),
        HelpItem("شروع کار", "قابلیت‌های پشتیبانی آفلاین", "راهنمای آفلاین درباره ثبت درآمد و هزینه، دسته‌بندی‌ها، حساب‌ها، پیامک بانکی، بودجه و هشدار، پس‌انداز، قرض و بدهی، گزارش PDF، پشتیبان‌گیری، قفل بخش‌ها، شخصی‌سازی و ماشین‌حساب راهنمایی می‌کند. اگر پاسخ دقیق نبود، نام صفحه و کاری را که انجام می‌دهی در سؤال بنویس.")
    )

    val faqCategories = listOf("همه", "شروع کار", "تراکنش‌ها", "پیامک بانکی", "حساب‌ها", "پس‌انداز و بدهی", "گزارش و امنیت", "ابزارها", "تنظیمات")

    fun faqCategory(question: String): String {
        val destination = smartSupportDestination(question)
        return when (destination) {
            "تنظیم پیامک بانک‌ها" -> "پیامک بانکی"
            "مدیریت بانک‌ها" -> "حساب‌ها"
            "پس‌انداز", "قرض و بدهی" -> "پس‌انداز و بدهی"
            "گزارش‌ها و PDF", "پشتیبان‌گیری", "قفل بخش‌های خصوصی" -> "گزارش و امنیت"
            "شخصی‌سازی", "تنظیمات" -> "تنظیمات"
            "ماشین‌حساب", "مرکز اعلان‌ها", "پشتیبانی هوشمند" -> "ابزارها"
            "خانه" -> "شروع کار"
            "ثبت درآمد", "ثبت هزینه", "جستجو و تاریخچه", "دسته‌بندی‌ها" -> "تراکنش‌ها"
            "تنظیم هشدارها", "بودجه‌بندی" -> "گزارش و امنیت"
            else -> {
                val value = question.trim()
                    .lowercase()
                    .replace('ي', 'ی')
                    .replace('ك', 'ک')
                    .replace("‌", " ")
                    .replace(Regex("[ًٌٍَُِّْٰـ؟?!،,؛;:.]+"), " ")
                    .replace(Regex("\\s+"), " ")
                when {
                    listOf("پیامک", "اس ام اس", "sms", "ریال", "تومان", "بلو").any { value.contains(it) } -> "پیامک بانکی"
                    listOf("حساب", "بانک", "موجودی", "کیف پول", "مانده").any { value.contains(it) } -> "حساب‌ها"
                    listOf("پس انداز", "قرض", "بدهی", "طلب", "وام").any { value.contains(it) } -> "پس‌انداز و بدهی"
                    listOf("خانه", "داشبورد", "شروع").any { value.contains(it) } -> "شروع کار"
                    listOf("تم", "آیکون", "تنظیمات", "نام برنامه").any { value.contains(it) } -> "تنظیمات"
                    listOf("pdf", "گزارش", "پشتیبان", "بکاپ", "بازیابی", "قفل", "رمز", "هشدار", "بودجه").any { value.contains(it) } -> "گزارش و امنیت"
                    listOf("ماشین حساب", "ماشین‌حساب", "محاسبه", "حافظه ماشین", "اعلان").any { value.contains(it) } -> "ابزارها"
                    else -> "تراکنش‌ها"
                }
            }
        }
    }

    val quickQuestions = listOf(
        "چرا پیامک بانکی ثبت نمی‌شود؟",
        "چرا مبلغ ریال به‌جای تومان ثبت می‌شود؟",
        "چرا موجودی حساب ثبت می‌شود؟",
        "چرا خرید اینترنت بلو هزینه نمی‌شود؟",
        "چطور نسخه پشتیبان بگیرم؟",
        "چطور تم و آیکون برنامه را عوض کنم؟",
        "چرا نوشته‌ها با تغییر تم خوانا نیستند؟",
        "چطور بودجه ماهانه تعیین کنم؟",
        "چطور بفهمم چقدر از بودجه‌ام باقی مانده؟",
        "چطور تراکنش قبلی را ویرایش یا حذف کنم؟",
        "چطور تراکنش تکراری یا اشتباه را پیدا کنم؟",
        "چطور درآمد جدید ثبت کنم؟",
        "چطور هزینه روزانه ثبت کنم؟",
        "چطور برای پس‌انداز هدف بسازم؟",
        "چطور موجودی و پیشرفت پس‌انداز را ببینم؟",
        "چطور قرض یا بدهی را تسویه کنم؟",
        "چطور هشدارهای مالی را تنظیم کنم؟",
        "چطور حساب بانکی اضافه کنم؟",
        "چطور موجودی حساب را با موجودی واقعی تطبیق بدهم؟",
        "چطور پیامک بانک را تنظیم کنم؟",
        "چطور قرض یا بدهی ثبت کنم؟",
        "چطور گزارش PDF بگیرم؟",
        "ماشین‌حساب برنامه کجاست؟",
        "چطور روی بخش‌های خصوصی قفل بگذارم؟",
        "اعلان‌های برنامه کجا هستند؟",
        "چطور دسته هزینه جدید بسازم؟",
        "چطور دسته درآمد یا هزینه سفارشی بسازم؟",
        "چطور درآمد نقدی ثبت کنم؟",
        "چطور از حافظه ماشین‌حساب استفاده کنم؟",
        "چطور فایل پشتیبان را بازیابی کنم؟",
        "چطور حساب نقدی اضافه کنم؟",
        "چطور از پس‌انداز برداشت کنم؟",
        "چطور سوابق قرض و بدهی را ببینم؟",
        "چطور به صفحه خانه برگردم؟",
        "تنظیمات برنامه کجاست؟",
        "پشتیبانی هوشمند چطور کار می‌کند؟",
        "چطور آیکون برنامه را عوض کنم؟",
        "می‌توانم نام برنامه را تغییر بدهم؟",
        "چرا نوشته‌ها در بعضی تم‌ها خوانا نیستند؟",
        "برای ثبت خودکار پیامک چه مجوزی لازم است؟",
        "پشتیبانی آفلاین چه چیزهایی را بلد است؟"
    )

    fun normalizeSupportText(value: String): String =
        value.trim()
            .lowercase()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace("‌", " ")
            .replace(Regex("[ًٌٍَُِّْٰـ؟?!،,؛;:.]+"), " ")
            .replace(Regex("\\s+"), " ")

    fun answerFor(question: String): String {
        val normalized = normalizeSupportText(question)
        if (normalized in listOf("سلام", "درود", "سلام حاجی", "hi", "hello")) {
            return "سلام! 👋 درباره بخش‌های برنامه مدیریت مالی می‌توانم راهنمایی‌ات کنم. مثلاً نام بخش، ثبت یک مورد، پیامک بانکی، بودجه، پس‌انداز یا گزارش را بپرس."
        }
        if (listOf("چه کارهایی بلدی", "چه چیزهایی بلدی", "چه کمکی می کنی", "قابلیت های پشتیبانی").any { normalized.contains(normalizeSupportText(it)) }) {
            return helpItems.first { it.title == "قابلیت‌های پشتیبانی آفلاین" }.answer
        }
        val words = normalized.split(" ").filter { it.length > 1 }.distinct()
        val match = helpItems
            .map { item ->
                val title = normalizeSupportText(item.title)
                val answer = normalizeSupportText(item.answer)
                val titleWords = title.split(" ").filter { it.length > 1 }.distinct()
                val titleMatches = words.count { word ->
                    titleWords.any { it == word || it.startsWith(word) || word.startsWith(it) }
                }
                val answerMatches = words.count { word -> answer.contains(word) }
                val score = when {
                    title == normalized -> 140
                    title.isNotBlank() && normalized.contains(title) -> 115
                    title.isNotBlank() && title.contains(normalized) -> 95
                    words.isNotEmpty() && titleMatches == words.size -> 75 + titleMatches
                    titleMatches >= 2 -> 45 + titleMatches * 3
                    words.size >= 2 && answerMatches == words.size -> 25 + answerMatches
                    answerMatches >= 2 -> 10 + answerMatches
                    else -> 0
                }
                item to score
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first

        if (match != null) return match.answer
        val destination = smartSupportDestination(question)
        if (destination != null) return smartSupportAnswer(destination)
        return "این پرسش هنوز پاسخ دقیق و مستقیمی در راهنمای آفلاین ندارد. نام بخش یا کاری را که می‌خواهی انجام بدهی کوتاه‌تر و روشن‌تر بنویس، یا از جست‌وجوی راهنمای پایین صفحه استفاده کن."
    }

    fun sendQuestion(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isNotEmpty()) {
            messages.add(cleanQuestion to answerFor(cleanQuestion))
            searchText = ""
            showFaq = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "پشتیبانی هوشمند",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )
                Text(
                    "سؤالت را بنویس؛ راهنمای برنامه کمکت می‌کند.",
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_support_robot),
                contentDescription = "ربات پشتیبان",
                modifier = Modifier.size(42.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = financeThemeShape(activeTheme, 16),
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.primary.copy(alpha = 0.12f)
                ),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.75f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = activeTheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "پاسخگوی آفلاین",
                            color = financeThemeTextPrimary(activeTheme),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        "فعال · بدون نیاز به اینترنت",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 11.sp
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = financeThemeShape(activeTheme, 16),
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Cloud,
                            contentDescription = null,
                            tint = financeThemeTextSecondary(activeTheme),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "پاسخگوی آنلاین",
                            color = financeThemeTextPrimary(activeTheme),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        "در آپدیت‌های بعدی فعال می‌شود",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        if (messages.isNotEmpty()) {
            TextButton(
                onClick = { messages.clear() },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = financeThemeTextSecondary(activeTheme)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "پاک کردن گفت‌وگو",
                    color = financeThemeTextSecondary(activeTheme)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 24),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.30f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                activeTheme.primary.copy(alpha = 0.10f),
                                activeTheme.surface,
                                activeTheme.primary.copy(alpha = 0.05f)
                            )
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "سلام!",
                        color = activeTheme.primary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "هر سؤالی درباره برنامه داری، از من بپرسید.",
                        color = financeThemeTextPrimary(activeTheme),
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Text(
                        "همیشه آماده راهنمایی‌ات هستم 💚",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.ic_support_robot),
                    contentDescription = "ربات سه‌بعدی پشتیبانی",
                    modifier = Modifier.width(150.dp).height(150.dp)
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showFaq = !showFaq }
                .animateContentSize(),
            shape = financeThemeShape(activeTheme, 18),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "سؤالات پرتکرار",
                        fontWeight = FontWeight.Bold,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                    Text(
                        "برای دیدن سؤال‌ها و انتخاب سریع لمس کن",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = if (showFaq) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = activeTheme.primary
                )
            }
            if (showFaq) {
                HorizontalDivider(color = activeTheme.primary.copy(alpha = 0.25f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = faqSearchText,
                        onValueChange = { faqSearchText = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("جستجو در سؤالات پرتکرار") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = activeTheme.primary
                            )
                        },
                        trailingIcon = {
                            if (faqSearchText.isNotEmpty()) {
                                IconButton(onClick = { faqSearchText = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "پاک کردن جستجو")
                                }
                            }
                        },
                        shape = financeThemeShape(activeTheme, 14),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = financeThemeTextPrimary(activeTheme),
                            unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                            focusedBorderColor = activeTheme.primary,
                            unfocusedBorderColor = activeTheme.primary.copy(alpha = 0.35f),
                            focusedPlaceholderColor = financeThemeTextSecondary(activeTheme),
                            unfocusedPlaceholderColor = financeThemeTextSecondary(activeTheme),
                            cursorColor = activeTheme.primary
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        faqCategories.forEach { category ->
                            TextButton(
                                onClick = { selectedFaqCategory = category },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    category,
                                    color = if (selectedFaqCategory == category) activeTheme.primary
                                        else financeThemeTextSecondary(activeTheme),
                                    fontWeight = if (selectedFaqCategory == category) FontWeight.Bold
                                        else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = activeTheme.primary.copy(alpha = 0.18f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                    fun normalizeFaqSearch(value: String): String =
                        value.trim()
                            .lowercase()
                            .replace('ي', 'ی')
                            .replace('ك', 'ک')
                            .replace("‌", " ")
                            .replace(Regex("[ًٌٍَُِّْٰـ؟?!،,؛;:.]+"), " ")
                            .replace(Regex("\\s+"), " ")

                    val normalizedFaqSearch = normalizeFaqSearch(faqSearchText)
                    val allHelpQuestions = (quickQuestions + helpItems.map { it.title }).distinct()
                    val visibleQuestions = allHelpQuestions.filter { question ->
                        val normalizedQuestion = normalizeFaqSearch(question)
                        val questionDestination = smartSupportDestination(question)
                        val relatedHelp = helpItems.filter { item ->
                            item.title == question ||
                                (questionDestination != null &&
                                    smartSupportDestination(item.title) == questionDestination)
                        }
                        val searchableContent = buildString {
                            append(normalizedQuestion)
                            relatedHelp.forEach { item ->
                                append(" ")
                                append(normalizeFaqSearch(item.title))
                                append(" ")
                                append(normalizeFaqSearch(item.answer))
                            }
                        }
                        (selectedFaqCategory == "همه" || faqCategory(question) == selectedFaqCategory) &&
                            (normalizedFaqSearch.isBlank() ||
                                searchableContent.contains(normalizedFaqSearch) ||
                                normalizedFaqSearch.split(" ").filter { it.isNotBlank() }
                                    .all { searchableContent.contains(it) })
                    }
                    if (visibleQuestions.isEmpty()) {
                        Text(
                            "سؤالی با این عبارت پیدا نشد. عبارت کوتاه‌تری بنویس یا دسته «همه» را انتخاب کن.",
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            color = financeThemeTextSecondary(activeTheme),
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                    visibleQuestions.forEachIndexed { index, question ->
                        TextButton(
                            onClick = { sendQuestion(question) },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.HelpOutline,
                                    contentDescription = null,
                                    tint = activeTheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    question,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Start,
                                    color = financeThemeTextPrimary(activeTheme),
                                    lineHeight = 20.sp
                                )
                                Icon(
                                    Icons.Filled.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = financeThemeTextSecondary(activeTheme),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (index != visibleQuestions.lastIndex) {
                            HorizontalDivider(
                                color = activeTheme.primary.copy(alpha = 0.10f),
                                modifier = Modifier.padding(start = 28.dp)
                            )
                        }
                    }
                    }
                }
            }
        }

        if (messages.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_support_robot),
                    contentDescription = "ربات پشتیبان",
                    modifier = Modifier.size(76.dp)
                )
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(
                        topStart = 22.dp,
                        topEnd = 22.dp,
                        bottomStart = 22.dp,
                        bottomEnd = 5.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = activeTheme.primary.copy(alpha = 0.10f)
                    ),
                    border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "سلام! 👋",
                            fontWeight = FontWeight.Bold,
                            color = activeTheme.primary,
                            fontSize = 18.sp
                        )
                        Text(
                            "هر سؤالی درباره برنامه داری همین‌جا بپرس؛ من کمکت می‌کنم 💚",
                            color = financeThemeTextPrimary(activeTheme),
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(messageScrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                messages.forEach { (question, answer) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 300.dp),
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 5.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = activeTheme.primary.copy(alpha = 0.18f)
                            ),
                            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "شما",
                                    fontWeight = FontWeight.Bold,
                                    color = activeTheme.primary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    question,
                                    color = financeThemeTextPrimary(activeTheme),
                                    lineHeight = 21.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(7.dp))
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "کاربر",
                            tint = financeThemeTextSecondary(activeTheme),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_support_robot),
                            contentDescription = "ربات پشتیبان",
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 5.dp,
                                bottomEnd = 20.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = activeTheme.surface
                            ),
                            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "پاسخگوی آفلاین",
                                        fontWeight = FontWeight.Bold,
                                        color = activeTheme.primary,
                                        fontSize = 12.sp
                                    )
                                    TextButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(
                                                ClipData.newPlainText("پاسخ پشتیبانی", answer)
                                            )
                                            Toast.makeText(context, "پاسخ کپی شد", Toast.LENGTH_SHORT).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = activeTheme.primary
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("کپی پاسخ", color = activeTheme.primary, fontSize = 11.sp)
                                    }
                                }
                                Text(
                                    answer,
                                    color = financeThemeTextPrimary(activeTheme),
                                    lineHeight = 22.sp
                                )
                                val destination = smartSupportDestination(question)
                                if (destination != null) {
                                    OutlinedButton(
                                        onClick = { onNavigate(destination) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = activeTheme.primary
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            activeTheme.primary.copy(alpha = 0.6f)
                                        )
                                    ) {
                                        Text("رفتن به بخش مرتبط")
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 24),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "سؤال خود را بنویسید..."
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { sendQuestion(searchText) },
                            enabled = searchText.isNotBlank()
                        ) {
                            Icon(
                                Icons.Default.Send,
                                contentDescription = "ارسال سؤال",
                                tint = activeTheme.primary
                            )
                        }
                    },
                    shape = financeThemeShape(activeTheme, 18),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.background,
                        unfocusedContainerColor = activeTheme.background,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        cursorColor = activeTheme.primary,
                        disabledTextColor = financeThemeTextSecondary(activeTheme),
                        disabledBorderColor = activeTheme.secondary.copy(alpha = 0.25f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = activeTheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "پاسخگوی آفلاین · بدون نیاز به اینترنت",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (messages.isEmpty()) {
            Text(
                "برای شروع، یکی از سؤال‌های پیشنهادی را انتخاب کن:",
                modifier = Modifier.fillMaxWidth(),
                color = financeThemeTextSecondary(activeTheme),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "چطور درآمد ثبت کنم؟",
                    "چرا پیامک بانکی ثبت نمی‌شود؟",
                    "چطور پس‌انداز بسازم؟",
                    "چطور گزارش PDF بگیرم؟"
                ).forEach { suggestion ->
                    FilterChip(
                        selected = false,
                        onClick = { sendQuestion(suggestion) },
                        label = { Text(suggestion, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = activeTheme.surface,
                            labelColor = financeThemeTextPrimary(activeTheme)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = activeTheme.primary.copy(alpha = 0.45f)
                        )
                    )
                }
            }
        }
    }
}
@Composable
private fun SmsBankRulesScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onChanged: () -> Unit
) {
    val rulesResult = remember(refresh) {
        runCatching { db.getSmsBankRules() }
    }
    val rules = rulesResult.getOrElse { emptyList() }

    var expandedBanks by remember { mutableStateOf(setOf<String>()) }
    var editingId by remember { mutableLongStateOf(-1L) }
    var bankName by remember { mutableStateOf("") }
    var senderKeyword by remember { mutableStateOf("") }
    var incomeKeywords by remember { mutableStateOf("") }
    var expenseKeywords by remember { mutableStateOf("") }
    var amountStart by remember { mutableStateOf("") }
    var amountEnd by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("ریال") }
    var balanceKeyword by remember { mutableStateOf("موجودی") }
    var enabled by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var sampleSender by remember { mutableStateOf("") }
    var sampleSms by remember { mutableStateOf("") }
    var testResult by remember { mutableStateOf("") }

    fun clearForm() {
        editingId = -1L
        bankName = ""
        senderKeyword = ""
        incomeKeywords = ""
        expenseKeywords = ""
        amountStart = ""
        amountEnd = ""
        unit = "ریال"
        balanceKeyword = "موجودی"
        enabled = true
        message = ""
        sampleSender = ""
        sampleSms = ""
        testResult = ""
    }

    
val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = financeThemeTextPrimary(activeTheme),
    unfocusedTextColor = financeThemeTextPrimary(activeTheme),
    focusedContainerColor = activeTheme.surface,
    unfocusedContainerColor = activeTheme.surface,
    focusedBorderColor = activeTheme.primary,
    unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
    focusedLabelColor = activeTheme.primary,
    unfocusedLabelColor = activeTheme.secondary,
    cursorColor = activeTheme.primary
)


    val outlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = activeTheme.primary
    )

    val outlinedButtonBorder = BorderStroke(
        1.dp,
        activeTheme.primary.copy(alpha = 0.65f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "تنظیم پیامک بانک‌ها",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        Text(
            "برای تشخیص پیامک هر بانک، کلمات و محدوده مبلغ را مشخص کن.",
            color = financeThemeTextSecondary(activeTheme)
        )

        if (rulesResult.isFailure) {
            Text(
                "خطا در خواندن تنظیمات بانک‌ها: ${
                    rulesResult.exceptionOrNull()?.message ?: "خطای نامشخص"
                }",
                color = financeThemeTextSecondary(activeTheme)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (editingId > 0) "ویرایش بانک"
                    else "افزودن یا تنظیم بانک",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("نام بانک") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = senderKeyword,
                    onValueChange = { senderKeyword = it },
                    label = { Text("کلمه شناسایی فرستنده پیامک") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = incomeKeywords,
                    onValueChange = { incomeKeywords = it },
                    label = { Text("کلمات واریز (با ویرگول جدا کن)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = expenseKeywords,
                    onValueChange = { expenseKeywords = it },
                    label = { Text("کلمات برداشت (با ویرگول جدا کن)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = amountStart,
                    onValueChange = { amountStart = it },
                    label = { Text("عبارت قبل از مبلغ") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = amountEnd,
                    onValueChange = { amountEnd = it },
                    label = { Text("عبارت بعد از مبلغ") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Text("واحد مبلغ", color = financeThemeTextPrimary(activeTheme))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = unit == "ریال",
                        onClick = { unit = "ریال" },
                        label = { Text("ریال") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeTheme.primary,
                            selectedLabelColor = financeThemeOnPrimary(activeTheme),
                            containerColor = activeTheme.surface,
                            labelColor = activeTheme.secondary
                        )
                    )

                    FilterChip(
                        selected = unit == "تومان",
                        onClick = { unit = "تومان" },
                        label = { Text("تومان") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeTheme.primary,
                            selectedLabelColor = financeThemeOnPrimary(activeTheme),
                            containerColor = activeTheme.surface,
                            labelColor = activeTheme.secondary
                        )
                    )
                }

                OutlinedTextField(
                    value = balanceKeyword,
                    onValueChange = { balanceKeyword = it },
                    label = {
                        Text("کلمه موجودی برای نادیده‌گرفتن مبلغ")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    "آزمایش تنظیمات با پیامک نمونه",
                    fontWeight = FontWeight.Bold,
                    color = financeThemeTextPrimary(activeTheme)
                )

                OutlinedTextField(
                    value = sampleSender,
                    onValueChange = { sampleSender = it },
                    label = { Text("شماره یا نام فرستنده نمونه") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = sampleSms,
                    onValueChange = {
                        sampleSms = it
                        testResult = ""
                    },
                    label = { Text("متن کامل پیامک نمونه") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = fieldColors
                )

                OutlinedButton(
                    onClick = {
                        if (bankName.isBlank()) {
                            testResult = "ابتدا نام بانک را وارد کن."
                        } else if (sampleSms.isBlank()) {
                            testResult = "متن پیامک نمونه را وارد کن."
                        } else {
                            val testRule = SmsBankRule(
                                id = editingId,
                                bankName = bankName.trim(),
                                senderKeyword = senderKeyword,
                                incomeKeywords = incomeKeywords,
                                expenseKeywords = expenseKeywords,
                                amountStart = amountStart,
                                amountEnd = amountEnd,
                                unit = unit,
                                balanceKeyword = balanceKeyword,
                                enabled = enabled,
                                isDefault = rules.firstOrNull {
                                    it.id == editingId
                                }?.isDefault ?: false
                            )

                            val result = BankSmsParser.parse(
                                sender = sampleSender,
                                message = sampleSms,
                                rules = listOf(testRule)
                            )

                            testResult = if (result != null) {
                                val formattedAmount =
                                    NumberFormat.getInstance(
                                        Locale("fa", "IR")
                                    ).format(result.amountToman)

                                "تشخیص موفق بود\n" +
                                    "بانک: ${result.bankName}\n" +
                                    "نوع: ${result.type}\n" +
                                    "مبلغ: $formattedAmount تومان"
                            } else {
                                "پیامک تشخیص داده نشد. تنظیمات را بررسی کن."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedButtonColors,
                    border = outlinedButtonBorder
                ) {
                    Text("آزمایش پیامک")
                }

                if (testResult.isNotBlank()) {
                    Text(
                        testResult,
                        color = if (testResult.startsWith("تشخیص موفق"))
                            financeThemeIncomeColor(activeTheme)
                        else
                            financeThemeTextPrimary(activeTheme)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "فعال بودن تشخیص پیامک",
                        color = financeThemeTextSecondary(activeTheme)
                    )

                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = financeThemeOnPrimary(activeTheme),
                            checkedTrackColor = activeTheme.primary,
                            uncheckedThumbColor = activeTheme.secondary,
                            uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                        )
                    )
                }

                Button(
                    onClick = {
                        if (bankName.isBlank()) {
                            message = "نام بانک را وارد کن"
                        } else {
                            val saved = db.saveSmsBankRule(
                                SmsBankRule(
                                    id = editingId,
                                    bankName = bankName.trim(),
                                    senderKeyword = senderKeyword,
                                    incomeKeywords = incomeKeywords,
                                    expenseKeywords = expenseKeywords,
                                    amountStart = amountStart,
                                    amountEnd = amountEnd,
                                    unit = unit,
                                    balanceKeyword = balanceKeyword,
                                    enabled = enabled,
                                    isDefault = rules.any {
                                        it.id == editingId && it.isDefault
                                    }
                                )
                            )

                            message = if (saved) {
                                clearForm()
                                onChanged()
                                "تنظیمات ذخیره شد"
                            } else {
                                "ذخیره انجام نشد؛ ممکن است این بانک قبلاً ثبت شده باشد."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.primary,
                        contentColor = financeThemeOnPrimary(activeTheme)
                    )
                ) {
                    Text(
                        if (editingId > 0) "ذخیره تغییرات"
                        else "افزودن بانک"
                    )
                }

                if (editingId > 0) {
                    OutlinedButton(
                        onClick = { clearForm() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedButtonColors,
                        border = outlinedButtonBorder
                    ) {
                        Text("لغو ویرایش")
                    }
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = financeThemeTextPrimary(activeTheme)
                    )
                }
            }
        }

        Text(
            "بانک‌های ثبت‌شده",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = financeThemeTextPrimary(activeTheme)
        )

        rules.groupBy { it.bankName }.forEach { (groupBankName, bankRules) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            groupBankName,
                            fontWeight = FontWeight.Bold,
                            color = financeThemeTextPrimary(activeTheme)
                        )

                        Switch(
                            checked = bankRules.all { it.enabled },
                            onCheckedChange = { isEnabled ->
                                bankRules.forEach {
                                    db.setSmsBankRuleEnabled(it.id, isEnabled)
                                }
                                onChanged()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = financeThemeOnPrimary(activeTheme),
                                checkedTrackColor = activeTheme.primary,
                                uncheckedThumbColor = activeTheme.secondary,
                                uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                            )
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            expandedBanks =
                                if (groupBankName in expandedBanks) {
                                    expandedBanks - groupBankName
                                } else {
                                    expandedBanks + groupBankName
                                }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedButtonColors,
                        border = outlinedButtonBorder
                    ) {
                        Text(
                            if (groupBankName in expandedBanks)
                                "بستن تنظیمات این بانک"
                            else
                                "مدیریت تنظیمات این بانک"
                        )
                    }

                    if (groupBankName in expandedBanks) {
                        bankRules.forEach { rule ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = financeThemeShape(activeTheme, 20),
            colors = CardDefaults.cardColors(
                                    containerColor = activeTheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        if (rule.isDefault)
                                            "قانون پیش‌فرض"
                                        else
                                            "قانون سفارشی",
                                        fontWeight = FontWeight.Bold,
                                        color = financeThemeTextPrimary(activeTheme)
                                    )

                                    Text(
                                        "واحد مبلغ: ${rule.unit}",
                                        color = financeThemeTextSecondary(activeTheme)
                                    )
                                    Text(
                                        if (rule.enabled) "فعال" else "غیرفعال",
                                        color = financeThemeTextSecondary(activeTheme)
                                    )

                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                editingId = rule.id
                                                bankName = rule.bankName
                                                senderKeyword = rule.senderKeyword
                                                incomeKeywords = rule.incomeKeywords
                                                expenseKeywords = rule.expenseKeywords
                                                amountStart = rule.amountStart
                                                amountEnd = rule.amountEnd
                                                unit = rule.unit
                                                balanceKeyword = rule.balanceKeyword
                                                enabled = rule.enabled
                                                message = ""
                                                sampleSender = ""
                                                sampleSms = ""
                                                testResult = ""
                                            },
                                            colors = outlinedButtonColors,
                                            border = outlinedButtonBorder
                                        ) {
                                            Text("ویرایش")
                                        }

                                        if (!rule.isDefault) {
                                            OutlinedButton(
                                                onClick = {
                                                    db.deleteSmsBankRule(rule.id)

                                                    if (editingId == rule.id) {
                                                        clearForm()
                                                    }

                                                    onChanged()
                                                },
                                                colors = outlinedButtonColors,
                                                border = outlinedButtonBorder
                                            ) {
                                                Text("حذف")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

