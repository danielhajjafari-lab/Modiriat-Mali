package ir.daniel.modiriatmali
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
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
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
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
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.imeNestedScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
internal val LocalAppLanguage = compositionLocalOf { "fa" }

private val appEnglishWords = mapOf(
    "مدیریت مالی" to "Finance Manager", "صفحه اصلی" to "Home", "خانه" to "Home",
    "تنظیمات" to "Settings", "تنظیمات عمومی" to "General settings", "ظاهر برنامه" to "Appearance",
    "زبان برنامه" to "App language", "پیش‌فرض دستگاه" to "Device default", "فارسی" to "Persian",
    "English" to "English", "بازگشت" to "Back", "ذخیره" to "Save", "لغو" to "Cancel",
    "تأیید" to "Confirm", "حذف" to "Delete", "ویرایش" to "Edit", "افزودن" to "Add",
    "ثبت" to "Submit", "بستن" to "Close", "جستجو" to "Search", "جستجو و تاریخچه" to "Search & history",
    "تراکنش‌ها" to "Transactions", "تراکنش" to "Transaction", "درآمد" to "Income",
    "هزینه" to "Expense", "همه" to "All", "دسته‌بندی" to "Category", "دسته‌بندی هزینه‌ها" to "Expense categories",
    "مبلغ" to "Amount", "توضیحات" to "Description", "تاریخ" to "Date", "زمان" to "Time",
    "موجودی" to "Balance", "حساب‌ها" to "Accounts", "حساب" to "Account", "بانک" to "Bank",
    "بانک‌ها" to "Banks", "پیامک" to "SMS", "تنظیم پیامک بانک‌ها" to "Bank SMS settings",
    "پس‌انداز" to "Savings", "هدف" to "Goal", "بودجه" to "Budget", "گزارش‌ها و PDF" to "Reports & PDF",
    "گزارش‌ها" to "Reports", "نمودارها" to "Charts", "هفته" to "Week", "ماه" to "Month",
    "سه ماه" to "3 months", "شش ماه" to "6 months", "سال" to "Year", "امروز" to "Today",
    "دیروز" to "Yesterday", "انتخاب کنید" to "Select", "انتخاب دسته‌بندی" to "Select category",
    "نوع تراکنش" to "Transaction type", "در انتظار" to "Pending", "موفق" to "Successful",
    "نام" to "Name", "نام دسته‌بندی" to "Category name", "صفحه شروع" to "Start page",
    "واحد پول" to "Currency", "فرمت تاریخ" to "Date format", "شمسی" to "Persian calendar",
    "میلادی" to "Gregorian", "روشن" to "Light", "تیره" to "Dark", "اعلان‌ها" to "Notifications",
    "تنظیم هشدارها" to "Alert settings", "امنیت و حریم خصوصی" to "Security & privacy",
    "پشتیبان‌گیری و بازیابی" to "Backup & restore", "ارتباط با سازنده" to "Contact developer",
    "تماس با پشتیبانی" to "Contact support", "بله" to "Yes", "خیر" to "No",
    "اختیاری" to "Optional", "الزامی" to "Required", "ریال" to "Rial", "تومان" to "Toman",
    "افزودن تراکنش" to "Add transaction", "ثبت تراکنش" to "Save transaction",
    "جزئیات تراکنش" to "Transaction details", "تراکنش‌های این دسته" to "Transactions in this category",
    "هیچ موردی یافت نشد" to "No items found", "موردی یافت نشد" to "No results found",
    "ذخیره تغییرات" to "Save changes", "ویرایش تراکنش" to "Edit transaction",
    "حذف تراکنش" to "Delete transaction", "انتخاب تصویر" to "Choose image",
    "افزودن باکس" to "Add pocket", "باکس جدید" to "New pocket", "واریز" to "Deposit",
    "برداشت" to "Withdrawal", "درآمد و هزینه" to "Income and expenses",
    "دسته‌بندی درآمدها" to "Income categories", "دسته‌بندی هزینه‌ها" to "Expense categories",
    "محل ذخیره گزارش PDF" to "PDF report location", "تنظیمات نمودار" to "Chart settings",
    "داشبورد" to "Dashboard", "مدیریت مالی" to "Finance management",
    "افزودن حساب" to "Add account", "افزودن دسته‌بندی" to "Add category",
    "مدیریت دسته‌بندی‌ها" to "Manage categories", "مدیریت حساب‌ها" to "Manage accounts",
    "انتقال وجه" to "Transfer", "انتقال بین حساب‌ها" to "Transfer between accounts",
    "مبلغ تراکنش" to "Transaction amount", "مبلغ هدف" to "Target amount",
    "مبلغ فعلی" to "Current amount", "مبلغ باقی‌مانده" to "Remaining amount",
    "درصد پیشرفت" to "Progress", "درصد هشدار" to "Alert percentage",
    "هشدار بودجه" to "Budget alert", "هشدارها" to "Alerts",
    "یادآوری" to "Reminder", "یادآوری پیامک ثبت‌نشده" to "Uncategorized SMS reminder",
    "صدا" to "Sound", "لرزش" to "Vibration", "بی‌صدا" to "Silent",
    "پشتیبان‌گیری" to "Backup", "بازیابی" to "Restore", "ساخت نسخه پشتیبان" to "Create backup",
    "بازیابی نسخه پشتیبان" to "Restore backup", "انتخاب فایل" to "Choose file",
    "انتخاب پوشه" to "Choose folder", "ذخیره فایل" to "Save file",
    "گزارش مالی" to "Financial report", "ذخیره گزارش PDF" to "Save PDF report",
    "روند درآمد و هزینه" to "Income and expense trend", "خلاصه مالی" to "Financial summary",
    "مانده" to "Remaining", "قرض" to "Loan", "خوراک" to "Food",
    "بهداشت و درمان" to "Health", "قبض و خدمات" to "Bills and services",
    "سایر" to "Other", "سرمایه‌گذاری" to "Investment", "حمل و نقل" to "Transport",
    "تفریح" to "Entertainment", "خرید" to "Shopping", "حقوق" to "Salary",
    "هدیه" to "Gift", "درآمد متفرقه" to "Other income",
    "نام حساب" to "Account name", "شماره حساب" to "Account number",
    "نام بانک" to "Bank name", "انتخاب بانک" to "Select bank",
    "ثبت پیامک نمونه" to "Register sample SMS", "الگوی پیامک" to "SMS pattern",
    "افزودن الگو" to "Add pattern", "ویرایش الگو" to "Edit pattern",
    "حذف الگو" to "Delete pattern", "ذخیره الگو" to "Save pattern",
    "پیامک‌های در انتظار" to "Pending SMS", "ثبت پیامک" to "Register SMS",
    "تراکنش‌های اخیر" to "Recent transactions", "مشاهده همه" to "View all",
    "فیلتر" to "Filter", "پاک کردن فیلتر" to "Clear filter",
    "بدون دسته‌بندی" to "Uncategorized", "موردی برای نمایش وجود ندارد" to "Nothing to display",
    "مطمئن هستید؟" to "Are you sure?", "عملیات با موفقیت انجام شد" to "Completed successfully",
    "خطا در انجام عملیات" to "Operation failed", "اتصال برقرار نیست" to "No connection",
    "صفحه قفل" to "Lock screen", "قفل برنامه" to "App lock",
    "رمز عبور" to "Password", "اثر انگشت" to "Fingerprint",
    "تغییر زبان" to "Change language", "زبان" to "Language",
    "پیش‌فرض سیستم" to "System default", "ذخیره خودکار" to "Auto save",
    "تأیید حذف" to "Confirm deletion", "نمایش اعلان" to "Show notification",
    "تنظیمات امنیتی" to "Security settings", "درباره برنامه" to "About app",
    "نسخه پشتیبان" to "Backup file", "فضای ذخیره‌سازی" to "Storage",
    "درصد" to "Percent", "روز" to "Day", "روزانه" to "Daily",
    "ماهانه" to "Monthly", "سالانه" to "Yearly", "ساعت" to "Hour",
    "دقیقه" to "Minute", "ثانیه" to "Second",
    "مدیریت مالی هوشمند" to "Smart Finance Manager", "کنترل بهتر، آینده روشن‌تر" to "Better control, brighter future",
    "همیشه همراه شما..." to "Always by your side...", "فعال‌سازی پیامک بانکی" to "Enable bank SMS",
    "برای تشخیص و ثبت خودکار تراکنش‌های بانکی، " to "To detect and automatically record bank transactions, ",
    "اجازه می‌دهم" to "Allow", "فعلاً نه" to "Not now", "ثبت تراکنش بانکی" to "Record bank transaction",
    "نوع تراکنش: " to "Transaction type: ", "مبلغ: " to "Amount: ",
    "این تراکنش را در کدام دسته ثبت کنم؟" to "Which category should this transaction use?",
    "برای این نوع تراکنش دسته‌ای تعریف نشده؛ می‌توانی همین‌جا دسته جدید بسازی." to "No category exists for this transaction type. You can create one here.",
    "توضیحات (اختیاری)" to "Description (optional)", "توضیحات دلخواه را وارد کن..." to "Enter a description...",
    "نام دسته جدید" to "New category name", "ساخت دسته و ثبت تراکنش" to "Create category and save transaction",
    "بعداً ثبت می‌کنم" to "I'll do this later", "نادیده گرفتن" to "Dismiss",
    "قفل بخش خصوصی" to "Private section lock", "برای ورود، رمز چهاررقمی را وارد کن." to "Enter your 4-digit passcode.",
    "رمز ورود" to "Passcode", "ورود" to "Sign in", "انصراف" to "Discard",
    "همه ابزارهای مالی شما" to "All your financial tools", "همیشه یک قدم جلوتر" to "Always one step ahead",
    "هنوز بانکی ثبت نکرده‌ای" to "No bank has been registered yet",
    "برای ثبت بانک و فعال‌سازی تشخیص پیامک بانکی، اینجا بزن." to "Tap here to register a bank and enable bank SMS detection.",
    "موجودی کل" to "Total balance", "روند موجودی بر اساس تراکنش‌ها" to "Balance trend based on transactions",
    "هزینه‌های این ماه" to "Expenses this month", "↓ هزینه‌ها" to "↓ Expenses",
    "درآمد این ماه" to "Income this month", "↑ درآمدها" to "↑ Income",
    "ثبت هزینه" to "Add expense", "ثبت درآمد" to "Add income",
    "مشاهده همه ←" to "View all →", "هنوز تراکنشی ثبت نشده است." to "No transactions have been recorded yet.",
    "پشتیبانی هوشمند" to "Smart assistant", "دستیار آفلاین مدیریت مالی" to "Offline finance assistant",
    "سؤالت رو بپرس؛ راهنمایی‌ات می‌کنم." to "Ask a question and I'll help.",
    "مرکز اعلان‌ها" to "Notification center", "خواندن همه" to "Mark all as read",
    "حذف خوانده‌شده‌ها" to "Delete read notifications", "مشاهده بخش" to "Open section",
    "خواندم" to "Mark as read", "مبلغ به تومان" to "Amount in toman", "دسته یا دلیل" to "Category or reason",
    "بله، حذف شود" to "Yes, delete", "مبلغ را وارد کن" to "Enter amount",
    "نام دسته دلخواه" to "Custom category name", "برای تغییر ساعت یا تاریخ، روی کادر مربوطه بزن." to "Tap the relevant field to change the date or time.",
    "اطلاعات تراکنش به‌صورت محلی روی همین گوشی ذخیره می‌شود." to "Transaction data is stored locally on this device.",
    "سوابق تغییرات تراکنش‌ها" to "Transaction change history",
    "ثبت، ویرایش و حذف تراکنش‌ها به‌صورت محلی روی گوشی نگهداری می‌شود." to "Transaction creation, edits and deletions are stored locally on this device.",
    "کل رویدادها" to "All events", "نتایج فیلتر" to "Filtered results",
    "جست‌وجو در دسته، توضیحات یا تاریخ" to "Search category, description or date",
    "تاریخ تراکنش: " to "Transaction date: ", "دسته‌های " to "Categories: ",
    "خلاصه دسته‌های " to "Category summary: ", "افزودن دسته" to "Add category",
    "جست‌وجوی دسته‌ها" to "Search categories", "مرتب‌سازی دسته‌ها" to "Sort categories",
    "دسته‌ای با این نام پیدا نشد." to "No category with this name was found.",
    "تراکنش ثبت‌شده" to "Recorded transaction", "هنوز تراکنشی با این دسته ثبت نشده" to "No transactions have been recorded in this category yet.",
    "تغییر نام دسته" to "Rename category", "نام جدید" to "New name",
    "با تغییر نام، دسته تراکنش‌های قبلی هم به‌روزرسانی می‌شود." to "Renaming also updates the category on previous transactions.",
    "میانبرهای برنامه" to "App shortcuts", "برای دسترسی سریع به بخش‌های پرکاربرد، یکی از میانبرها را انتخاب کن." to "Choose a shortcut to quickly access frequently used sections.",
    "جست‌وجو در مبلغ، توضیحات و دسته" to "Search amount, description and category",
    "بازه زمانی" to "Date range", "حداقل مبلغ" to "Minimum amount", "حداکثر مبلغ" to "Maximum amount",
    "حذف همه فیلترها" to "Clear all filters", "خلاصه نتایج فیلترشده" to "Filtered results summary",
    "پنج دسته پرتکرار در نتایج" to "Top five categories in results", "تعداد نتایج: " to "Results: ",
    "سقف هزینه روزانه" to "Daily spending limit", "ذخیره سقف روزانه" to "Save daily limit",
    "وضعیت هزینه‌های امروز" to "Today's spending status", "مجموع هزینه امروز" to "Total expenses today",
    "تعداد تراکنش‌های هزینه امروز" to "Expense transactions today", "مجموع هزینه این ماه" to "Total expenses this month",
    "باقی‌مانده بودجه" to "Budget remaining", "مصرف‌شده" to "Spent",
    "بودجه روزانه" to "Daily budget", "هزینه امروز: " to "Today's expenses: ",
    "باقی‌مانده: " to "Remaining: ", "میزان عبور از سقف: " to "Amount over limit: ",
    "هشدار: از سقف هزینه روزانه عبور کرده‌ای!" to "Warning: You have exceeded the daily spending limit!",
    "هشدار ثبت تراکنش" to "Transaction reminder", "یادآوری پیامک بانکی تا زمان ثبت تراکنش" to "Bank SMS reminders until the transaction is recorded",
    "تعداد یادآوری برای هر تراکنش ثبت‌نشده" to "Reminders per unrecorded transaction",
    "فاصله بین یادآوری‌ها (دقیقه)" to "Reminder interval (minutes)",
    "ذخیره تنظیمات هشدار" to "Save alert settings", "با هشدارها همیشه در جریان باش!" to "Stay informed with alerts!",
    "قبل از عبور از سقف هزینه باخبر شو" to "Get notified before exceeding your spending limit",
    "هشدارهای بودجه" to "Budget alerts", "درصد هشدار مصرف بودجه (۱ تا ۱۰۰)" to "Budget alert threshold (1–100)",
    "نوع اعلان" to "Notification type", "زمان هشدار صوتی (ثانیه)" to "Alert sound duration (seconds)",
    "فعال‌سازی لرزش گوشی" to "Enable phone vibration", "ذخیره تنظیمات  ✓" to "Save settings ✓",
    "هشدارهای فعال" to "Active alerts", "هنوز هشداری ثبت نشده است." to "No alerts have been created yet.",
    "حذف هشدار" to "Delete alert", "رمز فعلی" to "Current passcode", "تکرار رمز" to "Repeat passcode",
    "بخش‌های قفل‌شده" to "Locked sections", "هنوز بخشی برای قفل‌کردن اضافه نشده است. گزینه افزودن را بزن." to "No sections have been added to the lock. Tap Add.",
    "افزودن بخش برای قفل" to "Add section to lock", "همه بخش‌های قابل قفل اضافه شده‌اند." to "All lockable sections have been added.",
    "ابتدا رمز چهاررقمی بساز تا کلیدهای قفل فعال شوند." to "Create a 4-digit passcode first to enable locking.",
    "جستجو در تنظیمات..." to "Search settings...", "موردی با این عبارت پیدا نشد." to "No matching item found.",
    "اطلاعات برنامه" to "App information", "نام بانک جدید" to "New bank name",
    "مثلاً پاسارگاد یا سامان" to "For example, Pasargad or Saman",
    "انتخاب لوگو و ذخیره بانک" to "Choose logo and save bank", "لوگوی بانک‌ها را جداگانه مدیریت کن" to "Manage bank logos separately",
    "بانک‌های آماده" to "Available banks", "بانک‌های اضافه‌شده" to "Added banks",
    "لوگوی سفارشی" to "Custom logo", "افزودن بانک دیگر" to "Add another bank",
    "آیکون برنامه" to "App icon", "تنظیم صفحه اصلی" to "Home screen settings",
    "چیدمان کارت‌ها" to "Card layout", "اندازه نوشته‌ها" to "Text size",
    "اندازه و فاصله کارت‌ها" to "Card size and spacing",
    "بازگردانی تنظیمات پیش‌فرض" to "Restore default settings", "حافظه محاسبات" to "Calculation history",
    "بعد از انجام محاسبه و زدن مساوی، نتیجه‌ها اینجا ذخیره می‌شوند." to "After calculating and pressing equals, results are saved here.",
    "بازگشت به ماشین‌حساب" to "Back to calculator", "ثبت قرض و بدهی" to "Add loan or debt",
    "نوع حساب" to "Account type", "طلب از دیگران" to "Money owed to you", "بدهی به دیگران" to "Money you owe",
    "نام شخص" to "Person's name", "ثبت اطلاعات" to "Save details",
    "مجموع مانده حساب‌ها" to "Total account balance", "خلاصه قرض و بدهی" to "Loan and debt summary",
    "طلب باقی‌مانده" to "Outstanding receivables", "بدهی باقی‌مانده" to "Outstanding debts",
    "فهرست قرض و بدهی‌ها" to "Loans and debts", "جست‌وجوی نام یا توضیحات" to "Search name or description",
    "هنوز هیچ قرض یا بدهی ثبت نکرده‌ای." to "No loans or debts have been recorded yet.",
    "موردی با این جست‌وجو یا فیلتر پیدا نشد." to "No item matches this search or filter.",
    "مبلغ اولیه: " to "Original amount: ", "پرداخت‌شده: " to "Paid: ",
    "مانده: " to "Remaining: ", "توضیحات: " to "Description: ", "تاریخ ثبت: " to "Created: ",
    "مجموع پرداخت یا دریافت‌شده" to "Total paid or received", "ذخیره پرداخت" to "Save payment",
    "حذف این حساب" to "Delete this account", "افزودن حساب بانکی" to "Add bank account",
    "شماره حساب یا کارت (اختیاری)" to "Account or card number (optional)",
    "موجودی اولیه به تومان" to "Opening balance in toman", "افزودن بانک" to "Add bank",
    "جمع موجودی حساب‌ها" to "Total account balances", "پیش‌فرض دستگاه" to "Device default",
    "پیش‌فرض سیستم" to "System default",
    "هنوز بانکی ثبت نشده است." to "No bank has been registered yet.",
    "حذف بانک" to "Delete bank", "افزودن بانک جدید" to "Add new bank",
    "قالب پیام اطلاع‌رسانی" to "Notification message template", "قالب متن پیام" to "Message text template",
    "ذخیره قالب" to "Save template", "پیامک‌های دریافتی" to "Received SMS",
    "مشاهده و مدیریت" to "View and manage", "پیامک‌های دریافتی شما" to "Your received SMS messages",
    "هنوز پیامک بانکی ثبت‌شده‌ای وجود ندارد." to "There are no registered bank SMS messages yet.",
    "تمام پیامک‌های پردازش‌شده به‌صورت خودکار در این بخش نگهداری می‌شوند." to "All processed SMS messages are automatically stored here.",
    "حذف پیام" to "Delete message", "جست‌وجو در تراکنش‌ها..." to "Search transactions...",
    "در این بازه هزینه‌ای ثبت نشده است." to "No expenses recorded in this period.",
    "خلاصه مالی این بازه" to "Financial summary for this period", "مدیریت بودجه" to "Manage budget",
    "بودجه ماهانه" to "Monthly budget", "خرج‌شده" to "Spent", "جزئیات مصرف" to "Spending details",
    "در این ماه هزینه‌ای ثبت نشده است." to "No expenses recorded this month.",
    "تنظیم بودجه روزانه" to "Set daily budget", "مبلغ روزانه به تومان" to "Daily amount in toman",
    "تنظیم بودجه ماهانه" to "Set monthly budget", "مجموع پس‌اندازها" to "Total savings",
    "اهداف پس‌انداز" to "Savings goals", "افزودن هدف جدید" to "Add new goal",
    "نام هدف" to "Goal name", "ثبت هدف" to "Save goal",
    "هنوز هدف پس‌اندازی ثبت نکرده‌ای." to "You haven't created a savings goal yet.",
    "مبلغ پس‌انداز فعلی" to "Current savings amount", "افزودن مبلغ" to "Add amount",
    "تاریخ هدف" to "Target date", "مبلغ واریزی جدید (تومان)" to "New deposit amount (toman)",
    "ثبت و افزودن به پس‌انداز" to "Save and add to savings", "نکته هوشمندانه" to "Smart tip",
    "تاریخچه پس‌انداز" to "Savings history", "هنوز سابقه‌ای برای نمایش وجود ندارد." to "There is no history to display yet.",
    "گزارش پس‌انداز" to "Savings report", "درصد پیشرفت کلی: " to "Overall progress: ",
    "ثبت مورد جدید" to "Add new item", "روش ثبت را انتخاب کن" to "Choose a recording method",
    "ثبت دستی" to "Manual entry", "ثبت از روی تراکنش" to "From transaction",
    "تراکنش موردنظر را انتخاب کن" to "Select a transaction",
    "هنوز تراکنشی برای انتخاب وجود ندارد." to "There are no transactions to select yet.",
    "نام شخص را وارد کنید" to "Enter the person's name", "مثلاً علی محمدی" to "For example, Alex Smith",
    "جستجو در لیست..." to "Search the list...", "ثبت پرداخت" to "Save payment",
    "موجودی ثبت‌شده" to "Recorded balance", "موجودی واقعی (اختیاری)" to "Actual balance (optional)",
    "حذف حساب" to "Delete account", "نام بانک یا حساب" to "Bank or account name",
    "ثبت حساب" to "Save account", "صفحه نمایش" to "Display", "رنگ" to "Color",
    "دیگر کنترل‌های نمایشگر" to "Other display controls", "پشتیبانی و ارتباط با سازنده" to "Support and contact developer",
    "برای ارسال پیشنهاد، گزارش مشکل یا دریافت راهنمایی، از طریق تلگرام پیام بده." to "Message us on Telegram to send suggestions, report issues or get help.",
    "گفت‌وگو در تلگرام" to "Chat on Telegram", "صفحه شروع برنامه" to "App start screen",
    "تأیید قبل از حذف اطلاعات" to "Confirm before deleting data",
    "برای ویرایش سقف مبلغ و ارتفاع، هر پله را انتخاب کن." to "Select each step to edit its amount limit and height.",
    "حداکثر مبلغ به تومان" to "Maximum amount in toman", "حالت نمایش" to "Display mode",
    "افزودن پس‌انداز" to "Add savings", "مبلغ پس‌انداز" to "Savings amount",
    "مبلغ هدف" to "Target amount", "تکمیل هدف" to "Complete goal",
    "تراکنش‌های این دسته" to "Transactions in this category",
    "تعداد یادآوری برای هر تراکنش ثبت‌نشده" to "Reminders per unrecorded transaction",
    "حذف فیلتر دسته: " to "Clear category filter: ",
    "نمایش " to "Showing ", "در این بازه" to "In this period",
    "نام شخص" to "Person's name", "مرحله " to "Step ",
    "حداکثر مبلغ" to "Maximum amount", "ارتفاع کندل" to "Bar height",
    "پله " to "Step ", "ارتفاع: " to "Height: ", "از ۴۸" to "of 48",
    "هشدارهای فعال" to "Active alerts", "حذف پیامک" to "Delete SMS",
    "تنظیمات پس از انتخاب ذخیره می‌شوند و با بستن برنامه باقی می‌مانند." to "Settings are saved after selection and remain after closing the app.",
    "جستجو در اعلان‌ها" to "Search notifications", "تعداد اعلان‌ها: " to "Notifications: ",
    "خوانده‌نشده: " to "Unread: ", "نمایش " to "Showing ", " از " to " of ",
    "حذف بانک" to "Delete bank", "افزودن بانک جدید" to "Add new bank",
    "قالب پیام اطلاع‌رسانی" to "Notification message template", "قالب متن پیام" to "Message text template",
    "ذخیره قالب" to "Save template", "پیامک‌های دریافتی" to "Received SMS",
    "مشاهده و مدیریت" to "View and manage", "پیامک‌های دریافتی شما" to "Your received SMS",
    "هنوز پیامک بانکی ثبت‌شده‌ای وجود ندارد." to "There are no registered bank SMS messages yet.",
    "تمام پیامک‌های پردازش‌شده به‌صورت خودکار در این بخش نگهداری می‌شوند." to "All processed SMS messages are automatically stored here.",
    "حذف پیام" to "Delete message", "جست‌وجو در تراکنش‌ها..." to "Search transactions...",
    "در این بازه هزینه‌ای ثبت نشده است." to "No expenses recorded in this period.",
    "خلاصه مالی این بازه" to "Financial summary for this period", "مدیریت بودجه" to "Manage budget",
    "بودجه ماهانه" to "Monthly budget", "خرج‌شده" to "Spent", "جزئیات مصرف" to "Spending details",
    "در این ماه هزینه‌ای ثبت نشده است." to "No expenses recorded this month.",
    "تنظیم بودجه روزانه" to "Set daily budget", "مبلغ روزانه به تومان" to "Daily amount in toman",
    "تنظیم بودجه ماهانه" to "Set monthly budget", "مجموع پس‌اندازها" to "Total savings",
    "اهداف پس‌انداز" to "Savings goals", "افزودن هدف جدید" to "Add new goal",
    "نام هدف" to "Goal name", "ثبت هدف" to "Save goal",
    "هنوز هدف پس‌اندازی ثبت نکرده‌ای." to "You have not created a savings goal yet.",
    "از دکمهٔ «افزودن پس‌انداز» اولین هدفت را بساز." to "Create your first goal with the Add savings button.",
    "مبلغ پس‌انداز فعلی" to "Current savings amount", "افزودن مبلغ" to "Add amount",
    "تاریخ هدف" to "Target date", "مبلغ واریزی جدید (تومان)" to "New deposit amount (toman)",
    "ثبت و افزودن به پس‌انداز" to "Save and add to savings", "نکته هوشمندانه" to "Smart tip",
    "تاریخچه پس‌انداز" to "Savings history", "هنوز سابقه‌ای برای نمایش وجود ندارد." to "No history to display yet.",
    "گزارش پس‌انداز" to "Savings report", "درصد پیشرفت کلی: " to "Overall progress: ",
    "ثبت مورد جدید" to "Add new item", "روش ثبت را انتخاب کن" to "Choose a recording method",
    "ثبت دستی" to "Manual entry", "ثبت از روی تراکنش" to "From transaction",
    "تراکنش موردنظر را انتخاب کن" to "Select a transaction",
    "هنوز تراکنشی برای انتخاب وجود ندارد." to "There are no transactions to select yet.",
    "مبلغ اولیه: " to "Initial amount: ", "پرداخت/دریافت‌شده: " to "Paid/received: ",
    "موجودی ثبت‌شده" to "Recorded balance", "موجودی واقعی (اختیاری)" to "Actual balance (optional)",
    "حذف حساب" to "Delete account", "نام بانک یا حساب" to "Bank or account name",
    "ثبت حساب" to "Save account", "صفحه نمایش" to "Display", "رنگ" to "Color",
    "دیگر کنترل‌های نمایشگر" to "Other display controls", "پشتیبانی و ارتباط با سازنده" to "Support and contact developer",
    "برای ارسال پیشنهاد، گزارش مشکل یا دریافت راهنمایی، از طریق تلگرام پیام بده." to "Message us on Telegram for suggestions, bug reports or help.",
    "گفت‌وگو در تلگرام" to "Chat on Telegram", "صفحه شروع برنامه" to "App start screen",
    "تأیید قبل از حذف اطلاعات" to "Confirm before deleting data",
    "برای ویرایش سقف مبلغ و ارتفاع، هر پله را انتخاب کن." to "Select a step to edit its amount limit and height.",
    "حداکثر مبلغ به تومان" to "Maximum amount in toman", "حالت نمایش" to "Display mode",
    "مجموع مانده حساب‌ها" to "Total account balances", "حساب‌های بانکی" to "Bank accounts",
    "جست‌وجوی بانک یا شماره حساب" to "Search bank or account number",
    "هنوز حساب بانکی ثبت نشده است." to "No bank account has been registered yet.",
    "حسابی با این عبارت پیدا نشد." to "No account matches this search.",
    "موجودی ثبت‌شده به تومان" to "Recorded balance in toman",
    "موجودی واقعی از اپ بانک یا کارت‌خوان" to "Actual balance from bank app or card terminal",
    "تطبیق و ذخیره موجودی واقعی" to "Reconcile and save actual balance",
    "ذخیره موجودی" to "Save balance", "حذف حساب بانکی" to "Delete bank account",
    "باکس‌های من" to "My pockets", "هر باکس موجودی، واریز، هدف و تنظیمات مستقل خودش را دارد." to "Each pocket has its own balance, deposits, goal and settings.",
    "مجموع موجودی باکس‌ها" to "Total pocket balance", "تعیین هدف" to "Set goal",
    "تغییر نام باکس" to "Rename pocket", "هنوز هدفی برای این باکس تعیین نشده" to "No goal set for this pocket yet",
    "نام باکس" to "Pocket name", "ایجاد هدف پس‌انداز" to "Create savings goal",
    "عنوان هدف؛ مثلاً خرید گوشی" to "Goal title, e.g. buying a phone", "مبلغ هدف به تومان" to "Target amount in toman",
    "افزودن هدف" to "Add goal", "نمای کلی پس‌انداز" to "Savings overview",
    "تکمیل‌شده" to "Completed", "بودجه هدف‌ها" to "Goal budgets",
    "پس‌اندازشده: " to "Saved: ", "باقی‌مانده: " to "Remaining: ",
    "هدف‌های پس‌انداز من" to "My savings goals", "جست‌وجوی عنوان هدف" to "Search goal title",
    "هنوز هدفی ثبت نکرده‌ای." to "You have not created a goal yet.",
    "هدفی با این عنوان پیدا نشد." to "No goal with this title was found.",
    "مبلغ هدف: " to "Target amount: ", "پس‌انداز شده: " to "Saved: ",
    "مانده تا هدف: " to "Remaining to goal: ", "پیشرفت: " to "Progress: ",
    "مبلغ پس‌انداز فعلی به تومان" to "Current savings amount in toman",
    "ویرایش مبلغ" to "Edit amount", "ذخیره مبلغ" to "Save amount", "حذف این هدف" to "Delete this goal",
    "هنوز باکسی ساخته نشده است." to "No pocket has been created yet.",
    "موجودی باکس • تومان" to "Pocket balance • toman", "امکانات باکس" to "Pocket options",
    "هدف باکس" to "Pocket goal", "ویرایش نام" to "Edit name", "تغییر تصویر" to "Change image",
    "حذف باکس" to "Delete pocket", "انتخاب تصویر باکس" to "Choose pocket image",
    "تراز حساب" to "Account balance", "درآمدها" to "Income", "هزینه‌ها" to "Expenses",
    "جزئیات دسته‌بندی هزینه‌ها" to "Expense category details",
    "ذخیره گزارش به صورت PDF" to "Save report as PDF",
    "از اطلاعات مالی و تنظیمات برنامه یک فایل پشتیبان تهیه کن." to "Create a backup of your financial data and app settings.",
    "ایجاد فایل پشتیبان" to "Create backup file", "بازیابی اطلاعات از فایل" to "Restore data from file",
    "تأیید بازیابی" to "Confirm restore", "ادامه" to "Continue",
    "سلام! 👋" to "Hello! 👋", "من دستیار هوشمند شما هستم." to "I'm your smart assistant.",
    "هر سؤالی درباره برنامه دارید، در خدمتم." to "I'm here to answer any questions about the app.",
    "آفلاین" to "Offline", "پاسخگوی آنلاین" to "Online assistant",
    "سؤالات پرتکرار" to "Frequently asked questions",
    "برای راهنمایی سریع، یکی از سؤال‌ها را انتخاب کنید" to "Choose a question for quick help",
    "امکانات پشتیبانی" to "Support options", "بایگانی گفتگوها" to "Archived chats",
    "هنوز گفت‌وگویی بایگانی نشده است." to "No chats have been archived yet.",
    "گفت‌وگوی جدید" to "New chat", "گفتگوهای قبلی" to "Previous chats",
    "ویرایش نام گفتگو" to "Rename chat", "حذف گفتگو" to "Delete chat",
    "ارتباط با پشتیبانی" to "Contact support", "مشاهده بخش مرتبط  ›" to "View related section ›",
    "از پاسخگوی آفلاین بپرسید..." to "Ask the offline assistant...",
    "این گفتگو و پیام‌های داخل آن حذف شوند؟" to "Delete this chat and its messages?",
    "حذف شود" to "Delete", "نام گفتگو" to "Chat name",
    "این قابلیت در آپدیت‌های بعدی فعال می‌شود." to "This feature will be available in a future update.",
    "متوجه شدم" to "Got it", "برای تشخیص پیامک هر بانک، کلمات و محدوده مبلغ را مشخص کن." to "Set keywords and amount boundaries to identify each bank's SMS.",
    "کلمه شناسایی فرستنده پیامک" to "SMS sender identification keyword",
    "کلمات واریز (با ویرگول جدا کن)" to "Deposit keywords (separate with commas)",
    "کلمات برداشت (با ویرگول جدا کن)" to "Withdrawal keywords (separate with commas)",
    "عبارت قبل از مبلغ" to "Text before amount", "عبارت بعد از مبلغ" to "Text after amount",
    "واحد مبلغ" to "Amount unit", "کلمه موجودی برای نادیده‌گرفتن مبلغ" to "Balance keyword to ignore",
    "آزمایش تنظیمات با پیامک نمونه" to "Test settings with sample SMS",
    "شماره یا نام فرستنده نمونه" to "Sample sender number or name",
    "متن کامل پیامک نمونه" to "Full sample SMS text", "آزمایش پیامک" to "Test SMS",
    "فعال بودن تشخیص پیامک" to "SMS detection enabled", "لغو ویرایش" to "Cancel editing",
    "بانک‌های ثبت‌شده" to "Registered banks", "نام بانک را انتخاب یا وارد کنید" to "Select or enter bank name",
    "ثبت بانک جدید" to "Register new bank", "جدید" to "New",
    "برای شروع ثبت بانک لمس کنید" to "Tap to start registering a bank",
    "برای تغییر اطلاعات بانک لمس کنید" to "Tap to edit bank information",
    "آخرین بروزرسانی: " to "Last updated: ", "آخرین بروزرسانی: —" to "Last updated: —",
    "تنظیم پیامک‌ها" to "SMS settings", "دریافت پیام‌های اطلاع‌رسانی" to "Receive notification messages",
    "دریافت پیامک تراکنش‌ها و هشدارها" to "Receive transaction and alert SMS",
    "اطلاعات ثبت‌شده بانک" to "Registered bank information", "فعال بودن تشخیص این بانک" to "Enable detection for this bank",
    "مرحله قبل" to "Previous step", "مدیریت بانک‌های فعال شما" to "Manage your active banks",
    "مرحله اول: اطلاعات بانک و پیامک برداشت" to "Step 1: Bank details and withdrawal SMS",
    "نام بانک و نمونه پیامک برداشت را وارد کنید." to "Enter the bank name and a sample withdrawal SMS.",
    "مرحله دوم: ثبت پیامک واریز" to "Step 2: Register deposit SMS",
    "نمونه پیامک واریز را وارد کنید؛ اطلاعات برداشت حفظ می‌شود." to "Enter a sample deposit SMS; withdrawal details will be kept.",
    "مرحله سوم: بررسی و ثبت نهایی" to "Step 3: Review and save",
    "اطلاعات هر دو جهت را بررسی کنید؛ سپس بانک ذخیره می‌شود." to "Review both transaction directions, then save.",
    "❤️ کنترل بهتر، آینده روشن‌تر" to "❤️ Better control, brighter future",
    "بانک: " to "Bank: ", "نوع تراکنش: " to "Transaction type: ", "مبلغ: " to "Amount: ",
    "جستجو در اعلان‌ها" to "Search notifications", "تعداد اعلان‌ها: " to "Notifications: ",
    "خوانده‌نشده: " to "Unread: ", "تومان  ·  ویرایش" to "Toman · Edit",
    "مرتب‌سازی" to "Sort", "حافظه" to "Memory", "وضعیت تطبیق موجودی" to "Balance reconciliation status",
    "حساب‌های بررسی‌شده: " to "Accounts checked: ", "جمع اختلاف حساب‌های بررسی‌شده: " to "Total checked account difference: ",
    "بیشترین موجودی در یک حساب: " to "Highest balance in one account: ",
    "تعداد حساب‌ها: " to "Accounts: ", "سهم از مجموع موجودی: " to "Share of total balance: ",
    "شماره حساب: " to "Account number: ", "هدف: " to "Goal: ",
    "فهرست دسته‌های " to "Category list: ", "دسته‌های " to "Categories: ",
    "خلاصه دسته‌های " to "Category summary: ", "تعداد نتایج: " to "Results: ",
    "تاریخ تراکنش: " to "Transaction date: ", "دسته: " to "Category: ",
    "توضیحات قبلی: " to "Previous description: ", "توضیحات جدید: " to "New description: ",
    "مبلغ اولیه: " to "Initial amount: ", "پرداخت‌شده: " to "Paid: ", "مانده: " to "Remaining: ",
    "توضیحات: " to "Description: ", "تاریخ ثبت: " to "Created: ",
    "باقی‌مانده" to "Remaining", "کل هزینه‌ها" to "Total expenses",
    "مبلغ را وارد کنید" to "Enter amount", "مبلغ را وارد کن" to "Enter amount",
    "برای این بازه هزینه‌ای ثبت نشده است." to "No expenses recorded in this period.",
    "فایل شامل تراکنش‌ها، حساب‌ها، دسته‌بندی‌ها، پس‌انداز، قرض و بدهی و تنظیمات شخصی‌سازی است." to "The file includes transactions, accounts, categories, savings, loans, debts and personalization settings.",
    "پشتیبان فقط با انتخاب خودت ذخیره می‌شود. فایل را در محل امن نگه دار؛ ممکن است اطلاعات مالی خصوصی داشته باشد." to "The backup is saved only when you choose. Keep it secure; it may contain private financial information.",
    "مهم: بازیابی، اطلاعات فعلی را جایگزین می‌کند. قبل از ادامه، تاریخ و نام فایل را بررسی کن و اگر اطلاعات فعلی برایت مهم است، ابتدا یک نسخه پشتیبان جداگانه بگیر." to "Important: restoring replaces current data. Check the file date and name first, and create a separate backup if your current data matters.",
    "با انتخاب فایل، ابتدا اعتبار و سلامت پایگاه داده بررسی می‌شود. اگر فایل معتبر باشد، اطلاعات مالی فعلی با نسخه داخل فایل جایگزین خواهد شد. مطمئنی؟" to "The file and database will be checked first. If valid, current financial data will be replaced. Are you sure?",
    "مشاهده " to "View ", "مرحله " to "Step ", "فعال" to "Active",
    "پله " to "Step ", "ارتفاع: " to "Height: ", "حداکثر مبلغ" to "Maximum amount",
    "واحد مبلغ: " to "Amount unit: ", "خطا در خواندن تنظیمات بانک‌ها: " to "Error reading bank settings: ",
    "حذف فیلتر دسته: " to "Clear category filter: ", "هدف: " to "Goal: ",
    "پس‌اندازشده: " to "Saved: ", "باقی‌مانده: " to "Remaining: ",
    "نمایش " to "Showing ", "از " to "of ", "تومان" to "Toman",
    "تعداد اعلان‌ها: " to "Notifications: ", " | خوانده‌نشده: " to " | Unread: ",
    "اعلان" to "Notification", "تراکنش ثبت‌شده" to "Recorded transaction",
    "از حذف این " to "Are you sure you want to delete this ", " به مبلغ " to " for ",
    " مطمئنی؟ این کار قابل بازگشت نیست." to "? This action cannot be undone.",
    " تراکنش " to " transaction ", " ← " to " ← ",
    " دسته: " to " Category: ", "توضیحات قبلی: " to "Previous description: ",
    "توضیحات جدید: " to "New description: ", " تومان • دسته: " to " Toman • Category: ",
    " دسته " to " categories", " تراکنش" to " transactions", " فعال" to " active",
    "تاریخ (مثلاً ۱۴۰۵/۰۸)" to "Date (e.g. 2026/10)", "تراکنش ثبت‌شده" to "Recorded transaction",
    "بیشترین هزینه امروز: " to "Highest expense today: ", "پرهزینه‌ترین دسته امروز: " to "Top spending category today: ",
    "هزینه امروز: " to "Today's expenses: ", "میزان عبور از سقف: " to "Amount over budget: ",
    "۱ تا ۱۰۰ یادآوری؛ اولین یادآوری پس از فاصله زمانی انتخاب‌شده ارسال می‌شود." to "1 to 100 reminders; the first reminder is sent after the selected interval.",
    "از ۱ دقیقه تا ۷ روز؛ برای یک اعلان، فاصله اهمیتی ندارد." to "From 1 minute to 7 days; the interval does not matter for a single notification.",
    " مصرف بودجه" to " of budget used", " ثانیه" to " seconds",
    "نکته: تصویر انتخابی فقط روی همین گوشی ذخیره می‌شود و برای نمایش آن اینترنت لازم نیست." to "Note: The selected image is stored only on this phone and does not require an internet connection to display.",
    "روی هر بانک بزن تا وارد صفحه اختصاصی آن شوی؛ می‌توانی لوگوی آماده را نگه داری یا تصویر دلخواهت را جایگزین کنی." to "Tap a bank to open its dedicated page. You can keep its preset logo or replace it with your own image.",
    "نمایش " to "Showing ", " مورد از " to " of ", "حساب‌های بررسی‌شده: " to "Accounts checked: ",
    "جمع اختلاف حساب‌های بررسی‌شده: " to "Total difference across checked accounts: ",
    "بیشترین موجودی در یک حساب: " to "Highest balance in one account: ",
    "پس‌انداز شده: " to "Saved: ", "مانده تا هدف: " to "Remaining to goal: ",
    "پیشرفت: " to "Progress: ", "با حذف این باکس، موجودی و تاریخچه واریزهای همین باکس نیز حذف می‌شود." to "Deleting this pocket will also delete its balance and deposit history.",
    "مرحله " to "Step ", " از " to " of ", "واحد مبلغ: " to "Amount unit: ",
    "حذف فیلتر دسته: " to "Clear category filter: ", "ارتفاع کندل: " to "Candle height: ",
    "حداکثر مبلغ به تومان" to "Maximum amount in toman", "تنظیمات نمودار" to "Chart settings",
    "برای ویرایش سقف مبلغ و ارتفاع، هر پله را انتخاب کن." to "Select a tier to edit its amount limit and height.",
    "تغییرات ذخیره شد" to "Changes saved", "ثبت تغییرات" to "Save changes",
    "صفحه شروع برنامه" to "App start page", "تأیید قبل از حذف اطلاعات" to "Confirm before deleting data",
    "حالت نمایش" to "Display mode", "برای ورود، رمز چهاررقمی را وارد کن." to "Enter your four-digit passcode.",
    "بانک «" to "Bank “", "» و تنظیمات پیامک واریز و برداشت آن حذف شود؟" to "” and its deposit and withdrawal SMS settings will be deleted. Continue?",
    "بانک: " to "Bank: ", "نوع تراکنش: " to "Transaction type: ", "مبلغ: " to "Amount: ",
    "تعداد حساب‌ها: " to "Number of accounts: ", "شماره حساب: " to "Account number: ",
    "سهم از مجموع موجودی: " to "Share of total balance: ", "هدف: " to "Goal: ",
    "پرداخت‌شده: " to "Paid: ", "مبلغ اولیه: " to "Initial amount: ", "مانده: " to "Remaining: ",
    "توضیحات: " to "Description: ", "تاریخ ثبت: " to "Created on: ",
    "مرحله " to "Step ", "ارتفاع: " to "Height: ", "حداکثر مبلغ" to "Maximum amount",
    "برای تغییر ساعت یا تاریخ، روی کادر مربوطه بزن." to "Tap the relevant field to change the date or time.",
    "انتخاب فایل" to "Choose file", "انتخاب پوشه" to "Choose folder",
    "تومان" to "Toman", "ریال" to "Rial",

    // Additional screen labels and settings
    "قرض و بدهی" to "Loans & debts",
    "ماشین‌حساب" to "Calculator",
    "مدیریت بانک‌ها" to "Manage banks",
    "قفل بخش‌های خصوصی" to "Private sections lock",
    "بودجه‌بندی" to "Budgeting",
    "دسته‌بندی‌ها" to "Categories",
    "میانبرها" to "Shortcuts",
    "خطا" to "Error",
    "بدهی‌ها" to "Debts",
    "ابزارها" to "Tools",
    "نمایش" to "Display",
    "امنیت" to "Security",
    "اندازه نمایش و نوشتار" to "Display and text size",
    "لوگوهای بانک‌ها" to "Bank logos",
    "درباره مدیریت مالی" to "About Finance Manager",
    "هشدار" to "Alert",
    "گزارش" to "Report",
    "شماره فرستنده" to "Sender number",
    "تعیین نشده" to "Not set",
    "واریزی" to "Deposit",
    "تسویه‌شده" to "Settled",
    "پشتیبان" to "Backup",
    "بکاپ" to "Backup",
    "رمز" to "Passcode",
    "قفل" to "Lock",
    "پیش‌فرض" to "Default",
    "ویرایش بانک" to "Edit bank",
    "غیرفعال" to "Disabled",
    "فعال" to "Enabled",
    "حساب‌ها و بانک‌ها" to "Accounts & banks",
    "بودجه و هشدارها" to "Budgets & alerts",
    "ارتباط و پشتیبانی" to "Contact & support",
    "شخصی‌سازی" to "Personalization",
    "خوانده‌نشده" to "Unread",
    "خوانده‌شده" to "Read",
    "سقف مبلغ هر پله" to "Amount limit per tier",
    "همه زمان‌ها" to "All time",
    "بیشترین مبلغ" to "Highest amount",
    "کمترین مبلغ" to "Lowest amount",
    "بیشترین موجودی" to "Highest balance",
    "کمترین موجودی" to "Lowest balance",
    "بیشترین مانده" to "Highest remaining balance",
    "مانده‌دار" to "With a balance",
    "طلب‌ها" to "Receivables",
    "بدهی" to "Debt",
    "جمع بدهی‌ها" to "Total debts",
    "جمع موجودی پس‌انداز" to "Total savings balance",
    "مانده حساب‌ها" to "Account balances",
    "واریز به باکس" to "Deposit into pocket",
    "مبلغ واریز به تومان" to "Deposit amount in toman",
    "قلک پس‌انداز" to "Savings jar",
    "افزودن حساب نقدی" to "Add cash account",
    "حساب بانکی" to "Bank account",
    "تنظیمات برنامه" to "App settings",
    "تغییر نام برنامه" to "Rename app",
    "تاریخچه" to "History",
    "مخارج" to "Expenses",
    "پرداخت" to "Payment",
    "انتخاب و مدیریت پوشه ذخیره گزارش‌ها" to "Choose and manage the reports folder",
    "تنظیم هفت پله مبلغ و ارتفاع کندل‌ها" to "Configure seven amount tiers and candlestick heights",
    "پله کندل نمودار محدودیت تراکنش‌ها" to "Chart candlestick tiers and transaction limits",
    "آموزش کامل استفاده از برنامه" to "Complete app usage guide",
    "قابلیت‌های پشتیبانی آفلاین" to "Offline support features",
    "تلگرام در دسترس نیست." to "Telegram is unavailable.",
    "مبلغ معتبر وارد کن." to "Enter a valid amount.",
    "موجودی معتبر وارد کن." to "Enter a valid balance.",
    "مبلغ باید بین صفر و مبلغ اولیه باشد." to "The amount must be between zero and the initial amount.",
    "به‌روزرسانی انجام نشد." to "Update failed.",
    "هدف پس‌انداز اضافه شد." to "Savings goal added.",
    "نام بانک را وارد کن." to "Enter the bank name.",
    "نام بانک را وارد کنید." to "Please enter the bank name.",
    "پیامک:" to "SMS:",
    "بانک:" to "Bank:",
    "کلمات پیامک واریز" to "Deposit SMS keywords",
    "کلمات پیامک برداشت" to "Withdrawal SMS keywords",
    "کلمه تشخیص موجودی" to "Balance detection keyword",
    "تراکنش دیروز" to "Yesterday's transaction",
    "ماشین حساب" to "Calculator",
    "آلارم" to "Alarm",
    "اس ام اس" to "SMS",
    "پی دی اف" to "PDF",
    "محافظت" to "Protection",
    "در تنظیمات عمومی" to "In General settings",
    "در تنظیمات نمودار" to "In Chart settings",
    "در ظاهر برنامه" to "In Appearance",
    "برای تغییر ساعت یا تاریخ، روی کادر مربوطه بزن." to "Tap the relevant field to change the time or date.",
    "تراکنش‌های ثبت‌نشده" to "Unrecorded transactions",
    "یادآوری پیامک ثبت‌نشده" to "Unrecorded SMS reminder",
    "مجموع موجودی پس‌انداز" to "Total savings balance",
    "مشاهده باکس‌ها ←" to "View pockets →",
    "مشاهده جزئیات ←" to "View details →",
    " باکس" to " pockets",
    " مورد" to " items",
    "مبلغ را وارد کن" to "Enter the amount",
    "توضیحات دلخواه را وارد کن..." to "Enter a description...",
    "شماره فرستنده" to "Sender number",
    "انتخاب بانک" to "Select a bank",
    "مدیریت بانک‌ها" to "Manage banks",
    "تنظیم پیامک" to "SMS settings",
    "پشتیبانی هوشمند" to "Smart support",
    "به پشتیبانی مراجعه کنید" to "Please contact support",

    "جمع‌وجور" to "Compact",
    "باز" to "Open",
    "متوسط" to "Medium",
    "معمولی" to "Normal",
    "جدیدترین" to "Newest",
    "قدیمی‌ترین" to "Oldest",
    "برنامه‌ریزی" to "Planning",
    "کنتراست رنگ" to "Color contrast",
    "غذا" to "Food",
    "مسکن" to "Housing",
    "خودرو" to "Vehicle",
    "حمل" to "Transport",
    "درمان" to "Medical care",
    "آموزش" to "Education",
    "سفر" to "Travel",
    "رستوران" to "Restaurant",
    "فروشگاه" to "Store",
    "سلامت" to "Health",
    "دارو" to "Medicine",
    "تحصیل" to "Education",
    "اجاره" to "Rent",
    "قبض" to "Bill",
    "برق" to "Electricity",
    "بنزین" to "Fuel",
    "شارژ" to "Top-up",
    "پاداش" to "Bonus",
    "پوشاک" to "Clothing",
    "سود" to "Profit",
    "قبوض" to "Bills",
    "ملی" to "Melli Bank",
    "ملت" to "Mellat Bank",
    "تجارت" to "Tejarat Bank",
    "مهر ایران" to "Mehr Iran Bank",
    "بلو" to "Blu Bank",
    "شروع کار" to "Getting started",
    "سلب مسئولیت" to "Disclaimer",
    "نمایش اعلان" to "Show notification",
    "اندازه نمایش" to "Display size",
    "متن و نوشتار" to "Text",
    "تنظیمات عمومی" to "General settings",
    "تعداد اعلان‌ها: " to "Notifications: ",
    "نمایش " to "Showing ",
    " مورد از " to " of ",
    "حساب‌های بررسی‌شده: " to "Accounts checked: ",
    "جمع اختلاف حساب‌های بررسی‌شده: " to "Total reconciliation difference: ",
    "بیشترین موجودی در یک حساب: " to "Highest balance in one account: ",
    "سهم از مجموع موجودی: " to "Share of total balance: ",
    "پس‌اندازشده: " to "Saved: ",
    "پس‌انداز شده: " to "Saved: ",
    "مانده تا هدف: " to "Remaining to goal: ",
    "پیشرفت: " to "Progress: ",
    "میزان عبور از سقف: " to "Amount over limit: ",
    "هزینه امروز: " to "Today's expenses: ",
    "بیشترین هزینه امروز: " to "Highest expense today: ",
    "پرداخت/دریافت‌شده: " to "Paid/received: ",
    "مبلغ اولیه: " to "Initial amount: ",
    "شناسه تلگرام پشتیبانی" to "Support Telegram username",
    "اولین باکس پس‌اندازت را بساز." to "Create your first savings pocket.",
    "نام بانک را وارد کن." to "Enter the bank name.",
    "مبلغ معتبر وارد کن." to "Enter a valid amount.",
    "سفید با سبز زمردی و رنگ‌های ملایم" to "White with emerald green and soft colors",
    "مشکی با سبز زمردی و صورتی" to "Black with emerald green and pink",
    "گاز" to "Gas",
    "نقل" to "Transport",
    "شهریه" to "Tuition",
    "سرگرمی" to "Entertainment",
    "حیوان" to "Pets",
    "دام" to "Livestock",
    "اینترنت" to "Internet",
    "دستمزد" to "Wages",
    "لباس" to "Clothing",
    "ورزش" to "Sports",
    "باشگاه" to "Gym",
    "بیمه" to "Insurance",
    "مالیات" to "Tax",
    "فروش" to "Sales",
    "سود سرمایه‌گذاری" to "Investment profit",
    "حمل‌ونقل" to "Transportation",
    "اجاره و مسکن" to "Rent and housing",
    "قسط و بدهی" to "Installments and debt",
    "مهر" to "Mehr",
    "تراکنش‌های امروز" to "Today's transactions",
    "تراکنش‌های این ماه" to "This month's transactions",
    "مجموع درآمد" to "Total income",
    "مجموع هزینه" to "Total expenses",
    "موجودی کل" to "Total balance",
    "ثبت تراکنش" to "Record transaction",
    "انتخاب دسته‌بندی" to "Select category",
    "انتخاب حساب" to "Select account",
    "تاریخ و زمان" to "Date and time",
    "توضیحات اختیاری" to "Optional description",
    "هیچ موردی یافت نشد." to "No items found.",
    "موردی برای نمایش وجود ندارد." to "Nothing to display.",
    "بازگشت" to "Back",
    "بستن" to "Close",
    "ذخیره تغییرات" to "Save changes",
    "تغییرات ذخیره شد." to "Changes saved.",
    "خطایی رخ داد." to "Something went wrong.",
    "درآمد جدید ثبت شد" to "New income recorded",
    "هزینه جدید ثبت شد" to "New expense recorded",
    "تراکنش ویرایش شد" to "Transaction updated",
    "تراکنش حذف شد" to "Transaction deleted",
    "هدف پس‌انداز جدید" to "New savings goal",
    "به پس‌انداز اضافه شد" to "Added to savings",
    "از پس‌انداز کم شد" to "Deducted from savings",
    "پس‌انداز به‌روزرسانی شد" to "Savings updated",
    "قرض جدید ثبت شد" to "New loan recorded",
    "بدهی جدید ثبت شد" to "New debt recorded",
    "قرض و بدهی تسویه شد" to "Loan or debt settled",
    "پرداخت بدهی ثبت شد" to "Debt payment recorded",
    "موجودی حساب به‌روزرسانی شد" to "Account balance updated",
    "حساب بانکی حذف شد" to "Bank account deleted",
    "نام دسته را وارد کن" to "Enter a category name",
    "پیامک نادیده گرفته شد" to "SMS ignored",
    "کارت‌های بزرگ" to "Large cards",
    "کوچک" to "Small",
    "بزرگ" to "Large",
    "فشرده" to "Compact",
    "منوی کناری" to "Side menu",
    "ثبت بانک" to "Register bank",
    "پنهان‌کردن موجودی" to "Hide balance",
    "نمایش موجودی" to "Show balance",
    "آیکون پشتیبانی هوشمند" to "Smart support icon",
    "مراقب هزینه‌هات باش" to "Keep an eye on your spending",
    "مدیریت بهتر، آرامش بیشتر" to "Better management, more peace of mind",
    "دسته‌بندی درآمد" to "Income categories",
    "دسته‌بندی هزینه" to "Expense categories",
    "الفبایی" to "Alphabetical",
    "پراستفاده‌ترین" to "Most used",
    "هفته جاری" to "This week",
    "ماه جاری" to "This month",
    "بستن فیلترهای بیشتر" to "Close additional filters",
    "فیلترهای بیشتر" to "More filters",
    "عملیات تراکنش" to "Transaction action",
    "سقف بودجه تعیین نشده" to "No budget limit set",
    "رمز جدید" to "New passcode",
    "رمز چهاررقمی" to "Four-digit passcode",
    "تغییر رمز" to "Change passcode",
    "ذخیره رمز" to "Save passcode",
    "حذف مورد قفل" to "Remove locked item",
    "فایل تصویر خوانده نشد" to "Could not read image file",
    "مدیریت لوگوی بانک‌ها" to "Manage bank logos",
    "تغییر لوگو از گالری" to "Change logo from gallery",
    "انتخاب لوگو از گالری" to "Choose logo from gallery",
    "بازگشت به لوگوی اصلی" to "Restore original logo",
    "حذف لوگوی سفارشی" to "Remove custom logo",
    "لوگوی سفارشی فعال" to "Custom logo active",
    "لوگوی آماده برنامه" to "Built-in app logo",
    "کارت و کیف پول" to "Cards and wallet",
    "بیت‌کوین" to "Bitcoin",
    "محاسبات مهندسی" to "Scientific calculations",
    "تبدیل واحد" to "Unit conversion",
    "پاک کردن حافظه" to "Clear memory",
    "حذف محاسبه" to "Delete calculation",
    "پیشرفت بیشتر" to "Most progress",
    "بیشترین مبلغ باقی‌مانده" to "Highest remaining amount",
    "گزینه‌های باکس" to "Pocket options",
    "تعیین هدف باکس" to "Set pocket goal",
    "مدیریت باکس" to "Manage pocket",
    "قلک سبز پس‌انداز" to "Green savings piggy bank",
    "هنوز مبلغی برای هدف تعیین نشده" to "No target amount has been set yet",
    "تعیین یا ویرایش مبلغ هدف" to "Set or edit target amount",
    "مبلغ واریز" to "Deposit amount",
    "رشد نسبت به قبل" to "Growth compared with before",
    "میانگین روزانه درآمد" to "Average daily income",
    "میانگین روزانه هزینه" to "Average daily expenses",
    "ردیف" to "No.",
    "شرح تراکنش" to "Transaction description",
    "تهیه‌شده با برنامه مدیریت مالی" to "Created with Finance Manager",
    "گزارش تراکنش‌های حساب شما" to "Your account transaction report",
    "مانده خالص" to "Net balance",
    "کل برداشت‌ها" to "Total withdrawals",
    "کل واریزها" to "Total deposits",
    "راهنمای پشتیبانی" to "Support guide",
    "چطور از پشتیبانی استفاده کنم" to "How do I use support?",
    "این ربات چیکار می کند" to "What does this bot do?",
    "برگشت به صفحه اول" to "Back to home",
    "صفحه اول برنامه" to "App home screen",
    "تنظیمات کجاست" to "Where are the settings?",
    "تنظیمات برنامه کجاست" to "Where can I find app settings?",
    "اسم برنامه" to "App name",
    "نام برنامه" to "App name",
    "حسابگر" to "Calculator",
    "محاسبه کن" to "Calculate",
    "ماشین حساب کجاست" to "Where is the calculator?",
    "جمع و تفریق" to "Addition and subtraction",
    "ضرب و تقسیم" to "Multiplication and division",
    "حساب کتاب" to "Calculations",
    "با چی حساب کنم" to "What can I use to calculate?",
    "ماشین حسابو باز کن" to "Open the calculator",
    "حافظه ماشین حساب" to "Calculator memory",
    "ذخیره عدد در ماشین حساب" to "Store a number in the calculator",
    "محاسبه مبلغ" to "Calculate amount",
    "درصد حساب کن" to "Calculate percentage",
    "درصد بگیر" to "Calculate percentage",
    "پس انداز" to "Savings",
    "هدف مالی" to "Financial goal",
    "جمع کردن پول" to "Saving money",
    "پس انداز بسازم" to "Create savings",
    "قلک" to "Piggy bank",
    "پول کنار بذارم" to "Set money aside",
    "پول پس انداز کنم" to "Save money",
    "چجوری پس انداز کنم" to "How can I save money?",
    "برای آینده پول جمع" to "Save money for the future",
    "هدف پس انداز" to "Savings goal",
    "میخوام پول جمع کنم" to "I want to save money",
    "موجودی پس انداز" to "Savings balance",
    "برداشت از پس انداز" to "Withdraw from savings",
    "واریز به پس انداز" to "Deposit into savings",
    "چقدر تا هدفم مونده" to "How much is left to reach my goal?",
    "جدید" to "New",
    "آخرین بروزرسانی" to "Last updated",
    "آخرین به‌روزرسانی" to "Last updated",
    "ثبت بانک جدید" to "Register new bank",
    "اعلان‌های مدیریت مالی" to "Finance Manager notifications",
    "هشدارها و رویدادهای برنامه مدیریت مالی" to "Finance Manager alerts and events",
    "اجازه دریافت پیامک لازم است. " to "SMS permission is required. ",
    "برای نمایش اعلان تراکنش جدید نیز به مجوز اعلان نیاز داریم. " to "Notification permission is also required to show new transaction alerts. ",
    "متن خام پیامک در دیتابیس ذخیره نمی‌شود." to "Raw SMS content is not stored in the database.",
    "ساخت دسته انجام نشد؛ شاید این نام تکراری باشد" to "Could not create the category; this name may already exist.",
    "پشتیبان‌گیری با موفقیت انجام شد." to "Backup completed successfully.",
    "بازیابی اطلاعات با موفقیت انجام شد." to "Data restored successfully.",
    "رمز واردشده اشتباه است." to "The entered passcode is incorrect.",
    "هنوز اعلانی ثبت نشده است." to "No notifications yet.",
    "اعلانی با این جستجو یا فیلتر پیدا نشد." to "No notifications match this search or filter.",
    "این تراکنش دیگر در فهرست انتظار نیست." to "This transaction is no longer in the pending list.",
    "این بخش هنوز در دست ساخت است. اطلاعات مالی شما در این نسخه در بخش ثبت تراکنش‌ها ذخیره می‌شود." to "This section is still under development. In this version, your financial data is stored in the transaction section.",
    "نوع: درآمد" to "Type: Income",
    "نوع: هزینه" to "Type: Expense",
    "دسته یا دلیل را وارد کن." to "Enter a category or reason.",
    "عالیه! درآمد جدید ثبت کن" to "Great! Record new income",
    "هر ثبت، یک قدم به هدف نزدیک‌ترت می‌کنه" to "Every entry brings you one step closer to your goal.",
    "مبلغ درآمد (تومان)" to "Income amount (toman)",
    "مبلغ هزینه (تومان)" to "Expense amount (toman)",
    "توضیحات (اجباری)" to "Description (required)",
    "یک دسته‌بندی انتخاب کن." to "Choose a category.",
    "نام دسته دلخواه را وارد کن." to "Enter a custom category name.",
    "برای دسته «سایر»، توضیحات را وارد کن." to "Enter a description for the Other category.",
    "ثبت درآمد  ✓" to "Save income  ✓",
    "ثبت هزینه  ✓" to "Save expense  ✓",
    "هنوز سابقه‌ای برای تراکنش‌ها ثبت نشده است." to "No transaction history yet.",
    "موردی با این فیلتر پیدا نشد." to "No items match this filter.",
    "نام دسته را وارد کن." to "Enter a category name.",
    "دسته جدید اضافه شد." to "New category added.",
    "این دسته قبلاً وجود دارد." to "This category already exists.",
    "دسته «سایر» قابل حذف نیست." to "The Other category cannot be deleted.",
    "دسته حذف شد." to "Category deleted.",
    "حذف دسته انجام نشد." to "Could not delete the category.",
    "نام جدید را وارد کن." to "Enter the new name.",
    "نام دسته و تراکنش‌های مرتبط تغییر کرد." to "The category name and related transactions were updated.",
    "تغییر نام انجام نشد؛ شاید نام تکراری باشد." to "Could not rename; this name may already exist.",
    "تراکنشی با این مشخصات پیدا نشد." to "No transaction matches these details.",
    "یک مبلغ معتبر وارد کن." to "Enter a valid amount.",
    "سقف هزینه روزانه ذخیره شد." to "Daily spending limit saved.",
    "درصد مصرف: نامشخص" to "Usage: unavailable",
    "تعداد اعلان باید بین ۱ تا ۱۰۰ باشد." to "Notification count must be between 1 and 100.",
    "فاصله باید بین ۱ تا ۱۰۰۸۰ دقیقه باشد." to "The interval must be between 1 and 10,080 minutes.",
    "تنظیم هشدار ثبت تراکنش ذخیره شد." to "Transaction reminder settings saved.",
    "هشدار ثبت تراکنش خاموش شد." to "Transaction reminder disabled.",
    "درصد باید بین ۱ تا ۱۰۰ باشد." to "Percentage must be between 1 and 100.",
    "زمان هشدار باید بین ۱ تا ۶۰ ثانیه باشد." to "Alert duration must be between 1 and 60 seconds.",
    "هشدار با موفقیت ذخیره شد." to "Alert saved successfully.",
    "ذخیره هشدار انجام نشد." to "Could not save the alert.",
    "رمز چهاررقمی شما تنظیم شده است." to "Your four-digit passcode is set.",
    "برای فعال‌کردن قفل، ابتدا یک رمز چهاررقمی بسازید." to "Create a four-digit passcode first to enable the lock.",
    "رمز فعلی باید چهار رقم باشد." to "The current passcode must contain four digits.",
    "رمز فعلی اشتباه است." to "The current passcode is incorrect.",
    "رمز جدید باید دقیقاً چهار رقم باشد." to "The new passcode must be exactly four digits.",
    "تکرار رمز با رمز جدید مطابقت ندارد." to "The repeated passcode does not match the new passcode.",
    "رمز با موفقیت ذخیره شد." to "Passcode saved successfully.",
    "حالت نمایش، آیکون و تنظیم صفحه اصلی" to "Display mode, icon and home screen settings",
    "واحد پول، صفحه شروع، زبان، تأیید حذف و قالب تاریخ" to "Currency, start page, language, deletion confirmation and date format",
    "بودجه، یادآوری پیامک ثبت‌نشده، صدا و لرزش" to "Budget, unrecorded SMS reminders, sound and vibration",
    "ثبت و مدیریت بانک‌هایی که پیامک تراکنش آن‌ها خوانده می‌شود" to "Register and manage banks whose transaction SMS messages are read",
    "افزودن تصویر لوگوی بانک‌های دیگر از گالری" to "Add other bank logos from the gallery",
    "حفاظت از بخش‌های انتخاب‌شده" to "Protect selected sections",
    "ساخت و بازیابی نسخه پشتیبان" to "Create and restore backups",
    "این ابزار در نسخه فعلی فعال نیست." to "This tool is not available in the current version.",
    "هنوز محاسبه‌ای ثبت نشده است." to "No calculations yet.",
    "نام شخص و مبلغ معتبر وارد کن." to "Enter a valid person's name and amount.",
    "ثبت اطلاعات انجام نشد." to "Could not save the information.",
    "مبلغ به‌روزرسانی شد." to "Amount updated.",
    "حساب حذف شد." to "Account deleted.",
    "حساب بانکی اضافه شد." to "Bank account added.",
    "ثبت حساب انجام نشد." to "Could not save the account.",
    "همه حساب‌های بررسی‌شده با موجودی واقعی برابرند." to "All checked accounts match their actual balances.",
    "موجودی ثبت‌شده و واقعی برابرند." to "Recorded and actual balances match.",
    "ابتدا موجودی واقعی حساب را وارد کن." to "Enter the actual account balance first.",
    "موجودی واقعی با موفقیت تطبیق و ذخیره شد." to "Actual balance reconciled and saved successfully.",
    "ذخیره موجودی واقعی انجام نشد." to "Could not save the actual balance.",
    "عنوان و مبلغ معتبر وارد کن." to "Enter a valid title and amount.",
    "ثبت هدف انجام نشد." to "Could not save the goal.",
    "ابتدا مبلغ را وارد کن و ویرایش را بزن." to "Enter an amount first, then tap Edit.",
    "مبلغ پس‌انداز به‌روزرسانی شد." to "Savings amount updated.",
    "به هدف رسیدی!" to "Goal reached!",
    "امکان باز کردن فایل وجود ندارد." to "Unable to open the file.",
    "همگام‌سازی اطلاعات پایگاه داده انجام نشد؛ دوباره تلاش کن." to "Database synchronization failed; try again.",
    "فایل اصلی اطلاعات برنامه پیدا نشد یا خالی است." to "The app's main data file was not found or is empty.",
    "ساخت فایل فشرده ناموفق بود." to "Could not create the archive.",
    "اطلاعات پایگاه داده برای پشتیبان‌گیری معتبر نیست." to "Database data is invalid for backup.",
    "فایل پشتیبان کامل ساخته نشد." to "The backup file was not created completely.",
    "امکان نوشتن فایل در محل انتخاب‌شده وجود ندارد." to "Cannot write the file to the selected location.",
    "فایل قابل خواندن نیست." to "The file cannot be read.",
    "فایل پشتیبان معتبر نیست." to "The backup file is invalid.",
    "فایل پشتیبان خراب است و قابل بازیابی نیست." to "The backup file is corrupted and cannot be restored.",
    "ساختار فایل پشتیبان معتبر نیست." to "The backup file structure is invalid.",
    "ذخیره اطلاعات قبلی ناموفق بود." to "Could not save the previous data.",
    "بازیابی انجام نشد؛ اطلاعات قبلی حفظ شدند." to "Restore failed; previous data was preserved.",
    "حساب بانکی حذف شد." to "Bank account deleted.",
)

internal fun translateAppText(value: String, language: String): String {
    if (language != "en") return value
    appEnglishWords[value]?.let { return it }
    var translated = value
    appEnglishWords.entries.sortedByDescending { it.key.length }.forEach { (fa, en) ->
        translated = translated.replace(fa, en)
    }
    return translated
}

@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    fontStyle: androidx.compose.ui.text.font.FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (androidx.compose.ui.text.TextLayoutResult) -> Unit = {},
    style: androidx.compose.ui.text.TextStyle = androidx.compose.ui.text.TextStyle.Default
) {
    val language = LocalAppLanguage.current
    androidx.compose.material3.Text(
        text = translateAppText(text, language), modifier = modifier, color = color,
        fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
        fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration,
        textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
        softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        onTextLayout = onTextLayout, style = style
    )
}

private val LocalCurrency = compositionLocalOf { "تومان" }
private val LocalDateFormat = compositionLocalOf { "شمسی" }
private val LocalFinanceTextColor = compositionLocalOf { Color.White }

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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.autoBringIntoViewOnFocus(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    return this
        .bringIntoViewRequester(requester)
        .onFocusChanged { focusState ->
            if (focusState.isFocused) {
                scope.launch {
                    delay(180)
                    runCatching { requester.bringIntoView() }
                }
            }
        }
}


private val Night = Color(0xFF000000)
private val Panel = Color(0xFF0A1711)
private val Cyan = Color(0xFF00E6AD)
private val Purple = Color(0xFF00E6AD)
private val Green = Color(0xFF00DDA5)
private val Red = Color(0xFFF15C8B)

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

private fun financeThemeShape(theme: AppThemePreset, base: Int = 18): RoundedCornerShape =
    RoundedCornerShape((base + 2).coerceAtMost(26).dp)

internal fun financeThemeTextPrimary(theme: AppThemePreset): Color =
    if (theme.id == "light") Color.Black else Color.White
internal fun financeThemeTextSecondary(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFF595959) else Color(0xFFB3B3B3)
internal fun financeThemeCardText(themeId: String): Color =
    financeThemeTextPrimary(themeId)
private fun financeThemeOnColor(background: Color): Color {
    fun linear(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92
        else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    val luminance = 0.2126 * linear(background.red) +
        0.7152 * linear(background.green) +
        0.0722 * linear(background.blue)
    return if (luminance > 0.179) Color.Black else Color.White
}
internal fun financeThemeOnPrimary(theme: AppThemePreset): Color =
    financeThemeOnColor(theme.primary)
internal fun financeThemeOnSecondary(theme: AppThemePreset): Color =
    financeThemeOnColor(theme.secondary)
internal fun financeThemeIncomeColor(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFF087F5B) else Color(0xFF00DDA5)
internal fun financeThemeExpenseColor(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFFD32F2F) else Color(0xFFFF3B30)

internal val appThemePresets = listOf(
    AppThemePreset("light", "روشن", "سفید با سبز زمردی و رنگ‌های ملایم", "☀️",
        Color(0xFFF5FBF7), Color(0xFFFFFFFF), Color(0xFF087F5B), Color(0xFFB7D2C4)),
    AppThemePreset("dark", "تیره", "مشکی با سبز زمردی و صورتی", "🌙",
        Color(0xFF020806), Color(0xFF0D1C15), Color(0xFF00E5A8), Color(0xFF315D4B))
)


internal fun financeThemePreset(themeId: String): AppThemePreset =
    appThemePresets.firstOrNull { it.id == themeId }
        ?: appThemePresets.first { it.id == "dark" }

private fun financeThemeShape(themeId: String, base: Int = 18): RoundedCornerShape =
    RoundedCornerShape(base.dp)

internal fun financeThemeTextPrimary(themeId: String): Color =
    financeThemeTextPrimary(financeThemePreset(themeId))
internal fun financeThemeTextSecondary(themeId: String): Color =
    financeThemeTextSecondary(financeThemePreset(themeId))
internal fun financeThemeOnPrimary(themeId: String): Color =
    financeThemeOnPrimary(financeThemePreset(themeId))
internal fun financeThemeOnSecondary(themeId: String): Color =
    financeThemeOnSecondary(financeThemePreset(themeId))
internal fun financeThemeIncomeColor(themeId: String): Color =
    financeThemeIncomeColor(financeThemePreset(themeId))
internal fun financeThemeExpenseColor(themeId: String): Color =
    financeThemeExpenseColor(financeThemePreset(themeId))

data class MoneyTransaction(
    val id: Long,
    val type: String,
    val amount: Long,
    val category: String,
    val note: String,
    val date: String
)


private fun collapseExpenseCategoryTotals(
    orderedTotals: List<Pair<String, Long>>,
    maxNamedCategories: Int = 4
): List<Pair<String, Long>> {
    val namedCategories = orderedTotals.filter { it.first != "سایر" }
    val existingOtherTotal = orderedTotals.filter { it.first == "سایر" }.sumOf { it.second }
    val visibleNamed = namedCategories.take(maxNamedCategories)
    val collapsedTotal = existingOtherTotal + namedCategories.drop(maxNamedCategories).sumOf { it.second }
    return visibleNamed + if (collapsedTotal > 0L) listOf("سایر" to collapsedTotal) else emptyList()
}

private fun categoryDisplayIcon(name: String, note: String = "", type: String = ""): ImageVector {
    val category = name.trim()
    val context = "$category $note"
    return when {
        context.contains("خوراک") || context.contains("غذا") || context.contains("رستوران") -> Icons.Default.Restaurant
        context.contains("خرید") || context.contains("فروشگاه") -> Icons.Default.ShoppingCart
        context.contains("مسکن") || context.contains("خانه") || context.contains("اجاره") -> Icons.Default.Home
        context.contains("قبض") || context.contains("برق") || context.contains("آب") || context.contains("گاز") -> Icons.Default.Bolt
        context.contains("حمل") || context.contains("خودرو") || context.contains("بنزین") || context.contains("نقل") -> Icons.Default.DirectionsCar
        context.contains("درمان") || context.contains("سلامت") || context.contains("دارو") -> Icons.Default.LocalHospital
        context.contains("آموزش") || context.contains("تحصیل") || context.contains("شهریه") -> Icons.Default.School
        context.contains("تفریح") || context.contains("سرگرمی") -> Icons.Default.Movie
        context.contains("سفر") -> Icons.Default.Flight
        context.contains("حیوان") || context.contains("دام") || context.contains("پت") -> Icons.Default.Pets
        context.contains("اینترنت") || context.contains("شارژ") -> Icons.Default.Wifi
        context.contains("حقوق") || context.contains("درآمد") || context.contains("دستمزد") -> Icons.Default.AccountBalanceWallet
        context.contains("پاداش") || context.contains("هدیه") -> Icons.Default.CardGiftcard
        context.contains("پوشاک") || context.contains("لباس") -> Icons.Default.Checkroom
        context.contains("ورزش") || context.contains("باشگاه") -> Icons.Default.FitnessCenter
        context.contains("بیمه") -> Icons.Default.Security
        context.contains("مالیات") -> Icons.Default.ReceiptLong
        context.contains("سود") || context.contains("سرمایه‌گذاری") -> Icons.Default.TrendingUp
        category.contains("سایر") -> Icons.Default.MoreHoriz
        type == "درآمد" -> Icons.Default.Work
        else -> Icons.Default.Category
    }
}
private fun categoryIconOptions(name: String): List<ImageVector> =
    if (name.contains("سایر")) listOf(
        Icons.Default.MoreHoriz, Icons.Default.Restaurant, Icons.Default.ShoppingCart,
        Icons.Default.DirectionsCar, Icons.Default.LocalHospital, Icons.Default.School,
        Icons.Default.Flight, Icons.Default.Pets, Icons.Default.Wifi, Icons.Default.Bolt
    ) else listOf(categoryDisplayIcon(name))

private fun transactionCategoryIcon(item: MoneyTransaction): ImageVector =
    categoryDisplayIcon(item.category, item.note, item.type)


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
    val saved: Long,
    val deadline: String = ""
)

data class SavingsPocket(val id: Long, val name: String, val balance: Long, val target: Long, val imageKey: String = "wallet")

data class SavingsHistoryPoint(
    val date: String,
    val label: String,
    val totalSaved: Long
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
    val isDefault: Boolean,
    val updatedAt: Long = 0L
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
private const val APP_NOTIFICATION_CHANNEL_ID = "app_notifications"

private fun showAppSystemNotification(
    context: Context,
    notificationId: Long,
    title: String,
    message: String,
    targetPage: String
) {
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
        android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            APP_NOTIFICATION_CHANNEL_ID,
            "اعلان‌های مدیریت مالی",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "هشدارها و رویدادهای برنامه مدیریت مالی"
        }
        manager.createNotificationChannel(channel)
    }

    val openIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("notification_target_page", targetPage)
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId.toInt(),
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, APP_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setSilent(title == "هشدار بودجه")
        .build()
    runCatching { manager.notify(notificationId.toInt(), notification) }
}

class FinanceDb(context: Context) :
    SQLiteOpenHelper(context, "finance.db", null, 24) {
    private val appContext = context.applicationContext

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
        createSavingsPocketsTable(db)
        createSavingsHistoryTable(db)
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

        db.execSQL("DELETE FROM budget_alerts WHERE percentage = 75")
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
if (oldVersion < 14) {
    createSmsBankRulesTable(db)
}
if (oldVersion < 15) {
    createSavingsHistoryTable(db)
}
if (oldVersion < 16) {
    var hasSavingsDeadline = false
    db.rawQuery("PRAGMA table_info(savings_goals)", null).use { cursor ->
        val nameIndex = cursor.getColumnIndexOrThrow("name")
        while (cursor.moveToNext()) {
            if (cursor.getString(nameIndex) == "deadline") hasSavingsDeadline = true
        }
    }
    if (!hasSavingsDeadline) {
        db.execSQL("ALTER TABLE savings_goals ADD COLUMN deadline TEXT NOT NULL DEFAULT ''")
    }
}
if (oldVersion < 17) {
    // بانک‌های پیش‌فرض حذف می‌شوند؛ قوانین ثبت‌شده توسط کاربر حفظ می‌شوند.
    db.execSQL("DELETE FROM sms_bank_rules WHERE is_default = 1")
}
if (oldVersion < 18) {
    var hasUpdatedAt = false
    db.rawQuery("PRAGMA table_info(sms_bank_rules)", null).use { cursor ->
        val nameIndex = cursor.getColumnIndexOrThrow("name")
        while (cursor.moveToNext()) {
            if (cursor.getString(nameIndex) == "updated_at") hasUpdatedAt = true
        }
    }
    if (!hasUpdatedAt) {
        db.execSQL("ALTER TABLE sms_bank_rules ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
    }
}
if (oldVersion < 19) {
    createSavingsPocketsTable(db)
}
if (oldVersion < 20) {
    // Ensure the per-pocket deposit history table exists for users upgrading from v19.
    createSavingsPocketsTable(db)
}
if (oldVersion < 21) {
    // Preserve existing pocket balances and deposit history during upgrades.
    createSavingsPocketsTable(db)
}
if (oldVersion < 22) {
    var hasImageKey = false
    db.rawQuery("PRAGMA table_info(savings_pockets)", null).use { cursor ->
        val nameIndex = cursor.getColumnIndexOrThrow("name")
        while (cursor.moveToNext()) if (cursor.getString(nameIndex) == "image_key") hasImageKey = true
    }
    if (!hasImageKey) db.execSQL("ALTER TABLE savings_pockets ADD COLUMN image_key TEXT NOT NULL DEFAULT 'wallet'")
}

if (oldVersion < 23) {
    createSavingsPocketsTable(db)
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
            is_default INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
    )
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

db.execSQL("DELETE FROM budget_alerts WHERE percentage = 75")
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
        writableDatabase.delete("budget_alerts", "percentage = ?", arrayOf("75"))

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
    if (
        percentage !in 1..100 ||
        alertType !in setOf("صدا", "لرزش", "بی‌صدا", "تماس‌مانند") ||
        durationSeconds !in 1..60
    ) return false

    val effectiveVibration = vibration && alertType != "بی‌صدا"
    val values = ContentValues().apply {
        put("percentage", percentage)
        put("enabled", 1)
        put("alert_type", alertType)
        put("sound_uri", soundUri)
        put("duration_seconds", durationSeconds)
        put("vibration", if (effectiveVibration) 1 else 0)
    }

    return writableDatabase.insert(
        "budget_alerts",
        null,
        values
    ) != -1L
}
    

    fun updateBudgetAlert(alert: BudgetAlert): Boolean {
        if (
            alert.id <= 0L ||
            alert.percentage !in 1..100 ||
            alert.alertType !in setOf("صدا", "لرزش", "بی‌صدا", "تماس‌مانند") ||
            alert.durationSeconds !in 1..60
        ) return false

        val effectiveVibration = alert.vibration && alert.alertType != "بی‌صدا"
        val values = ContentValues().apply {
            put("percentage", alert.percentage)
            put("enabled", if (alert.enabled) 1 else 0)
            put("alert_type", alert.alertType)
            put("sound_uri", alert.soundUri)
            put("duration_seconds", alert.durationSeconds)
            put("vibration", if (effectiveVibration) 1 else 0)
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
        note: String,
        date: String? = null
    ) {
        // اعتبارسنجی در لایه پایگاه‌داده؛ از ثبت مبلغ نامعتبر حتی از مسیرهای
        // پیامک، بازیابی یا فراخوانی‌های غیرمستقیم جلوگیری می‌کند.
        if (type !in listOf("درآمد", "هزینه") || amount <= 0L || category.isBlank()) return

        val db = writableDatabase
        db.beginTransaction()
        try {
            val transactionDate = date?.takeIf { it.isNotBlank() } ?: SimpleDateFormat(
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

            val insertedTransactionId = db.insertOrThrow("transactions", null, values)
            recordTransactionAudit(
                action = "ثبت",
                transactionType = type,
                newAmount = amount,
                newCategory = category,
                newNote = note,
                transactionDate = transactionDate
            )

            val amountText = NumberFormat.getInstance(Locale("fa", "IR")).format(amount)
            val transactionTitle = if (type == "درآمد") "درآمد جدید ثبت شد" else "هزینه جدید ثبت شد"
            val transactionMessage = "$amountText تومان در دسته «$category» ثبت شد."
            addNotification(
                title = transactionTitle,
                message = transactionMessage,
                targetPage = "جستجو و تاریخچه"
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun update(item: MoneyTransaction) {
        // نوع و تاریخ تراکنش پس از ثبت ثابت می‌مانند؛ فقط مقادیر معتبر ویرایش شوند.
        if (item.amount <= 0L || item.category.isBlank()) return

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
            saved INTEGER NOT NULL DEFAULT 0,
            deadline TEXT NOT NULL DEFAULT ''
        )
        """.trimIndent()
    )
}

fun createSavingsHistoryTable(db: SQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS savings_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            total_saved INTEGER NOT NULL,
            event_date TEXT NOT NULL
        )
        """.trimIndent()
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS idx_savings_history_date ON savings_history(event_date, id)")
}


private fun createSavingsPocketsTable(db: SQLiteDatabase) {
    db.execSQL("""
        CREATE TABLE IF NOT EXISTS savings_pockets (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            balance INTEGER NOT NULL DEFAULT 0,
            target INTEGER NOT NULL DEFAULT 0,
            image_key TEXT NOT NULL DEFAULT 'wallet'
        )
    """.trimIndent())
    db.execSQL("""
        CREATE TABLE IF NOT EXISTS savings_pocket_events (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            pocket_id INTEGER NOT NULL,
            amount INTEGER NOT NULL,
            event_date TEXT NOT NULL,
            FOREIGN KEY(pocket_id) REFERENCES savings_pockets(id) ON DELETE CASCADE
        )
    """.trimIndent())
    db.execSQL("CREATE INDEX IF NOT EXISTS idx_savings_pocket_events ON savings_pocket_events(pocket_id, id)")
}

fun getSavingsPockets(): List<SavingsPocket> {
    val result = mutableListOf<SavingsPocket>()
    readableDatabase.rawQuery("SELECT id, name, balance, target, image_key FROM savings_pockets ORDER BY id ASC", null).use { cursor ->
        while (cursor.moveToNext()) result.add(SavingsPocket(cursor.getLong(0), cursor.getString(1), cursor.getLong(2), cursor.getLong(3), cursor.getString(4)))
    }
    return result
}

fun updateSavingsPocketImage(id: Long, imageKey: String): Boolean =
    writableDatabase.update("savings_pockets", ContentValues().apply { put("image_key", imageKey) }, "id = ?", arrayOf(id.toString())) > 0

fun addSavingsPocket(name: String): Boolean {
    val clean = name.trim()
    if (clean.isBlank()) return false
    return writableDatabase.insert("savings_pockets", null, ContentValues().apply {
        put("name", clean); put("balance", 0L); put("target", 0L)
    }) != -1L
}

fun renameSavingsPocket(id: Long, name: String): Boolean {
    val clean = name.trim()
    if (clean.isBlank()) return false
    return writableDatabase.update("savings_pockets", ContentValues().apply { put("name", clean) }, "id = ?", arrayOf(id.toString())) > 0
}

fun depositToSavingsPocket(id: Long, amount: Long): Boolean {
    if (amount <= 0L) return false
    val db = writableDatabase
    db.beginTransaction()
    return try {
        db.execSQL("UPDATE savings_pockets SET balance = balance + ? WHERE id = ?", arrayOf(amount, id))
        db.insert("savings_pocket_events", null, ContentValues().apply {
            put("pocket_id", id)
            put("amount", amount)
            put("event_date", SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")).format(Date()))
        })
        db.setTransactionSuccessful()
        true
    } catch (_: Exception) {
        false
    } finally {
        db.endTransaction()
    }
}

fun getSavingsPocketEvents(pocketId: Long): List<Pair<String, Long>> {
    val result = mutableListOf<Pair<String, Long>>()
    readableDatabase.rawQuery(
        "SELECT event_date, amount FROM savings_pocket_events WHERE pocket_id = ? ORDER BY id DESC",
        arrayOf(pocketId.toString())
    ).use { cursor ->
        while (cursor.moveToNext()) result.add(cursor.getString(0) to cursor.getLong(1))
    }
    return result
}

fun updateSavingsPocketTarget(id: Long, amount: Long): Boolean {
    if (amount < 0L) return false
    return writableDatabase.update("savings_pockets", ContentValues().apply { put("target", amount) }, "id = ?", arrayOf(id.toString())) > 0
}

fun deleteSavingsPocket(id: Long): Boolean =
    writableDatabase.delete("savings_pockets", "id = ?", arrayOf(id.toString())) > 0

fun getSavingsGoals(): List<SavingsGoal> {
    val result = mutableListOf<SavingsGoal>()

    readableDatabase.rawQuery(
        "SELECT id, title, target, saved, deadline FROM savings_goals ORDER BY id DESC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(
                SavingsGoal(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getLong(2),
                    cursor.getLong(3),
                    cursor.getString(4)
                )
            )
        }
    }

    return result
}


private fun recordSavingsHistorySnapshot() {
    val totalSaved = readableDatabase.rawQuery(
        "SELECT COALESCE(SUM(saved), 0) FROM savings_goals",
        null
    ).use { cursor ->
        if (cursor.moveToFirst()) cursor.getLong(0) else 0L
    }
    val eventDate = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR")).format(Date())
    writableDatabase.insert(
        "savings_history",
        null,
        ContentValues().apply {
            put("total_saved", totalSaved)
            put("event_date", eventDate)
        }
    )
}

fun getSavingsHistoryLast5Months(): List<SavingsHistoryPoint> {
    val historyCount = readableDatabase.rawQuery("SELECT COUNT(*) FROM savings_history", null)
        .use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    if (historyCount == 0) recordSavingsHistorySnapshot()

    val parser = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val history = mutableListOf<Pair<Date, Long>>()
    readableDatabase.rawQuery(
        "SELECT event_date, total_saved FROM savings_history ORDER BY event_date ASC, id ASC",
        null
    ).use { cursor ->
        while (cursor.moveToNext()) {
            val parsed = runCatching { parser.parse(cursor.getString(0)) }.getOrNull()
            if (parsed != null) history.add(parsed to cursor.getLong(1))
        }
    }

    val persianLocale = android.icu.util.ULocale("fa_IR@calendar=persian")
    val monthFormatter = android.icu.text.SimpleDateFormat("MMMM", persianLocale)
    val today = Date()
    val result = mutableListOf<SavingsHistoryPoint>()
    for (offset in 4 downTo 0) {
        val monthStart = android.icu.util.Calendar.getInstance(persianLocale).apply {
            time = today
            add(android.icu.util.Calendar.MONTH, -offset)
            set(android.icu.util.Calendar.DAY_OF_MONTH, 1)
            set(android.icu.util.Calendar.HOUR_OF_DAY, 0)
            set(android.icu.util.Calendar.MINUTE, 0)
            set(android.icu.util.Calendar.SECOND, 0)
            set(android.icu.util.Calendar.MILLISECOND, 0)
        }
        val nextMonth = (monthStart.clone() as android.icu.util.Calendar).apply {
            add(android.icu.util.Calendar.MONTH, 1)
        }
        val endDate = Date(nextMonth.timeInMillis - 1L)
        val snapshot = history.lastOrNull { !it.first.after(endDate) }?.second ?: 0L
        result.add(
            SavingsHistoryPoint(
                date = parser.format(monthStart.time),
                label = monthFormatter.format(monthStart.time),
                totalSaved = snapshot
            )
        )
    }
    return result
}

fun getSavingsHistoryLast7Days(): List<SavingsHistoryPoint> {
    val historyCount = readableDatabase.rawQuery(
        "SELECT COUNT(*) FROM savings_history",
        null
    ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    if (historyCount == 0) recordSavingsHistorySnapshot()

    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val labelFormatter = SimpleDateFormat("EEE", Locale("fa", "IR"))
    val todayCalendar = Calendar.getInstance(Locale("fa", "IR"))
    val today = formatter.format(todayCalendar.time)
    val startCalendar = (todayCalendar.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, -6)
    }
    val startDate = formatter.format(startCalendar.time)
    val history = mutableListOf<Pair<String, Long>>()

    readableDatabase.rawQuery(
        "SELECT event_date, total_saved FROM savings_history WHERE event_date <= ? ORDER BY event_date ASC, id ASC",
        arrayOf(today)
    ).use { cursor ->
        while (cursor.moveToNext()) {
            history.add(cursor.getString(0) to cursor.getLong(1))
        }
    }

    var lastKnownTotal: Long? = history.lastOrNull { it.first < startDate }?.second
    val totalsByDay = history
        .filter { it.first >= startDate && it.first <= today }
        .groupBy { it.first }
        .mapValues { (_, entries) -> entries.last().second }
    val points = mutableListOf<SavingsHistoryPoint>()

    for (offset in 0..6) {
        val dayCalendar = (startCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offset)
        }
        val dateKey = formatter.format(dayCalendar.time)
        totalsByDay[dateKey]?.let { lastKnownTotal = it }
        lastKnownTotal?.let { total ->
            points.add(
                SavingsHistoryPoint(
                    date = dateKey,
                    label = labelFormatter.format(dayCalendar.time),
                    totalSaved = total
                )
            )
        }
    }
    return points
}


fun addSavingsGoal(title: String, target: Long, deadline: String = ""): Boolean {
    if (title.isBlank() || target <= 0) return false

    val values = ContentValues().apply {
        put("title", title.trim())
        put("target", target)
        put("saved", 0L)
        put("deadline", deadline)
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

fun updateSavingsDeadline(id: Long, deadline: String): Boolean {
    if (id <= 0L) return false
    return writableDatabase.update(
        "savings_goals",
        ContentValues().apply { put("deadline", deadline) },
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}

fun updateSavingsAmount(id: Long, amount: Long): Boolean {
    // موجودی پس‌انداز نباید با مقدار منفی جایگزین شود.
    if (id <= 0L || amount < 0L) return false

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

    val newAmount = amount
    val updated = writableDatabase.update(
        "savings_goals",
        ContentValues().apply { put("saved", newAmount) },
        "id = ?",
        arrayOf(id.toString())
    ) > 0

    if (updated && newAmount != oldSaved) {
        recordSavingsHistorySnapshot()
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
    val deleted = writableDatabase.delete(
        "savings_goals",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
    if (deleted) recordSavingsHistorySnapshot()
    return deleted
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
    val deleted = writableDatabase.delete(
        "pending_bank_sms",
        "id = ?",
        arrayOf(id.toString())
    ) > 0
    if (deleted) TransactionReminderScheduler.cancelForPendingSms(appContext, id)
    return deleted
}fun getSmsBankRules(): List<SmsBankRule> {
    val result = mutableListOf<SmsBankRule>()

    // اطمینان از وجود جدول قوانین بانک‌های ثبت‌شده توسط کاربر
    val database = writableDatabase
    createSmsBankRulesTable(database)

    database.rawQuery(
        """
        SELECT id, bank_name, sender_keyword, income_keywords,
               expense_keywords, amount_start, amount_end,
               unit, balance_keyword, enabled, is_default, updated_at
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
                    isDefault = cursor.getInt(10) == 1,
                    updatedAt = cursor.getLong(11)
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
        put("updated_at", System.currentTimeMillis())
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
        put("updated_at", System.currentTimeMillis())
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
    targetPage: String = "خانه",
    showSystemNotification: Boolean = false
): Long {
    if (title.isBlank() || message.isBlank()) return -1L

    val values = ContentValues().apply {
        put("title", title.trim())
        put("message", message.trim())
        put("target_page", targetPage)
        put("created_at", System.currentTimeMillis())
        put("is_read", 0)
    }

    val notificationId = writableDatabase.insert("app_notifications", null, values)
    if (notificationId > 0L && showSystemNotification) {
        showAppSystemNotification(appContext, notificationId, title.trim(), message.trim(), targetPage)
    }
    return notificationId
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

    override fun attachBaseContext(newBase: Context) {
        val code = newBase.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            .getString("app_language", "system") ?: "system"
        if (code == "system") {
            super.attachBaseContext(newBase)
        } else {
            val locale = java.util.Locale.forLanguageTag(code)
            val configuration = android.content.res.Configuration(newBase.resources.configuration)
            configuration.setLocale(locale)
            configuration.setLayoutDirection(locale)
            super.attachBaseContext(newBase.createConfigurationContext(configuration))
        }
    }

    private var pendingSmsId by mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        val splashStartTime = android.os.SystemClock.elapsedRealtime()

        splashScreen.setKeepOnScreenCondition {
            android.os.SystemClock.elapsedRealtime() - splashStartTime < 500
        }

        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        @Suppress("DEPRECATION")
        run {
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }

        pendingSmsId = intent.getLongExtra(
            "open_pending_sms_id",
            -1L
        )

        val db = FinanceDb(this)
        val notificationPolicyPrefs = getSharedPreferences("app_notification_policy", Context.MODE_PRIVATE)
        if (!notificationPolicyPrefs.getBoolean("budget_only_policy_v1", false)) {
            runCatching {
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
                db.getPendingSms().forEach { pendingSms ->
                    TransactionReminderScheduler.cancelForPendingSms(this, pendingSms.id)
                }
            }
            notificationPolicyPrefs.edit().putBoolean("budget_only_policy_v1", true).apply()
        }
        if (!notificationPolicyPrefs.getBoolean("restore_sms_reminders_v1", false)) {
            db.getPendingSms().forEach { pending ->
                val dateText = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR"))
                    .format(Date(pending.receivedAt))
                TransactionReminderScheduler.scheduleForPendingSms(
                    context = this,
                    smsId = pending.id,
                    bank = pending.bankName,
                    type = pending.type,
                    amount = pending.amount,
                    dateText = dateText
                )
            }
            notificationPolicyPrefs.edit().putBoolean("restore_sms_reminders_v1", true).apply()
        }

        setContent {
            val languagePrefs = remember { getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
            val appLanguage = languagePrefs.getString("app_language", "system") ?: "system"
            val resolvedLanguage = if (appLanguage == "system") {
                val systemLanguage = resources.configuration.locales[0]?.language
                    ?: java.util.Locale.getDefault().language
                if (systemLanguage == "fa") "fa" else "en"
            } else appLanguage
            CompositionLocalProvider(
                LocalAppLanguage provides resolvedLanguage,
                LocalLayoutDirection provides if (resolvedLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
            ) {
            FinanceApp(
                db = db,
                pendingSmsId = pendingSmsId
            )
            }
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
internal data class BudgetAlertPlayback(
    val playSound: Boolean,
    val loopSound: Boolean,
    val vibrate: Boolean
)

internal fun budgetAlertPlayback(
    alertType: String,
    vibration: Boolean
): BudgetAlertPlayback = BudgetAlertPlayback(
    playSound = alertType == "صدا" || alertType == "تماس‌مانند",
    loopSound = alertType == "تماس‌مانند",
    vibrate = vibration && alertType != "بی‌صدا"
)

private suspend fun playBudgetAlert(
    context: Context,
    alert: BudgetAlert
) {
    val duration = alert.durationSeconds.coerceIn(1, 60)
    val playback = budgetAlertPlayback(alert.alertType, alert.vibration)

    var ringtone: android.media.Ringtone? = null
    var vibrator: Vibrator? = null

    try {
        if (playback.playSound) {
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
                ringtone?.isLooping = playback.loopSound
            }

            ringtone?.play()
        }

        if (playback.vibrate) {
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
private fun enqueueBudgetAlertsForCurrentDay(
    context: Context,
    db: FinanceDb
) {
    val today = SimpleDateFormat(
        "yyyy/MM/dd",
        Locale("fa", "IR")
    ).format(Date())
    val dailyLimit = db.getDailyLimit()
    if (dailyLimit <= 0L) return

    val todayExpenses = db.all()
        .asSequence()
        .filter { it.type == "هزینه" && it.date.startsWith(today) }
        .sumOf { it.amount }
    val percentage = (
        todayExpenses.toDouble() / dailyLimit.toDouble() * 100
    ).toInt().coerceAtLeast(0)

    db.getBudgetAlertsForPercentage(percentage, today).forEach { alert ->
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

private const val BUDGET_ALERT_CHANNEL_ID = "budget_alerts"

private fun showBudgetSystemNotification(
    context: Context,
    alert: BudgetAlert
) {
    if (
        Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            BUDGET_ALERT_CHANNEL_ID,
            "هشدارهای بودجه",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "اعلان رسیدن مصرف هزینه به درصد هشدار تعیین‌شده"
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(channel)
    }

    val message = "مصرف هزینه روزانه به آستانه ${alert.percentage}٪ رسیده است."
    val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        alert.id.toInt(),
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, BUDGET_ALERT_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("هشدار بودجه")
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setSilent(true)
        .build()

    runCatching {
        notificationManager.notify(
            ("budget-alert-" + alert.id).hashCode(),
            notification
        )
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

FinanceDb(applicationContext).use { notificationDb ->
    notificationDb.addNotification(
        title = "هشدار بودجه",
        message = "مصرف هزینه روزانه به آستانه ${alert.percentage}٪ رسیده است.",
        targetPage = "بودجه‌بندی",
        showSystemNotification = false
    )
    notificationDb.markBudgetAlertTriggered(alertId, today)
}
showBudgetSystemNotification(applicationContext, alert)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
private fun money(value: Long, currency: String = "تومان"): String =
    NumberFormat.getInstance(Locale("fa", "IR")).format(value) + " " + currency

private fun persianAmountWords(value: Long): String {
    if (value == 0L) return "صفر"
    if (value < 0L) return "منفی " + persianAmountWords(kotlin.math.abs(value))
    val ones = listOf("", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه")
    val teens = listOf("ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده")
    val tens = listOf("", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
    val hundreds = listOf("", "یکصد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد")
    val scales = listOf("", "هزار", "میلیون", "میلیارد", "تریلیون", "کوادریلیون")
    fun underThousand(n: Int): String {
        if (n == 0) return ""
        val parts = mutableListOf<String>()
        val h = n / 100
        val r = n % 100
        if (h > 0) parts += hundreds[h]
        when {
            r in 10..19 -> parts += teens[r - 10]
            r >= 20 -> {
                parts += tens[r / 10]
                if (r % 10 > 0) parts += ones[r % 10]
            }
            r in 1..9 -> parts += ones[r]
        }
        return parts.joinToString(" و ")
    }
    var rest = value
    var index = 0
    val groups = mutableListOf<String>()
    while (rest > 0L && index < scales.size) {
        val group = (rest % 1000L).toInt()
        if (group > 0) {
            val words = underThousand(group)
            groups.add(if (scales[index].isBlank()) words else "$words ${scales[index]}")
        }
        rest /= 1000L
        index++
    }
    return groups.asReversed().joinToString(" و ")
}

@Composable
private fun AmountWordsHint(value: String, modifier: Modifier = Modifier) {
    val amount = value.toLongOrNull()
    if (amount != null && amount > 0L) {
        Text(
            persianAmountWords(amount) + " " + LocalCurrency.current,
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun displayMoney(value: Long): String {
    return money(value, LocalCurrency.current)
}
private fun formatFinancialDigits(value: String): String {
    val digits = toEnglishDigits(value).filter(Char::isDigit)
    return digits.reversed().chunked(3).joinToString(" ").reversed()
}

private class GroupedAmountVisualTransformation : androidx.compose.ui.text.input.VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.input.TransformedText {
        val digits = text.text
        val formatted = buildString {
            digits.forEachIndexed { index, digit ->
                append(digit)
                val remaining = digits.length - index - 1
                if (remaining > 0 && remaining % 3 == 0) append(' ')
            }
        }
        val originalToTransformed = IntArray(digits.length + 1)
        var transformedOffset = 0
        originalToTransformed[0] = 0
        digits.forEachIndexed { index, _ ->
            transformedOffset++
            val remaining = digits.length - index - 1
            if (remaining > 0 && remaining % 3 == 0) transformedOffset++
            originalToTransformed[index + 1] = transformedOffset
        }
        val offsetMapping = object : androidx.compose.ui.text.input.OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                originalToTransformed[offset.coerceIn(0, digits.length)]

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset.coerceIn(0, formatted.length)).count(Char::isDigit)
                    .coerceIn(0, digits.length)
        }
        return androidx.compose.ui.text.input.TransformedText(
            androidx.compose.ui.text.AnnotatedString(formatted),
            offsetMapping
        )
    }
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
        "coin" to ".CoinIcon"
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
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FinanceApp(
    db: FinanceDb,
    pendingSmsId: Long
) {
    
    var transactionFilter by remember { mutableStateOf("همه") }
var categoryFilter by remember { mutableStateOf("") }
var refresh by remember { mutableIntStateOf(0) }
val registeredSmsBankCount = remember(refresh) {
    runCatching { db.getSmsBankRules().count { !it.isDefault } }.getOrDefault(0)
}
val context = LocalContext.current
val focusManager = LocalFocusManager.current
val keyboardController = LocalSoftwareKeyboardController.current
val offlineAiAssistant = remember(context) { OfflineAiAssistant(context) }
DisposableEffect(offlineAiAssistant) {
    onDispose { offlineAiAssistant.close() }
}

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
var showLaunchWelcome by remember {
    mutableStateOf(!themePreferences.getBoolean("launch_welcome_seen", false))
}
LaunchedEffect(showLaunchWelcome) {
    if (showLaunchWelcome) {
        delay(1900)
        themePreferences.edit().putBoolean("launch_welcome_seen", true).apply()
        showLaunchWelcome = false
    }
}
val currency = themePreferences.getString("currency", "تومان") ?: "تومان"
    val dateFormat = themePreferences.getString("date_format", "شمسی") ?: "شمسی"

var selectedThemeId by remember {
    mutableStateOf(
        themePreferences.getString("theme_id", "system")
            ?.takeIf { it in setOf("light", "dark", "system") } ?: "system"
    )
}
val systemDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
val effectiveThemeId = when (selectedThemeId) {
    "light" -> "light"
    "dark" -> "dark"
    else -> if (systemDarkTheme) "dark" else "light"
}
val activeTheme = appThemePresets.first { it.id == effectiveThemeId }

if (showLaunchWelcome) {
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF064D37), Color(0xFF001B12), Color.Black),
                    radius = 1150f
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_support_mascot),
                    contentDescription = null,
                    modifier = Modifier.size(230.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
                Card(
                    Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD031B12)),
                    border = BorderStroke(1.5.dp, Color(0xFF00DDA5))
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("مدیریت مالی هوشمند", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        Text("❤️ کنترل بهتر، آینده روشن‌تر", color = Color(0xFF8FFFD4), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(50.dp),
                    color = Color(0xFF063D2B),
                    border = BorderStroke(1.dp, Color(0xFF00DDA5))
                ) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF00DDA5), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("همیشه همراه شما...", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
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
            shape = RoundedCornerShape(16.dp),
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
                Text("اجازه می‌دهم", color =LocalFinanceTextColor.current)
            }
        },
        dismissButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    showSmsPermissionDialog = false
                }
            ) {
                Text("فعلاً نه", color =LocalFinanceTextColor.current)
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

LaunchedEffect(page) {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
}

val hostWindow = (context as? ComponentActivity)?.window
SideEffect {
    hostWindow?.let { window ->
        // Draw the app edge-to-edge and keep both system bars transparent on every page.
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            // Keep the status bar fully transparent and independent of the app theme.
            // Fixed light status icons; this changes icon contrast only, never the bar background.
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = activeTheme.id == "light"
        }
        window.decorView.requestApplyInsets()
    }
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
    var smsDescription by remember(sms.id) { mutableStateOf("") }
    var showOtherCategoryDescription by remember(sms.id) { mutableStateOf(false) }

    fun saveSmsTransaction(category: String) {
        val description = smsDescription.trim()
        val transactionNote = "بانک: " + sms.bankName +
            if (description.isBlank()) "" else "\n$description"
        db.add(
            type = sms.type,
            amount = sms.amount,
            category = category,
            note = transactionNote,
            date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")).format(Date(sms.receivedAt))
        )
        if (sms.type == "هزینه") enqueueBudgetAlertsForCurrentDay(context, db)
        db.deletePendingSms(sms.id)
        refresh++
        pendingSmsToCategorize = null
    }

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
                Text(
                    "این تراکنش را در کدام دسته ثبت کنم؟",
                    fontWeight = FontWeight.Bold
                )

                if (categories.isEmpty()) {
                    Text("برای این نوع تراکنش دسته‌ای تعریف نشده؛ می‌توانی همین‌جا دسته جدید بسازی.")
                }

                categories.forEach { category ->
                    OutlinedButton(
                    shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = activeTheme.primary),
                        border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.42f)),
                        onClick = {
                            if (category.trim().equals("سایر", ignoreCase = true)) {
                                showOtherCategoryDescription = !showOtherCategoryDescription
                            } else {
                                saveSmsTransaction(category)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(category)
                    }
                }

                if (showOtherCategoryDescription) {
                    OutlinedTextField(
                        value = smsDescription,
                        onValueChange = { smsDescription = it },
                        label = { Text("توضیحات (اختیاری)") },
                        placeholder = { Text("توضیحات دلخواه را وارد کن...") },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = financeThemeTextPrimary(activeTheme),
                            unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                            focusedContainerColor = activeTheme.surface,
                            unfocusedContainerColor = activeTheme.surface,
                            focusedBorderColor = activeTheme.primary,
                            unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                            focusedLabelColor = financeThemeTextPrimary(activeTheme),
                            unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                            cursorColor = activeTheme.primary
                        )
                    )
                    Button(
                        onClick = { saveSmsTransaction("سایر") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeTheme.primary,
                            contentColor = financeThemeOnPrimary(activeTheme)
                        )
                    ) {
                        Text("ثبت تراکنش")
                    }
                }

                Divider()
                OutlinedTextField(
                    shape = RoundedCornerShape(16.dp),
                    value = customSmsCategory,
                    onValueChange = { customSmsCategory = it },
                    label = { Text("نام دسته جدید") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )
                Button(
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme)),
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
                                saveSmsTransaction(categoryName)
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
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    pendingSmsToCategorize = null
                }
            ) {
                Text("بعداً ثبت می‌کنم", color =LocalFinanceTextColor.current)
            }
        },
        dismissButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    db.deletePendingSms(sms.id)
                    refresh++
                    pendingSmsToCategorize = null
                    Toast.makeText(context, "پیامک نادیده گرفته شد", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("نادیده گرفتن", color =LocalFinanceTextColor.current)
            }
        },
        containerColor = activeTheme.surface,
        titleContentColor = financeThemeTextPrimary(activeTheme),
        textContentColor = financeThemeTextSecondary(activeTheme)
    )
}

var pendingPrivatePage by remember {
    mutableStateOf<String?>(null)
}
var privatePinInput by remember { mutableStateOf("") }
var privatePinError by remember { mutableStateOf("") }

val privateSectionLockKeys = mapOf(
    "ثبت درآمد" to "lock_income",
    "ثبت هزینه" to "lock_expense",
    "تراکنش‌ها" to "lock_transactions",
    "دسته‌بندی‌ها" to "lock_categories",
    "قرض و بدهی" to "lock_debts",
    "پس‌انداز" to "lock_savings",
    "مدیریت بانک‌ها" to "lock_banks",
    "تنظیم پیامک بانک‌ها" to "lock_bank_sms",
    "مرکز اعلان‌ها" to "lock_notifications",
    "بودجه‌بندی" to "lock_budget",
    "تنظیم هشدارها" to "lock_alerts",
    "گزارش‌ها و PDF" to "lock_reports",
    "ماشین‌حساب" to "lock_calculator",
    "جستجو و تاریخچه" to "lock_history",
    "پشتیبان‌گیری" to "lock_backup",
    "میانبرها" to "lock_shortcuts",
    "پشتیبانی هوشمند" to "lock_support",
    "تنظیمات" to "lock_settings"
)

val navigateTo: (String) -> Unit = { target ->
    val lockKey = privateSectionLockKeys[target]
    if (lockKey != null && themePreferences.getBoolean(lockKey, false)) {
        pendingPrivatePage = target
        privatePinInput = ""
        privatePinError = ""
    } else if (target == "خانه") {
        pageHistory = emptyList()
        page = "خانه"
    } else if (target != page) {
        pageHistory = pageHistory + page
        page = target
    }
}
val navigateBack: () -> Unit = {
    if (pageHistory.isNotEmpty()) {
        page = pageHistory.last()
        pageHistory = pageHistory.dropLast(1)
    } else {
        pageHistory = emptyList()
        page = "خانه"
    }
}
val backToSettings: () -> Unit = {
    if (pageHistory.lastOrNull() == "تنظیمات") pageHistory = pageHistory.dropLast(1)
    page = "تنظیمات"
}
val settingsChildBack: () -> Unit =
    if (pageHistory.lastOrNull() == "تنظیمات") backToSettings else navigateBack

BackHandler(enabled = page != "خانه" || pageHistory.isNotEmpty()) {
    navigateBack()
}
LaunchedEffect(Unit) {
    val startPage = themePreferences.getString(
        "start_page",
        "خانه"
    ) ?: "خانه"

    val startLockKey = privateSectionLockKeys[startPage]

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
var homeBalanceVisible by remember {
    mutableStateOf(themePreferences.getBoolean("home_balance_visible", true))
}
val textScalePreference = personalizationPrefs.getString("text_scale", "معمولی") ?: "معمولی"
val cardStylePreference = personalizationPrefs.getString("card_style", "متوسط") ?: "متوسط"
val appFontScale = when (textScalePreference) {
    "کوچک" -> 0.90f
    "بزرگ" -> 1.12f
    else -> 1f
}
val compactHome = homeLayoutPreference == "فشرده"
val homeCardPadding = when {
    compactHome || cardStylePreference == "جمع‌وجور" -> 10.dp
    cardStylePreference == "باز" -> 22.dp
    else -> 16.dp
}
val appSectionSpacing = when {
    compactHome -> 7.dp
    cardStylePreference == "جمع‌وجور" -> 8.dp
    cardStylePreference == "باز" -> 18.dp
    else -> 12.dp
}

val savedIconId = themePreferences.getString("icon_id", null)

var selectedIconId by remember {
    mutableStateOf(
        savedIconId?.takeIf { it in setOf("wallet", "coin") } ?: "wallet"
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

fun normalizeMonthKey(value: String): String {
    // ساعت ممکن است در بعضی تاریخ‌های قدیمی پیش از تاریخ قرار گرفته باشد؛
    // بنابراین سال/ماه را از خود الگوی تاریخ پیدا می‌کنیم، نه از شش رقم اول.
    val normalized = value.map { ch ->
        when (ch) {
            in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
            in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
            else -> ch
        }
    }.joinToString("")

    val dateMatch = Regex("""(\d{4})\D+(\d{1,2})""")
        .find(normalized)

    return if (dateMatch != null) {
        dateMatch.groupValues[1] + dateMatch.groupValues[2].padStart(2, '0')
    } else {
        normalized.filter { it in '0'..'9' }.take(6)
    }
}

// Compare normalized year/month keys so legacy dates with a time prefix,
 // Persian/Arabic digits, or different date separators are included.
val normalizedCurrentMonth = normalizeMonthKey(currentMonth)
val monthlyTransactions = transactions.filter { transaction ->
    normalizeMonthKey(transaction.date) == normalizedCurrentMonth
}

val monthlyIncome = monthlyTransactions
    .filter { it.type.trim() == "درآمد" }
    .sumOf { it.amount }

val monthlyExpenses = monthlyTransactions
    .filter { it.type.trim() == "هزینه" }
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
    budgetPercentage >= 85 -> Red
    else -> Green
}
    

val appColorScheme = if (activeTheme.id == "light") {
    lightColorScheme(
        primary = activeTheme.primary,
        onPrimary = financeThemeOnPrimary(activeTheme),
        secondary = activeTheme.secondary,
        onSecondary = financeThemeOnSecondary(activeTheme),
        tertiary = activeTheme.secondary,
        background = activeTheme.background,
        onBackground = financeThemeTextPrimary(activeTheme),
        surface = activeTheme.surface,
        onSurface = financeThemeTextPrimary(activeTheme),
        surfaceVariant = activeTheme.secondary.copy(alpha = 0.09f),
        onSurfaceVariant = financeThemeTextPrimary(activeTheme),
        outline = activeTheme.primary.copy(alpha = 0.48f),
        error = Red,
        onError = financeThemeOnColor(Red)
    )
} else {
    darkColorScheme(
        primary = activeTheme.primary,
        onPrimary = financeThemeOnPrimary(activeTheme),
        primaryContainer = activeTheme.primary.copy(alpha = 0.19f),
        onPrimaryContainer = financeThemeTextPrimary(activeTheme),
        secondary = activeTheme.secondary,
        onSecondary = financeThemeOnSecondary(activeTheme),
        secondaryContainer = activeTheme.secondary.copy(alpha = 0.19f),
        onSecondaryContainer = financeThemeTextPrimary(activeTheme),
        tertiary = activeTheme.secondary,
        onTertiary = financeThemeOnSecondary(activeTheme),
        background = activeTheme.background,
        onBackground = financeThemeTextPrimary(activeTheme),
        surface = activeTheme.surface,
        onSurface = financeThemeTextPrimary(activeTheme),
        surfaceVariant = activeTheme.secondary.copy(alpha = 0.12f),
        onSurfaceVariant = financeThemeTextPrimary(activeTheme),
        outline = activeTheme.primary.copy(alpha = 0.52f),
        error = Red,
        onError = financeThemeOnColor(Red)
    )
}

CompositionLocalProvider(
    LocalCurrency provides currency,
    LocalDateFormat provides dateFormat,
    LocalFinanceTextColor provides financeThemeTextPrimary(activeTheme),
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
        modifier = Modifier.autoBringIntoViewOnFocus(),
                    shape = RoundedCornerShape(16.dp),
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
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                if (privatePinError.isNotEmpty()) {
                    Text(
                        privatePinError,
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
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
                            if (targetPage == "خانه") {
                                pageHistory = emptyList()
                                page = "خانه"
                            } else if (targetPage != page) {
                                pageHistory = pageHistory + page
                                page = targetPage
                            }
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
                Text("ورود", color =LocalFinanceTextColor.current)
            }
        },
        dismissButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    pendingPrivatePage = null
                    privatePinInput = ""
                    privatePinError = ""
                }
            ) {
                Text("انصراف", color =LocalFinanceTextColor.current)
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
                                colors = listOf(
                                    activeTheme.primary.copy(alpha = 0.18f),
                                    activeTheme.surface,
                                    activeTheme.background
                                )
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                Modifier.size(48.dp).background(
                                    activeTheme.primary.copy(alpha = 0.18f),
                                    RoundedCornerShape(15.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, null, tint = activeTheme.primary, modifier = Modifier.size(27.dp))
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "مدیریت مالی",
                                    color = LocalFinanceTextColor.current,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "همه ابزارهای مالی شما",
                                    color = LocalFinanceTextColor.current.copy(alpha = 0.72f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                drawerGroups.forEach { (groupTitle, groupPages) ->
                    val isExpanded =
                        groupTitle != "خانه" && groupTitle in expandedDrawerGroups

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .background(
                                Brush.horizontalGradient(
                                    if (isExpanded) listOf(
                                        activeTheme.primary.copy(alpha = 0.28f),
                                        activeTheme.primary.copy(alpha = 0.10f),
                                        activeTheme.surface
                                    ) else listOf(
                                        activeTheme.primary.copy(alpha = 0.12f),
                                        activeTheme.surface,
                                        activeTheme.secondary.copy(alpha = 0.07f)
                                    )
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .then(
                                Modifier.border(
                                    1.dp,
                                    activeTheme.primary.copy(alpha = if (isExpanded) 0.62f else 0.24f),
                                    RoundedCornerShape(16.dp)
                                )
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
                                25.dp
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
                            color =LocalFinanceTextColor.current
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

                    Spacer(modifier = Modifier.height(3.dp))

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
                                            color =LocalFinanceTextColor.current,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (
                                            item == "مرکز اعلان‌ها" &&
                                            unreadNotificationCount > 0
                                        ) {
                                            Text(
                                                text = unreadNotificationCount.toString(),
                                                color =LocalFinanceTextColor.current,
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
                                    navigateTo(item)
                                    scope.launch {
                                        drawerState.close()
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
                                            21.dp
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
                                        start = 22.dp,
                                        end = 10.dp,
                                        top = 2.dp,
                                        bottom = 2.dp
                                    )
                                    .heightIn(min = 46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = activeTheme.primary.copy(alpha = 0.15f),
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
    
        val settingsStylePages = setOf(
            "تنظیمات", "تنظیم هشدارها", "قفل بخش‌های خصوصی", "پشتیبان‌گیری", "گزارش‌ها و PDF"
        )
        val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        val statusBarTopInset = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
        Scaffold(
            containerColor = activeTheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {},
            bottomBar = {}
        ) { padding ->
            

            val pageBackdrop = when (page) {
                "ماشین‌حساب" -> Brush.verticalGradient(listOf(Color(0xFF00291F), Color(0xFF063E2F), Color(0xFFEEF5F2)))
                "تنظیمات", "تنظیم هشدارها", "قفل بخش‌های خصوصی", "پشتیبان‌گیری", "گزارش‌ها و PDF" -> {
                    val settingsCanvas = if (activeTheme.id == "light") Color(0xFFF6F6F6) else Color.Black
                    Brush.verticalGradient(listOf(settingsCanvas, settingsCanvas))
                }
                "پس‌انداز" -> Brush.verticalGradient(listOf(activeTheme.background, activeTheme.surface, activeTheme.background))
                else -> if (activeTheme.id == "light") {
                    Brush.verticalGradient(listOf(Color(0xFFF0FAF4), Color(0xFFF8FCFA), Color.White))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF03130C), Color(0xFF000604), Color(0xFF010907)))
                }
            }
            // The background belongs to this full-screen container so it is also
            // drawn beneath the transparent status bar, not only below its inset.
            Box(Modifier.fillMaxSize().background(pageBackdrop)) {
            if (page == "پس‌انداز") {
                // Soft emerald light blooms continue behind the transparent system status bar.
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .size(340.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(activeTheme.primary.copy(alpha = if (activeTheme.id == "light") 0.10f else 0.20f), activeTheme.secondary.copy(alpha = 0.06f), Color.Transparent)
                            )
                        )
                )
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(270.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(activeTheme.primary.copy(alpha = if (activeTheme.id == "light") 0.08f else 0.16f), Color.Transparent)
                            )
                        )
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .size(width = 420.dp, height = 300.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(activeTheme.secondary.copy(alpha = if (activeTheme.id == "light") 0.07f else 0.17f), Color.Transparent)
                            )
                        )
                )
            }
            Column(Modifier
    .fillMaxSize()
    .imePadding()
    .padding(padding)
    .then(
        if (page == "ماشین‌حساب" || page == "پشتیبانی هوشمند" || page == "تنظیمات" || page == "تنظیم پیامک بانک‌ها" || page == "پس‌انداز") {
            Modifier
                .padding(top = (statusBarTopInset - 8.dp).coerceAtLeast(0.dp))
        } else {
            Modifier
                .verticalScroll(rememberScrollState())
                .imeNestedScroll()
                .padding(top = (statusBarTopInset - 8.dp).coerceAtLeast(0.dp))
        }
    )
    .then(if (page == "پس‌انداز") Modifier.navigationBarsPadding() else Modifier)
    .padding(bottom = if (keyboardVisible) 0.dp else if (page == "خانه" || page == "میانبرها") 116.dp else 24.dp)
    .padding(if (page == "ماشین‌حساب") 0.dp else if (page == "خانه") homeCardPadding else if (page in settingsStylePages || page == "پس‌انداز") 0.dp else if (compactHome) 10.dp else 16.dp)
    .then(if (page == "پس‌انداز") Modifier.padding(horizontal = 10.dp) else Modifier),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pagesNeedingHeader = setOf(
                    "میانبرها", "دسته‌بندی‌ها", "مرکز اعلان‌ها",
                    "ثبت درآمد", "ثبت هزینه"
                )
                if (page in pagesNeedingHeader) {
                    val header = when (page) {
                        "میانبرها" -> "میانبرها" to Icons.Default.GridView
                        "دسته‌بندی‌ها" -> "دسته‌بندی‌ها" to Icons.Default.Category
                        "مرکز اعلان‌ها" -> "مرکز اعلان‌ها" to Icons.Default.Notifications
                        "ثبت درآمد" -> "ثبت درآمد" to Icons.Default.TrendingUp
                        "ثبت هزینه" -> "ثبت هزینه" to Icons.Default.ShoppingCart
                        else -> "پشتیبان‌گیری" to Icons.Default.Backup
                    }
                    ReferencePageHeader(header.first, header.second, activeTheme, navigateBack)
                }
                if (page == "خانه") {
                    val homeIncomeColor = financeThemeIncomeColor(activeTheme)
                    val homeExpenseColor = financeThemeExpenseColor(activeTheme)
                    val homeNumber = NumberFormat.getInstance(Locale("fa", "IR"))
                    val isLightHome = activeTheme.id == "light"
                    val homePrimaryText = financeThemeTextPrimary(activeTheme)
                    val homeSecondaryText = financeThemeTextSecondary(activeTheme)
                    val recentHomeTransactions = transactions.take(4)
                    val homeSavingsPockets = db.getSavingsPockets()
                    val homeSavingsCount = homeSavingsPockets.size
                    val homeOpenDebts = db.getDebts().filter { it.amount > it.paid }
                    val homeDebtCount = homeOpenDebts.size
                    val transactionCandles = transactions
                        .sortedWith(compareBy<MoneyTransaction> { it.date }.thenBy { it.id })
                        .takeLast(24)
                    val defaultCandleThresholds = listOf(1_000_000L, 2_000_000L, 3_000_000L, 4_000_000L, 5_000_000L, 10_000_000L, 20_000_000L)
                    val defaultCandleHeights = listOf(8f, 13f, 18f, 23f, 28f, 38f, 48f)
                    val transactionCandleThresholds = (0 until 7).map { index ->
                        themePreferences.getLong("transaction_candle_threshold_${index + 1}", defaultCandleThresholds[index])
                    }
                    val transactionCandleHeights = (0 until 7).map { index ->
                        themePreferences.getFloat("transaction_candle_height_${index + 1}", defaultCandleHeights[index]).coerceIn(8f, 48f)
                    }
                    var selectedTransactionCandleId by remember { mutableStateOf<Long?>(null) }
                    val homeCard = if (isLightHome) Color(0xFFFFFFFF) else activeTheme.surface
                    val homeBorder = if (isLightHome) Color(0xFFE9EDF0) else activeTheme.secondary.copy(alpha = 0.20f)

                    Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 0.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.size(46.dp)) {
                            Icon(Icons.Default.Menu, contentDescription = "منوی کناری", tint = if (isLightHome) Color(0xFF087A54) else Color.White, modifier = Modifier.size(27.dp))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("مدیریت مالی", color = homePrimaryText, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text("همیشه یک قدم جلوتر", color = homeSecondaryText, fontSize = 9.sp)
                        }
                        Box {
                            IconButton(onClick = { navigateTo("مرکز اعلان‌ها") }, modifier = Modifier.size(46.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = "اعلان‌ها", tint = if (isLightHome) Color(0xFF087A54) else Color.White, modifier = Modifier.size(28.dp))
                            }
                            if (unreadNotificationCount > 0) {
                                Box(Modifier.align(Alignment.TopEnd).size(19.dp).clip(CircleShape).background(Color(0xFFFF4774)), contentAlignment = Alignment.Center) {
                                    Text(unreadNotificationCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (registeredSmsBankCount == 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { navigateTo("تنظیم پیامک بانک‌ها") },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLightHome) Color(0xFFEAFBF4) else Color(0xFF142F25)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isLightHome) Color(0xFFBFEAD6) else Color(0xFF28664D)
                            )
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = Color(0xFF159B70),
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(
                                    Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "هنوز بانکی ثبت نکرده‌ای",
                                        color = homePrimaryText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "برای ثبت بانک و فعال‌سازی تشخیص پیامک بانکی، اینجا بزن.",
                                        color = homeSecondaryText,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.End
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronLeft,
                                    contentDescription = "ثبت بانک",
                                    tint = Color(0xFF159B70),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp)
                            .shadow(if (isLightHome) 1.dp else 3.dp, RoundedCornerShape(26.dp)),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isLightHome) Color(0xFFE4F9F0) else Color(0xFF103A2B)),
                        border = BorderStroke(1.dp, if (isLightHome) Color(0xFFD5F2E5) else Color(0xFF1F7656))
                    ) {
                        Box(
                            Modifier.fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        if (isLightHome) listOf(Color(0xFFE7FBF3), Color(0xFFD9F8EC))
                                        else listOf(Color(0xFF0B3B2A), Color(0xFF0B2118))
                                    )
                                )
                                .padding(horizontal = 20.dp, vertical = 17.dp)
                        ) {
                            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                                val upperWave = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(0f, size.height * 0.64f)
                                    cubicTo(size.width * 0.22f, size.height * 0.53f, size.width * 0.39f, size.height * 0.86f, size.width * 0.62f, size.height * 0.61f)
                                    cubicTo(size.width * 0.78f, size.height * 0.42f, size.width * 0.91f, size.height * 0.48f, size.width, size.height * 0.36f)
                                    lineTo(size.width, 0f)
                                    lineTo(0f, 0f)
                                    close()
                                }
                                drawPath(upperWave, Color(0xFF00DDA5).copy(alpha = 0.08f))
                                val lowerWave = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(0f, size.height * 0.91f)
                                    cubicTo(size.width * 0.30f, size.height * 0.73f, size.width * 0.50f, size.height * 0.97f, size.width * 0.72f, size.height * 0.77f)
                                    cubicTo(size.width * 0.86f, size.height * 0.64f, size.width * 0.92f, size.height * 0.58f, size.width, size.height * 0.50f)
                                    lineTo(size.width, size.height)
                                    lineTo(0f, size.height)
                                    close()
                                }
                                drawPath(lowerWave, Color(0xFF00DDA5).copy(alpha = 0.07f))
                            }
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (homeBalanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (homeBalanceVisible) "پنهان‌کردن موجودی" else "نمایش موجودی",
                                        tint = Color(0xFF159B70),
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable {
                                                homeBalanceVisible = !homeBalanceVisible
                                                themePreferences.edit()
                                                    .putBoolean("home_balance_visible", homeBalanceVisible)
                                                    .apply()
                                            }
                                    )
                                    Text("موجودی کل", color = homePrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    if (homeBalanceVisible) homeNumber.format(income - expenses) else "••••••",
                                    color = homePrimaryText,
                                    fontSize = 29.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(currency, color = homePrimaryText, fontSize = 13.sp)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text("روند موجودی بر اساس تراکنش‌ها", color = homeSecondaryText, fontSize = 10.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF159B70), modifier = Modifier.size(16.dp))
                                }
                                val sparkItems = transactions.sortedWith(compareBy<MoneyTransaction> { it.date }.thenBy { it.id }).takeLast(10)
                                val sparkValues = mutableListOf((income - expenses).toDouble())
                                sparkItems.asReversed().forEach { sparkItem ->
                                    val delta = if (sparkItem.type == "درآمد") sparkItem.amount.toDouble() else -sparkItem.amount.toDouble()
                                    sparkValues.add(sparkValues.last() - delta)
                                }
                                val orderedSparkValues = sparkValues.reversed()
                                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(38.dp)) {
                                    if (orderedSparkValues.size > 1) {
                                        val minimum = orderedSparkValues.minOrNull() ?: 0.0
                                        val maximum = orderedSparkValues.maxOrNull() ?: 1.0
                                        val span = (maximum - minimum).coerceAtLeast(1.0)
                                        var previous: androidx.compose.ui.geometry.Offset? = null
                                        orderedSparkValues.forEachIndexed { index, value ->
                                            val point = androidx.compose.ui.geometry.Offset(
                                                size.width * index / (orderedSparkValues.size - 1).toFloat(),
                                                size.height - (((value - minimum) / span).toFloat() * (size.height - 4.dp.toPx())) - 2.dp.toPx()
                                            )
                                            previous?.let { drawLine(Color(0xFF00D6A0), it, point, 2.dp.toPx()) }
                                            drawCircle(Color(0xFF00D6A0), 2.dp.toPx(), point)
                                            previous = point
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(
                            Modifier.weight(1f).height(158.dp)
                                .clickable { transactionFilter = "هزینه"; navigateTo("جستجو و تاریخچه") },
                            shape = RoundedCornerShape(23.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isLightHome) Color(0xFFFFF3F4) else Color(0xFF321B1B)),
                            border = BorderStroke(1.dp, if (isLightHome) Color(0xFFF9E5E8) else Color(0xFF63302E))
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(11.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier.size(46.dp).clip(CircleShape)
                                            .background(if (isLightHome) Color(0xFFFFDDE2) else Color(0xFF542B34)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.ShoppingCart, null, tint = homeExpenseColor, modifier = Modifier.size(25.dp))
                                    }
                                    Text("هزینه‌های این ماه", color = homePrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(if (homeBalanceVisible) homeNumber.format(monthlyExpenses) else "••••••", color = homePrimaryText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                Text(currency, color = homeSecondaryText, fontSize = 12.sp)
                                Text("↓ هزینه‌ها", color = homeExpenseColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                                    val heights = listOf(7f, 10f, 13f, 17f, 22f)
                                    heights.forEachIndexed { index, value ->
                                        val x = size.width - (index + 1) * 13.dp.toPx()
                                        drawLine(homeExpenseColor.copy(alpha = 0.18f), androidx.compose.ui.geometry.Offset(x, size.height), androidx.compose.ui.geometry.Offset(x, size.height - value.dp.toPx()), 7.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                    }
                                }
                            }
                        }
                        Card(
                            Modifier.weight(1f).height(158.dp)
                                .clickable { transactionFilter = "درآمد"; navigateTo("جستجو و تاریخچه") },
                            shape = RoundedCornerShape(23.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isLightHome) Color(0xFFF0FCF8) else Color(0xFF142C24)),
                            border = BorderStroke(1.dp, if (isLightHome) Color(0xFFDFF5EC) else Color(0xFF28513F))
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(11.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier.size(46.dp).clip(CircleShape)
                                            .background(if (isLightHome) Color(0xFFD8F8EA) else Color(0xFF214A3B)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.AccountBalanceWallet, null, tint = homeIncomeColor, modifier = Modifier.size(25.dp))
                                    }
                                    Text("درآمد این ماه", color = homePrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(if (homeBalanceVisible) homeNumber.format(monthlyIncome) else "••••••", color = homePrimaryText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                Text(currency, color = homeSecondaryText, fontSize = 12.sp)
                                Text("↑ درآمدها", color = homeIncomeColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                                    val heights = listOf(7f, 10f, 13f, 17f, 22f)
                                    heights.forEachIndexed { index, value ->
                                        val x = size.width - (index + 1) * 13.dp.toPx()
                                        drawLine(homeIncomeColor.copy(alpha = 0.18f), androidx.compose.ui.geometry.Offset(x, size.height), androidx.compose.ui.geometry.Offset(x, size.height - value.dp.toPx()), 7.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                    }
                                }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(
                            Modifier.weight(1f).height(64.dp).clickable { navigateTo("ثبت هزینه") },
                            shape = RoundedCornerShape(19.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isLightHome) Color(0xFFFFEEEE) else Color(0xFF321D23)),
                            border = BorderStroke(1.dp, if (isLightHome) Color(0xFFF3CCCC) else Color(0xFF56303A))
                        ) {
                            Row(
                                Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ShoppingCart, null, tint = homeExpenseColor, modifier = Modifier.size(21.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("ثبت هزینه", color = homePrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        Card(
                            Modifier.weight(1f).height(64.dp).clickable { navigateTo("ثبت درآمد") },
                            shape = RoundedCornerShape(19.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isLightHome) Color(0xFFE8F9F1) else Color(0xFF173B2E)),
                            border = BorderStroke(1.dp, if (isLightHome) Color(0xFFD1F0E2) else Color(0xFF28513F))
                        ) {
                            Row(
                                Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.TrendingUp, null, tint = homeIncomeColor, modifier = Modifier.size(21.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("ثبت درآمد", color = homePrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    SummaryCards(
                        savingsCount = homeSavingsCount,
                        debtCount = homeDebtCount,
                        onSavingsClick = { navigateTo("پس‌انداز") },
                        onDebtClick = { navigateTo("قرض و بدهی") },
                    )

                    Card(Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = homeCard),
                        border = BorderStroke(1.dp, homeBorder)) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { categoryFilter = ""; transactionFilter = "همه"; navigateTo("جستجو و تاریخچه") },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("مشاهده همه ←", color = Color(0xFF159B70), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text("تراکنش‌های اخیر", color = homePrimaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = homeBorder)
                            if (transactionCandles.isNotEmpty()) {
                                Row(
                                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    transactionCandles.takeLast(14).forEach { candleItem ->
                                        val isIncomeCandle = candleItem.type == "درآمد"
                                        val candleColor = if (isIncomeCandle) homeIncomeColor else homeExpenseColor
                                        val isSelected = selectedTransactionCandleId == candleItem.id
                                        val heightIndex = transactionCandleThresholds.indexOfFirst { candleItem.amount <= it }
                                            .let { if (it < 0) transactionCandleHeights.lastIndex else it }
                                        val bodyHeight = transactionCandleHeights[heightIndex].dp
                                        androidx.compose.foundation.Canvas(
                                            Modifier.width(37.dp).height(68.dp).clickable {
                                                selectedTransactionCandleId = if (isSelected) null else candleItem.id
                                            }
                                        ) {
                                            val centerX = size.width / 2f
                                            val bodyPx = bodyHeight.toPx().coerceIn(8.dp.toPx(), 48.dp.toPx())
                                            val bodyTop = (size.height - bodyPx) / 2f
                                            val bodyBottom = bodyTop + bodyPx
                                            val wickTop = (bodyTop - 5.dp.toPx()).coerceAtLeast(2.dp.toPx())
                                            val wickBottom = (bodyBottom + 5.dp.toPx()).coerceAtMost(size.height - 2.dp.toPx())
                                            drawLine(
                                                color = candleColor,
                                                start = androidx.compose.ui.geometry.Offset(centerX, wickTop),
                                                end = androidx.compose.ui.geometry.Offset(centerX, wickBottom),
                                                strokeWidth = 2.5.dp.toPx(),
                                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                                            )
                                            drawRoundRect(
                                                color = candleColor,
                                                topLeft = androidx.compose.ui.geometry.Offset(centerX - 5.dp.toPx(), bodyTop),
                                                size = androidx.compose.ui.geometry.Size(10.dp.toPx(), bodyPx),
                                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                                            )
                                            if (isSelected) {
                                                drawCircle(
                                                    color = candleColor.copy(alpha = 0.22f),
                                                    radius = 14.dp.toPx(),
                                                    center = androidx.compose.ui.geometry.Offset(centerX, size.height / 2f)
                                                )
                                                drawRoundRect(
                                                    color = candleColor,
                                                    topLeft = androidx.compose.ui.geometry.Offset(centerX - 5.dp.toPx(), bodyTop),
                                                    size = androidx.compose.ui.geometry.Size(10.dp.toPx(), bodyPx),
                                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = homeBorder)
                            if (recentHomeTransactions.isEmpty()) {
                                Text("هنوز تراکنشی ثبت نشده است.", Modifier.fillMaxWidth().padding(vertical = 22.dp),
                                    color = homeSecondaryText, textAlign = TextAlign.Center, fontSize = 14.sp)
                            } else {
                                recentHomeTransactions.forEachIndexed { index, item ->
                                    val isIncome = item.type == "درآمد"
                                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable {
                                        transactionFilter = item.type
                                        navigateTo("جستجو و تاریخچه")
                                    }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        Box(Modifier.size(43.dp).clip(CircleShape).background(
                                            if (isIncome) Color(0xFFDDF8EC) else Color(0xFFFFE1E1)), contentAlignment = Alignment.Center) {
                                            Icon(transactionCategoryIcon(item), null,
                                                tint = if (isIncome) homeIncomeColor else homeExpenseColor, modifier = Modifier.size(22.dp))
                                        }
                                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(item.category.ifBlank { item.type }, color = homePrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                            Text(if (item.note.isBlank()) displayDate(item.date) else "${displayDate(item.date)} • ${item.note}",
                                                color = homeSecondaryText, fontSize = 11.sp, maxLines = 1)
                                        }
                                        Text(if (homeBalanceVisible) (if (isIncome) "+" else "−") + homeNumber.format(item.amount) + "  " + currency else "••••••",
                                            color = if (isIncome) homeIncomeColor else homeExpenseColor, fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
                                    }
                                    if (index != recentHomeTransactions.lastIndex) HorizontalDivider(color = homeBorder)
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 126.dp)
                            .shadow(2.dp, RoundedCornerShape(24.dp))
                            .clickable { navigateTo("پشتیبانی هوشمند") },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLightHome) Color(0xFFEAFBF4) else Color(0xFF142F25)
                        ),
                        border = BorderStroke(1.dp, if (isLightHome) Color(0xFFCDEFE0) else Color(0xFF28513F))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_support_mascot),
                                contentDescription = "آیکون پشتیبانی هوشمند",
                                modifier = Modifier.size(104.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text("پشتیبانی هوشمند", color = homePrimaryText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Text("دستیار آفلاین مدیریت مالی", color = homeSecondaryText, fontSize = 12.sp)
                                Text("سؤالت رو بپرس؛ راهنمایی‌ات می‌کنم.", color = Color(0xFF159B70), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFF159B70), modifier = Modifier.size(23.dp))
                        }
                    }


                } else if (page == "ثبت درآمد" || page == "ثبت هزینه") {
                    TransactionForm(
    page = page,
    categories = db.getCategories(
        if (page == "ثبت درآمد") "درآمد" else "هزینه"
    ),
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onSave = { amount, category, note, transactionDate ->
    val transactionType =
        if (page == "ثبت درآمد") "درآمد" else "هزینه"

    db.add(transactionType, amount, category, note, transactionDate)
refresh++
    if (transactionType == "هزینه") {
        enqueueBudgetAlertsForCurrentDay(context, db)
    }

        
    navigateTo("خانه")
})
                } else {
                    when (page) {
                        "میانبرها" -> {
                            QuickShortcutsScreen(activeTheme = activeTheme, onNavigate = navigateTo)
                        }
                        "گزارش‌ها و PDF" -> {
                            ReferenceChartsScreen(
                                transactions = transactions,
                                activeTheme = activeTheme,
                                onBack = settingsChildBack,
                                onExport = { pdfLauncher.launch("گزارش مالی $currentMonth.pdf") },
                                onCategorySelected = { category ->
                                    categoryFilter = category
                                    transactionFilter = "هزینه"
                                    navigateTo("جستجو و تاریخچه")
                                }
                            )
                        }
                        "پس‌انداز" -> {
                            SavingsPocketScreen(db, refresh, activeTheme, navigateBack)
                        }
                        "قرض و بدهی" -> {
                            ReferenceDebtScreen(db, refresh, activeTheme, navigateBack) { refresh++ }
                        }
                        "مدیریت بانک‌ها" -> {
                            ReferenceBankManagementScreen(db, refresh, activeTheme, navigateBack) { refresh++ }
                        }
                        "تنظیم پیامک بانک‌ها" -> {
                            SmsBankSettingsReferenceScreen(
                                db = db,
                                refresh = refresh,
                                activeTheme = activeTheme,
                                onBack = navigateBack,
                                onChanged = { refresh++ },
                                onOpenReceived = { navigateTo("پیامک‌های دریافتی") },
                                onOpenSupport = {
                                    context.getSharedPreferences("smart_support_chat", Context.MODE_PRIVATE)
                                        .edit().putBoolean("sms_support_entry", true).apply()
                                    navigateTo("پشتیبانی هوشمند")
                                }
                            )
                        }
                        "پیامک‌های دریافتی" -> {
                            ReceivedBankSmsReferenceScreen(db, refresh, activeTheme, navigateBack) { refresh++ }
                        }"ماشین‌حساب" -> {
    FinanceCalculator(
            activeTheme = activeTheme,
            cardStylePreference = cardStylePreference,
            onOpenSettings = { navigateTo("تنظیمات") },
            onBack = navigateBack
        )
                        }
                        "جستجو و تاریخچه" -> {
                            ReferenceTransactionScreen(
                                transactions = transactions,
                                activeTheme = activeTheme,
                                initialType = transactionFilter,
                                initialCategory = categoryFilter,
                                onBack = navigateBack,
                                onEdit = { item ->
                                    editing = item
                                    editAmount = item.amount.toString()
                                    editCategory = item.category
                                    val existingBankName = transactionBankName(item.note, context)
                                    editNote = transactionUserDescription(item.note, existingBankName)
                                    editError = ""
                                },
                                onDelete = { item ->
                                    if (confirmDelete) deleting = item else { db.delete(item); refresh++ }
                                },
                                onAddIncome = { navigateTo("ثبت درآمد") },
                                onAddExpense = { navigateTo("ثبت هزینه") }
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
            color =LocalFinanceTextColor.current
        )

        val unreadCount = appNotifications.count { !it.isRead }

        Text(
            "تعداد اعلان‌ها: ${appNotifications.size} | خوانده‌نشده: $unreadCount",
            color =LocalFinanceTextColor.current
        )

        OutlinedTextField(
                    shape = RoundedCornerShape(16.dp),
            value = notificationSearch,
            onValueChange = { notificationSearch = it },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            singleLine = true,
            label = { Text("جستجو در اعلان‌ها", color =LocalFinanceTextColor.current) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary) },
            colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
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
                    shape = RoundedCornerShape(14.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = activeTheme.primary),
                    border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.42f)),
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = activeTheme.primary),
                    border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.42f)),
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
            color =LocalFinanceTextColor.current,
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
                    elevation = 3.dp,
                    shape = financeThemeShape(
                        activeTheme,
                        when (cardStylePreference) {
                            "جمع‌وجور" -> 14
                            "باز" -> 24
                            else -> 19
                        }
                    ),
                    ambientColor = Color.Black.copy(alpha = if (activeTheme.id == "light") 0.07f else 0.24f)
                ),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(
                activeTheme,
                when (cardStylePreference) {
                    "جمع‌وجور" -> 14
                    "باز" -> 24
                    else -> 19
                }
            ),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.22f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(activeTheme.surface)
                    .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy((appSectionSpacing - 4.dp).coerceAtLeast(4.dp))
            ) {
                Text(
                    notification.title,
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                Text(
                    notification.message,
                    color =LocalFinanceTextColor.current
                )

                Text(
                    SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale("fa", "IR"))
                        .format(Date(notification.createdAt)),
                    color =LocalFinanceTextColor.current,
                    fontSize = 11.sp
                )

                Text(
                    if (notification.isRead) {
                        "خوانده‌شده"
                    } else {
                        "خوانده‌نشده"
                    },
                    color =LocalFinanceTextColor.current,
                    fontSize = 12.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
            shape = RoundedCornerShape(16.dp),
                        onClick = {
                            if (!notification.isRead) {
                                db.markNotificationAsRead(notification.id)
                                refresh++
                            }
                            val target = notification.targetPage.trim()
                            if (target.startsWith("پیامک:")) {
                                val smsId = target.substringAfter("پیامک:").toLongOrNull()
                                val pendingSms = smsId?.let { id ->
                                    db.getPendingSms().firstOrNull { it.id == id }
                                }
                                if (pendingSms != null) {
                                    pendingSmsToCategorize = pendingSms
                                } else {
                                    Toast.makeText(
                                        context,
                                        "این تراکنش دیگر در فهرست انتظار نیست.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navigateTo("پیامک‌های دریافتی")
                                }
                            } else {
                                val destination = when (target) {
                                    "مدیریت حساب‌ها" -> "مدیریت بانک‌ها"
                                    "خانه",
                                    "جستجو و تاریخچه",
                                    "میانبرها",
                                    "گزارش‌ها و PDF",
                                    "تنظیمات",
                                    "بودجه‌بندی",
                                    "قرض و بدهی",
                                    "پس‌انداز",
                                    "مدیریت بانک‌ها",
                                    "تنظیم پیامک بانک‌ها",
                                    "پیامک‌های دریافتی",
                                    "تنظیم هشدارها",
                                    "قفل بخش‌های خصوصی",
                                    "ثبت درآمد",
                                    "ثبت هزینه",
                                    "دسته‌بندی‌ها",
                                    "مرکز اعلان‌ها",
                                    "ماشین‌حساب",
                                    "پشتیبانی هوشمند",
                                    "پشتیبان‌گیری" -> target
                                    else -> "خانه"
                                }
                                navigateTo(destination)
                            }
                        }
                    ) {
                        Text(
                            "مشاهده بخش",
                            color =LocalFinanceTextColor.current
                        )
                    }

                    if (!notification.isRead) {
                        TextButton(
            shape = RoundedCornerShape(16.dp),
                            onClick = {
                                db.markNotificationAsRead(notification.id)
                                refresh++
                            }
                        ) {
                            Text(
                                "خواندم",
                                color =LocalFinanceTextColor.current
                            )
                        }
                    }

                    TextButton(
            shape = RoundedCornerShape(16.dp),
                        onClick = {
                            db.deleteNotification(notification.id)
                            refresh++
                        }
                    ) {
                        Text(
                            "حذف",
                            color =LocalFinanceTextColor.current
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
    ReferenceBudgetScreen(
        db = db,
        transactions = transactions,
        activeTheme = activeTheme,
        onBack = navigateBack,
        onAlerts = { navigateTo("تنظیم هشدارها") }
    )
}

"تنظیم هشدارها" -> {
    BudgetAlertsScreen(
    db = db,
    preferences = themePreferences,
    activeTheme = activeTheme,
    onBack = settingsChildBack
)
}
"قفل بخش‌های خصوصی" -> {
    PrivateSectionLockScreen(
    preferences = themePreferences,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onBack = settingsChildBack
)
}

"تنظیمات" -> {
    SettingsScreen(
    preferences = themePreferences,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    selectedThemeId = selectedThemeId,
    onThemeSelected = { mode ->
        selectedThemeId = mode
        themePreferences.edit().putString("theme_id", mode).apply()
    },
    selectedIconId = selectedIconId,
    onIconSelected = { iconId ->
        selectedIconId = iconId
        themePreferences.edit().putString("icon_id", iconId).apply()
        applyLauncherIcon(context, iconId)
    },
    onNavigate = navigateTo,
    onPersonalizationChanged = { refresh++ },
    onBack = navigateBack
)
}

"ارتباط با سازنده" -> {
    DeveloperContactScreen(activeTheme = activeTheme, onBack = navigateBack)
}
"پشتیبانی هوشمند" -> {
    SmartSupportScreen(
        activeTheme = activeTheme,
        offlineAssistant = offlineAiAssistant,
        onNavigate = navigateTo,
        onBack = navigateBack
    )
}
"پشتیبان‌گیری" -> {
    BackupScreen(
    message = backupMessage,
    activeTheme = activeTheme,
    cardStylePreference = cardStylePreference,
    onBack = settingsChildBack,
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

                // Keep the status bar fully clear: no translucent overlay over page content.
                if (page == "خانه" || page == "میانبرها") run {
                    val selectedMainPage = when (page) {
                        "بودجه‌بندی" -> "خانه"
                        "قرض و بدهی", "پس‌انداز", "مدیریت بانک‌ها" -> "میانبرها"
                        "تنظیم پیامک بانک‌ها", "پیامک‌های دریافتی" -> "خانه"
                        else -> page
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.22f to activeTheme.background.copy(alpha = 0.14f),
                                        0.48f to activeTheme.background.copy(alpha = 0.42f),
                                        0.76f to activeTheme.background.copy(alpha = 0.78f),
                                        1.0f to activeTheme.background.copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .navigationBarsPadding(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        NavigationBar(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(68.dp),
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets(0, 0, 0, 0)
                        ) {
                            val navItems = listOf(
                                Triple("خانه", Icons.Default.Home, "خانه"),
                                Triple("تراکنش‌ها", Icons.Default.ReceiptLong, "جستجو و تاریخچه"),
                                Triple("میانبرها", Icons.Default.GridView, "میانبرها"),
                                Triple("نمودارها", Icons.Default.PieChart, "گزارش‌ها و PDF"),
                                Triple("تنظیمات", Icons.Default.Settings, "تنظیمات")
                            )
                            navItems.forEach { item ->
                                NavigationBarItem(
                                    selected = selectedMainPage == item.third,
                                    onClick = { if (page != item.third) navigateTo(item.third) },
                                    icon = { Icon(item.second, contentDescription = item.first) },
                                    label = { Text(item.first, fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = activeTheme.primary,
                                        selectedTextColor = activeTheme.primary,
                                        indicatorColor = activeTheme.primary.copy(alpha = 0.24f),
                                        unselectedIconColor = financeThemeTextSecondary(activeTheme),
                                        unselectedTextColor = financeThemeTextSecondary(activeTheme)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            
editing?.let { item ->
    AlertDialog(
        onDismissRequest = { editing = null },
        title = {
            Text(
                "ویرایش تراکنش",
                color =LocalFinanceTextColor.current
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (item.type == "درآمد") "نوع: درآمد" else "نوع: هزینه",
                    color =LocalFinanceTextColor.current
                )

                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
        modifier = Modifier.autoBringIntoViewOnFocus(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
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
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )
                AmountWordsHint(editAmount)

                OutlinedTextField(
        modifier = Modifier.autoBringIntoViewOnFocus(),
                    shape = RoundedCornerShape(16.dp),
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
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                OutlinedTextField(
        modifier = Modifier.autoBringIntoViewOnFocus(),
                    shape = RoundedCornerShape(16.dp),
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
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )

                if (editError.isNotBlank()) {
                    Text(editError, color =LocalFinanceTextColor.current)
                }
            }
        },
        confirmButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    val amount = editAmount.toLongOrNull()
                    when {
                        amount == null || amount <= 0 ->
                            editError = "مبلغ معتبر وارد کن."

                        editCategory.isBlank() ->
                            editError = "دسته یا دلیل را وارد کن."

                        else -> {
                            val preservedBankName = transactionBankName(item.note, context)
                            val editedDescription = editNote.trim()
                            val updatedNote = if (preservedBankName.isNotBlank()) {
                                "بانک: $preservedBankName" +
                                    if (editedDescription.isBlank()) "" else "\n$editedDescription"
                            } else {
                                editedDescription
                            }
                            db.update(
                                item.copy(
                                    amount = amount,
                                    category = editCategory.trim(),
                                    note = updatedNote
                                )
                            )
                            if (item.type == "هزینه") {
                                enqueueBudgetAlertsForCurrentDay(context, db)
                            }
                            refresh++
                            editing = null
                        }
                    }
                }
            ) {
                Text("ذخیره تغییرات", color =LocalFinanceTextColor.current)
            }
        },
        dismissButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),onClick = { editing = null }) {
                Text("انصراف", color =LocalFinanceTextColor.current)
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
            Text("حذف تراکنش", color =LocalFinanceTextColor.current)
        },
        text = {
            Text(
                "از حذف این ${item.type} به مبلغ ${displayMoney(item.amount)} مطمئنی؟ این کار قابل بازگشت نیست.",
                color =LocalFinanceTextColor.current
            )
        },
        confirmButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),
                onClick = {
                    db.delete(item)
                    refresh++
                    deleting = null
                }
            ) {
                Text("بله، حذف شود", color =LocalFinanceTextColor.current)
            }
        },
        dismissButton = {
            TextButton(
            shape = RoundedCornerShape(16.dp),onClick = { deleting = null }) {
                Text("انصراف", color =LocalFinanceTextColor.current)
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

@Composable
private fun PersianDatePickerDialog(
    initialMillis: Long,
    activeTheme: AppThemePreset,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val locale = remember { android.icu.util.ULocale("fa_IR@calendar=persian") }
    var displayedMonthMillis by remember(initialMillis) { mutableLongStateOf(initialMillis) }
    var selectedMillis by remember(initialMillis) { mutableLongStateOf(initialMillis) }
    val dark = activeTheme.id != "light"
    val surface = if (dark) Color(0xFF101A16) else Color.White
    val textColor = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    val monthCalendar = android.icu.util.Calendar.getInstance(locale).apply {
        timeInMillis = displayedMonthMillis
        set(android.icu.util.Calendar.DAY_OF_MONTH, 1)
    }
    val monthTitle = android.icu.text.SimpleDateFormat("MMMM yyyy", locale).format(Date(displayedMonthMillis))
    val firstDayOffset = monthCalendar.get(android.icu.util.Calendar.DAY_OF_WEEK) % 7
    val daysInMonth = monthCalendar.getActualMaximum(android.icu.util.Calendar.DAY_OF_MONTH)
    val selectedCalendar = android.icu.util.Calendar.getInstance(locale).apply { timeInMillis = selectedMillis }
    val selectedYear = selectedCalendar.get(android.icu.util.Calendar.YEAR)
    val selectedMonth = selectedCalendar.get(android.icu.util.Calendar.MONTH)
    val selectedDay = selectedCalendar.get(android.icu.util.Calendar.DAY_OF_MONTH)
    val dayLabels = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val cells = (0 until 42).map { index ->
        val day = index - firstDayOffset + 1
        if (day in 1..daysInMonth) day else null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    android.icu.text.SimpleDateFormat("yyyy", locale).format(Date(selectedMillis)),
                    color = accent,
                    fontSize = 14.sp
                )
                Text(
                    android.icu.text.SimpleDateFormat("d MMMM", locale).format(Date(selectedMillis)),
                    color = textColor,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = {
                        val c = android.icu.util.Calendar.getInstance(locale).apply { timeInMillis = displayedMonthMillis; add(android.icu.util.Calendar.MONTH, -1) }
                        displayedMonthMillis = c.timeInMillis
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = accent) }
                    Text(monthTitle, color = textColor, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        val c = android.icu.util.Calendar.getInstance(locale).apply { timeInMillis = displayedMonthMillis; add(android.icu.util.Calendar.MONTH, 1) }
                        displayedMonthMillis = c.timeInMillis
                    }) { Icon(Icons.Filled.ArrowForward, null, tint = accent) }
                }
                Row(Modifier.fillMaxWidth()) {
                    dayLabels.forEach { label ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(label, color = muted, fontSize = 12.sp)
                        }
                    }
                }
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            Box(
                                Modifier.weight(1f).aspectRatio(1f)
                                    .then(if (day != null) Modifier.clip(CircleShape).background(
                                        if (selectedYear == monthCalendar.get(android.icu.util.Calendar.YEAR) &&
                                            selectedMonth == monthCalendar.get(android.icu.util.Calendar.MONTH) &&
                                            selectedDay == day) accent else Color.Transparent
                                    ).clickable {
                                        val c = android.icu.util.Calendar.getInstance(locale).apply {
                                            timeInMillis = displayedMonthMillis
                                            set(android.icu.util.Calendar.DAY_OF_MONTH, day)
                                            val oldTime = android.icu.util.Calendar.getInstance().apply { timeInMillis = selectedMillis }
                                            set(android.icu.util.Calendar.HOUR_OF_DAY, oldTime.get(android.icu.util.Calendar.HOUR_OF_DAY))
                                            set(android.icu.util.Calendar.MINUTE, oldTime.get(android.icu.util.Calendar.MINUTE))
                                            set(android.icu.util.Calendar.SECOND, oldTime.get(android.icu.util.Calendar.SECOND))
                                        }
                                        selectedMillis = c.timeInMillis
                                    } else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day != null) {
                                    val isSelected = selectedYear == monthCalendar.get(android.icu.util.Calendar.YEAR) &&
                                        selectedMonth == monthCalendar.get(android.icu.util.Calendar.MONTH) && selectedDay == day
                                    Text(
                                        NumberFormat.getInstance(Locale("fa", "IR")).format(day),
                                        color = if (isSelected) financeThemeOnPrimary(activeTheme) else textColor,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDateSelected(selectedMillis); onDismiss() }) {
                Text("تأیید", color = accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", color = accent) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun TransactionForm(
    page: String,
    categories: List<String>,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onSave: (Long, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE).getString("app_language", "system") ?: "system" }
    CompositionLocalProvider(LocalAppLanguage provides if (appLanguage == "system") java.util.Locale.getDefault().language else appLanguage) {

    val isIncome = page == "ثبت درآمد"
    val accent = if (isIncome) Color(0xFF00DDA5) else Color(0xFFFF4965)
    val dark = activeTheme.id != "light"
    val panel = if (dark) Color(0xFF07130F) else Color(0xFFF4FBF7)
    val field = if (dark) Color(0xFF14251F) else Color.White
    val primaryText = financeThemeTextPrimary(activeTheme)
    val secondaryText = financeThemeTextSecondary(activeTheme)
    val numberFormat = remember { NumberFormat.getInstance(Locale("fa", "IR")) }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val quickAmounts = if (isIncome) listOf(500_000L, 1_000_000L, 5_000_000L, 10_000_000L)
        else listOf(100_000L, 500_000L, 1_000_000L, 5_000_000L)
    val categoryIcon: (String) -> androidx.compose.ui.graphics.vector.ImageVector = { name ->
        categoryDisplayIcon(name, type = if (isIncome) "درآمد" else "هزینه")
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = primaryText, unfocusedTextColor = primaryText,
        focusedContainerColor = field, unfocusedContainerColor = field,
        focusedBorderColor = accent, unfocusedBorderColor = accent.copy(alpha = 0.30f),
        focusedLabelColor = accent, unfocusedLabelColor = secondaryText, cursorColor = accent
    )

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Card(
            Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = panel),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
        ) {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.verticalGradient(listOf(accent.copy(alpha = if (dark) 0.12f else 0.08f), panel, panel))
                ).padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                        Icon(if (isIncome) Icons.Default.TrendingUp else Icons.Default.ShoppingCart, null, tint = accent, modifier = Modifier.size(25.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (isIncome) "عالیه! درآمد جدید ثبت کن" else "مراقب هزینه‌هات باش", color = primaryText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(if (isIncome) "هر ثبت، یک قدم به هدف نزدیک‌ترت می‌کنه" else "مدیریت بهتر، آرامش بیشتر", color = secondaryText, fontSize = 11.sp)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (isIncome) "مبلغ درآمد (تومان)" else "مبلغ هزینه (تومان)", color = primaryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    value = amountText,
                        onValueChange = { amountText = toEnglishDigits(it).filter(Char::isDigit); error = "" },
                        placeholder = { Text("مبلغ را وارد کن", color = secondaryText) },
                        trailingIcon = { Icon(Icons.Default.Calculate, null, tint = accent) },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), shape = RoundedCornerShape(18.dp),
                        colors = fieldColors, singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, textDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                    )
                    AmountWordsHint(amountText)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    quickAmounts.forEach { value ->
                        val label = if (value >= 1_000_000L) numberFormat.format(value / 1_000_000L) + " میلیون" else numberFormat.format(value / 1_000L) + " هزار"
                        Surface(
                            Modifier.weight(1f).height(39.dp).clickable { amountText = value.toString(); error = "" },
                            shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(label, color = primaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                Text(if (isIncome) "دسته‌بندی درآمد" else "دسته‌بندی هزینه", color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                categories.chunked(4).forEach { rowCategories ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        rowCategories.forEach { item ->
                            val selected = category == item
                            Surface(
                                Modifier.weight(1f).height(69.dp).clickable { category = item; customCategory = ""; error = "" },
                                shape = RoundedCornerShape(15.dp),
                                color = if (selected) accent.copy(alpha = 0.20f) else field,
                                border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) accent else accent.copy(alpha = 0.24f))
                            ) {
                                Column(Modifier.fillMaxSize().padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(categoryIcon(item), null, tint = accent, modifier = Modifier.size(23.dp))
                                    Spacer(Modifier.height(3.dp))
                                    Text(item, color = primaryText, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                        repeat((4 - rowCategories.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (category == "سایر") {
                    OutlinedTextField(value = customCategory, onValueChange = { customCategory = it; error = "" },
                        label = { Text("نام دسته دلخواه") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        shape = RoundedCornerShape(15.dp), colors = fieldColors, singleLine = true)
                }
                Box(
                    Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = note, onValueChange = { note = it },
                        label = { Text(if (category == "سایر") "توضیحات (اجباری)" else "توضیحات (اختیاری)") },
                        leadingIcon = { Icon(Icons.Default.EditNote, null, tint = accent) },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        shape = RoundedCornerShape(15.dp),
                        colors = fieldColors, minLines = 2, maxLines = 3
                    )
                }
                val selectedDate = Date(selectedDateTime)
                val timeText = SimpleDateFormat("HH:mm", Locale("fa", "IR")).format(selectedDate)
                val dateLocale = if (LocalDateFormat.current == "شمسی") {
                    android.icu.util.ULocale("fa_IR@calendar=persian")
                } else {
                    android.icu.util.ULocale("fa_IR@calendar=gregorian")
                }
                val dateText = android.icu.text.SimpleDateFormat("yyyy/MM/dd", dateLocale).format(selectedDate)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(Modifier.weight(1f).clickable {
                        val cal = java.util.Calendar.getInstance().apply { timeInMillis = selectedDateTime }
                        android.app.TimePickerDialog(context, { _, h, m ->
                            cal.set(java.util.Calendar.HOUR_OF_DAY, h)
                            cal.set(java.util.Calendar.MINUTE, m)
                            selectedDateTime = cal.timeInMillis
                        }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), true).show()
                    }, shape = RoundedCornerShape(13.dp), color = field, border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, null, tint = accent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(6.dp)); Text(timeText, color = primaryText, fontSize = 11.sp)
                            Spacer(Modifier.weight(1f)); Icon(Icons.Default.Edit, null, tint = accent, modifier = Modifier.size(14.dp))
                        }
                    }
                    Surface(Modifier.weight(1f).clickable {
                        showDatePicker = true
                    }, shape = RoundedCornerShape(13.dp), color = field, border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, tint = accent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(6.dp)); Text(dateText, color = primaryText, fontSize = 11.sp)
                            Spacer(Modifier.weight(1f)); Icon(Icons.Default.Edit, null, tint = accent, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                if (showDatePicker && LocalDateFormat.current == "شمسی") {
                    PersianDatePickerDialog(
                        initialMillis = selectedDateTime,
                        activeTheme = activeTheme,
                        onDismiss = { showDatePicker = false },
                        onDateSelected = { selectedDateTime = it }
                    )
                } else if (showDatePicker) {
                    LaunchedEffect(showDatePicker) {
                        val cal = java.util.Calendar.getInstance().apply { timeInMillis = selectedDateTime }
                        android.app.DatePickerDialog(context, { _, y, m, d ->
                            cal.set(java.util.Calendar.YEAR, y)
                            cal.set(java.util.Calendar.MONTH, m)
                            cal.set(java.util.Calendar.DAY_OF_MONTH, d)
                            selectedDateTime = cal.timeInMillis
                            showDatePicker = false
                        }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).apply {
                            setOnCancelListener { showDatePicker = false }
                        }.show()
                    }
                }
                Text("برای تغییر ساعت یا تاریخ، روی کادر مربوطه بزن.", color = secondaryText, fontSize = 10.sp)
                if (error.isNotBlank()) {
                    Text(error, color = Color(0xFFFF647C), fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFF4965).copy(alpha = 0.10f)).padding(10.dp))
                }
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        val finalCategory = if (category == "سایر") customCategory.trim() else category
                        when {
                            amount == null || amount <= 0L -> error = "مبلغ معتبر وارد کن."
                            category.isBlank() -> error = "یک دسته‌بندی انتخاب کن."
                            finalCategory.isBlank() -> error = "نام دسته دلخواه را وارد کن."
                            category == "سایر" && note.isBlank() -> error = "برای دسته «سایر»، توضیحات را وارد کن."
                            else -> onSave(amount, finalCategory, note.trim(), SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")).format(Date(selectedDateTime)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF03130D)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp)
                ) {
                    Text(if (isIncome) "ثبت درآمد  ✓" else "ثبت هزینه  ✓", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
        Text("اطلاعات تراکنش به‌صورت محلی روی همین گوشی ذخیره می‌شود.", color = secondaryText, fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
    }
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
            color =LocalFinanceTextColor.current,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "ثبت، ویرایش و حذف تراکنش‌ها به‌صورت محلی روی گوشی نگهداری می‌شود.",
            color =LocalFinanceTextColor.current,
            fontSize = 12.sp
        )
        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("کل رویدادها", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(formatter.format(logs.size), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("نتایج فیلتر", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(formatter.format(visibleLogs.size), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
            }
        }
        OutlinedTextField(
                    shape = RoundedCornerShape(16.dp),
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            singleLine = true,
            label = { Text("جست‌وجو در دسته، توضیحات یا تاریخ", color =LocalFinanceTextColor.current) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary) },
            colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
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
                    shape = RoundedCornerShape(14.dp),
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
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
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
                                color =LocalFinanceTextColor.current,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                dateFormatter.format(Date(log.changedAt)),
                                color =LocalFinanceTextColor.current,
                                fontSize = 11.sp
                            )
                        }
                        if (log.action == "ویرایش") {
                            Text(
                                "${formatter.format(log.oldAmount ?: 0L)} ← ${formatter.format(log.newAmount ?: 0L)} تومان",
                                color =LocalFinanceTextColor.current
                            )
                            Text(
                                "دسته: ${log.oldCategory} ← ${log.newCategory}",
                                color =LocalFinanceTextColor.current,
                                fontSize = 12.sp
                            )
                            if (log.oldNote != log.newNote) {
                                Text(
                                    "توضیحات قبلی: ${log.oldNote.ifBlank { "بدون توضیح" }}",
                                    color =LocalFinanceTextColor.current,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "توضیحات جدید: ${log.newNote.ifBlank { "بدون توضیح" }}",
                                    color =LocalFinanceTextColor.current,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            val amount = log.newAmount ?: log.oldAmount ?: 0L
                            val category = log.newCategory.ifBlank { log.oldCategory }
                            Text(
                                "${formatter.format(amount)} تومان • دسته: $category",
                                color =LocalFinanceTextColor.current
                            )
                            val note = log.newNote.ifBlank { log.oldNote }
                            if (note.isNotBlank()) {
                                Text(note, color =LocalFinanceTextColor.current, fontSize = 12.sp)
                            }
                        }
                        Text(
                            "تاریخ تراکنش: ${log.transactionDate}",
                            color =LocalFinanceTextColor.current,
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
        focusedLabelColor = financeThemeTextPrimary(activeTheme),
        unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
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
                        containerColor = if (type == itemType) activeTheme.primary else activeTheme.primary.copy(alpha = 0.07f),
                        contentColor = if (type == itemType) financeThemeOnPrimary(activeTheme) else activeTheme.primary
                    ),
                    shape = financeThemeShape(activeTheme, 16),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("دسته‌های $itemType")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("خلاصه دسته‌های $type", color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                Text(
                    "${categories.size} دسته  •  $totalCategoryTransactions تراکنش",
                    color =LocalFinanceTextColor.current
                )
                Text(
                    "${NumberFormat.getInstance(Locale("fa", "IR")).format(totalCategoryAmount)} تومان گردش ثبت‌شده",
                    color =LocalFinanceTextColor.current,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (categoryUsage.values.any { it.second > 0L }) {
            val chartSegments = categoryUsage.entries
                .filter { it.value.second > 0L }
                .sortedByDescending { it.value.second }
                .take(6)
            val chartTotal = chartSegments.sumOf { it.value.second }.coerceAtLeast(1L)
            val chartColors = listOf(
                Color(0xFF20B982), Color(0xFFEF5350), Color(0xFF5687E8),
                Color(0xFFFFB74D), Color(0xFF8E65D6), Color(0xFF26A69A)
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                            var startAngle = -90f
                            chartSegments.forEachIndexed { index, entry ->
                                val sweep = 360f * entry.value.second.toFloat() / chartTotal.toFloat()
                                drawArc(
                                    color = chartColors[index % chartColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = size.minDimension * 0.19f
                                    )
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("کل هزینه‌ها", color = financeThemeTextSecondary(activeTheme), fontSize = 10.sp)
                            Text(NumberFormat.getInstance(Locale("fa", "IR")).format(chartTotal), color = financeThemeTextPrimary(activeTheme), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        chartSegments.forEachIndexed { index, entry ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(9.dp).clip(CircleShape).background(chartColors[index % chartColors.size]))
                                Text(entry.key, modifier = Modifier.weight(1f), color = financeThemeTextPrimary(activeTheme), fontSize = 11.sp, maxLines = 1)
                                Text("${(entry.value.second.toDouble() / chartTotal * 100).toInt()}٪", color = financeThemeTextSecondary(activeTheme), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it; message = "" },
            label = { Text("نام دسته جدید", color =LocalFinanceTextColor.current) },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            shape = financeThemeShape(activeTheme, 16),
            colors = fieldColors,
            singleLine = true
        )

        Button(
                    shape = RoundedCornerShape(14.dp),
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
            label = { Text("جست‌وجوی دسته‌ها", color =LocalFinanceTextColor.current) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = activeTheme.primary)
            },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            shape = financeThemeShape(activeTheme, 16),
            colors = fieldColors,
            singleLine = true
        )

        Text("مرتب‌سازی دسته‌ها", color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("الفبایی", "پراستفاده‌ترین", "بیشترین مبلغ").forEach { sort ->
                FilterChip(
                    selected = categorySort == sort,
                    onClick = { categorySort = sort },
                    label = { Text(sort) },
                    shape = RoundedCornerShape(14.dp),
colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
        }

        if (message.isNotBlank()) {
            Text(message, color =LocalFinanceTextColor.current)
        }

        Text(
            "فهرست دسته‌های $type (${visibleCategories.size})",
            color =LocalFinanceTextColor.current,
            fontWeight = FontWeight.Bold
        )

        if (visibleCategories.isEmpty()) {
            Text("دسته‌ای با این نام پیدا نشد.", color =LocalFinanceTextColor.current)
        }

        visibleCategories.forEach { name ->
            val usage = categoryUsage[name]?.first ?: 0
            val amount = categoryUsage[name]?.second ?: 0L
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 18),
                border = androidx.compose.foundation.BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.16f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (name == "سایر") {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                categoryIconOptions(name).take(5).forEach { sampleIcon ->
                                    Icon(sampleIcon, null, tint = activeTheme.primary, modifier = Modifier.size(17.dp))
                                }
                            }
                        } else {
                            Icon(categoryDisplayIcon(name, type = type), null, tint = activeTheme.primary, modifier = Modifier.size(24.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(name, color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                            Text(
                                "$usage تراکنش ثبت‌شده",
                                color =LocalFinanceTextColor.current,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                editingName = name
                                editText = name
                            },
                            modifier = Modifier.size(36.dp).background(activeTheme.primary.copy(alpha = 0.10f), CircleShape)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "ویرایش", tint = activeTheme.primary)
                        }
                        IconButton(
                            onClick = {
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
                            },
                            modifier = Modifier.size(36.dp).background(financeThemeExpenseColor(activeTheme).copy(alpha = 0.10f), CircleShape)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = financeThemeExpenseColor(activeTheme))
                        }
                    }
                    if (usage > 0) {
                        Text(
                            "${NumberFormat.getInstance(Locale("fa", "IR")).format(amount)} تومان گردش مالی",
                            color = financeThemeTextSecondary(activeTheme),
                            fontSize = 12.sp
                        )
                        val usageMaximum = categoryUsage.values.maxOfOrNull { it.first } ?: 0
                        val usageShare = if (usageMaximum > 0) {
                            usage.toFloat() / usageMaximum.toFloat()
                        } else 0f
                        LinearProgressIndicator(
                            progress = { usageShare.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = activeTheme.primary,
                            trackColor = financeThemeTextSecondary(activeTheme).copy(alpha = 0.14f)
                        )
                    } else {
                        Text(
                            "هنوز تراکنشی با این دسته ثبت نشده",
                            color = financeThemeTextSecondary(activeTheme),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    editingName?.let { oldName ->
        AlertDialog(
            onDismissRequest = { editingName = null },
            title = { Text("تغییر نام دسته", color =LocalFinanceTextColor.current) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
        modifier = Modifier.autoBringIntoViewOnFocus(),
                    shape = RoundedCornerShape(16.dp),
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("نام جدید", color =LocalFinanceTextColor.current) },
                        colors = fieldColors,
                        singleLine = true
                    )
                    Text(
                        "با تغییر نام، دسته تراکنش‌های قبلی هم به‌روزرسانی می‌شود.",
                        color =LocalFinanceTextColor.current,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
            shape = RoundedCornerShape(16.dp),onClick = {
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
                    Text("ذخیره", color =LocalFinanceTextColor.current)
                }
            },
            dismissButton = {
                TextButton(
            shape = RoundedCornerShape(16.dp),onClick = { editingName = null }) {
                    Text("انصراف", color =LocalFinanceTextColor.current)
                }
            },
            containerColor = activeTheme.surface
        )
    }
}

@Composable
private fun QuickShortcutsScreen(
    activeTheme: AppThemePreset,
    onNavigate: (String) -> Unit
) {
    val shortcuts = listOf(
        Triple("پس‌انداز", Icons.Default.Savings, "پس‌انداز"),
        Triple("بودجه‌بندی", Icons.Default.CalendarMonth, "بودجه‌بندی"),
        Triple("گزارش‌ها", Icons.Default.BarChart, "گزارش‌ها و PDF"),
        Triple("ماشین‌حساب", Icons.Default.Calculate, "ماشین‌حساب"),
        Triple("حساب‌ها", Icons.Default.AccountBalance, "مدیریت بانک‌ها"),
        Triple("دسته‌بندی‌ها", Icons.Default.GridView, "دسته‌بندی‌ها")
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("میانبرهای برنامه", color = financeThemeTextPrimary(activeTheme), fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("برای دسترسی سریع به بخش‌های پرکاربرد، یکی از میانبرها را انتخاب کن.", color = financeThemeTextSecondary(activeTheme), fontSize = 13.sp)
        shortcuts.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { item ->
                    Card(
                        modifier = Modifier.weight(1f).height(118.dp).clickable { onNavigate(item.third) },
                        shape = RoundedCornerShape(21.dp),
                        colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                        border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.18f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(item.second, contentDescription = null, tint = activeTheme.primary, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(item.first, color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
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
    var showAdvancedFilters by remember { mutableStateOf(false) }
    val searchDateFormatter = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val todayForSearch = searchDateFormatter.format(Date())
    val currentMonthForSearch = todayForSearch.substringBeforeLast("/")
    val weekStartCalendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.SATURDAY
        set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
    }
    val weekStartForSearch = searchDateFormatter.format(weekStartCalendar.time)
    val weekEndCalendar = (weekStartCalendar.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 6)
    }
    val weekEndForSearch = searchDateFormatter.format(weekEndCalendar.time)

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
        val itemDate = item.date.take(10)
        val matchesPeriod = when (selectedPeriod) {
            "امروز" -> item.date.startsWith(todayForSearch)
            "هفته جاری" -> itemDate >= weekStartForSearch && itemDate <= weekEndForSearch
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
        focusedLabelColor = financeThemeTextPrimary(activeTheme),
        unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
        cursorColor = activeTheme.primary
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(searchSpacing)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy((searchSpacing - 4.dp).coerceAtLeast(4.dp))
        ) {
            listOf("همه", "درآمد", "هزینه").forEach { type ->
                Button(
                    shape = RoundedCornerShape(14.dp),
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
                    shape = RoundedCornerShape(16.dp),
            value = searchText,
            onValueChange = { searchText = it },
            label = {
                Text(
                    "جست‌وجو در مبلغ، توضیحات و دسته",
                    color =LocalFinanceTextColor.current
                )
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = searchSpacing - 4.dp).autoBringIntoViewOnFocus(),
            singleLine = true,
            colors = fieldColors
        )

        val activeFilterCount = listOf(
            categoryText.isNotBlank(),
            dateText.isNotBlank(),
            minAmount.isNotBlank(),
            maxAmount.isNotBlank(),
            selectedPeriod != "همه زمان‌ها",
            selectedSort != "جدیدترین"
        ).count { it }

        Card(
            modifier = Modifier.fillMaxWidth().clickable {
                showAdvancedFilters = !showAdvancedFilters
            },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.22f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (showAdvancedFilters) "بستن فیلترهای بیشتر" else "فیلترهای بیشتر",
                    color = financeThemeTextPrimary(activeTheme),
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeFilterCount > 0) {
                        Text(
                            "$activeFilterCount فعال",
                            color = activeTheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        if (showAdvancedFilters) "−" else "+",
                        color = activeTheme.primary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showAdvancedFilters) {
            Column(verticalArrangement = Arrangement.spacedBy(searchSpacing)) {
                OutlinedTextField(
                    shape = RoundedCornerShape(16.dp),
                    value = categoryText,
                    onValueChange = { categoryText = it },
                    label = { Text("دسته‌بندی", color = LocalFinanceTextColor.current) },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    shape = RoundedCornerShape(16.dp),
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("تاریخ (مثلاً ۱۴۰۵/۰۸)", color = LocalFinanceTextColor.current) },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    singleLine = true,
                    colors = fieldColors
                )

                Text("بازه زمانی", color = LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("همه زمان‌ها", "امروز", "هفته جاری", "ماه جاری").forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period) },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeTheme.primary,
                                selectedLabelColor = financeThemeOnPrimary(activeTheme),
                                containerColor = activeTheme.surface,
                                labelColor = financeThemeTextSecondary(activeTheme)
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = minAmount,
                            onValueChange = { minAmount = toEnglishDigits(it).filter(Char::isDigit) },
                            label = { Text("حداقل مبلغ", color = LocalFinanceTextColor.current) },
                            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                            singleLine = true,
                            colors = fieldColors
                        )
                        AmountWordsHint(minAmount)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = maxAmount,
                            onValueChange = { maxAmount = toEnglishDigits(it).filter(Char::isDigit) },
                            label = { Text("حداکثر مبلغ", color = LocalFinanceTextColor.current) },
                            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                            singleLine = true,
                            colors = fieldColors
                        )
                        AmountWordsHint(maxAmount)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مرتب‌سازی", color = LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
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
                        Text("حذف همه فیلترها", color = LocalFinanceTextColor.current)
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
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeTheme.primary,
                                selectedLabelColor = financeThemeOnPrimary(activeTheme),
                                containerColor = activeTheme.surface,
                                labelColor = financeThemeTextSecondary(activeTheme)
                            )
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "خلاصه نتایج فیلترشده",
                    color =LocalFinanceTextColor.current,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("درآمد", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                        Text(
                            NumberFormat.getInstance(Locale("fa", "IR")).format(filteredIncome),
                            color =LocalFinanceTextColor.current,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("هزینه", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                        Text(
                            NumberFormat.getInstance(Locale("fa", "IR")).format(filteredExpenses),
                            color =LocalFinanceTextColor.current,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(color = financeThemeTextSecondary(activeTheme).copy(alpha = 0.25f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مانده", color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                    Text(
                        NumberFormat.getInstance(Locale("fa", "IR")).format(filteredBalance) + " تومان",
                        color =LocalFinanceTextColor.current,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (filteredCategoryTotals.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 18),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "پنج دسته پرتکرار در نتایج",
                        color =LocalFinanceTextColor.current,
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
                                Text("${index + 1}. ${entry.first}", color =LocalFinanceTextColor.current)
                                Text(
                                    NumberFormat.getInstance(Locale("fa", "IR")).format(entry.second) + " تومان",
                                    color =LocalFinanceTextColor.current,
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
            color =LocalFinanceTextColor.current,
            fontWeight = FontWeight.Bold
        )

        if (filtered.isEmpty()) {
            EmptyCard(
                message = "تراکنشی با این مشخصات پیدا نشد.",
                activeTheme = activeTheme
            )
        } else {
            val todayKey = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR")).format(Date())
            filtered.groupBy { it.date.take(10) }.forEach { (dayKey, dayItems) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${dayItems.size} تراکنش",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 11.sp
                    )
                    Text(
                        if (dayKey == todayKey) "امروز" else displayDate(dayKey),
                        color = financeThemeTextPrimary(activeTheme),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .background(activeTheme.surface)
                        .border(1.dp, activeTheme.secondary.copy(alpha = 0.17f), RoundedCornerShape(19.dp))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    dayItems.forEachIndexed { index, item ->
                        TransactionRow(
                            item = item,
                            activeTheme = activeTheme,
                            cardStylePreference = cardStylePreference,
                            onEdit = { onEdit(item) },
                            onDelete = { onDelete(item) }
                        )
                        if (index != dayItems.lastIndex) {
                            HorizontalDivider(color = activeTheme.secondary.copy(alpha = 0.14f))
                        }
                    }
                }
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
    cardPadding: Dp = 16.dp,
    onClick: () -> Unit = {}
) {
    val isIncome = title.contains("درآمد")
    val isLight = themeId == "light"
    val cardShape = financeThemeShape(themeId, 20)
    val cardBackground = if (isLight) Color(0xFFFFFFFF) else Color(0xFF141414)
    val iconBackground = color.copy(alpha = if (isLight) 0.10f else 0.16f)
    val textColor = financeThemeCardText(themeId)

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .shadow(
            elevation = if (isLight) 3.dp else 8.dp,
            shape = cardShape,
            ambientColor = color.copy(alpha = 0.12f),
            spotColor = color.copy(alpha = 0.22f)
        ),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = cardShape,
        border = BorderStroke(
            width = 1.dp,
            color = color.copy(alpha = if (isLight) 0.38f else 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBackground)
                .padding(cardPadding),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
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
                    modifier = Modifier.size(25.dp)
                )
            }

            Text(
                title,
                color =LocalFinanceTextColor.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                amount,
                color =LocalFinanceTextColor.current,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                LocalCurrency.current,
                color =LocalFinanceTextColor.current,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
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
    val accent = when {
        label.contains("درآمد") -> if (themeId == "light") Color(0xFF2E7D32) else Color(0xFF36D399)
        label.contains("هزینه") -> if (themeId == "light") Color(0xFFC62828) else Color(0xFFFF647C)
        else -> tint
    }
    val shape = RoundedCornerShape(18.dp)
    val isLight = themeId == "light"
    Card(
        modifier = modifier
            .shadow(3.dp, shape, ambientColor = accent.copy(alpha = 0.10f))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = activeQuickActionSurface(isLight)),
        shape = shape,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(accent.copy(alpha = if (isLight) 0.045f else 0.09f))
                .padding(
                    vertical = (cardPadding + 4.dp).coerceIn(12.dp, 26.dp),
                    horizontal = (cardPadding * 0.75f).coerceIn(8.dp, 18.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(accent.copy(alpha = 0.13f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(25.dp))
            }
            Text(label, color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

private fun activeQuickActionSurface(isLight: Boolean): Color =
    if (isLight) Color.White else Color(0xFF141414)

@Composable
private fun TransactionRow(
    item: MoneyTransaction,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showActions by remember { mutableStateOf(false) }
    val isIncome = item.type == "درآمد"
    val accent = if (isIncome) financeThemeIncomeColor(activeTheme) else financeThemeExpenseColor(activeTheme)
    val iconBackground = accent.copy(alpha = if (activeTheme.id == "light") 0.11f else 0.18f)
    val number = NumberFormat.getInstance(Locale("fa", "IR"))

    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { showActions = true }
            .padding(horizontal = 2.dp, vertical = if (cardStylePreference == "جمع‌وجور") 8.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            val categoryIcon = when {
                isIncome -> Icons.Default.ArrowDownward
                item.category.contains("خوراک") || item.category.contains("غذا") || item.category.contains("رستوران") -> Icons.Default.Restaurant
                item.category.contains("خرید") || item.category.contains("فروشگاه") -> Icons.Default.ShoppingCart
                item.category.contains("مسکن") || item.category.contains("خانه") || item.category.contains("قبوض") -> Icons.Default.Home
                item.category.contains("حمل") || item.category.contains("خودرو") || item.category.contains("بنزین") -> Icons.Default.DirectionsCar
                item.category.contains("درمان") || item.category.contains("سلامت") || item.category.contains("دارو") -> Icons.Default.LocalHospital
                item.category.contains("آموزش") || item.category.contains("تحصیل") -> Icons.Default.School
                item.category.contains("تفریح") || item.category.contains("سرگرمی") -> Icons.Default.Movie
                item.category.contains("سفر") -> Icons.Default.Flight
                item.category.contains("حیوان") || item.category.contains("دام") -> Icons.Default.Pets
                item.category.contains("سایر") && item.note.contains("غذا") -> Icons.Default.Restaurant
                item.category.contains("سایر") && item.note.contains("خرید") -> Icons.Default.ShoppingCart
                item.category.contains("سایر") && item.note.contains("رفت") -> Icons.Default.DirectionsCar
                item.category.contains("سایر") && item.note.contains("دارو") -> Icons.Default.LocalHospital
                else -> Icons.Default.MoreHoriz
            }
            Icon(categoryIcon, contentDescription = item.category.ifBlank { item.type }, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                item.category.ifBlank { item.type },
                color = financeThemeTextPrimary(activeTheme),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1
            )
            Text(
                if (item.note.isBlank()) displayDate(item.date) else "${displayDate(item.date)} • ${item.note}",
                color = financeThemeTextSecondary(activeTheme),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
        Text(
            (if (isIncome) "+" else "−") + number.format(item.amount) + " تومان",
            color = accent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
        )
        Box {
            IconButton(onClick = { showActions = true }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "عملیات تراکنش", tint = financeThemeTextSecondary(activeTheme))
            }
            DropdownMenu(expanded = showActions, onDismissRequest = { showActions = false }) {
                DropdownMenuItem(
                    text = { Text("ویرایش") },
                    onClick = { showActions = false; onEdit() },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text("حذف") },
                    onClick = { showActions = false; onDelete() },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
                )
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
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, financeThemeShape(activeTheme, 24)),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            shape = financeThemeShape(activeTheme, 24),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "سقف هزینه روزانه",
                    color =LocalFinanceTextColor.current,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = limitText,
                    onValueChange = {
                        limitText = toEnglishDigits(it).filter(Char::isDigit)
                        message = ""
                    },
                    label = {
                        Text(
                            "مبلغ به تومان",
                            color =LocalFinanceTextColor.current
                        )
                    },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = financeThemeTextPrimary(activeTheme),
                        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
                        focusedContainerColor = activeTheme.surface,
                        unfocusedContainerColor = activeTheme.surface,
                        focusedBorderColor = activeTheme.primary,
                        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
                        focusedLabelColor = financeThemeTextPrimary(activeTheme),
                        unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
                        cursorColor = activeTheme.primary
                    )
                )
                AmountWordsHint(limitText)

                Button(
                    shape = RoundedCornerShape(16.dp),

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
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, financeThemeShape(activeTheme, 24)),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            shape = financeThemeShape(activeTheme, 24),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "وضعیت هزینه‌های امروز",
                    color =LocalFinanceTextColor.current,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "مجموع هزینه امروز",
                    color =LocalFinanceTextColor.current
                )

                Text(
                    displayMoney(todayExpenses),
                    color =LocalFinanceTextColor.current,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تعداد تراکنش‌های هزینه امروز", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(todayExpenseCount.toString(), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مجموع هزینه این ماه", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(displayMoney(monthExpenses), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
                if (largestTodayExpense != null) {
                    Text(
                        "بیشترین هزینه امروز: ${largestTodayExpense.category} — ${displayMoney(largestTodayExpense.amount)}",
                        color =LocalFinanceTextColor.current,
                        fontSize = 12.sp
                    )
                }
                if (topTodayCategory != null) {
                    Text(
                        "پرهزینه‌ترین دسته امروز: ${topTodayCategory.key} — ${displayMoney(topTodayCategory.value.sumOf { it.amount })}",
                        color =LocalFinanceTextColor.current,
                        fontSize = 12.sp
                    )
                }

                Text(
                    "باقی‌مانده بودجه",
                    color =LocalFinanceTextColor.current
                )

                Text(
                    if (dailyLimit > 0) {
                        displayMoney(remaining)
                    } else {
                        "سقف بودجه تعیین نشده"
                    },
                    color =LocalFinanceTextColor.current,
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
                    color =LocalFinanceTextColor.current,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = if (overBudget) financeThemeExpenseColor(activeTheme) else financeThemeIncomeColor(activeTheme),
                            trackColor = financeThemeTextSecondary(activeTheme).copy(alpha = 0.14f),
                            strokeWidth = 10.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(progress * 100).toInt()}٪", color = financeThemeTextPrimary(activeTheme), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text("مصرف‌شده", color = financeThemeTextSecondary(activeTheme), fontSize = 10.sp)
                        }
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("بودجه روزانه", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                        Text(if (dailyLimit > 0) displayMoney(dailyLimit) else "تعیین نشده", color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                        Text("هزینه امروز: ${displayMoney(todayExpenses)}", color = financeThemeTextPrimary(activeTheme), fontSize = 12.sp)
                        val remainingLabel = if (dailyLimit > 0) displayMoney(remaining) else "—"
                        Text("باقی‌مانده: $remainingLabel", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = if (overBudget) financeThemeExpenseColor(activeTheme)
                    else financeThemeIncomeColor(activeTheme),
                    trackColor = financeThemeTextSecondary(activeTheme).copy(alpha = 0.16f)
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
                        color =LocalFinanceTextColor.current,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "هشدار: از سقف هزینه روزانه عبور کرده‌ای!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                financeThemeExpenseColor(activeTheme).copy(alpha = 0.10f),
                                financeThemeShape(activeTheme, 12)
                            )
                            .padding(12.dp),
                        color =LocalFinanceTextColor.current,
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
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    onBack: () -> Unit
) {
    var refresh by remember { mutableIntStateOf(0) }
    var percentageText by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf("صدا") }
    var durationText by remember { mutableStateOf("5") }
    var vibration by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var transactionAlertsEnabled by remember { mutableStateOf(preferences.getBoolean("transaction_alert_enabled", true)) }
    var transactionAlertCount by remember { mutableStateOf(preferences.getInt("transaction_alert_count", 1).toString()) }
    var transactionAlertInterval by remember { mutableStateOf(preferences.getInt("transaction_alert_interval_minutes", 15).toString()) }
    var transactionAlertMessage by remember { mutableStateOf("") }
    val dark = activeTheme.id != "light"
    val accent = Color(0xFF00DDA5)
    val panel = settingsCardSurface(activeTheme)
    val field = if (dark) Color(0xFF242424) else Color.White
    val primaryText = financeThemeTextPrimary(activeTheme)
    val secondaryText = financeThemeTextSecondary(activeTheme)
    val alerts = remember(refresh) { db.getBudgetAlerts() }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = primaryText, unfocusedTextColor = primaryText,
        focusedContainerColor = field, unfocusedContainerColor = field,
        focusedBorderColor = accent, unfocusedBorderColor = accent.copy(alpha = 0.28f),
        focusedLabelColor = accent, unfocusedLabelColor = secondaryText, cursorColor = accent
    )

    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        SettingsSubpageHeader("تنظیم هشدارها", activeTheme, onBack)
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = panel),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = transactionAlertsEnabled,
                        onCheckedChange = { transactionAlertsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text("هشدار ثبت تراکنش", color = primaryText, fontWeight = FontWeight.Bold)
                        Text("یادآوری پیامک بانکی تا زمان ثبت تراکنش", color = secondaryText, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.NotificationsActive, null, tint = accent, modifier = Modifier.size(25.dp))
                }
                OutlinedTextField(
                    value = transactionAlertCount,
                    onValueChange = { transactionAlertCount = toEnglishDigits(it).filter(Char::isDigit).take(3) },
                    label = { Text("تعداد یادآوری برای هر تراکنش ثبت‌نشده") },
                    supportingText = { Text("۱ تا ۱۰۰ یادآوری؛ اولین یادآوری پس از فاصله زمانی انتخاب‌شده ارسال می‌شود.") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), shape = RoundedCornerShape(14.dp),
                    singleLine = true, colors = fieldColors
                )
                OutlinedTextField(
                    value = transactionAlertInterval,
                    onValueChange = { transactionAlertInterval = toEnglishDigits(it).filter(Char::isDigit).take(5) },
                    label = { Text("فاصله بین یادآوری‌ها (دقیقه)") },
                    supportingText = { Text("از ۱ دقیقه تا ۷ روز؛ برای یک اعلان، فاصله اهمیتی ندارد.") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), shape = RoundedCornerShape(14.dp),
                    singleLine = true, colors = fieldColors
                )
                Button(
                    onClick = {
                        val count = transactionAlertCount.toIntOrNull()
                        val interval = transactionAlertInterval.toIntOrNull()
                        when {
                            count == null || count !in 1..100 -> transactionAlertMessage = "تعداد اعلان باید بین ۱ تا ۱۰۰ باشد."
                            interval == null || interval !in 1..10080 -> transactionAlertMessage = "فاصله باید بین ۱ تا ۱۰۰۸۰ دقیقه باشد."
                            else -> {
                                preferences.edit()
                                    .putBoolean("transaction_alert_enabled", transactionAlertsEnabled)
                                    .putInt("transaction_alert_count", count)
                                    .putInt("transaction_alert_interval_minutes", interval)
                                    .apply()
                                transactionAlertMessage = if (transactionAlertsEnabled) "تنظیم هشدار ثبت تراکنش ذخیره شد." else "هشدار ثبت تراکنش خاموش شد."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(47.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF03130D))
                ) { Text("ذخیره تنظیمات هشدار", fontWeight = FontWeight.Bold) }
                if (transactionAlertMessage.isNotBlank()) {
                    Text(transactionAlertMessage, color = accent, fontSize = 12.sp)
                }
            }
        }
        Card(
            Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = panel),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
        ) {
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.12f), panel, panel))).padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, null, tint = accent, modifier = Modifier.size(29.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("با هشدارها همیشه در جریان باش!", color = primaryText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("قبل از عبور از سقف هزینه باخبر شو", color = secondaryText, fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("هشدارهای بودجه", color = primaryText, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = alerts.any { it.enabled },
                        onCheckedChange = { enabled -> alerts.forEach { db.setBudgetAlertEnabled(it.id, enabled) }; refresh++ },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                    )
                }
                OutlinedTextField(
                    value = percentageText,
                    onValueChange = { percentageText = toEnglishDigits(it).filter(Char::isDigit); message = "" },
                    label = { Text("درصد هشدار مصرف بودجه (۱ تا ۱۰۰)") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), shape = RoundedCornerShape(15.dp),
                    singleLine = true, colors = fieldColors
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(50, 80, 100).forEach { percent ->
                        Surface(
                            Modifier.weight(1f).height(38.dp).clickable { percentageText = percent.toString(); message = "" },
                            shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$percent٪", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(containerColor = panel),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Tune, null, tint = accent, modifier = Modifier.size(25.dp))
                    Text("نوع اعلان", color = primaryText, fontWeight = FontWeight.Bold)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("صدا", "لرزش", "بی‌صدا", "تماس‌مانند").forEach { option ->
                        val selected = alertType == option
                        Surface(
                            Modifier.weight(1f).height(43.dp).clickable {
                                alertType = option
                                if (option == "بی‌صدا") vibration = false
                                if (option == "لرزش") vibration = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent.copy(alpha = 0.22f) else field,
                            border = BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = 0.20f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(option, color = primaryText, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = toEnglishDigits(it).filter(Char::isDigit) },
                    label = { Text("زمان هشدار صوتی (ثانیه)") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), shape = RoundedCornerShape(14.dp),
                    singleLine = true, colors = fieldColors
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = vibration, onCheckedChange = { vibration = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                    )
                    Text("فعال‌سازی لرزش گوشی", color = primaryText, fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        val percentage = percentageText.toIntOrNull()
                        val duration = durationText.toIntOrNull() ?: 5
                        when {
                            percentage == null || percentage !in 1..100 -> message = "درصد باید بین ۱ تا ۱۰۰ باشد."
                            duration !in 1..60 -> message = "زمان هشدار باید بین ۱ تا ۶۰ ثانیه باشد."
                            else -> {
                                val added = db.addBudgetAlert(
                                    percentage = percentage, alertType = alertType,
                                    durationSeconds = if (alertType == "بی‌صدا" || alertType == "لرزش") 1 else duration,
                                    vibration = vibration || alertType == "لرزش"
                                )
                                message = if (added) "هشدار با موفقیت ذخیره شد." else "ذخیره هشدار انجام نشد."
                                if (added) { percentageText = ""; refresh++ }
                            }
                        }
                    },
                    Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF03130D))
                ) {
                    Text("ذخیره تنظیمات  ✓", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                if (message.isNotBlank()) Text(message, color = if (message.contains("موفق")) accent else Color(0xFFFF647C), fontSize = 12.sp)
            }
        }

        Text("هشدارهای فعال", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        if (alerts.isEmpty()) {
            Text("هنوز هشداری ثبت نشده است.", color = secondaryText, modifier = Modifier.fillMaxWidth().padding(18.dp), textAlign = TextAlign.Center)
        }
        alerts.forEach { alert ->
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = field),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = alert.enabled, onCheckedChange = { db.setBudgetAlertEnabled(alert.id, it); refresh++ },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${alert.percentage}٪ مصرف بودجه", color = primaryText, fontWeight = FontWeight.Bold)
                            Text("${alert.alertType}  •  ${alert.durationSeconds} ثانیه  •  ${if (alert.vibration) "لرزش روشن" else "لرزش خاموش"}", color = secondaryText, fontSize = 11.sp)
                        }
                    }
                    TextButton(onClick = { db.deleteBudgetAlert(alert.id); refresh++ }, modifier = Modifier.align(Alignment.End)) {
                        Text("حذف هشدار", color = Color(0xFFFF647C))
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
    cardStylePreference: String = "متوسط",
    onBack: () -> Unit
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
        "ثبت درآمد" to "lock_income",
        "ثبت هزینه" to "lock_expense",
        "تراکنش‌ها" to "lock_transactions",
        "جستجو و تاریخچه" to "lock_history",
        "دسته‌بندی‌ها" to "lock_categories",
        "قرض و بدهی" to "lock_debts",
        "پس‌انداز" to "lock_savings",
        "مدیریت بانک‌ها" to "lock_banks",
        "تنظیم پیامک بانک‌ها" to "lock_bank_sms",
        "مرکز اعلان‌ها" to "lock_notifications",
        "بودجه‌بندی" to "lock_budget",
        "تنظیم هشدارها" to "lock_alerts",
        "گزارش‌ها و PDF" to "lock_reports",
        "ماشین‌حساب" to "lock_calculator",
        "پشتیبان‌گیری" to "lock_backup",
        "میانبرها" to "lock_shortcuts",
        "پشتیبانی هوشمند" to "lock_support",
        "تنظیمات" to "lock_settings"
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
    var showAddLockDialog by remember { mutableStateOf(false) }
    var selectedLockKeys by remember {
        mutableStateOf(
            preferences.getStringSet("private_lock_selected", emptySet())?.toSet()
                ?: sections.filter { (_, key) -> preferences.getBoolean(key, false) }.map { it.second }.toSet()
        )
    }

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
    focusedLabelColor = financeThemeTextPrimary(activeTheme),
    unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
    cursorColor = activeTheme.primary,
    focusedTextColor = financeThemeTextPrimary(activeTheme),
    unfocusedTextColor = financeThemeTextPrimary(activeTheme),
    focusedContainerColor = settingsCardSurface(activeTheme),
    unfocusedContainerColor = settingsCardSurface(activeTheme)
)

    Column(
        modifier = Modifier
            .fillMaxWidth()
             .padding(horizontal = lockPadding),
        verticalArrangement = Arrangement.spacedBy(lockSpacing)
    ) {
        SettingsSubpageHeader("قفل بخش‌های خصوصی", activeTheme, onBack)

        Text(
            if (pinConfigured)
                "رمز چهاررقمی شما تنظیم شده است."
            else
                "برای فعال‌کردن قفل، ابتدا یک رمز چهاررقمی بسازید.",
            color =LocalFinanceTextColor.current
        )

        if (pinConfigured) {
            OutlinedTextField(
                    shape = RoundedCornerShape(18.dp),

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
                modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                colors = fieldColors
            )
        }

        OutlinedTextField(
                    shape = RoundedCornerShape(18.dp),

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
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            colors = fieldColors
        )

        OutlinedTextField(
                    shape = RoundedCornerShape(18.dp),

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
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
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
                color =LocalFinanceTextColor.current
            )
        }

        HorizontalDivider(
            color = financeThemeTextSecondary(activeTheme)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("بخش‌های قفل‌شده", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = LocalFinanceTextColor.current)
            Button(
                onClick = { showAddLockDialog = true },
                enabled = pinConfigured,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("افزودن")
            }
        }

        if (selectedLockKeys.isEmpty()) {
            Text("هنوز بخشی برای قفل‌کردن اضافه نشده است. گزینه افزودن را بزن.", color = LocalFinanceTextColor.current)
        }

        sections.filter { it.second in selectedLockKeys }.forEach { (name, key) ->
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 18)),
                colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme)),
                shape = financeThemeShape(activeTheme, 18),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(lockPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(name, color = LocalFinanceTextColor.current, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = lockStates[key] == true,
                            enabled = pinConfigured,
                            onCheckedChange = { enabled ->
                                preferences.edit().putBoolean(key, enabled).apply()
                                lockStates = lockStates.toMutableMap().apply { put(key, enabled) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = financeThemeOnPrimary(activeTheme),
                                checkedTrackColor = activeTheme.primary,
                                uncheckedThumbColor = activeTheme.secondary,
                                uncheckedTrackColor = activeTheme.secondary.copy(alpha = 0.22f)
                            )
                        )
                        IconButton(onClick = {
                            selectedLockKeys = selectedLockKeys - key
                            preferences.edit().putStringSet("private_lock_selected", selectedLockKeys).apply()
                            preferences.edit().putBoolean(key, false).apply()
                            lockStates = lockStates.toMutableMap().apply { put(key, false) }
                        }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف مورد قفل", tint = activeTheme.secondary)
                        }
                    }
                }
            }
        }

        if (showAddLockDialog) {
            val availableSections = sections.filter { it.second !in selectedLockKeys }
            AlertDialog(
                onDismissRequest = { showAddLockDialog = false },
                title = { Text("افزودن بخش برای قفل") },
                text = {
                    Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                        if (availableSections.isEmpty()) {
                            Text("همه بخش‌های قابل قفل اضافه شده‌اند.")
                        } else {
                            availableSections.forEach { (name, key) ->
                                TextButton(
                                    onClick = {
                                        selectedLockKeys = selectedLockKeys + key
                                        preferences.edit().putStringSet("private_lock_selected", selectedLockKeys).apply()
                                        showAddLockDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(name, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                    Icon(Icons.Default.Add, contentDescription = null)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAddLockDialog = false }) { Text("بستن") }
                },
                containerColor = activeTheme.surface
            )
        }

        if (!pinConfigured) {
            Text(
                "ابتدا رمز چهاررقمی بساز تا کلیدهای قفل فعال شوند.",
                color =LocalFinanceTextColor.current
            )
        }
    }
}


@Composable
private fun EmptyCard(
    message: String,
    activeTheme: AppThemePreset
) {
    val isLight = activeTheme.id == "light"
    val accent = activeTheme.primary
    val shape = RoundedCornerShape(20.dp)
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, shape, ambientColor = accent.copy(alpha = 0.10f)).padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
        shape = shape,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(accent.copy(alpha = if (isLight) 0.035f else 0.07f))
                .padding(vertical = 28.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(60.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Inbox, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            }
            Text(
                message,
                color =LocalFinanceTextColor.current,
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
    cardStylePreference: String = "متوسط",
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit,
    selectedIconId: String,
    onIconSelected: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onPersonalizationChanged: () -> Unit
) {
    val settingsContext = LocalContext.current
    var selectedSettingsPage by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    BackHandler(enabled = selectedSettingsPage != null) { selectedSettingsPage = null }
    var currency by remember { mutableStateOf(preferences.getString("currency", "تومان") ?: "تومان") }
    var startPage by remember { mutableStateOf(preferences.getString("start_page", "خانه") ?: "خانه") }
    var confirmDelete by remember { mutableStateOf(preferences.getBoolean("confirm_delete", true)) }
    var dateFormat by remember { mutableStateOf(preferences.getString("date_format", "شمسی") ?: "شمسی") }
    val mainText = financeThemeTextPrimary(activeTheme)
    val subText = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    val surface = settingsCardSurface(activeTheme)
    val rowSurface = settingsCardSurface(activeTheme)
    val searchSurface = settingsSearchSurface(activeTheme)
    val shape = RoundedCornerShape(22.dp)

    val defaultThresholds = listOf(1_000_000L, 2_000_000L, 3_000_000L, 4_000_000L, 5_000_000L, 10_000_000L, 20_000_000L)
    val defaultHeights = listOf(8f, 13f, 18f, 23f, 28f, 38f, 48f)
    var thresholdTexts by remember {
        mutableStateOf((0 until 7).map { i ->
            preferences.getLong("transaction_candle_threshold_${i + 1}", defaultThresholds[i]).toString()
        })
    }
    var candleHeights by remember {
        mutableStateOf((0 until 7).map { i ->
            preferences.getFloat("transaction_candle_height_${i + 1}", defaultHeights[i]).coerceIn(8f, 48f)
        })
    }

    when (selectedSettingsPage) {
        "ظاهر برنامه" -> AppearanceSettingsSubpage(
            selectedThemeId, onThemeSelected, selectedIconId, onIconSelected,
            activeTheme, onPersonalizationChanged = onPersonalizationChanged,
            onBack = { selectedSettingsPage = null }
        )
        "تنظیمات عمومی" -> GeneralSettingsSubpage(
            preferences, activeTheme, currency, { currency = it }, startPage, { startPage = it },
            confirmDelete, { confirmDelete = it }, dateFormat, { dateFormat = it },
            preferences.getString("app_language", "system") ?: "system",
            { selectedLanguage ->
                preferences.edit().putString("app_language", selectedLanguage).apply()
                (settingsContext as? android.app.Activity)?.recreate()
            },
            onContact = { onNavigate("ارتباط با سازنده") },
            onBack = { selectedSettingsPage = null }
        )
        "تنظیمات نمودار" -> TransactionTierSettingsSubpage(
            preferences, activeTheme, thresholdTexts, { thresholdTexts = it },
            candleHeights, { candleHeights = it }, onBack = { selectedSettingsPage = null }
        )
        "لوگوهای بانک‌ها" -> BankLogoSettingsSubpage(
            activeTheme,
            onBack = { selectedSettingsPage = null }
        )
        "درباره مدیریت مالی" -> SettingsInfoSubpage(
            "درباره مدیریت مالی",
            "مدیریت مالی برای ثبت و پیگیری درآمد، هزینه، بودجه، پس‌انداز، قرض و حساب‌های بانکی طراحی شده است. اطلاعات مالی به‌صورت محلی روی دستگاه نگهداری می‌شوند.",
            activeTheme, { selectedSettingsPage = null }
        )
        "سلب مسئولیت" -> SettingsInfoSubpage(
            "سلب مسئولیت",
            "مدیریت مالی ابزاری برای ثبت، دسته‌بندی و پیگیری شخصی اطلاعات مالی است. محاسبات و گزارش‌ها بر اساس داده‌هایی هستند که در برنامه ثبت می‌کنی و جایگزین اسناد رسمی بانکی یا مشاوره مالی، مالیاتی و حقوقی نیستند.",
            activeTheme, { selectedSettingsPage = null }
        )
        else -> {
            data class SettingEntry(
                val title: String,
                val subtitle: String,
                val icon: ImageVector,
                val tint: Color,
                val action: () -> Unit,
                val keywords: String = ""
            )
            val entries = listOf(
                SettingEntry("ظاهر برنامه", "حالت نمایش، آیکون و تنظیم صفحه اصلی", Icons.Default.Palette, accent,
                    { selectedSettingsPage = "ظاهر برنامه" }, "پوسته تم روشن تیره آیکون شخصی سازی صفحه اصلی"),
                SettingEntry("تنظیمات عمومی", "واحد پول، صفحه شروع، زبان، تأیید حذف و قالب تاریخ", Icons.Default.Settings, accent,
                    { selectedSettingsPage = "تنظیمات عمومی" }, "عمومی تاریخ واحد پول زبان"),
                SettingEntry("تنظیم هشدارها", "بودجه، یادآوری پیامک ثبت‌نشده، صدا و لرزش", Icons.Default.Notifications, Color(0xFFFFC928),
                    { onNavigate("تنظیم هشدارها") }, "هشدار اعلان یادآوری بودجه پیامک"),
                SettingEntry("تنظیم پیامک بانک‌ها", "ثبت و مدیریت بانک‌هایی که پیامک تراکنش آن‌ها خوانده می‌شود", Icons.Default.Sms, Color(0xFF35CDB0),
                    { onNavigate("تنظیم پیامک بانک‌ها") }, "پیامک بانک تشخیص خودکار ثبت بانک پیامک‌های بانکی"),
                SettingEntry("لوگوهای بانک‌ها", "افزودن تصویر لوگوی بانک‌های دیگر از گالری", Icons.Default.AccountBalance, accent,
                    { selectedSettingsPage = "لوگوهای بانک‌ها" }, "تصویر عکس لوگو بانک گالری"),
                SettingEntry("قفل بخش‌های خصوصی", "حفاظت از بخش‌های انتخاب‌شده", Icons.Default.Lock, Color(0xFF35CDB0),
                    { onNavigate("قفل بخش‌های خصوصی") }, "امنیت رمز قفل حریم خصوصی"),
                SettingEntry("پشتیبان‌گیری و بازیابی", "ساخت و بازیابی نسخه پشتیبان", Icons.Default.Backup, Color(0xFF49B879),
                    { onNavigate("پشتیبان‌گیری") }, "اطلاعات بازیابی بکاپ"),
                SettingEntry("محل ذخیره گزارش PDF", "انتخاب و مدیریت پوشه ذخیره گزارش‌ها", Icons.Default.PictureAsPdf, Color(0xFF31B9C9),
                    { onNavigate("گزارش‌ها و PDF") }, "گزارش pdf پوشه فایل ذخیره"),
                SettingEntry("تنظیمات نمودار", "تنظیم هفت پله مبلغ و ارتفاع کندل‌ها", Icons.Default.BarChart, Color(0xFF43B96B),
                    { selectedSettingsPage = "تنظیمات نمودار" }, "پله کندل نمودار محدودیت تراکنش‌ها"),
                SettingEntry("تماس با پشتیبانی", "گفتگو در تلگرام با پشتیبانی مدیریت مالی", Icons.Default.SupportAgent, Color(0xFF229ED9),
                    { onNavigate("ارتباط با سازنده") }, "تماس پشتیبانی تلگرام Hajafary سازنده"),
                SettingEntry("محل ذخیره گزارش PDF", "انتخاب و مدیریت پوشه ذخیره گزارش‌ها", Icons.Default.PictureAsPdf, Color(0xFF31B9C9),
                    { onNavigate("گزارش‌ها و PDF") }, "گزارش pdf پوشه فایل ذخیره"),
                SettingEntry("تنظیمات نمودار", "تنظیم هفت پله مبلغ و ارتفاع کندل‌ها", Icons.Default.BarChart, Color(0xFF43B96B),
                    { selectedSettingsPage = "تنظیمات نمودار" }, "پله کندل نمودار محدودیت تراکنش‌ها"),
                // Inner settings are searchable too; selecting one opens its parent settings page.
                SettingEntry("حالت نمایش", "در ظاهر برنامه", Icons.Default.DarkMode, accent,
                    { selectedSettingsPage = "ظاهر برنامه" }, "تم روشن تیره پیش‌فرض دستگاه"),
                SettingEntry("آیکون برنامه", "در ظاهر برنامه", Icons.Default.Apps, accent,
                    { selectedSettingsPage = "ظاهر برنامه" }, "نماد تصویر برنامه"),
                SettingEntry("واحد پول", "در تنظیمات عمومی", Icons.Default.Payments, accent,
                    { selectedSettingsPage = "تنظیمات عمومی" }, "تومان ریال"),
                SettingEntry("صفحه شروع برنامه", "در تنظیمات عمومی", Icons.Default.Home, accent,
                    { selectedSettingsPage = "تنظیمات عمومی" }, "شروع خانه ثبت درآمد ثبت هزینه"),
                SettingEntry("تأیید قبل از حذف اطلاعات", "در تنظیمات عمومی", Icons.Default.Delete, accent,
                    { selectedSettingsPage = "تنظیمات عمومی" }, "تأیید حذف"),
                SettingEntry("فرمت تاریخ", "در تنظیمات عمومی", Icons.Default.CalendarMonth, accent,
                    { selectedSettingsPage = "تنظیمات عمومی" }, "شمسی میلادی"),
                SettingEntry("سقف مبلغ هر پله", "در تنظیمات نمودار", Icons.Default.Payments, accent,
                    { selectedSettingsPage = "تنظیمات نمودار" }, "مبلغ تومان"),
                SettingEntry("ارتفاع کندل", "در تنظیمات نمودار", Icons.Default.BarChart, accent,
                    { selectedSettingsPage = "تنظیمات نمودار" }, "اندازه بلندی کوتاهی"),
            )
            fun normalizeSettingSearch(value: String): String =
                value.lowercase(Locale.ROOT)
                    .replace('ي', 'ی')
                    .replace('ك', 'ک')
                    .replace("‌", "")
                    .replace("ۀ", "ه")
                    .replace("ة", "ه")
            val normalizedQuery = normalizeSettingSearch(searchQuery).trim()
            val searchTerms = normalizedQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
            val filtered = if (normalizedQuery.isBlank()) {
                entries.filter { it.title !in setOf("حالت نمایش", "آیکون برنامه", "واحد پول", "صفحه شروع برنامه", "تأیید قبل از حذف اطلاعات", "فرمت تاریخ", "سقف مبلغ هر پله", "ارتفاع کندل") }
                    .distinctBy { it.title }
            } else {
                entries.filter { item ->
                    val searchable = normalizeSettingSearch("${item.title} ${item.subtitle} ${item.keywords}")
                    searchTerms.all { term -> searchable.contains(term) }
                }
            }

            Column(
                Modifier.fillMaxWidth().padding(
                    start = if (cardStylePreference == "جمع‌وجور") 10.dp else 14.dp,
                    top = 0.dp,
                    end = if (cardStylePreference == "جمع‌وجور") 10.dp else 14.dp,
                    bottom = 8.dp
                ).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().height(68.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    placeholder = { Text("جستجو در تنظیمات...", color = subText) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF00C9B8)) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, "پاک کردن", tint = subText)
                        }
                    },
                    shape = RoundedCornerShape(36.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = mainText, unfocusedTextColor = mainText,
                        focusedBorderColor = if (activeTheme.id == "light") Color(0xFFB9A69E) else Color(0xFF58423A),
                        unfocusedBorderColor = if (activeTheme.id == "light") Color(0xFFD8D0CC) else Color(0xFF34251F),
                        focusedContainerColor = searchSurface, unfocusedContainerColor = searchSurface,
                        cursorColor = accent
                    )
                )
                if (filtered.isEmpty()) {
                    Text("موردی با این عبارت پیدا نشد.", color = subText, modifier = Modifier.fillMaxWidth().padding(20.dp), textAlign = TextAlign.Center)
                } else {
                    val settingGroups = listOf(
                        "ظاهر و نمایش" to listOf("ظاهر برنامه", "تنظیمات عمومی", "تنظیمات نمودار", "حالت نمایش", "آیکون برنامه", "واحد پول", "صفحه شروع برنامه", "تأیید قبل از حذف اطلاعات", "فرمت تاریخ", "سقف مبلغ هر پله", "ارتفاع کندل"),
                        "بانک‌ها و پیامک" to listOf("تنظیم پیامک بانک‌ها", "لوگوهای بانک‌ها"),
                        "اعلان‌ها و یادآوری‌ها" to listOf("تنظیم هشدارها"),
                        "امنیت و اطلاعات" to listOf("قفل بخش‌های خصوصی", "پشتیبان‌گیری و بازیابی", "محل ذخیره گزارش PDF"),
                        "ارتباط و پشتیبانی" to listOf("تماس با پشتیبانی")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        settingGroups.forEach { (groupTitle, groupItems) ->
                            val groupEntries = filtered.filter { it.title in groupItems }
                            if (groupEntries.isNotEmpty()) {
                                Card(
                                    Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = surface)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp)) {
                                        Text(
                                            groupTitle,
                                            color = accent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
                                            textAlign = TextAlign.Start
                                        )
                                        groupEntries.forEachIndexed { index, item ->
                                            Row(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                                                    .clickable { item.action() }
                                                    .padding(horizontal = 5.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(13.dp)
                                            ) {
                                                Box(
                                                    Modifier.size(45.dp).clip(RoundedCornerShape(14.dp))
                                                        .background(item.tint.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(25.dp))
                                                }
                                                Column(
                                                    Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Text(item.title, color = mainText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        if (item.title == "تماس با پشتیبانی") "تلگرام پشتیبانی: @Hajafary" else item.subtitle,
                                                        color = subText, fontSize = 11.5.sp, lineHeight = 17.sp
                                                    )
                                                }
                                                Icon(Icons.Default.ChevronLeft, null, tint = subText, modifier = Modifier.size(21.dp))
                                            }
                                            if (index < groupEntries.lastIndex) {
                                                Divider(color = activeTheme.secondary.copy(alpha = 0.18f), thickness = 0.7.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (searchQuery.isBlank()) {
                Text("اطلاعات برنامه", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("درباره مدیریت مالی", Icons.Default.Info, { selectedSettingsPage = "درباره مدیریت مالی" }),
                        Triple("سلب مسئولیت", Icons.Default.Description, { selectedSettingsPage = "سلب مسئولیت" })
                    ).forEach { (title, icon, action) ->
                        Card(
                            Modifier.fillMaxWidth().clickable { action() },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = rowSurface)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(Modifier.size(50.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                    Icon(icon, null, tint = accent, modifier = Modifier.size(27.dp))
                                }
                                Text(title, modifier = Modifier.weight(1f), color = mainText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, textAlign = TextAlign.Start)
                            }
                        }
                    }
                }
                }
            }
        }
    }
}


private fun normalizeBankLogoName(value: String): String =
    value.trim().lowercase(Locale.ROOT)
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace("‌", "")
        .replace(" ", "")
        .replace("بانک", "")

private fun bundledBankLogo(name: String): Int? {
    val key = normalizeBankLogoName(name)
    return when {
        key.contains("بلو") -> R.drawable.bank_logo_blubank
        key.contains("ملی") -> R.drawable.bank_logo_melli
        key.contains("مهر") -> R.drawable.bank_logo_mehr_iran
        key.contains("ملت") -> R.drawable.bank_logo_mellat
        key.contains("تجارت") -> R.drawable.bank_logo_tejarat
        else -> null
    }
}

private fun hasAvailableBankLogo(context: Context, bankName: String): Boolean {
    if (bundledBankLogo(bankName) != null) return true
    val key = normalizeBankLogoName(bankName)
    val prefs = context.getSharedPreferences("bank_logos", Context.MODE_PRIVATE)
    val customPath = prefs.getString("custom_$key", null)
    return !customPath.isNullOrBlank() && File(customPath).isFile
}

private fun isRecognizedBankName(context: Context, bankName: String): Boolean {
    val key = normalizeBankLogoName(bankName)
    if (key.isBlank()) return false
    val builtInBanks = listOf("بلو", "ملی", "مهر ایران", "ملت", "تجارت")
    if (builtInBanks.any { normalizeBankLogoName(it) == key }) return true
    val prefs = context.getSharedPreferences("bank_logos", Context.MODE_PRIVATE)
    return prefs.all.keys
        .filter { it.startsWith("name_") }
        .mapNotNull { prefs.getString(it, null) }
        .any { normalizeBankLogoName(it) == key }
}

private fun transactionBankName(note: String, context: Context): String =
    note.lineSequence().map { it.trim() }.firstOrNull { line ->
        line.startsWith("بانک:") || (line.isNotBlank() && isRecognizedBankName(context, line))
    }?.removePrefix("بانک:")?.trim().orEmpty()

private fun transactionUserDescription(note: String, bankName: String): String {
    val lines = note.lines().map { it.trim() }.filter { it.isNotBlank() }
    val bankLine = lines.firstOrNull { it.startsWith("بانک:") }
        ?: lines.firstOrNull { it == bankName && bankName.isNotBlank() }
    return if (bankLine != null) lines.filterNot { it == bankLine }.joinToString("\n") else note.trim()
}

@Composable
private fun BankLogoDisplay(bankName: String, activeTheme: AppThemePreset, size: Dp = 54.dp) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("bank_logos", Context.MODE_PRIVATE) }
    val key = remember(bankName) { normalizeBankLogoName(bankName) }
    val customPath = prefs.getString("custom_$key", null)
    val customBitmap = remember(customPath) {
        customPath?.let { path ->
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    null
                } else {
                    var sampleSize = 1
                    val maxDimension = maxOf(bounds.outWidth, bounds.outHeight)
                    while (maxDimension / sampleSize > 512) sampleSize *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    BitmapFactory.decodeFile(path, options)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    val bundled = bundledBankLogo(bankName)
    if (customBitmap != null || bundled != null) {
        Box(
            Modifier.size(size).clip(RoundedCornerShape(13.dp)).background(Color.White).padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (customBitmap != null) {
                Image(bitmap = customBitmap, contentDescription = "لوگوی $bankName", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
            } else {
                Image(painter = painterResource(bundled!!), contentDescription = "لوگوی $bankName", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
            }
        }
    } else {
        Text(bankName, color = financeThemeTextPrimary(activeTheme), fontSize = if (size < 45.dp) 10.sp else 14.sp, textAlign = TextAlign.End, maxLines = 2)
    }
}

@Composable
private fun BankLogoSettingsSubpage(
    activeTheme: AppThemePreset,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("bank_logos", Context.MODE_PRIVATE) }
    var selectedBank by remember { mutableStateOf<String?>(null) }
    var newBankName by remember { mutableStateOf("") }
    var addingBank by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var pickerTarget by remember { mutableStateOf("") }
    val main = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    val builtInBanks = listOf("بلو", "ملی", "مهر ایران", "ملت", "تجارت")
    val customBanks = remember(refresh) {
        prefs.all.keys.filter { it.startsWith("custom_") }.sorted().mapNotNull { prefKey ->
            val key = prefKey.removePrefix("custom_")
            val name = prefs.getString("name_$key", null)
            val path = prefs.getString(prefKey, null)
            if (name.isNullOrBlank() || path.isNullOrBlank() || !File(path).isFile) null else name
        }
    }
    val allBanks = (builtInBanks + customBanks).distinctBy { normalizeBankLogoName(it) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && pickerTarget.isNotBlank()) {
            val name = pickerTarget.trim()
            val key = normalizeBankLogoName(name)
            if (key.isNotBlank()) {
                val destination = File(context.filesDir, "bank_logo_" + Integer.toHexString(key.hashCode()) + ".img")
                val copied = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        destination.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("فایل تصویر خوانده نشد")
                }.isSuccess
                if (copied) {
                    prefs.edit().putString("custom_$key", destination.absolutePath)
                        .putString("name_$key", name).apply()
                    selectedBank = name
                    addingBank = false
                    newBankName = ""
                    message = "لوگوی $name ذخیره شد."
                    refresh++
                } else {
                    message = "ذخیره تصویر انجام نشد؛ دوباره امتحان کن."
                }
            }
        }
    }
    fun chooseLogo(name: String) {
        pickerTarget = name
        message = ""
        imagePicker.launch("image/*")
    }
    fun removeCustomLogo(name: String) {
        val key = normalizeBankLogoName(name)
        prefs.getString("custom_$key", null)?.let { File(it).delete() }
        prefs.edit().remove("custom_$key").remove("name_$key").apply()
        refresh++
        message = if (bundledBankLogo(name) != null) "لوگوی سفارشی حذف شد؛ لوگوی اصلی بانک نمایش داده می‌شود."
            else "لوگوی سفارشی حذف شد."
    }
    Column(
        Modifier.fillMaxWidth()
            .padding(horizontal = 14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                when {
                    selectedBank != null -> { selectedBank = null; message = "" }
                    addingBank -> { addingBank = false; message = "" }
                    else -> onBack()
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = accent)
            }
            Text(
                when {
                    selectedBank != null -> "تنظیم لوگوی $selectedBank"
                    addingBank -> "افزودن بانک جدید"
                    else -> "مدیریت لوگوی بانک‌ها"
                },
                color = main, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.End
            )
            Spacer(Modifier.size(48.dp))
        }

        if (selectedBank != null) {
            val bank = selectedBank!!
            val key = normalizeBankLogoName(bank)
            val customPath = prefs.getString("custom_$key", null)
            val hasCustom = !customPath.isNullOrBlank() && File(customPath).isFile
            val hasBuiltIn = bundledBankLogo(bank) != null
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        Modifier.size(68.dp).clip(RoundedCornerShape(18.dp))
                            .background(settingsPageBackground(activeTheme))
                            .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasCustom || hasBuiltIn) {
                            BankLogoDisplay(bank, activeTheme, 42.dp)
                        } else {
                            Icon(Icons.Default.AccountBalance, null, tint = accent, modifier = Modifier.size(38.dp))
                        }
                    }
                    Text(bank, color = main, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            hasCustom -> "لوگوی سفارشی برای این بانک انتخاب شده است."
                            hasBuiltIn -> "لوگوی اصلی این بانک همراه برنامه نصب می‌شود."
                            else -> "هنوز لوگویی برای این بانک انتخاب نکرده‌ای."
                        },
                        color = muted, fontSize = 12.sp, textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { chooseLogo(bank) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = financeThemeOnPrimary(activeTheme)
                        )
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (hasCustom) "تغییر لوگو از گالری" else "انتخاب لوگو از گالری")
                    }
                    if (hasCustom) {
                        OutlinedButton(
                            onClick = { removeCustomLogo(bank) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Icon(Icons.Default.Restore, null)
                            Spacer(Modifier.width(7.dp))
                            Text(if (hasBuiltIn) "بازگشت به لوگوی اصلی" else "حذف لوگوی سفارشی")
                        }
                    }
                }
            }
            Text(
                "نکته: تصویر انتخابی فقط روی همین گوشی ذخیره می‌شود و برای نمایش آن اینترنت لازم نیست.",
                color = muted, fontSize = 11.sp, lineHeight = 18.sp,
                textAlign = TextAlign.End
            )
        } else if (addingBank) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("نام بانک جدید", color = main, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = newBankName,
                        onValueChange = { newBankName = it; message = "" },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        singleLine = true,
                        label = { Text("نام بانک") },
                        placeholder = { Text("مثلاً پاسارگاد یا سامان") },
                        shape = RoundedCornerShape(15.dp)
                    )
                    Button(
                        onClick = {
                            val name = newBankName.trim()
                            val key = normalizeBankLogoName(name)
                            when {
                                key.isBlank() -> message = "نام بانک را وارد کن."
                                allBanks.any { normalizeBankLogoName(it) == key } -> {
                                    selectedBank = allBanks.first { normalizeBankLogoName(it) == key }
                                    addingBank = false
                                }
                                else -> chooseLogo(name)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, null)
                        Spacer(Modifier.width(8.dp))
                        Text("انتخاب لوگو و ذخیره بانک")
                    }
                    if (message.isNotBlank()) Text(message, color = accent, fontSize = 12.sp)
                }
            }
        } else {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("لوگوی بانک‌ها را جداگانه مدیریت کن", color = main, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "روی هر بانک بزن تا وارد صفحه اختصاصی آن شوی؛ می‌توانی لوگوی آماده را نگه داری یا تصویر دلخواهت را جایگزین کنی.",
                        color = muted, fontSize = 12.sp, lineHeight = 19.sp, textAlign = TextAlign.End
                    )
                }
            }
            Text("بانک‌های آماده", color = main, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            builtInBanks.forEach { bank ->
                Card(
                    Modifier.fillMaxWidth().clickable { selectedBank = bank; message = "" },
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.14f)),
                    colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ChevronLeft, null, tint = muted)
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(bank, color = main, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(
                                if (prefs.getString("custom_${normalizeBankLogoName(bank)}", null) != null) "لوگوی سفارشی فعال" else "لوگوی آماده برنامه",
                                color = muted, fontSize = 9.sp
                            )
                        }
                        Box(
                            Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                                .background(Color.White).padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) { BankLogoDisplay(bank, activeTheme, 22.dp) }
                    }
                }
            }
            if (customBanks.isNotEmpty()) {
                Text("بانک‌های اضافه‌شده", color = main, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                customBanks.filterNot { custom -> builtInBanks.any { normalizeBankLogoName(it) == normalizeBankLogoName(custom) } }
                    .forEach { bank ->
                        Card(
                            Modifier.fillMaxWidth().clickable { selectedBank = bank; message = "" },
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.14f)),
                            colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, null, tint = muted)
                                Spacer(Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(bank, color = main, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("لوگوی سفارشی", color = muted, fontSize = 10.sp)
                                }
                                Box(
                                    Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                                        .background(Color.White).padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) { BankLogoDisplay(bank, activeTheme, 22.dp) }
                            }
                        }
                    }
            }
            OutlinedButton(
                onClick = { addingBank = true; newBankName = ""; message = "" },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("افزودن بانک دیگر")
            }
            if (message.isNotBlank()) Text(message, color = accent, fontSize = 12.sp)
        }
    }
}
@Composable
private fun AppThemeScreen(
    selectedIconId: String,
    onIconSelected: (String) -> Unit,
    activeTheme: AppThemePreset,
    onPersonalizationChanged: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("finance_personalization", Context.MODE_PRIVATE) }
    var homeLayout by remember { mutableStateOf(prefs.getString("home_layout", "کارت‌های بزرگ") ?: "کارت‌های بزرگ") }
    var textScale by remember { mutableStateOf(prefs.getString("text_scale", "معمولی") ?: "معمولی") }
    var cardStyle by remember { mutableStateOf(prefs.getString("card_style", "متوسط") ?: "متوسط") }
    val main = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    fun save(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
        onPersonalizationChanged()
    }
    val icons = listOf(
        Triple("wallet", "کارت و کیف پول", R.drawable.ic_launcher_coin),
        Triple("coin", "بیت‌کوین", R.drawable.ic_launcher_bitcoin)
    )
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("آیکون برنامه", color = main, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    icons.forEach { item ->
                        val selected = selectedIconId == item.first
                        Card(Modifier.weight(1f).height(126.dp).clickable { onIconSelected(item.first) },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(if (selected) 2.dp else 1.dp,
                                if (selected) activeTheme.primary else activeTheme.secondary.copy(alpha = 0.25f)),
                            colors = CardDefaults.cardColors(containerColor = settingsPageBackground(activeTheme))) {
                            Box(Modifier.fillMaxSize().padding(9.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Image(painter = painterResource(item.third), contentDescription = item.second, modifier = Modifier.size(58.dp))
                                    Text(item.second, color = main, fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                                if (selected) Icon(Icons.Default.CheckCircle, null, tint = activeTheme.primary,
                                    modifier = Modifier.align(Alignment.TopEnd).size(20.dp))
                            }
                        }
                    }
                }
                HorizontalDivider(color = muted.copy(alpha = 0.18f))
                Text("تنظیم صفحه اصلی", color = main, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("چیدمان کارت‌ها", color = muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("کارت‌های بزرگ", "فشرده").forEach { option ->
                        FilterChip(selected = homeLayout == option,
                            onClick = { homeLayout = option; save("home_layout", option) },
                            label = { Text(option) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = activeTheme.primary,
                                selectedLabelColor = financeThemeOnPrimary(activeTheme), containerColor = activeTheme.background,
                                labelColor = muted))
                    }
                }
                Text("اندازه نوشته‌ها", color = muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("کوچک", "معمولی", "بزرگ").forEach { option ->
                        FilterChip(selected = textScale == option,
                            onClick = { textScale = option; save("text_scale", option) },
                            label = { Text(option) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = activeTheme.primary,
                                selectedLabelColor = financeThemeOnPrimary(activeTheme), containerColor = activeTheme.background,
                                labelColor = muted))
                    }
                }
                Text("اندازه و فاصله کارت‌ها", color = muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("جمع‌وجور", "متوسط", "باز").forEach { option ->
                        FilterChip(selected = cardStyle == option,
                            onClick = { cardStyle = option; save("card_style", option) },
                            label = { Text(option) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = activeTheme.primary,
                                selectedLabelColor = financeThemeOnPrimary(activeTheme), containerColor = activeTheme.background,
                                labelColor = muted))
                    }
                }
            }
        }
        Text("تنظیمات پس از انتخاب ذخیره می‌شوند و با بستن برنامه باقی می‌مانند.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            color = muted, fontSize = 11.sp, lineHeight = 17.sp, textAlign = TextAlign.End)
        TextButton(onClick = {
            homeLayout = "کارت‌های بزرگ"
            textScale = "معمولی"
            cardStyle = "متوسط"
            prefs.edit().putString("home_layout", homeLayout).putString("text_scale", textScale)
                .putString("card_style", cardStyle).apply()
            onPersonalizationChanged()
        }, modifier = Modifier.align(Alignment.End),
            colors = ButtonDefaults.textButtonColors(contentColor = muted)) {
            Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text("بازگردانی تنظیمات پیش‌فرض")
        }
    }
}


@Composable
private fun FinanceCalculator(
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isLight = activeTheme.id == "light"
    val canvasBackground = if (isLight) Color(0xFFEFF5F3) else Color(0xFF001E18)
    val numberKeyColor = if (isLight) Color(0xFFF9FBFC) else Color(0xFF123129)
    val utilityKeyColor = if (isLight) Color(0xFFD8F3EA) else Color(0xFF1D4B3D)
    val operationKeyColor = if (isLight) Color(0xFFBFEADA) else Color(0xFF23634E)
    val keyTextColor = if (isLight) Color(0xFF13231D) else Color(0xFFE7F5EF)
    val accentGreen = if (isLight) Color(0xFF07835D) else Color(0xFF36D399)
    val calculatorPrefs = remember {
        context.getSharedPreferences("calculator_history", Context.MODE_PRIVATE)
    }
    var calculationHistory by remember {
        mutableStateOf(
            runCatching {
                val array = org.json.JSONArray(calculatorPrefs.getString("history", "[]") ?: "[]")
                List(array.length()) { index ->
                    val item = array.getJSONObject(index)
                    item.getString("expression") to item.getString("result")
                }
            }.getOrDefault(emptyList())
        )
    }
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var startNewNumber by remember { mutableStateOf(false) }
    var lastExpression by remember { mutableStateOf("") }
    var showCursor by remember { mutableStateOf(false) }
    var cursorBlinkVisible by remember { mutableStateOf(false) }
    var cursorPosition by remember { mutableIntStateOf(1) }
    var showMemory by remember { mutableStateOf(false) }
    var displayTextLayout by remember {
        mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null)
    }
    LaunchedEffect(showCursor) {
        if (!showCursor) {
            cursorBlinkVisible = false
            return@LaunchedEffect
        }
        while (true) {
            cursorBlinkVisible = true
            delay(500)
            cursorBlinkVisible = false
            delay(500)
        }
    }

    fun formatNumber(value: Double): String {
        if (!value.isFinite()) return "خطا"
        if (kotlin.math.abs(value) < 0.00000001) return "0"
        return if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
    }

    fun formatCalculatorDisplay(raw: String): String {
        if (raw.isBlank() || raw == "خطا") return raw
        val negative = raw.startsWith("-")
        val unsigned = raw.removePrefix("-")
        val parts = unsigned.split(".", limit = 2)
        val grouped = parts[0].reversed().chunked(3).joinToString(" ").reversed()
        return (if (negative) "-" else "") + grouped + if (parts.size > 1) "${parts[1]}" else ""
    }

    fun rawOffsetFromFormatted(formatted: String, offset: Int): Int =
        formatted.take(offset.coerceIn(0, formatted.length)).count { it != ' ' }

    fun formattedOffsetFromRaw(raw: String, offset: Int): Int {
        val safeOffset = offset.coerceIn(0, raw.length)
        val integerStart = if (raw.startsWith("-")) 1 else 0
        val decimalIndex = raw.indexOf('.').let { if (it < 0) raw.length else it }
        val integerDigits = (decimalIndex - integerStart).coerceAtLeast(0)
        var transformedOffset = 0
        for (index in 0 until safeOffset) {
            if (index > integerStart && index < decimalIndex) {
                val remainingFromCurrent = integerDigits - (index - integerStart)
                if (remainingFromCurrent > 0 && remainingFromCurrent % 3 == 0) {
                    transformedOffset++
                }
            }
            transformedOffset++
        }
        return transformedOffset
    }

    fun saveHistory() {
        val array = org.json.JSONArray()
        calculationHistory.forEach { item ->
            array.put(org.json.JSONObject().put("expression", item.first).put("result", item.second))
        }
        calculatorPrefs.edit().putString("history", array.toString()).apply()
    }

    fun press(key: String) {
        when (key) {
            "AC" -> {
                display = "0"
                storedValue = null
                pendingOperator = null
                startNewNumber = false
                lastExpression = ""
                cursorPosition = 1
                showCursor = false
            }
            "⌫" -> {
                if (display != "خطا") {
                    // After a completed calculation, Backspace edits the visible result
                    // instead of only dismissing the temporary expression above it.
                    if (startNewNumber) {
                        startNewNumber = false
                        storedValue = null
                        pendingOperator = null
                    }
                    val position = if (showCursor) cursorPosition.coerceIn(0, display.length) else display.length
                    if (position > 0) {
                        val shortened = display.removeRange(position - 1, position)
                        display = shortened.ifEmpty { "0" }
                        cursorPosition = if (shortened.isEmpty()) 1 else (position - 1).coerceAtMost(display.length)
                    } else {
                        cursorPosition = 0
                    }
                    showCursor = true
                }
            }
            "( )" -> {
                if (display == "خطا") display = "0"
                val expression = display.replace(" ", "")
                val openCount = expression.count { it == '(' }
                val closeCount = expression.count { it == ')' }
                val last = expression.lastOrNull()
                val insertOpen = startNewNumber || expression == "0" ||
                    last == null || last in listOf('+', '−', '×', '÷', '(') ||
                    openCount == closeCount
                val bracket = if (insertOpen) "(" else ")"
                val base = if (expression == "0" && insertOpen) "" else expression
                display = base + bracket
                cursorPosition = display.length
                showCursor = false
                startNewNumber = false
                storedValue = null
                pendingOperator = null
            }
            "+/−" -> {
                if (display != "0" && display != "خطا") {
                    display = if (display.startsWith("-")) display.drop(1) else "-$display"
                    cursorPosition = display.length
                    showCursor = false
                }
            }
            "%" -> {
                if (display.contains('(') || display.contains(')')) {
                    val expression = display.replace(" ", "")
                    if (expression.lastOrNull()?.let { it.isDigit() || it == ')' } == true) {
                        display = expression + "%"
                        cursorPosition = display.length
                        showCursor = false
                    }
                    return
                }
                val value = display.toDoubleOrNull() ?: return
                val percentValue = when (pendingOperator) {
                    "+", "−" -> (storedValue ?: 0.0) * value / 100.0
                    else -> value / 100.0
                }
                display = formatNumber(percentValue)
                cursorPosition = display.length
                showCursor = false
                startNewNumber = false
            }
            "+", "−", "×", "÷" -> {
                if (display.contains('(') || display.contains(')')) {
                    val expression = display.replace(" ", "")
                    if (expression.isNotEmpty() && expression.last() !in listOf('+', '−', '×', '÷', '(')) {
                        display = expression + key
                        cursorPosition = display.length
                        showCursor = false
                        startNewNumber = true
                    }
                    return
                }
                val current = display.toDoubleOrNull() ?: return
                if (storedValue != null && pendingOperator != null && !startNewNumber) {
                    val result = CalculatorMath.calculate(storedValue!!, current, pendingOperator!!)
                    if (result == null) {
                        display = "خطا"
                        storedValue = null
                        pendingOperator = null
                        cursorPosition = display.length
                        showCursor = false
                        return
                    }
                    storedValue = result
                    display = formatNumber(result)
                } else {
                    storedValue = current
                }
                pendingOperator = key
                startNewNumber = true
                cursorPosition = display.length
                showCursor = false
            }
            "=" -> {
                if (display.contains('(') || display.contains(')')) {
                    val expression = display.replace(" ", "")
                    val result = CalculatorMath.evaluateExpression(expression)
                    if (result != null) {
                        val resultText = formatNumber(result)
                        calculationHistory = (listOf(expression to resultText) + calculationHistory).take(100)
                        saveHistory()
                        lastExpression = "$expression ="
                        display = resultText
                    } else {
                        display = "خطا"
                    }
                    storedValue = null
                    pendingOperator = null
                    startNewNumber = true
                    cursorPosition = display.length
                    showCursor = false
                    return
                }
                val first = storedValue
                val op = pendingOperator
                val second = display.toDoubleOrNull()
                if (first != null && op != null && second != null) {
                    val result = CalculatorMath.calculate(first, second, op)
                    if (result != null) {
                        val expression = "${formatNumber(first)} $op ${formatNumber(second)}"
                        val resultText = formatNumber(result)
                        calculationHistory = (listOf(expression to resultText) + calculationHistory).take(100)
                        saveHistory()
                        display = resultText
                        lastExpression = "$expression ="
                    } else {
                        display = "خطا"
                    }
                    storedValue = null
                    pendingOperator = null
                    startNewNumber = true
                    cursorPosition = display.length
                    showCursor = false
                }
            }
            "." -> {
                if ((display.contains('(') || display.contains(')')) && display != "خطا") {
                    val expression = display.replace(" ", "")
                    val lastNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
                    if (!lastNumber.contains('.')) {
                        val insertion = if (lastNumber.isEmpty()) "0." else "."
                        display = expression + insertion
                        cursorPosition = display.length
                        showCursor = false
                        startNewNumber = false
                    }
                } else if (startNewNumber || display == "خطا") {
                    display = "0."
                    cursorPosition = display.length
                    showCursor = false
                    startNewNumber = false
                } else if (!display.contains(".")) {
                    val position = if (showCursor) cursorPosition.coerceIn(0, display.length) else display.length
                    display = display.substring(0, position) + "." + display.substring(position)
                    cursorPosition = position + 1
                }
            }
            else -> {
                if (key.all { it.isDigit() }) {
                    if ((display.contains('(') || display.contains(')')) && display != "خطا") {
                        val expression = display.replace(" ", "")
                        val position = if (showCursor) cursorPosition.coerceIn(0, expression.length) else expression.length
                        display = expression.substring(0, position) + key + expression.substring(position)
                        cursorPosition = position + 1
                        showCursor = false
                        startNewNumber = false
                    } else if (startNewNumber || display == "0" || display == "خطا") {
                        lastExpression = ""
                        display = key
                        cursorPosition = display.length
                        showCursor = false
                        startNewNumber = false
                    } else if (display.length < 15) {
                        lastExpression = ""
                        val position = if (showCursor) cursorPosition.coerceIn(0, display.length) else display.length
                        display = display.substring(0, position) + key + display.substring(position)
                        cursorPosition = position + 1
                    }
                }
            }
        }
    }

    val standardRows = listOf(
        listOf("AC", "( )", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+")
    )
    val keypadFont = if (cardStylePreference == "باز") 37.sp else 34.sp
    val keyShape = CircleShape
    val displayShape = RoundedCornerShape(42.dp)
    val headerMuted = if (isLight) Color(0xFFC1D9D0) else Color(0xFFB5D9CC)
    val screenBrush = Brush.verticalGradient(
        if (isLight) listOf(Color(0xFF003E30), Color(0xFF006B4C), Color(0xFFEEF5F2))
        else listOf(Color(0xFF00291F), Color(0xFF063E2F), Color(0xFF001E18))
    )
    val displayBrush = Brush.linearGradient(
        if (isLight) listOf(Color(0xFF006448), Color(0xFF002E23))
        else listOf(Color(0xFF07503B), Color(0xFF00271E))
    )

    Column(
        modifier = Modifier.fillMaxSize()
            .background(screenBrush)
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReferencePageHeader("ماشین‌حساب", Icons.Default.Calculate, activeTheme, onBack)

        Card(
            modifier = Modifier.fillMaxWidth().height(218.dp).shadow(10.dp, displayShape),
            shape = displayShape,
            colors = CardDefaults.cardColors(containerColor = canvasBackground),
            border = BorderStroke(1.dp, Color(0xFF2ABF94).copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .background(displayBrush)
                    .padding(horizontal = 17.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showMemory = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("حافظه", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(1.dp))
                }
                Text(
                    if (lastExpression.isNotBlank()) lastExpression
                    else if (storedValue != null && pendingOperator != null) "${formatNumber(storedValue!!)} $pendingOperator"
                    else "",
                    modifier = Modifier.fillMaxWidth(),
                    color = headerMuted,
                    fontSize = 17.sp,
                    maxLines = 1,
                    textAlign = TextAlign.End
                )
                val formattedDisplay = formatCalculatorDisplay(display)
                Box(
                    modifier = Modifier.fillMaxWidth().height(126.dp)
                        .pointerInput(formattedDisplay, displayTextLayout) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                fun moveCaret(position: androidx.compose.ui.geometry.Offset) {
                                    displayTextLayout?.let { layout ->
                                        val textTop = (size.height - layout.size.height) / 2f
                                        val visualOffset = layout.getOffsetForPosition(
                                            androidx.compose.ui.geometry.Offset(position.x, position.y - textTop)
                                        ).coerceIn(0, formattedDisplay.length)
                                        cursorPosition = rawOffsetFromFormatted(formattedDisplay, visualOffset)
                                            .coerceIn(0, display.length)
                                        showCursor = true
                                    }
                                }
                                moveCaret(down.position)
                                var released = false
                                var dragging = false
                                while (!released) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (change.pressed) {
                                        val dx = change.position.x - down.position.x
                                        val dy = change.position.y - down.position.y
                                        if (dx * dx + dy * dy > viewConfiguration.touchSlop * viewConfiguration.touchSlop) {
                                            dragging = true
                                        }
                                        if (dragging) {
                                            moveCaret(change.position)
                                            change.consume()
                                        }
                                    } else {
                                        released = true
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = formattedDisplay,
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = when {
                                formattedDisplay.length > 13 -> 35.sp
                                formattedDisplay.length > 10 -> 42.sp
                                formattedDisplay.length > 7 -> 50.sp
                                else -> 58.sp
                            },
                            fontWeight = FontWeight.ExtraBold,
                            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                            textAlign = TextAlign.End,
                            letterSpacing = 2.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        onTextLayout = { displayTextLayout = it }
                    )
                    androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                        val layout = displayTextLayout
                        if (showCursor && layout != null) {
                            val textTop = (size.height - layout.size.height) / 2f
                            val visualCursorPosition = formattedOffsetFromRaw(display, cursorPosition)
                            val caret = layout.getCursorRect(visualCursorPosition.coerceIn(0, formattedDisplay.length))
                            val caretX = caret.left
                            val caretTop = caret.top + textTop
                            val caretBottom = caret.bottom + textTop
                            if (cursorBlinkVisible) {
                                drawLine(
                                    color = accentGreen,
                                    start = androidx.compose.ui.geometry.Offset(caretX, caretTop),
                                    end = androidx.compose.ui.geometry.Offset(caretX, caretBottom),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                            // Restore the original raindrop cursor size from before the shrink change.
                            val handleTop = caretBottom + 1.dp.toPx()
                            val handleHalfWidth = 9.dp.toPx()
                            val handleHeight = 23.dp.toPx()
                            val handlePath = androidx.compose.ui.graphics.Path().apply {
                                moveTo(caretX, handleTop)
                                cubicTo(caretX - 2.dp.toPx(), handleTop + 3.dp.toPx(), caretX - handleHalfWidth, handleTop + 8.dp.toPx(), caretX - handleHalfWidth, handleTop + 13.dp.toPx())
                                cubicTo(caretX - handleHalfWidth, handleTop + 19.dp.toPx(), caretX - 5.dp.toPx(), handleTop + handleHeight, caretX, handleTop + handleHeight)
                                cubicTo(caretX + 5.dp.toPx(), handleTop + handleHeight, caretX + handleHalfWidth, handleTop + 19.dp.toPx(), caretX + handleHalfWidth, handleTop + 13.dp.toPx())
                                cubicTo(caretX + handleHalfWidth, handleTop + 8.dp.toPx(), caretX + 2.dp.toPx(), handleTop + 3.dp.toPx(), caretX, handleTop)
                                close()
                            }
                            drawPath(handlePath, Color(0xFF82ADFF))
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            standardRows.forEach { row ->
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val background = when (key) {
                            "AC", "⌫", "( )", "%" -> utilityKeyColor
                            "×", "−", "+", "÷" -> operationKeyColor
                            else -> numberKeyColor
                        }
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .padding(vertical = 2.dp)
                                .shadow(3.dp, keyShape)
                                .clip(keyShape)
                                .background(background)
                                .border(1.dp, Color.White.copy(alpha = if (isLight) 0.72f else 0.08f), keyShape)
                                .clickable { press(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (key == "AC") "AC" else key,
                                color = keyTextColor,
                                fontSize = if (key == "AC" || key == "⌫" || key == "( )") 25.sp else keypadFont,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("." to 1f, "0" to 1f, "⌫" to 1f).forEach { (key, weight) ->
                    Box(
                        Modifier.weight(weight).fillMaxHeight()
                            .padding(vertical = 2.dp)
                            .shadow(3.dp, keyShape).clip(keyShape)
                            .background(numberKeyColor)
                            .clickable { press(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key, color = keyTextColor, fontSize = if (key == "⌫") 29.sp else keypadFont, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Box(
                    Modifier.weight(1f).fillMaxHeight().padding(vertical = 2.dp)
                        .shadow(3.dp, keyShape).clip(keyShape)
                        .background(accentGreen).clickable { press("=") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("=", color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(66.dp).clip(RoundedCornerShape(24.dp))
                .background(if (isLight) Color(0xFFF9FBFA) else Color(0xFF102C23))
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple("محاسبات مهندسی", Icons.Default.Functions, false),
                Triple("ماشین حساب", Icons.Default.Calculate, true),
                Triple("تبدیل واحد", Icons.Default.SwapHoriz, false)
            )
            tabs.forEach { tab ->
                val selected = tab.third
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) accentGreen else Color.Transparent)
                        .clickable {
                            if (!selected) {
                                Toast.makeText(context, "این ابزار در نسخه فعلی فعال نیست.", Toast.LENGTH_SHORT).show()
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        tab.second,
                        contentDescription = tab.first,
                        tint = if (selected) Color.White else financeThemeTextSecondary(activeTheme),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        tab.first,
                        color = if (selected) Color.White else financeThemeTextSecondary(activeTheme),
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showMemory) {
        Dialog(
            onDismissRequest = { showMemory = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = if (isLight) Color(0xFFF4FAF6) else Color(0xFF051B13)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp).navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showMemory = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = accentGreen)
                        }
                        Text(
                            "حافظه محاسبات",
                            modifier = Modifier.weight(1f),
                            color = financeThemeTextPrimary(activeTheme),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                        IconButton(
                            onClick = { calculationHistory = emptyList(); saveHistory() },
                            enabled = calculationHistory.isNotEmpty()
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "پاک کردن حافظه", tint = Color(0xFFFF8290))
                        }
                    }
                    Text(
                        if (calculationHistory.isEmpty()) "هنوز محاسبه‌ای ثبت نشده است." else "${calculationHistory.size} محاسبه ذخیره‌شده",
                        color = financeThemeTextSecondary(activeTheme),
                        fontSize = 12.sp
                    )
                    if (calculationHistory.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                "بعد از انجام محاسبه و زدن مساوی، نتیجه‌ها اینجا ذخیره می‌شوند.",
                                color = financeThemeTextSecondary(activeTheme),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            calculationHistory.forEachIndexed { index, item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        display = item.second
                                        storedValue = null
                                        pendingOperator = null
                                        startNewNumber = true
                                        lastExpression = "${item.first} ="
                                        cursorPosition = display.length
                                        showCursor = false
                                        showMemory = false
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isLight) Color.White else Color(0xFF102B20)
                                    )
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                calculationHistory = calculationHistory.filterIndexed { row, _ -> row != index }
                                                saveHistory()
                                            }
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "حذف محاسبه", tint = Color(0xFFFF8290))
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(item.first, color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                                            Text(
                                                "= ${item.second}",
                                                color = financeThemeTextPrimary(activeTheme),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { showMemory = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("بازگشت به ماشین‌حساب")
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
        focusedLabelColor = financeThemeTextPrimary(activeTheme),
        unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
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
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 24),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 7.dp else if (cardStylePreference == "باز") 15.dp else 12.dp)
            ) {
                Text(
                    "ثبت قرض و بدهی",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                Text("نوع حساب", color =LocalFinanceTextColor.current)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
                ) {
                    FilterChip(
                        selected = type == "طلب از دیگران",
                        onClick = { type = "طلب از دیگران" },
                        label = { Text("طلب از دیگران") },
                        shape = RoundedCornerShape(14.dp),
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
                        shape = RoundedCornerShape(14.dp),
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
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = amount,
                    onValueChange = {
                        amount = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("مبلغ به تومان") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    singleLine = true,
                    colors = fieldColors
                )
                AmountWordsHint(amount)

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    colors = fieldColors
                )

                Button(
                    shape = financeThemeShape(activeTheme, 16),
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
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
            ) {
                Text(
                    "مجموع مانده حساب‌ها",
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                Text(
                    displayMoney(totalRemaining),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                Text(
                    "تعداد حساب‌ها: ${debts.size}",
                    color =LocalFinanceTextColor.current
                )
            }
        }

        Text(
            "خلاصه قرض و بدهی",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f).shadow(2.dp, financeThemeShape(activeTheme, 16)),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 16),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f)),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("طلب باقی‌مانده", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(displayMoney(totalClaimRemaining), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
            }
            Card(
                modifier = Modifier.weight(1f).shadow(2.dp, financeThemeShape(activeTheme, 16)),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                shape = financeThemeShape(activeTheme, 16),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f)),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("بدهی باقی‌مانده", color =LocalFinanceTextColor.current, fontSize = 12.sp)
                    Text(displayMoney(totalOwedRemaining), color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text(
            "فهرست قرض و بدهی‌ها",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )
        OutlinedTextField(
            value = debtSearch,
            onValueChange = { debtSearch = it },
            label = { Text("جست‌وجوی نام یا توضیحات") },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            shape = financeThemeShape(activeTheme, 16),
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
                    shape = RoundedCornerShape(14.dp),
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
                    shape = RoundedCornerShape(14.dp),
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
            color =LocalFinanceTextColor.current,
            fontSize = 12.sp
        )

        if (debts.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 24),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Text(
                    "هنوز هیچ قرض یا بدهی ثبت نکرده‌ای.",
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 12.dp else if (cardStylePreference == "باز") 22.dp else 18.dp),
                    color =LocalFinanceTextColor.current
                )
            }
        }

        if (debts.isNotEmpty() && filteredDebts.isEmpty()) {
            Text("موردی با این جست‌وجو یا فیلتر پیدا نشد.", color =LocalFinanceTextColor.current)
        }

        filteredDebts.forEach { debt ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 18),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
            ) {
                Column(
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 6.dp else if (cardStylePreference == "باز") 12.dp else 9.dp)
                ) {
                    Text(
                        debt.person,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        debt.type,
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "مبلغ اولیه: ${displayMoney(debt.amount)}",
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "پرداخت‌شده: ${displayMoney(debt.paid)}",
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "مانده: ${displayMoney(debt.remaining)}",
                        fontWeight = FontWeight.Bold,
                        color =LocalFinanceTextColor.current
                    )

                    if (debt.note.isNotBlank()) {
                        Text(
                            "توضیحات: ${debt.note}",
                            color =LocalFinanceTextColor.current
                        )
                    }

                    Text(
                        "تاریخ ثبت: ${debt.date}",
                        color =LocalFinanceTextColor.current
                    )

                    HorizontalDivider()

                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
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
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        shape = financeThemeShape(activeTheme, 16),
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(paidInputs[debt.id] ?: debt.paid.toString())

                    Button(
                    shape = financeThemeShape(activeTheme, 16),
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
                    shape = financeThemeShape(activeTheme, 16),
                        onClick = {
                            db.deleteDebt(debt.id)
                            message = "حساب حذف شد."
                            onChanged()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "حذف این حساب",
                            color =LocalFinanceTextColor.current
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
    focusedLabelColor = financeThemeTextPrimary(activeTheme),
    unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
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
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, financeThemeShape(activeTheme, 20)),
            shape = financeThemeShape(activeTheme, 20),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.14f)),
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
                    color =LocalFinanceTextColor.current
                )

                OutlinedTextField(
                    shape = financeThemeShape(activeTheme, 16),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام بانک") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    shape = financeThemeShape(activeTheme, 16),
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("شماره حساب یا کارت (اختیاری)") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    shape = financeThemeShape(activeTheme, 16),
                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = balance,
                    onValueChange = {
                        balance = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("موجودی اولیه به تومان") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    singleLine = true,
                    colors = fieldColors
                )
                AmountWordsHint(balance)

                Button(
                    shape = financeThemeShape(activeTheme, 16),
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
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "جمع موجودی حساب‌ها",
                    color =LocalFinanceTextColor.current
                )
                Text(
                    displayMoney(totalBankBalance),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )
                Text(
                    "تعداد حساب‌ها: ${banks.size}",
                    color =LocalFinanceTextColor.current
                )
                if (largestBankBalance > 0L) {
                    Text(
                        "بیشترین موجودی در یک حساب: ${displayMoney(largestBankBalance)}",
                        color =LocalFinanceTextColor.current,
                        fontSize = 12.sp
                    )
                }
                Divider(color = activeTheme.secondary.copy(alpha = 0.18f))
                Text(
                    "وضعیت تطبیق موجودی",
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )
                Text(
                    "حساب‌های بررسی‌شده: ${reconciliationEntries.size} از ${banks.size}",
                    color =LocalFinanceTextColor.current,
                    fontSize = 12.sp
                )
                Text(
                    if (reconciliationMismatchCount == 0 && reconciliationEntries.isNotEmpty()) {
                        "همه حساب‌های بررسی‌شده با موجودی واقعی برابرند."
                    } else {
                        "حساب‌های دارای اختلاف: $reconciliationMismatchCount"
                    },
                    color =LocalFinanceTextColor.current,
                    fontWeight = FontWeight.SemiBold
                )
                if (reconciliationEntries.isNotEmpty()) {
                    Text(
                        "جمع اختلاف حساب‌های بررسی‌شده: ${displayMoney(totalReconciliationDifference)}",
                        color =LocalFinanceTextColor.current,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Text(
            "حساب‌های بانکی",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )

        OutlinedTextField(
                    shape = financeThemeShape(activeTheme, 16),
            value = bankSearch,
            onValueChange = { bankSearch = it },
            label = { Text("جست‌وجوی بانک یا شماره حساب") },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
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
                    shape = RoundedCornerShape(14.dp),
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
                color =LocalFinanceTextColor.current
            )
        } else if (filteredBanks.isEmpty()) {
            Text(
                "حسابی با این عبارت پیدا نشد.",
                color =LocalFinanceTextColor.current
            )
        }

        filteredBanks.forEach { bank ->
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 16),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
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
                        color =LocalFinanceTextColor.current
                    )

                    val share = if (totalBankBalance > 0L) {
                        (bank.balance.toFloat() / totalBankBalance.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Text(
                        "سهم از مجموع موجودی: ${(share * 100).toInt()}٪",
                        color =LocalFinanceTextColor.current,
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
                            color =LocalFinanceTextColor.current
                        )
                    }

                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    shape = financeThemeShape(activeTheme, 16),
                        textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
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
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(balanceInputs[bank.id] ?: bank.balance.toString())

                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    shape = financeThemeShape(activeTheme, 16),
                        textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = actualBalanceInputs[bank.id] ?: "",
                        onValueChange = {
                            actualBalanceInputs = actualBalanceInputs.toMutableMap().apply {
                                put(bank.id, toEnglishDigits(it).filter(Char::isDigit))
                            }
                        },
                        label = { Text("موجودی واقعی از اپ بانک یا کارت‌خوان") },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(actualBalanceInputs[bank.id] ?: "")

                    val actualBalance = actualBalanceInputs[bank.id]?.toLongOrNull()
                    if (actualBalance != null) {
                        val difference = actualBalance - bank.balance
                        Text(
                            when {
                                difference > 0L -> "موجودی واقعی ${displayMoney(difference)} بیشتر است."
                                difference < 0L -> "موجودی واقعی ${displayMoney(kotlin.math.abs(difference))} کمتر است."
                                else -> "موجودی ثبت‌شده و واقعی برابرند."
                            },
                            color =LocalFinanceTextColor.current,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    OutlinedButton(
                    shape = financeThemeShape(activeTheme, 16),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = activeTheme.primary),
                        border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.42f)),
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
                    shape = financeThemeShape(activeTheme, 16),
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
                    shape = financeThemeShape(activeTheme, 16),
                        onClick = {
                            db.deleteBank(bank.id)
                            message = "حساب بانکی حذف شد."
                            onChanged()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "حذف حساب بانکی",
                            color =LocalFinanceTextColor.current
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
    var pocketRefresh by remember { mutableStateOf(0) }
    var pocketDialog by remember { mutableStateOf("") }
    var selectedPocketId by remember { mutableStateOf<Long?>(null) }
    var pocketNameInput by remember { mutableStateOf("") }
    var pocketAmountInput by remember { mutableStateOf("") }
    var pocketMenuId by remember { mutableStateOf<Long?>(null) }

    val pockets = remember(refresh, pocketRefresh) { db.getSavingsPockets() }
    val pocketTotal = pockets.sumOf { it.balance }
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
        focusedLabelColor = financeThemeTextPrimary(activeTheme),
        unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
        cursorColor = activeTheme.primary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 8.dp else if (cardStylePreference == "باز") 18.dp else 14.dp)
    ) {
        Text("باکس‌های من", color = financeThemeTextPrimary(activeTheme), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("هر باکس موجودی، واریز، هدف و تنظیمات مستقل خودش را دارد.", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)

        // These bank-style pockets use their own table and do not share data with savings goals.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.55f))
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مجموع موجودی باکس‌ها", color = financeThemeTextSecondary(activeTheme), fontSize = 13.sp)
                    Text(displayMoney(pocketTotal), color = financeThemeTextPrimary(activeTheme), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
                pockets.forEach { pocket ->
                    val progress = if (pocket.target > 0L) (pocket.balance.toFloat() / pocket.target.toFloat()).coerceIn(0f, 1f) else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = activeTheme.background),
                        border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.62f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Box {
                                    IconButton(onClick = { pocketMenuId = pocket.id }) {
                                        Icon(Icons.Default.MoreVert, "گزینه‌های باکس", tint = activeTheme.primary)
                                    }
                                    DropdownMenu(expanded = pocketMenuId == pocket.id, onDismissRequest = { pocketMenuId = null }) {
                                        DropdownMenuItem(text = { Text("تعیین هدف") }, onClick = {
                                            selectedPocketId = pocket.id; pocketAmountInput = pocket.target.toString(); pocketDialog = "target"; pocketMenuId = null
                                        })
                                        DropdownMenuItem(text = { Text("تغییر نام باکس") }, onClick = {
                                            selectedPocketId = pocket.id; pocketNameInput = pocket.name; pocketDialog = "rename"; pocketMenuId = null
                                        })
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(pocket.name, color = financeThemeTextPrimary(activeTheme), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text("موجودی", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
                                    Text(displayMoney(pocket.balance), color = financeThemeTextPrimary(activeTheme), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("تومان", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
                                }
                            }
                            if (pocket.target > 0L) {
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(20.dp)), color = activeTheme.primary, trackColor = activeTheme.primary.copy(alpha = 0.15f))
                                Text("هدف: ${displayMoney(pocket.target)} تومان  •  ${(progress * 100).toInt()}٪", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
                            } else {
                                Text("هنوز هدفی برای این باکس تعیین نشده", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
                            }
                            Button(
                                onClick = { selectedPocketId = pocket.id; pocketAmountInput = ""; pocketDialog = "deposit" },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))
                            ) {
                                Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("واریز")
                            }
                        }
                    }
                }
            }
        }

        if (pocketDialog.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { pocketDialog = "" },
                title = { Text(when (pocketDialog) {
                    "deposit" -> "واریز به باکس"
                    "target" -> "تعیین هدف باکس"
                    "rename" -> "تغییر نام باکس"
                    else -> "مدیریت باکس"
                }) },
                text = {
                    when (pocketDialog) {
                        "rename" -> OutlinedTextField(
                            value = pocketNameInput, onValueChange = { pocketNameInput = it },
                            label = { Text("نام باکس") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        else -> OutlinedTextField(
                            value = pocketAmountInput, onValueChange = { pocketAmountInput = toEnglishDigits(it).filter(Char::isDigit) },
                            label = { Text(if (pocketDialog == "deposit") "مبلغ واریز به تومان" else "مبلغ هدف به تومان") },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            visualTransformation = GroupedAmountVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val id = selectedPocketId
                        when (pocketDialog) {
                            "deposit" -> if (id != null && db.depositToSavingsPocket(id, pocketAmountInput.toLongOrNull() ?: 0L)) pocketRefresh++
                            "target" -> if (id != null && db.updateSavingsPocketTarget(id, pocketAmountInput.toLongOrNull() ?: -1L)) pocketRefresh++
                            "rename" -> if (id != null && db.renameSavingsPocket(id, pocketNameInput)) pocketRefresh++
                        }
                        pocketDialog = ""
                    }) { Text("تأیید") }
                },
                dismissButton = { TextButton(onClick = { pocketDialog = "" }) { Text("انصراف") } }
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            ),
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 24),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
        ) {
            Column(
                modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 7.dp else if (cardStylePreference == "باز") 15.dp else 12.dp)
            ) {
                Text(
                    "ایجاد هدف پس‌انداز",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان هدف؛ مثلاً خرید گوشی") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = target,
                    onValueChange = {
                        target = toEnglishDigits(it).filter(Char::isDigit)
                    },
                    label = { Text("مبلغ هدف به تومان") },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                    shape = financeThemeShape(activeTheme, 16),
                    singleLine = true,
                    colors = fieldColors
                )
                AmountWordsHint(target)

                Button(
                    shape = financeThemeShape(activeTheme, 16),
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
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            shape = financeThemeShape(activeTheme, 18),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("نمای کلی پس‌انداز", color =LocalFinanceTextColor.current, fontWeight = FontWeight.Bold)
                val overallProgress = if (totalGoalTarget > 0L) (totalGoalSaved.toFloat() / totalGoalTarget.toFloat()).coerceIn(0f, 1f) else 0f
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = Color(0xFF20B982),
                            trackColor = activeTheme.secondary.copy(alpha = 0.16f),
                            strokeWidth = 10.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(overallProgress * 100).toInt()}٪", color = financeThemeTextPrimary(activeTheme), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("تکمیل‌شده", color = financeThemeTextSecondary(activeTheme), fontSize = 10.sp)
                        }
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("بودجه هدف‌ها", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                        Text(displayMoney(totalGoalTarget), color = financeThemeTextPrimary(activeTheme), fontWeight = FontWeight.Bold)
                        Text("پس‌اندازشده: ${displayMoney(totalGoalSaved)}", color = financeThemeTextPrimary(activeTheme), fontSize = 12.sp)
                        Text("باقی‌مانده: ${displayMoney(totalGoalRemaining)}", color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
                    }
                }
            }
        }

        Text(
            "هدف‌های پس‌انداز من",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )
        OutlinedTextField(
            value = goalSearch,
            onValueChange = { goalSearch = it },
            label = { Text("جست‌وجوی عنوان هدف") },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            shape = financeThemeShape(activeTheme, 16),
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
                    shape = RoundedCornerShape(14.dp),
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
            color =LocalFinanceTextColor.current,
            fontSize = 12.sp
        )

        if (goals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 24),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
            colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                )
            ) {
                Text(
                    "هنوز هدفی ثبت نکرده‌ای.",
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 12.dp else if (cardStylePreference == "باز") 22.dp else 18.dp),
                    color =LocalFinanceTextColor.current
                )
            }
        }

        if (goals.isNotEmpty() && filteredGoals.isEmpty()) {
            Text("هدفی با این عنوان پیدا نشد.", color =LocalFinanceTextColor.current)
        }

        filteredGoals.forEach { goal ->
            val progress = (
                goal.saved.toFloat() / goal.target.toFloat()
            ).coerceIn(0f, 1f)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = activeTheme.surface
                ),
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 18),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.24f)),
            ) {
                Column(
                    modifier = Modifier.padding(if (cardStylePreference == "جمع‌وجور") 10.dp else if (cardStylePreference == "باز") 20.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 6.dp else if (cardStylePreference == "باز") 13.dp else 10.dp)
                ) {
                    Text(
                        goal.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "مبلغ هدف: ${displayMoney(goal.target)}",
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "پس‌انداز شده: ${displayMoney(goal.saved)}",
                        color =LocalFinanceTextColor.current
                    )

                    Text(
                        "مانده تا هدف: ${displayMoney((goal.target - goal.saved).coerceAtLeast(0L))}",
                        color =LocalFinanceTextColor.current
                    )

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = financeThemeIncomeColor(activeTheme),
                        trackColor = financeThemeIncomeColor(activeTheme).copy(alpha = 0.18f)
                    )

                    Text(
                        "پیشرفت: ${(progress * 100).toInt()}٪",
                        color =LocalFinanceTextColor.current
                    )

                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        value = if (editingId == goal.id) savedAmount else "",
                        onValueChange = {
                            savedAmount = toEnglishDigits(it).filter(Char::isDigit)
                        },
                        label = { Text("مبلغ پس‌انداز فعلی به تومان") },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                        shape = financeThemeShape(activeTheme, 16),
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(if (editingId == goal.id) savedAmount else "")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (cardStylePreference == "جمع‌وجور") 5.dp else if (cardStylePreference == "باز") 11.dp else 8.dp)
                    ) {
                        Button(
                    shape = financeThemeShape(activeTheme, 16),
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
                    shape = financeThemeShape(activeTheme, 16),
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
                    shape = financeThemeShape(activeTheme, 16),
                        onClick = {
                            db.deleteSavingsGoal(goal.id)
                            editingId = null
                            savedAmount = ""
                            onChanged()
                        }
                    ) {
                        Text(
                            "حذف این هدف",
                            color =LocalFinanceTextColor.current
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun SavingsPocketScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit
) {
    var pocketRefresh by remember { mutableIntStateOf(0) }
    var selectedPocketId by remember { mutableStateOf<Long?>(null) }
    var dialog by remember { mutableStateOf("") }
    var inputName by remember { mutableStateOf("") }
    var inputAmount by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var deleteConfirm by remember { mutableStateOf(false) }
    var imagePicker by remember { mutableStateOf(false) }
    val imageOptions = listOf("wallet" to "👛", "cash" to "💵", "moneybag" to "💰", "bank" to "🏦", "home" to "🏠", "car" to "🚗", "coin" to "🪙", "safe" to "🐷", "gold" to "🥇", "travel" to "✈️")
    val pockets = remember(refresh, pocketRefresh) { db.getSavingsPockets() }
    val selectedPocket = pockets.firstOrNull { it.id == selectedPocketId }
    val primary = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    val green = Color(0xFF20D99A)
    val panel = Color(0xFF07130F)
    val panelRaised = Color(0xFF0D2119)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = primary, unfocusedTextColor = primary,
        focusedContainerColor = activeTheme.surface, unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = accent, unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.4f),
        cursorColor = accent
    )
    val imageEmoji: (String) -> String = { key -> imageOptions.firstOrNull { it.first == key }?.second ?: "👛" }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF020806), Color(0xFF07140F), Color(0xFF020806))))
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedPocket == null) {
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = accent, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text("پس‌انداز", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Savings, null, tint = accent, modifier = Modifier.size(25.dp))
                }
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    if (pockets.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_savings_pig),
                                contentDescription = "قلک سبز پس‌انداز",
                                modifier = Modifier.size(112.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                            Text("هنوز باکسی ساخته نشده است.", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text("اولین باکس پس‌اندازت را بساز.", color = secondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        Column(
                            Modifier.fillMaxSize().padding(bottom = 76.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            pockets.chunked(2).forEach { rowPockets ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    rowPockets.forEach { pocket ->
                                        val progress = if (pocket.target > 0L) (pocket.balance.toFloat() / pocket.target.toFloat()).coerceIn(0f, 1f) else 0f
                                        val discTint = when (pocket.imageKey) {
                                            "cash" -> Color(0xFF164A37)
                                            "bank" -> Color(0xFF51472A)
                                            "moneybag", "gold", "coin" -> Color(0xFF51432F)
                                            "home" -> Color(0xFF35465A)
                                            "car" -> Color(0xFF3B4654)
                                            "safe" -> Color(0xFF44414F)
                                            else -> Color(0xFF263D31)
                                        }
                                        Card(
                                            Modifier.weight(1f).clickable { selectedPocketId = pocket.id },
                                            shape = RoundedCornerShape(24.dp),
                                            colors = CardDefaults.cardColors(containerColor = panel),
                                            border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
                                        ) {
                                            Column(
                                                Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Box(Modifier.size(126.dp), contentAlignment = Alignment.Center) {
                                                    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                                        val stroke = 5.dp.toPx()
                                                        drawCircle(accent.copy(alpha = 0.16f), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                                                        if (pocket.target > 0L) drawArc(
                                                            green, -90f, progress * 360f, false,
                                                            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                                        )
                                                    }
                                                    Box(
                                                        Modifier.size(104.dp).shadow(9.dp, CircleShape).clip(CircleShape)
                                                            .background(Brush.radialGradient(listOf(discTint, Color(0xFF08130E))))
                                                            .border(1.dp, accent.copy(alpha = 0.30f), CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                         if (pocket.imageKey == "safe") {
                                                             Image(painterResource(R.drawable.ic_piggy_bank_reference), contentDescription = "قلک پس‌انداز", modifier = Modifier.size(76.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                                                         } else {
                                                             Text(imageEmoji(pocket.imageKey), fontSize = 49.sp)
                                                         }
                                                     }
                                                    if (pocket.target > 0L && pocket.balance >= pocket.target) {
                                                        Box(Modifier.align(Alignment.BottomEnd).size(27.dp).clip(CircleShape).background(green), contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                                Text(pocket.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                Text(displayMoney(pocket.balance) + " تومان", color = secondary, fontSize = 12.sp, maxLines = 1)
                                            }
                                        }
                                    }
                                    if (rowPockets.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { inputName = ""; dialog = "add" },
                        modifier = Modifier.align(Alignment.BottomCenter).width(205.dp).height(54.dp)
                            .shadow(10.dp, RoundedCornerShape(50.dp)),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = financeThemeOnPrimary(activeTheme))
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("باکس جدید", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                val pocket = selectedPocket
                val progress = if (pocket.target > 0L) (pocket.balance.toFloat() / pocket.target.toFloat()).coerceIn(0f, 1f) else 0f
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedPocketId = null }, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = accent, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(pocket.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.MoreHoriz, "امکانات باکس", tint = accent, modifier = Modifier.size(26.dp))
                    }
                }
                Card(
                    Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = panelRaised),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 21.dp, horizontal = 17.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            Modifier.size(130.dp).shadow(12.dp, CircleShape).clip(CircleShape)
                                .background(Brush.radialGradient(listOf(Color(0xFF315D43), Color(0xFF0A2117))))
                                .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                             if (pocket.imageKey == "safe") {
                                 Image(painterResource(R.drawable.ic_piggy_bank_reference), contentDescription = "قلک پس‌انداز", modifier = Modifier.size(92.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                             } else {
                                 Text(imageEmoji(pocket.imageKey), fontSize = 65.sp)
                             }
                         }
                        Text(displayMoney(pocket.balance), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("موجودی باکس • تومان", color = secondary, fontSize = 13.sp)
                        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { inputAmount = ""; dialog = "deposit" },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = financeThemeOnPrimary(activeTheme))
                            ) {
                                Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("واریز", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { menuOpen = true },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(15.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
                            ) {
                                Icon(Icons.Default.MoreHoriz, null); Spacer(Modifier.width(6.dp)); Text("امکانات باکس")
                            }
                        }
                    }
                }
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = panel),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                val stroke = 7.dp.toPx()
                                drawCircle(Color(0xFF244033), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                                if (pocket.target > 0L) drawArc(
                                    if (progress >= 1f) green else accent, -90f, progress * 360f, false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                            }
                            Text(if (pocket.target > 0L) ((progress * 100).toInt().toString() + "٪") else "—", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            if (progress >= 1f && pocket.target > 0L) {
                                Box(Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape).background(green), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("هدف باکس", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (pocket.target > 0L) "از " + displayMoney(pocket.balance) + " تا " + displayMoney(pocket.target) + " تومان" else "هنوز مبلغی برای هدف تعیین نشده",
                                color = secondary, fontSize = 12.sp
                            )
                            if (pocket.target > 0L) Text(
                                if (progress >= 1f) "به هدف رسیدی!" else "مانده تا هدف: " + displayMoney((pocket.target - pocket.balance).coerceAtLeast(0L)) + " تومان",
                                color = if (progress >= 1f) green else secondary, fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = { inputAmount = if (pocket.target > 0L) pocket.target.toString() else ""; dialog = "target" },
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Default.Edit, "تعیین یا ویرایش مبلغ هدف", tint = accent, modifier = Modifier.size(22.dp)) }
                    }
                }
                Spacer(Modifier.weight(1f))
            }
        }
    }

    if (menuOpen && selectedPocket != null) {
        Dialog(onDismissRequest = { menuOpen = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)).clickable { menuOpen = false },
                contentAlignment = Alignment.BottomCenter) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))
                    .background(activeTheme.surface).clickable { }.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("امکانات باکس", color = primary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    TextButton(onClick = { inputName = selectedPocket.name; dialog = "rename"; menuOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("ویرایش نام") }
                    TextButton(onClick = { imagePicker = true; menuOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("تغییر تصویر") }
                    TextButton(onClick = { deleteConfirm = true; menuOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("حذف باکس", color = Color(0xFFE45B65)) }
                    TextButton(onClick = { menuOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("انصراف") }
                }
            }
        }
    }

    if (imagePicker && selectedPocket != null) {
        AlertDialog(onDismissRequest = { imagePicker = false }, title = { Text("انتخاب تصویر باکس") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                imageOptions.chunked(5).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { (key, emoji) ->
                            TextButton(onClick = { db.updateSavingsPocketImage(selectedPocket.id, key); pocketRefresh++; imagePicker = false }) {
                                Text(emoji, fontSize = 27.sp)
                            }
                        }
                    }
                }
            } },
            confirmButton = { TextButton(onClick = { imagePicker = false }) { Text("بستن") } })
    }

    if (deleteConfirm && selectedPocket != null) {
        AlertDialog(onDismissRequest = { deleteConfirm = false }, title = { Text("حذف باکس") },
            text = { Text("با حذف این باکس، موجودی و تاریخچه واریزهای همین باکس نیز حذف می‌شود.") },
            confirmButton = { TextButton(onClick = { db.deleteSavingsPocket(selectedPocket.id); selectedPocketId = null; deleteConfirm = false; pocketRefresh++ }) { Text("حذف", color = Color(0xFFE45B65)) } },
            dismissButton = { TextButton(onClick = { deleteConfirm = false }) { Text("انصراف") } })
    }

    if (dialog.isNotBlank()) {
        AlertDialog(onDismissRequest = { dialog = "" },
            title = { Text(when (dialog) { "add" -> "باکس جدید"; "rename" -> "ویرایش نام"; "target" -> "مبلغ هدف"; else -> "واریز به باکس" }) },
            text = {
                if (dialog == "add" || dialog == "rename") {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("نام باکس") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (dialog == "deposit") "مبلغ واریز" else "مبلغ هدف",
                            color = primary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                        OutlinedTextField(
                            value = inputAmount,
                            onValueChange = { inputAmount = toEnglishDigits(it).filter(Char::isDigit) },
                            label = { Text(if (dialog == "deposit") "مبلغ واریز به تومان" else "مبلغ هدف به تومان") },
                            leadingIcon = { Icon(Icons.Default.Calculate, contentDescription = null, tint = accent) },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                textAlign = TextAlign.Center
                            ),
                            visualTransformation = GroupedAmountVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors
                        )
                        AmountWordsHint(inputAmount)
                    }
                }
            },
            confirmButton = { TextButton(onClick = {
                val id = selectedPocketId
                val ok = when (dialog) {
                    "add" -> db.addSavingsPocket(inputName)
                    "rename" -> id != null && db.renameSavingsPocket(id, inputName)
                    "target" -> id != null && db.updateSavingsPocketTarget(id, inputAmount.toLongOrNull() ?: -1L)
                    else -> id != null && db.depositToSavingsPocket(id, inputAmount.toLongOrNull() ?: 0L)
                }
                if (ok) pocketRefresh++
                dialog = ""
            }) { Text("ثبت") } },
            dismissButton = { TextButton(onClick = { dialog = "" }) { Text("انصراف") } })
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
    var selectedRange by remember { mutableStateOf("هفته") }
    val ranges = listOf("سال", "شش ماه", "سه ماه", "ماه", "هفته")
    val calendar = Calendar.getInstance(Locale("fa", "IR"))
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val today = formatter.format(calendar.time)
    val days = when (selectedRange) { "هفته" -> 7; "ماه" -> 30; "سه ماه" -> 90; "شش ماه" -> 180; else -> 365 }
    val startCalendar = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(days - 1)) }
    val start = formatter.format(startCalendar.time)
    val rows = transactions.filter { it.date.take(10) in start..today }
    val income = rows.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expenses = rows.filter { it.type == "هزینه" }.sumOf { it.amount }
    val balance = income - expenses
    val previousEnd = (startCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val previousStart = (previousEnd.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(days - 1)) }
    val previousStartKey = formatter.format(previousStart.time)
    val previousEndKey = formatter.format(previousEnd.time)
    val previousIncome = transactions.filter { it.date.take(10) in previousStartKey..previousEndKey && it.type == "درآمد" }.sumOf { it.amount }
    val growth = if (previousIncome > 0L) ((income - previousIncome).toDouble() * 100.0 / previousIncome).toInt() else 0
    val averageIncome = income / days.coerceAtLeast(1)
    val averageExpense = expenses / days.coerceAtLeast(1)
    val number = NumberFormat.getInstance(Locale("fa", "IR"))
    val primary = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    val incomeColor = financeThemeIncomeColor(activeTheme)
    val expenseColor = financeThemeExpenseColor(activeTheme)
    val categories = rows.filter { it.type == "هزینه" }.groupBy { it.category.ifBlank { "سایر" } }
        .mapValues { it.value.sumOf { row -> row.amount } }.toList().sortedByDescending { it.second }.take(5)
    val palette = listOf(Color(0xFFEC376B), Color(0xFFF4B34D), Color(0xFF5598F0), Color(0xFF16C995), Color(0xFFAA50D8))
    val weekStart = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -6) }
    val week = (0..6).map { offset ->
        val key = formatter.format((weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }.time)
        val dayRows = rows.filter { it.date.startsWith(key) }
        val date = runCatching { formatter.parse(key) }.getOrNull()
        val label = date?.let { SimpleDateFormat("EEEE", Locale("fa", "IR")).format(it).take(3) } ?: key.takeLast(2)
        Triple(label, dayRows.filter { it.type == "درآمد" }.sumOf { it.amount }, dayRows.filter { it.type == "هزینه" }.sumOf { it.amount })
    }
    val maxBar = week.maxOfOrNull { maxOf(it.second, it.third) }?.coerceAtLeast(1L) ?: 1L
    val shape = RoundedCornerShape(24.dp)
    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ranges.forEach { range ->
                val selected = selectedRange == range
                Box(Modifier.weight(1f).clip(CircleShape).background(if (selected) activeTheme.primary else activeTheme.surface)
                    .clickable { selectedRange = range }.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                    Text(range, color = if (selected) financeThemeOnPrimary(activeTheme) else secondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = shape, colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f))) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.weight(1f).height(174.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.foundation.Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                        val total = (income + expenses).coerceAtLeast(1L).toFloat()
                        val incomeSweep = 360f * income.toFloat() / total
                        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(23.dp.toPx())
                        drawArc(incomeColor, -90f, incomeSweep, false, style = stroke)
                        drawArc(expenseColor, -90f + incomeSweep, 360f - incomeSweep, false, style = stroke)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = activeTheme.primary, modifier = Modifier.size(24.dp))
                        Text("تراز حساب", color = activeTheme.primary, fontSize = 11.sp)
                        Text(number.format(balance), color = primary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("تومان", color = secondary, fontSize = 10.sp)
                    }
                }
                Column(Modifier.weight(0.9f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(9.dp).background(incomeColor, CircleShape)); Spacer(Modifier.width(6.dp)); Text("درآمدها", color = primary, fontSize = 12.sp) }
                        Text(number.format(income), color = primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("تومان", color = secondary, fontSize = 10.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(9.dp).background(expenseColor, CircleShape)); Spacer(Modifier.width(6.dp)); Text("هزینه‌ها", color = primary, fontSize = 12.sp) }
                        Text(number.format(expenses), color = primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("تومان", color = secondary, fontSize = 10.sp)
                    }
                }
                Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    @Composable fun metric(icon: ImageVector, label: String, value: String) {
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(activeTheme.background.copy(alpha = 0.42f)).padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(icon, null, tint = activeTheme.primary, modifier = Modifier.size(22.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(label, color = secondary, fontSize = 9.sp, maxLines = 1)
                                Text(value, color = activeTheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                    metric(Icons.Default.TrendingUp, "رشد نسبت به قبل", (if (growth >= 0) "+" else "") + growth + "٪")
                    metric(Icons.Default.AccountBalanceWallet, "میانگین روزانه درآمد", number.format(averageIncome))
                    metric(Icons.Default.ShoppingCart, "میانگین روزانه هزینه", number.format(averageExpense))
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = shape, colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("روند درآمد و هزینه", color = primary, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.TrendingUp, null, tint = activeTheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).background(incomeColor, CircleShape)); Spacer(Modifier.width(5.dp)); Text("درآمدها", color = secondary, fontSize = 10.sp) }
                    Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).background(expenseColor, CircleShape)); Spacer(Modifier.width(5.dp)); Text("هزینه‌ها", color = secondary, fontSize = 10.sp) }
                }
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(138.dp)) {
                    val groupWidth = size.width / week.size.coerceAtLeast(1)
                    val barWidth = (groupWidth * 0.25f).coerceAtMost(18.dp.toPx())
                    for (line in 0..4) {
                        val y = size.height * line / 4f
                        drawLine(secondary.copy(alpha = 0.16f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
                    }
                    week.forEachIndexed { index, entry ->
                        val center = groupWidth * (index + 0.5f)
                        val hIncome = size.height * entry.second.toFloat() / maxBar.toFloat()
                        val hExpense = size.height * entry.third.toFloat() / maxBar.toFloat()
                        drawRect(incomeColor, androidx.compose.ui.geometry.Offset(center - barWidth - 1.dp.toPx(), size.height - hIncome), androidx.compose.ui.geometry.Size(barWidth, hIncome))
                        drawRect(expenseColor, androidx.compose.ui.geometry.Offset(center + 1.dp.toPx(), size.height - hExpense), androidx.compose.ui.geometry.Size(barWidth, hExpense))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { week.forEach { Text(it.first, color = secondary, fontSize = 9.sp) } }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = shape, colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.14f))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("جزئیات دسته‌بندی هزینه‌ها", color = primary, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.PieChart, null, tint = activeTheme.primary)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    categories.forEachIndexed { index, entry ->
                        val share = if (expenses > 0L) entry.second.toFloat() / expenses.toFloat() else 0f
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val icon = when {
                                entry.first.contains("خرید") -> Icons.Default.ShoppingCart
                                entry.first.contains("خوراک") || entry.first.contains("غذا") -> Icons.Default.Restaurant
                                entry.first.contains("مسکن") || entry.first.contains("خانه") || entry.first.contains("قبوض") -> Icons.Default.Home
                                entry.first.contains("حمل") || entry.first.contains("خودرو") -> Icons.Default.DirectionsCar
                                else -> Icons.Default.MoreHoriz
                            }
                            Icon(icon, null, tint = palette[index % palette.size], modifier = Modifier.size(22.dp))
                            Text(entry.first, color = primary, fontSize = 9.sp, maxLines = 1)
                            Text((share * 100).toInt().toString() + "٪", color = primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(secondary.copy(alpha = 0.14f))) {
                                Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(palette[index % palette.size]))
                            }
                        }
                    }
                }
                if (categories.isEmpty()) Text("برای این بازه هزینه‌ای ثبت نشده است.", color = secondary, fontSize = 12.sp)
            }
        }
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary)) {
            Text("ذخیره گزارش به صورت PDF", color = financeThemeOnPrimary(activeTheme))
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
    val pageWidth = 595
    val pageHeight = 842
    val margin = 40f
    val contentWidth = pageWidth - margin * 2
    val green = android.graphics.Color.rgb(0, 105, 78)
    val darkGreen = android.graphics.Color.rgb(0, 76, 57)
    val paleGreen = android.graphics.Color.rgb(232, 243, 239)
    val grid = android.graphics.Color.rgb(175, 188, 183)
    val ink = android.graphics.Color.rgb(25, 38, 34)
    val income = transactions.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == "هزینه" }.sumOf { it.amount }
    val net = income - expenses
    val sorted = transactions.sortedByDescending { it.date }
    val generatedAt = SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale("fa", "IR")).format(Date())
    val columnWidths = listOf(30f, 66f, 46f, 139f, 78f, 78f, 78f)
    var pageNumber = 0
    var page: PdfDocument.Page? = null
    var canvas: AndroidCanvas? = null
    var y = 0f

    fun paint(color: Int, size: Float = 10f, bold: Boolean = false): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

    fun text(value: String, x: Float, top: Float, width: Int, size: Float = 10f, bold: Boolean = false, color: Int = ink, align: Layout.Alignment = Layout.Alignment.ALIGN_OPPOSITE) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, p, width)
            .setAlignment(align)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()
        canvas?.save()
        canvas?.translate(x, top)
        layout.draw(canvas!!)
        canvas?.restore()
    }

    fun drawCell(left: Float, top: Float, width: Float, height: Float, value: String, header: Boolean = false, bold: Boolean = false) {
        val c = canvas ?: return
        val bg = paint(if (header) green else android.graphics.Color.WHITE)
        bg.style = Paint.Style.FILL
        c.drawRect(left, top, left + width, top + height, bg)
        val border = paint(grid, 0.8f)
        border.style = Paint.Style.STROKE
        c.drawRect(left, top, left + width, top + height, border)
        c.save()
        c.clipRect(left + 2f, top + 2f, left + width - 2f, top + height - 2f)
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (header) android.graphics.Color.WHITE else ink
            textSize = if (header) 8.2f else 8.5f
            typeface = Typeface.create("sans-serif", if (header || bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, p, (width - 7f).toInt().coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()
        c.translate(left + 3.5f, top + ((height - layout.height) / 2f).coerceAtLeast(2f))
        layout.draw(c)
        c.restore()
    }

    fun drawTableHeader() {
        var x = pageWidth - margin
        val labels = listOf("ردیف", "تاریخ", "ساعت", "شرح تراکنش", "دسته‌بندی", "واریز", "برداشت")
        labels.forEachIndexed { i, label ->
            val w = columnWidths[i]
            x -= w
            drawCell(x, y, w, 29f, label, header = true)
        }
        y += 29f
    }

    fun footer() {
        val c = canvas ?: return
        c.drawLine(margin, 805f, pageWidth - margin, 805f, paint(green, 1.4f))
        text("تهیه‌شده با برنامه مدیریت مالی", margin, 814f, 230, 8f, true, darkGreen)
        text("صفحه $pageNumber", 240f, 814f, 115, 8f, true, darkGreen, Layout.Alignment.ALIGN_CENTER)
        text("تاریخ تهیه: $generatedAt", 365f, 814f, 190, 8f, false, darkGreen)
    }

    fun startPage() {
        page?.let { footer(); document.finishPage(it) }
        pageNumber++
        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        canvas = page!!.canvas
        canvas!!.drawColor(android.graphics.Color.WHITE)
        y = 32f
        val c = canvas!!
        val logo = context.getDrawable(R.drawable.ic_launcher_coin)
        logo?.setBounds(274, 24, 321, 71)
        logo?.draw(c)
        text("مدیریت مالی", 170f, 76f, 255, 19f, true, darkGreen, Layout.Alignment.ALIGN_CENTER)
        text("گزارش تراکنش‌های حساب شما", 150f, 101f, 295, 10f, false, ink, Layout.Alignment.ALIGN_CENTER)
        text("تاریخ گزارش: $generatedAt", margin, 44f, 175, 9f, true)
        text("دوره گزارش: $month", margin, 62f, 175, 9f, false)
        text("واحد مبالغ: $currency", pageWidth - margin - 175f, 44f, 175, 9f, true)
        text("تعداد تراکنش‌ها: ${transactions.size}", pageWidth - margin - 175f, 62f, 175, 9f, false)
        val summaryTop = 132f
        val summaryHeight = 43f
        val summary = listOf(
            "مانده خالص" to money(net, currency),
            "کل برداشت‌ها" to money(expenses, currency),
            "کل واریزها" to money(income, currency)
        )
        val boxWidth = contentWidth / 3f
        summary.forEachIndexed { index, item ->
            val left = margin + index * boxWidth
            val p = paint(paleGreen); p.style = Paint.Style.FILL
            c.drawRect(left, summaryTop, left + boxWidth, summaryTop + summaryHeight, p)
            val b = paint(grid, 0.8f); b.style = Paint.Style.STROKE
            c.drawRect(left, summaryTop, left + boxWidth, summaryTop + summaryHeight, b)
            text(item.first, left + 4f, summaryTop + 5f, boxWidth.toInt() - 8, 8f, true, darkGreen, Layout.Alignment.ALIGN_CENTER)
            text(item.second, left + 4f, summaryTop + 22f, boxWidth.toInt() - 8, 9f, true, ink, Layout.Alignment.ALIGN_CENTER)
        }
        y = 190f
        drawTableHeader()
    }

    try {
        startPage()
        if (sorted.isEmpty()) {
            text("برای این دوره تراکنشی ثبت نشده است.", margin, y + 22f, contentWidth.toInt(), 12f, true, ink, Layout.Alignment.ALIGN_CENTER)
        } else {
            sorted.forEachIndexed { index, item ->
                if (y + 30f > 790f) {
                    footer()
                    document.finishPage(page!!)
                    page = null
                    pageNumber--
                    startPage()
                }
                val datePart = item.date.substringBefore(" ")
                val timePart = item.date.substringAfter(" ", "")
                val dateLabel = formatDisplayDate("$datePart 00:00", dateFormat).substringBefore(" ")
                val values = listOf(
                    (index + 1).toString(),
                    dateLabel,
                    timePart,
                    item.note.ifBlank { item.category },
                    item.category,
                    if (item.type == "درآمد") money(item.amount, currency) else "—",
                    if (item.type == "هزینه") money(item.amount, currency) else "—"
                )
                var x = pageWidth - margin
                values.forEachIndexed { i, value ->
                    val w = columnWidths[i]
                    x -= w
                    drawCell(x, y, w, 30f, value, bold = i == 0)
                }
                y += 30f
            }
        }
        footer()
        page?.let { document.finishPage(it); page = null }
        context.contentResolver.openOutputStream(uri)?.use { document.writeTo(it) }
            ?: throw Exception("امکان باز کردن فایل وجود ندارد.")
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        page?.let { document.finishPage(it) }
        document.close()
    }
}

@Composable
private fun BackupScreen(
    message: String,
    activeTheme: AppThemePreset,
    cardStylePreference: String = "متوسط",
    onCreateBackup: () -> Unit,
    onRestore: () -> Unit,
    onBack: () -> Unit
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
             .padding(horizontal = backupPadding),
        verticalArrangement = Arrangement.spacedBy(backupSpacing)
    ) {
        SettingsSubpageHeader("پشتیبان‌گیری", activeTheme, onBack)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, financeThemeShape(activeTheme, 20)),
            shape = financeThemeShape(activeTheme, 20),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.16f)),
            colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))
        ) {
            Column(
                modifier = Modifier.padding(backupPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "از اطلاعات مالی و تنظیمات برنامه یک فایل پشتیبان تهیه کن.",
                    color =LocalFinanceTextColor.current,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "فایل شامل تراکنش‌ها، حساب‌ها، دسته‌بندی‌ها، پس‌انداز، قرض و بدهی و تنظیمات شخصی‌سازی است.",
                    color =LocalFinanceTextColor.current
                )
                Text(
                    "پشتیبان فقط با انتخاب خودت ذخیره می‌شود. فایل را در محل امن نگه دار؛ ممکن است اطلاعات مالی خصوصی داشته باشد.",
                    color =LocalFinanceTextColor.current,
                    fontSize = 12.sp
                )
            }
        }

        Button(
            onClick = onCreateBackup,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = financeThemeShape(activeTheme, 16),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeTheme.primary,
                contentColor = financeThemeOnPrimary(activeTheme)
            )
        ) {
            Icon(Icons.Default.Backup, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ایجاد فایل پشتیبان", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { showConfirm = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = financeThemeShape(activeTheme, 16),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = financeThemeTextPrimary(activeTheme)
            ),
            border = BorderStroke(
                1.dp,
                financeThemeExpenseColor(activeTheme).copy(alpha = 0.75f)
            )
        ) {
            Icon(Icons.Default.Restore, contentDescription = null, tint = financeThemeExpenseColor(activeTheme))
            Spacer(Modifier.width(8.dp))
            Text("بازیابی اطلاعات از فایل", fontWeight = FontWeight.SemiBold)
        }

        if (message.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 14),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.28f)),
                colors = CardDefaults.cardColors(containerColor = activeTheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = activeTheme.primary)
                    Text(message, color =LocalFinanceTextColor.current)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
            shape = financeThemeShape(activeTheme, 20),
            border = BorderStroke(1.dp, financeThemeExpenseColor(activeTheme).copy(alpha = 0.30f)),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = financeThemeExpenseColor(activeTheme))
                Text(
                "مهم: بازیابی، اطلاعات فعلی را جایگزین می‌کند. قبل از ادامه، تاریخ و نام فایل را بررسی کن و اگر اطلاعات فعلی برایت مهم است، ابتدا یک نسخه پشتیبان جداگانه بگیر.",
                color =LocalFinanceTextColor.current
            )
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = activeTheme.surface,
            title = {
                Text(
                    "تأیید بازیابی",
                    color =LocalFinanceTextColor.current
                )
            },
            text = {
                Text(
                    "با انتخاب فایل، ابتدا اعتبار و سلامت پایگاه داده بررسی می‌شود. اگر فایل معتبر باشد، اطلاعات مالی فعلی با نسخه داخل فایل جایگزین خواهد شد. مطمئنی؟",
                    color =LocalFinanceTextColor.current
                )
            },
            confirmButton = {
                TextButton(
                    shape = financeThemeShape(activeTheme, 16),
                    onClick = {
                        showConfirm = false
                        onRestore()
                    }
                ) {
                    Text(
                        "ادامه",
                        color =LocalFinanceTextColor.current
                    )
                }
            },
            dismissButton = {
                TextButton(
                    shape = financeThemeShape(activeTheme, 16),
                    onClick = { showConfirm = false }
                ) {
                    Text(
                        "انصراف",
                        color =LocalFinanceTextColor.current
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
    val database = db.writableDatabase
    val databaseFile = File(database.path)

    // WAL را پیش از کپی به فایل اصلی منتقل می‌کنیم تا نسخه پشتیبان ناقص نباشد.
    database.rawQuery("PRAGMA wal_checkpoint(FULL)", null).use { cursor ->
        if (!cursor.moveToFirst() || cursor.getInt(0) != 0) {
            throw Exception("همگام‌سازی اطلاعات پایگاه داده انجام نشد؛ دوباره تلاش کن.")
        }
    }

    db.close()
    try {
        if (!databaseFile.exists() || databaseFile.length() < 100L) {
            throw Exception("فایل اصلی اطلاعات برنامه پیدا نشد یا خالی است.")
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

        // ابتدا ZIP کامل در حافظه ساخته و اعتبارسنجی می‌شود؛ سپس روی مقصد نوشته می‌شود.
        val archiveBuffer = java.io.ByteArrayOutputStream()
        ZipOutputStream(archiveBuffer).use { zip ->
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
                setProperty("databaseBytes", databaseFile.length().toString())
                setProperty("settingsCount", settings.stringPropertyNames().size.toString())
            }
            zip.putNextEntry(ZipEntry("backup-info.properties"))
            backupInfo.store(zip, "Finance App Backup Information")
            zip.closeEntry()
        }

        val archiveBytes = archiveBuffer.toByteArray()
        if (archiveBytes.isEmpty()) {
            throw Exception("ساخت فایل فشرده ناموفق بود.")
        }

        var hasDatabaseEntry = false
        var hasSettingsEntry = false
        ZipInputStream(java.io.ByteArrayInputStream(archiveBytes)).use { checkZip ->
            var entry = checkZip.nextEntry
            while (entry != null) {
                when (entry.name) {
                    "finance.db" -> {
                        val header = ByteArray(16)
                        val sqliteHeader = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
                        val headerIsComplete = runCatching {
                            java.io.DataInputStream(checkZip).readFully(header)
                            true
                        }.getOrDefault(false)
                        if (!headerIsComplete ||
                            !header.copyOfRange(0, sqliteHeader.size).contentEquals(sqliteHeader)
                        ) {
                            throw Exception("اطلاعات پایگاه داده برای پشتیبان‌گیری معتبر نیست.")
                        }
                        hasDatabaseEntry = true
                    }
                    "settings.properties" -> hasSettingsEntry = true
                }
                checkZip.closeEntry()
                entry = checkZip.nextEntry
            }
        }
        if (!hasDatabaseEntry || !hasSettingsEntry) {
            throw Exception("فایل پشتیبان کامل ساخته نشد.")
        }

        val output = context.contentResolver.openOutputStream(uri, "wt")
            ?: context.contentResolver.openOutputStream(uri, "w")
            ?: throw Exception("امکان نوشتن فایل در محل انتخاب‌شده وجود ندارد.")
        output.use {
            it.write(archiveBytes)
            it.flush()
        }

        if (archiveBytes.size < databaseFile.length()) {
            throw Exception("حجم فایل ذخیره‌شده کمتر از اطلاعات اصلی است.")
        }
    } finally {
        // FinanceDb در ادامه اجرای برنامه نیز قابل استفاده باقی می‌ماند.
        runCatching { db.writableDatabase }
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
                        val bytes = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(4096)
                        var copied = 0L
                        while (true) {
                            val count = zip.read(buffer)
                            if (count < 0) break
                            copied += count
                            if (copied > maxSettingsBytes) {
                                throw Exception("حجم تنظیمات داخل فایل بیش از حد مجاز است.")
                            }
                            bytes.write(buffer, 0, count)
                        }
                        settings.load(
                            java.io.ByteArrayInputStream(bytes.toByteArray())
                        )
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

if (!settingsFound) {
    tempDatabase.delete()
    throw Exception("بخش تنظیمات داخل فایل پشتیبان پیدا نشد.")
}

// تنظیمات را پیش از جایگزینی پایگاه داده اعتبارسنجی می‌کنیم تا فایل
// ناقص یا دست‌کاری‌شده باعث بازیابی نیمه‌کاره نشود.
val restoredPreferences = mutableMapOf<String, Any>()
try {
    settings.stringPropertyNames().forEach { key ->
        val value = settings.getProperty(key) ?: return@forEach
        val separator = value.indexOf('|')
        if (separator <= 0) {
            throw Exception("ساختار یکی از تنظیمات فایل پشتیبان معتبر نیست.")
        }
        val type = value.substring(0, separator)
        val content = value.substring(separator + 1)
        val parsed: Any = when (type) {
            "S" -> content
            "B" -> when (content) {
                "true" -> true
                "false" -> false
                else -> throw Exception("مقدار یکی از تنظیمات بولی معتبر نیست.")
            }
            "I" -> content.toIntOrNull()
                ?: throw Exception("مقدار عددی یکی از تنظیمات معتبر نیست.")
            "L" -> content.toLongOrNull()
                ?: throw Exception("مقدار عددی یکی از تنظیمات معتبر نیست.")
            "F" -> content.toFloatOrNull()?.takeIf { it.isFinite() }
                ?: throw Exception("مقدار اعشاری یکی از تنظیمات معتبر نیست.")
            else -> throw Exception("نوع یکی از تنظیمات فایل پشتیبان پشتیبانی نمی‌شود.")
        }
        restoredPreferences[key] = parsed
    }
} catch (error: Exception) {
    tempDatabase.delete()
    throw error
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
    restoredPreferences.forEach { (key, value) ->
        when (value) {
            is String -> editor.putString(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
        }
    }

    if (!editor.commit()) {
        throw Exception("پایگاه داده بازیابی شد، اما ذخیره تنظیمات ناموفق بود.")
    }
}
internal fun smartSupportDestination(question: String): String? {
    val normalized = question
        .trim()
        .lowercase()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('ؤ', 'و')
        .replace('ئ', 'ی')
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
        hasAny("تغییر نام برنامه", "اسم برنامه", "نام برنامه") -> "تنظیمات"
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
            "پیامک تکراری", "ثبت دوباره تراکنش", "دو بار ثبت شدن پیامک", "مجوز پیامک", "اجازه پیامک", "پیامک دسترسی ندارد",
            "پیامک بانکی کار نمی کنه", "تراکنش خودکار ثبت نمیشه", "پیامک رو دریافت نمی کنه",
            "مبلغ پیامک اشتباهه", "پیامک تکراری ثبت شد", "چرا پیامک دوبار ثبت شد"
        ) -> "تنظیم پیامک بانک‌ها"

        hasAny(
            "پیامک", "اس ام اس", "sms", "قانون بانک", "تشخیص بانک",
            "پیام بانک", "ثبت خودکار پیامک", "پیامک بانکی"
        ) -> "تنظیم پیامک بانک‌ها"

        hasAny(
            "دسته بندی", "دسته‌بندی", "گروه هزینه", "گروه درآمد",
            "دسته جدید", "دسته سفارشی", "ساخت گروه", "گروه بندی", "رنگ و آیکون دسته", "دسته اضافه کنم", "دسته بندی جدید", "دسته هزینه جدید", "دسته درآمد جدید", "آیکون دسته", "گروه درآمد جدید", "گروه هزینه جدید", "دسته درآمد بسازم", "دسته هزینه بسازم",
            "رنگ دسته", "ویرایش دسته", "حذف دسته"
        ) -> "دسته‌بندی‌ها"

        hasAny(
            "تطبیق موجودی", "موجودی واقعی", "موجودی ثبت شده", "موجودی ثبت‌شده",
            "موجودی با بانک یکی نیست", "موجودی حساب اشتباه", "اختلاف موجودی",
            "موجودی کیف پول", "مانده حساب", "موجودی نقدی", "پول نقد", "موجودی اولیه", "اصلاح موجودی", "موجودی اشتباه", "موجودی بانکمو اصلاح کنم",
            "بانک", "حساب بانکی", "موجودی حساب", "اضافه کردن حساب",
            "افزودن حساب", "شماره حساب", "حساب جدید", "کارت بانکی", "حساب نقدی"
        ) -> "مدیریت بانک‌ها"

        hasAny(
            "مرکز اعلان", "اعلان های برنامه", "زنگوله برنامه", "اعلان گوشی", "هشدارهای برنامه", "اعلان‌های برنامه", "اعلان های خوانده نشده", "اعلان‌های خوانده نشده", "پیام های برنامه",
            "پیام‌های برنامه", "اعلان خوانده نشده", "اعلان ها کجاست", "زنگوله",
            "اعلان جدید", "پیام جدید برنامه"
        ) -> "مرکز اعلان‌ها"

        hasAny(
            "هشدار", "اعلان بودجه", "درصد هشدار", "آلارم",
            "اعلان مالی", "اخطار هزینه", "وقتی خرج زیاد شد",
            "خبرم کن", "هشدار مصرف", "لرزش هشدار", "صدای اعلان", "اعلان با صدا", "اعلان بدون صدا", "هشدار نزدیک سقف", "هشدار صد درصد",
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
            "گزارش درآمدها", "گزارش روزانه", "گزارش ماه", "فایل pdf", "پی دی اف بگیرم", "گزارش ذخیره کنم", "گزارش هفتگی", "ذخیره گزارش در گوشی"
        ) -> "گزارش‌ها و PDF"

        hasAny(
            "پشتیبان", "بکاپ", "backup", "ذخیره اطلاعات", "کپی اطلاعات", "انتقال به گوشی جدید", "فایل بکاپ", "بازیابی اطلاعات",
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
        ) -> "تنظیمات"

        hasAny(
            "جستجو", "تاریخچه", "تراکنش های قبلی", "سوابق",
            "تراکنش قبلی", "پیدا کردن تراکنش", "فیلتر تراکنش",
            "تراکنش تکراری", "تراکنش اشتباه", "پیدا کردن پرداخت", "پیدا کردن واریز",
            "ویرایش تراکنش", "حذف تراکنش", "پاک کردن تراکنش",
            "تراکنشم کجاست", "تراکنش امروز", "هزینه های امروز", "درآمدهای امروز", "فیلتر تاریخ", "جستجوی مبلغ", "تراکنش دیروز", "تراکنش دیروز", "تراکنش با مبلغ مشخص",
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
            "هزینه روزانه", "پول از حسابم کم شد", "ثبت خرید", "ثبت قبض", "پرداخت قبض", "هزینه با کارت", "پرداخت جدید",
            "خرید روزانه", "هزینه نقدی", "خرج نقدی", "پرداخت با کارت", "هزینه متفرقه", "پول خرج کردم"
        ) -> "ثبت هزینه"

        else -> null
    }
}

private fun smartSupportAnswer(destination: String): String = when (destination) {
    "خانه" -> "برای دیدن نمای کلی و میانبرهای اصلی، گزینه «خانه» را از منوی کناری انتخاب کن. از کارت‌های صفحه اصلی یا منوی کناری می‌توانی به بخش‌های مختلف بروی."
    "تنظیمات" -> "از منوی کناری، بخش «تنظیمات» را باز کن. تنظیمات ظاهر، انتخاب آیکون و حالت روشن، تیره یا پیش‌فرض دستگاه را از همان بخش انجام بده. نام برنامه همیشه «مدیریت مالی» است و قابل تغییر نیست."
    "پشتیبانی هوشمند" -> "من دستیار راهنمای مدیریت مالی هستم و پاسخ‌ها را بر اساس امکانات واقعی همین برنامه می‌دهم. می‌توانی درباره ثبت درآمد و هزینه، پیامک بانک‌ها، حساب‌ها، بودجه و هشدارها، پس‌انداز، قرض و بدهی، گزارش PDF و تنظیمات سؤال کنی. اگر پاسخ به صفحه‌ای از برنامه مربوط باشد، دکمه «مشاهده بخش مرتبط» را می‌بینی و مستقیم وارد همان قسمت می‌شوی. این نسخه از موتور راهنمای آفلاین استفاده می‌کند و به سرور هوش مصنوعی آنلاین وصل نیست؛ برای پیگیری انسانی هم می‌توانی از تلگرام @Hajafary کمک بگیری."
    "ماشین‌حساب" -> "از صفحه اصلی یا منوی کناری ماشین‌حساب را باز کن. عددها و عملگرها را وارد کن؛ محاسبات و تاریخچه محاسبه‌ها در همان بخش در دسترس‌اند."
    "پس‌انداز" -> "برای شروع، در بخش پس‌انداز هدفی با نام و مبلغ موردنظر بساز. برای افزایش موجودی، واریز و برای کم‌کردن آن، برداشت ثبت کن. در صفحه هدف، موجودی فعلی، مبلغ باقی‌مانده و درصد پیشرفت را بررسی کن."
    "قرض و بدهی" -> "در بخش قرض و بدهی، مورد جدید بساز و مشخص کن پول را قرض داده‌ای یا گرفته‌ای. مبلغ، شخص و توضیحات را ثبت کن؛ هنگام پس‌دادن یا دریافت پول، پرداخت یا دریافت مربوط را ثبت کن تا مانده و سوابق هر مورد قابل پیگیری باشد."
    "تنظیم پیامک بانک‌ها" -> "برای راه‌اندازی درست پیامک بانکی این مراحل را انجام بده:\n۱. دریافت پیامک را در بالای همین صفحه روشن کن.\n۲. بانک را ثبت کن و نام بانک و شناسه فرستنده را دقیقاً مطابق پیامک واقعی وارد کن.\n۳. نمونه برداشت و نمونه واریز را جداگانه آزمایش کن تا نوع تراکنش اشتباه تشخیص داده نشود.\n۴. واحد مبلغ را درست انتخاب کن؛ مبلغ ریالی باید با واحد ریال و مبلغ تومانی با واحد تومان تنظیم شود.\n۵. اگر پیامک شامل مانده حساب است، عبارت «موجودی» یا «مانده» را در فیلد مربوط وارد کن.\n۶. نتیجه آزمایش را بررسی کن و فقط وقتی بانک و مبلغ و نوع تراکنش درست تشخیص داده شد، ثبت نهایی را بزن.\n\nاگر هنوز کار نکرد، نام بانک و نتیجه آزمایش را بفرست تا مرحله‌به‌مرحله بررسی کنیم. متن خام پیامک در دیتابیس برنامه ذخیره نمی‌شود."
    "مرکز اعلان‌ها" -> "مرکز اعلان‌ها رویدادهای داخل برنامه مثل ثبت یا ویرایش تراکنش و تغییرات مالی را نگه می‌دارد. اعلان گوشی فقط برای «هشدار بودجه» فرستاده می‌شود؛ بقیه رویدادها را از همین مرکز داخل برنامه ببین. برای دریافت هشدار بودجه، مجوز اعلان اندروید باید برای مدیریت مالی فعال باشد."
    "دسته‌بندی‌ها" -> "در بخش دسته‌بندی‌ها می‌توانی گروه‌های درآمد و هزینه را ببینی، دسته جدید بسازی و برای دسته‌های سفارشی نام، رنگ و آیکون انتخاب کنی. برای اصلاح یا حذف، دسته موردنظر را باز کن."
    "مدیریت بانک‌ها" -> "از منوی برنامه وارد مدیریت بانک‌ها شو. برای افزودن حساب، گزینه افزودن را بزن و نام بانک یا حساب نقدی و اطلاعات خواسته‌شده را ثبت کن. برای اصلاح، حساب را باز کن و ویرایش را بزن. اگر موجودی برنامه با موجودی واقعی بانک یا پول نقدت فرق دارد، موجودی واقعی را بررسی و مانده ثبت‌شده را اصلاح کن؛ قبل از اصلاح، تراکنش‌های اخیر همان حساب را هم مرور کن تا اختلاف دوباره ایجاد نشود."
    "تنظیم هشدارها" -> "برای دریافت اعلان گوشی، هشدار بودجه را در بخش «تنظیم هشدارها» فعال کن و درصد آستانه موردنظرت را ذخیره کن. مجوز اعلان اندروید هم باید برای مدیریت مالی روشن باشد. سایر رویدادها در مرکز اعلان‌های داخل برنامه می‌مانند و اعلان جداگانه گوشی ندارند."
    "بودجه‌بندی" -> "در بخش بودجه‌بندی، دسته هزینه و ماه موردنظر را انتخاب کن و سقف بودجه را ثبت کن. در ادامه مقدار خرج‌شده و باقی‌مانده هر دسته را بررسی کن؛ هشدارهای نزدیک‌شدن به سقف را نیز از تنظیم هشدارها مدیریت کن."
    "گزارش‌ها و PDF" -> "بازه و اطلاعات گزارش را انتخاب کن و خروجی PDF بگیر. هنگام ذخیره، پوشه مقصد را مشخص کن."
    "پشتیبان‌گیری" -> "از بخش پشتیبان‌گیری، نسخه پشتیبان دستی تهیه کن و فایل را در محل امن نگه دار. پیش از بازیابی، مطمئن شو فایل متعلق به همین برنامه و نسخه قابل پشتیبانی است."
    "قفل بخش‌های خصوصی" -> "ابتدا رمز چهاررقمی بخش‌های خصوصی را تنظیم کن؛ سپس فقط بخش‌هایی را که می‌خواهی محافظت شوند انتخاب کن."
    "شخصی‌سازی" -> "در تنظیمات، ظاهر برنامه را روی روشن، تیره یا پیش‌فرض دستگاه قرار بده. پیش‌فرض دستگاه فقط بین دو تم روشن و تیره جابه‌جا می‌شود. آیکون و چیدمان صفحه اصلی نیز از تنظیمات قابل تغییرند؛ نام برنامه ثابت است."
    "جستجو و تاریخچه" -> "در جستجو و تاریخچه، تراکنش‌ها را با فیلترهایی مثل نوع، مبلغ، تاریخ، بانک و دسته‌بندی محدود کن و سوابق را بررسی کن."
    "ثبت درآمد" -> "ثبت درآمد را باز کن، مبلغ و دسته‌بندی را وارد کن، تاریخ و توضیحات لازم را مشخص کن و ذخیره بزن. اگر پول نقد دریافت کرده‌ای، حساب نقدی را انتخاب کن."
    "ثبت هزینه" -> "ثبت هزینه را باز کن، مبلغ و دسته‌بندی مناسب را انتخاب کن و پس از بررسی تاریخ، حساب پرداخت و توضیحات، تراکنش را ذخیره کن."
    else -> "موضوع موردنظر را از آموزش‌های پایین انتخاب کن تا راهنمای مرحله‌به‌مرحله آن را ببینی."
}

@Composable
private fun SmartSupportScreen(
    activeTheme: AppThemePreset,
    offlineAssistant: OfflineAiAssistant,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var aiBusy by remember { mutableStateOf(false) }
    var aiStatus by remember { mutableStateOf("راهنمای آفلاین مدیریت مالی آماده است.") }
    var showFaq by remember { mutableStateOf(false) }
    var supportMode by remember { mutableStateOf("landing") }
    var showOnlineNotice by remember { mutableStateOf(false) }
    var showChatMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }
    val supportPrefs = remember { context.getSharedPreferences("smart_support_chat", Context.MODE_PRIVATE) }
    var conversationTitle by remember { mutableStateOf(supportPrefs.getString("active_title", "گفت‌وگوی جدید") ?: "گفت‌وگوی جدید") }
    var renameText by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            runCatching {
                val saved = org.json.JSONArray(supportPrefs.getString("messages", "[]") ?: "[]")
                for (index in 0 until saved.length()) {
                    val item = saved.getJSONObject(index)
                    add(item.getString("question") to item.getString("answer"))
                }
            }
        }
    }
    val archivedConversations = remember {
        mutableStateListOf<String>().apply {
            runCatching {
                val saved = org.json.JSONArray(supportPrefs.getString("archived_conversations", "[]") ?: "[]")
                for (index in 0 until saved.length()) add(saved.getString(index))
            }
        }
    }
    val messageScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        if (messages.isNotEmpty()) {
            val previous = org.json.JSONObject().put("title", conversationTitle).put("messages", org.json.JSONArray().also { array -> messages.forEach { (question, answer) -> array.put(org.json.JSONObject().put("question", question).put("answer", answer)) } })
            archivedConversations.add(0, previous.toString()); messages.clear()
        }
        conversationTitle = "گفت‌وگوی جدید"; supportMode = "landing"
        if (supportPrefs.getBoolean("sms_support_entry", false) &&
            !supportPrefs.getBoolean("sms_support_notice_seen", false)
        ) {
            messages.add("__sms_support_notice__" to "به پشتیبانی مراجعه کنید")
            supportPrefs.edit().putBoolean("sms_support_notice_seen", true).apply()
            supportMode = "chat"
            showFaq = false
        }
        supportPrefs.edit().remove("sms_support_entry").apply()
        runCatching { offlineAssistant.startNewConversation() }
    }

    BackHandler(enabled = supportMode == "chat" || supportMode == "archive") {
        supportMode = "landing"
        showFaq = true
        showArchived = false
    }

    LaunchedEffect(messages.toList(), conversationTitle) {
        val saved = org.json.JSONArray()
        messages.forEach { (question, answer) ->
            saved.put(org.json.JSONObject().put("question", question).put("answer", answer))
        }
        supportPrefs.edit()
            .putString("messages", saved.toString())
            .putString("active_title", conversationTitle)
            .apply()
    }

    LaunchedEffect(archivedConversations.toList()) {
        val saved = org.json.JSONArray()
        archivedConversations.forEach { saved.put(it) }
        supportPrefs.edit().putString("archived_conversations", saved.toString()).apply()
    }

    LaunchedEffect(messages.size) {
        // Wait for the new message to be measured before scrolling to the true bottom.
        androidx.compose.runtime.withFrameNanos { }
        messageScrollState.animateScrollTo(messageScrollState.maxValue)
    }

    data class HelpItem(
        val category: String,
        val title: String,
        val answer: String
    )

    val helpItems = listOf(
        HelpItem("شروع کار", "آموزش کامل استفاده از برنامه", """راهنمای کامل مدیریت مالی از اولین ورود تا استفاده روزمره

مرحله ۱ ـ ورود و آشنایی با صفحه اصلی
۱. پس از بازکردن برنامه، صفحه خانه نمای کلی و میانبرهای اصلی را نشان می‌دهد.
۲. برای ورود سریع، کارت یا میانبر بخش موردنظر را لمس کن؛ برای دیدن همه امکانات، منوی کناری را باز کن.
۳. برای برگشت از هر بخش از فلش بازگشت یا گزینه خانه استفاده کن.

مرحله ۲ ـ تنظیم اولیه برنامه
۱. از منوی کناری وارد «تنظیمات» و سپس «تنظیمات عمومی» شو.
۲. واحد پول، قالب تاریخ و در صورت تمایل صفحه شروع برنامه را انتخاب کن.
۳. از بخش «ظاهر برنامه» تم روشن یا تیره و آیکون دلخواه را انتخاب کن.

مرحله ۳ ـ ساخت حساب بانکی یا نقدی
۱. وارد «مدیریت بانک‌ها» شو و گزینه «افزودن حساب» را بزن.
۲. نام بانک یا حساب نقدی، شماره حساب در صورت نیاز و موجودی اولیه را وارد کن.
۳. موجودی اولیه را مطابق مانده واقعی در زمان شروع ثبت کن تا بعداً اختلاف حساب ایجاد نشود.

مرحله ۴ ـ آماده‌کردن دسته‌بندی‌ها
۱. بخش «دسته‌بندی‌ها» را باز کن و دسته‌های درآمد و هزینه را مرور کن.
۲. اگر دسته دلخواهت وجود ندارد، دسته جدید بساز و نوع، نام، رنگ و آیکون آن را انتخاب کن.

مرحله ۵ ـ راه‌اندازی پیامک بانکی
۱. وارد «تنظیم پیامک بانک‌ها» شو و دریافت پیامک را فعال کن؛ مجوز پیامک اندروید نیز باید صادر شده باشد.
۲. گزینه افزودن بانک را باز کن و نام بانک و شناسه یا کلیدواژه فرستنده را مطابق پیامک واقعی بنویس.
۳. نمونه برداشت و نمونه واریز را جداگانه ثبت و آزمایش کن؛ نوع تراکنش و مبلغ استخراج‌شده را با متن نمونه مقایسه کن.
۴. واحد مبلغ را درست انتخاب کن و اگر پیامک مانده حساب دارد، کلیدواژه موجودی را وارد کن.
۵. فقط وقتی نتیجه هر دو آزمایش درست است، ثبت نهایی را انجام بده.

مرحله ۶ ـ بررسی پیامک‌های دریافت‌شده
۱. پس از رسیدن پیامک از بانکی که قانونش ثبت شده، وارد «پیامک‌های دریافتی» شو.
۲. بانک، نوع تراکنش، مبلغ و تاریخ را بررسی کن و مورد درست را برای ثبت در تراکنش‌ها تکمیل کن.
۳. برای جلوگیری از ثبت تکراری، قبل از ثبت دوباره همان تاریخ و مبلغ را در جستجو و تاریخچه بررسی کن.

مرحله ۷ ـ ثبت دستی درآمد و هزینه
۱. برای دریافت پول «ثبت درآمد» و برای پرداخت «ثبت هزینه» را باز کن.
۲. مبلغ، دسته‌بندی، تاریخ و حساب مربوط را انتخاب کن و در صورت نیاز توضیحات بنویس.
۳. قبل از ذخیره، مبلغ و نوع تراکنش را یک بار دیگر کنترل کن.

مرحله ۸ ـ جستجو، ویرایش و حذف
۱. در «جستجو و تاریخچه» می‌توانی تراکنش‌ها را بر اساس نوع، تاریخ، مبلغ یا دسته پیدا کنی.
۲. برای اصلاح، جزئیات همان تراکنش را باز و ویرایش را انتخاب کن.
۳. حذف را فقط وقتی انجام بده که از انتخاب مورد درست مطمئن هستی.

مرحله ۹ ـ بودجه و هشدارها
۱. در «بودجه‌بندی» برای دسته‌های موردنظرت سقف هزینه تعیین کن.
۲. از «تنظیم هشدارها» درصد هشدار بودجه را فعال و ذخیره کن.
۳. اعلان گوشی فقط برای هشدار بودجه نمایش داده می‌شود؛ بقیه رویدادها در مرکز اعلان‌های داخل برنامه می‌مانند.

مرحله ۱۰ ـ پس‌انداز، قرض و بدهی
۱. در بخش «پس‌انداز» هدف بساز و واریز یا برداشت‌های جدید را جداگانه ثبت کن.
۲. در «قرض و بدهی» مشخص کن پول را قرض داده‌ای یا گرفته‌ای و پرداخت‌ها یا دریافت‌های بعدی را ثبت کن.

مرحله ۱۱ ـ گزارش‌ها و نمودارها
۱. از بخش گزارش‌ها و نمودارها بازه زمانی موردنظر را انتخاب و درآمد، هزینه و روندها را بررسی کن.
۲. برای نگهداری یا اشتراک‌گذاری، گزارش PDF تهیه کن.

مرحله ۱۲ ـ امنیت، پشتیبان‌گیری و تنظیمات تکمیلی
۱. از «قفل بخش‌های خصوصی» برای حفاظت از قسمت‌های پشتیبانی‌شده استفاده کن.
۲. از «پشتیبان‌گیری و بازیابی» مرتب نسخه پشتیبان بساز و فایل آن را در محل امن نگه دار.
۳. برای تغییرات ظاهری، تنظیمات عمومی، لوگوهای بانک‌ها و ارتباط با سازنده به بخش تنظیمات برگرد.

این راهنما به قرض و بدهی ختم نمی‌شود؛ گزارش‌ها، امنیت، پشتیبان‌گیری و تنظیمات تکمیلی را هم پوشش می‌دهد."""),
        HelpItem("تراکنش‌ها", "ثبت درآمد", "آموزش کامل ثبت درآمد\n۱. از صفحه اصلی یا منوی کناری وارد «ثبت درآمد» شو.\n۲. مبلغ دریافتی را با دقت وارد کن و واحدی را که برنامه در فرم نشان می‌دهد بررسی کن.\n۳. دسته‌بندی متناسب مثل حقوق، هدیه یا سایر را انتخاب کن؛ اگر دسته مناسب نداری، ابتدا از بخش دسته‌بندی‌ها یک دسته درآمد بساز.\n۴. تاریخ دریافت را بررسی کن و در صورت نیاز توضیحی مثل نام پرداخت‌کننده یا علت دریافت بنویس.\n۵. حساب مقصد را انتخاب کن؛ برای پول نقد، حساب نقدی را برگزین.\n۶. پیش از ذخیره، مبلغ، تاریخ، دسته و حساب را دوباره بررسی کن و ثبت را بزن.\n۷. پس از ثبت، به فهرست تراکنش‌ها برگرد و مطمئن شو درآمد یک بار و با مبلغ درست اضافه شده است. اگر اشتباه بود، از جستجو و تاریخچه همان تراکنش را ویرایش کن."),
        HelpItem("تراکنش‌ها", "ثبت هزینه", "آموزش کامل ثبت هزینه\n۱. از خانه یا منوی کناری «ثبت هزینه» را باز کن.\n۲. مبلغ پرداخت‌شده را وارد کن و تعداد صفرها را دوباره بررسی کن.\n۳. دسته درست مثل خوراک، حمل‌ونقل یا سایر را انتخاب کن.\n۴. تاریخ واقعی پرداخت را بررسی کن.\n۵. حسابی را که پول از آن خارج شده انتخاب کن؛ اگر نقدی پرداخت کرده‌ای، حساب نقدی را بزن.\n۶. در صورت نیاز شرح خرید، فروشگاه یا توضیح کوتاه را بنویس.\n۷. قبل از ذخیره مبلغ، دسته، تاریخ و حساب را کنترل کن و ثبت را بزن.\n۸. در فهرست تراکنش‌ها نتیجه را بررسی کن. برای اصلاح مورد ثبت‌شده، از جستجو و تاریخچه آن را پیدا و ویرایش کن؛ برای حذف، قبل از تأیید مطمئن شو همان تراکنش را انتخاب کرده‌ای."),
        HelpItem("تراکنش‌ها", "جستجو و تاریخچه", "آموزش جستجو و تاریخچه\n۱. از منوی برنامه «جستجو و تاریخچه» یا فهرست تراکنش‌ها را باز کن.\n۲. ابتدا نوع موردنظر را مشخص کن: همه، درآمد یا هزینه.\n۳. اگر تراکنش را پیدا نمی‌کنی، بازه تاریخ را محدود کن و مبلغ یا دسته‌بندی را بررسی کن؛ در صورت وجود فیلتر حساب یا بانک، حساب درست را انتخاب کن.\n۴. نتیجه‌ها را با تاریخ، مبلغ و شرح مقایسه کن تا مورد مشابه را اشتباه نگیری.\n۵. برای اصلاح، همان ردیف را باز کن و گزینه ویرایش را انتخاب کن؛ پس از تغییر، ذخیره کن.\n۶. برای حذف، مورد درست را بازبینی کن و فقط پس از اطمینان تأیید حذف را بزن. حذف را با ویرایش اشتباه نگیر؛ اگر درباره یک تراکنش شک داری، ابتدا جزئیاتش را بررسی کن."),
        HelpItem("حساب‌ها", "مدیریت بانک‌ها", "آموزش مدیریت حساب‌ها\n۱. از منوی کناری «مدیریت بانک‌ها» را باز کن.\n۲. برای ساخت حساب، گزینه افزودن حساب را انتخاب کن؛ نوع بانک یا حساب نقدی را مشخص کن و نام و اطلاعاتی را که فرم می‌خواهد وارد کن.\n۳. موجودی اولیه را مطابق مانده واقعی در زمان شروع ثبت کن؛ اگر از قبل تراکنش‌ها را وارد کرده‌ای، مراقب ثبت دوباره موجودی باش.\n۴. ذخیره را بزن و بررسی کن حساب در فهرست نمایش داده شود.\n۵. برای اصلاح، کارت همان حساب را باز کن و گزینه ویرایش را بزن؛ اطلاعات حساب‌های دیگر را تغییر نده.\n۶. اگر مانده برنامه با بانک فرق دارد، اول تراکنش‌های اخیر، تراکنش تکراری یا ثبت‌نشده و واحد ریال/تومان را بررسی کن؛ سپس مانده را اصلاح کن.\nنکته: افزودن حساب بانکی با ساخت قانون خواندن پیامک متفاوت است؛ برای تشخیص پیامک باید جداگانه تنظیم پیامک بانک‌ها را انجام بدهی."),
        HelpItem("حساب‌ها", "تنظیم پیامک بانک‌ها", "آموزش کامل ساخت قانون پیامک برای هر بانک\n۱. از منوی کناری وارد «تنظیم پیامک بانک‌ها» شو.\n۲. فرم «افزودن بانک» را جدا از کارت‌های بانک‌های ثبت‌شده باز کن.\n۳. نام بانک را وارد کن و کلیدواژه فرستنده را دقیقاً مطابق نام یا شناسه‌ای بنویس که در پیامک واقعی دیده می‌شود.\n۴. کلمات تشخیص واریز و برداشت را بر اساس متن واقعی پیامک وارد کن؛ واژه‌ای را انتخاب کن که در پیامک‌های همان بانک ثابت است.\n۵. واحد مبلغ را درست تعیین کن: اگر متن پیامک ریال است «ریال» و اگر از ابتدا تومان است «تومان».\n۶. اگر پیامک شامل مانده حساب است، عبارت‌هایی مثل «موجودی» یا «مانده» را در فیلد مربوط قرار بده تا با مبلغ تراکنش اشتباه نشود.\n۷. الگوی استخراج مبلغ و بخش‌های شروع/پایان را فقط مطابق نمونه واقعی همان بانک تنظیم کن.\n۸. متن یک پیامک نمونه را در قسمت آزمایش وارد کن و نتیجه تشخیص مبلغ، نوع تراکنش و بانک را بررسی کن. تا وقتی نتیجه درست نیست، بانک را ثبت نهایی نکن؛ کلیدواژه‌ها و الگو را اصلاح و دوباره آزمایش کن.\n۹. پس از ثبت موفق، بانک باید در فهرست بانک‌های ثبت‌شده ظاهر شود. از کارت همان بانک کلید فعال‌سازی مستقل و «مدیریت تنظیمات» را برای ویرایش همان قانون استفاده کن.\n۱۰. برای تغییر قانون یک بانک، کارت همان بانک را باز کن؛ تنظیمات بانک‌های دیگر را دست‌کاری نکن.\nنکته: همیشه با چند پیامک واقعی شامل واریز و برداشت آزمایش کن؛ یک نمونه به‌تنهایی همه حالت‌ها را پوشش نمی‌دهد."),
        HelpItem("حساب‌ها", "چرا پیامک بانکی ثبت نمی‌شود؟", "عیب‌یابی مرحله‌به‌مرحله\n۱. بررسی کن کلید اصلی تشخیص پیامک در تنظیمات برنامه روشن باشد و مجوز دریافت پیامک در تنظیمات اندروید صادر شده باشد.\n۲. در فهرست بانک‌های ثبت‌شده، مطمئن شو کلید همان بانک روشن است.\n۳. کلیدواژه فرستنده را دقیقاً با نام یا شناسه فرستنده پیامک واقعی مقایسه کن؛ فاصله یا تفاوت نوشتاری ممکن است مانع تشخیص شود.\n۴. کلمات واریز و برداشت را با متن پیامک تطبیق بده و مطمئن شو پیامک نمونه واقعاً شامل آن واژه است.\n۵. واحد ریال یا تومان و الگوی استخراج مبلغ را بررسی کن؛ مبلغ پیامک ریالی باید با قانون ریال پردازش شود و مبلغ تومانی نباید دوباره تقسیم شود.\n۶. متن نمونه را در آزمایش پیامک وارد کن. اگر مبلغ یا نوع اشتباه است، قبل از ذخیره قانون، کلیدواژه و الگو را اصلاح کن.\n۷. اگر آزمایش درست است ولی پیامک جدید ثبت نمی‌شود، مجوز اندروید، کلید کلی تشخیص و فعال‌بودن قانون بانک را دوباره بررسی کن."),
        HelpItem("حساب‌ها", "چرا مبلغ ریال به‌جای تومان ثبت می‌شود؟", "برای تبدیل درست، واحدی را انتخاب کن که در خود پیامک نوشته شده است. اگر پیامک مبلغ را به ریال می‌فرستد، قانون را روی «ریال» بگذار تا برنامه آن را به تومان تبدیل کند. اگر پیامک از ابتدا تومان است، «تومان» را انتخاب کن و مبلغ را بدون تقسیم اضافه ثبت کن. نمونه پیامک را در آزمایش وارد کن و عدد خروجی را با محاسبه دستی مقایسه کن؛ تفاوت ریال و تومان معمولاً یک صفر است."),
        HelpItem("حساب‌ها", "چرا موجودی حساب به‌جای مبلغ تراکنش ثبت می‌شود؟", "بعضی پیامک‌ها مبلغ تراکنش و موجودی نهایی را کنار هم دارند. در تنظیمات همان بانک، فیلد کلیدواژه موجودی را با عبارتی که قبل از مانده حساب می‌آید پر کن؛ مثلاً «موجودی» یا «مانده». سپس پیامک نمونه را آزمایش کن و خروجی مبلغ تراکنش را با عدد قبل از عبارت موجودی مقایسه کن، نه با مانده نهایی حساب. اگر قالب پیامک بانک فرق می‌کند، قانون همان بانک را ویرایش کن و بانک‌های دیگر را تغییر نده."),
        HelpItem("حساب‌ها", "چرا پیامک دوبار ثبت می‌شود؟", "ابتدا در تاریخچه، دو مورد مشکوک را از نظر مبلغ، تاریخ، ساعت، حساب و شرح مقایسه کن. ممکن است یک پیامک دوباره دریافت شده باشد یا تراکنش را قبلاً دستی ثبت کرده باشی. از واردکردن دوباره همان پیامک یا ثبت دستی مجدد خودداری کن. اگر دو تراکنش واقعاً یکسان‌اند، جزئیات هر دو را بررسی کن و فقط مورد تکراری را حذف کن. اگر این اتفاق برای پیامک‌های جدید مرتب تکرار می‌شود، نمونه پیامک و نام بانک را برای بررسی قانون تشخیص نگه دار."),
        HelpItem("حساب‌ها", "چرا خرید اینترنت بلو هزینه تشخیص داده نمی‌شود؟", "قانون بانک بلو را از کارت همان بانک با «مدیریت تنظیمات» باز کن. در کلمات تشخیص هزینه، واژه «خرید» را قرار بده و مطمئن شو کلیدواژه فرستنده با پیامک واقعی بلو مطابقت دارد. واحد مبلغ را از روی متن پیامک تعیین کن؛ اگر مبلغ ریال است «ریال» و اگر تومان است «تومان» را انتخاب کن. متن نمونه خرید را در آزمایش وارد کن و بررسی کن مبلغ و نوع خروجی هزینه باشد. اگر همچنان تشخیص نمی‌دهد، متن واقعی پیامک را بدون اطلاعات حساس در تنظیم الگو مقایسه کن."),
        HelpItem("حساب‌ها", "قرض و بدهی", "راهنمای ثبت قرض یا بدهی\n۱. از منوی کناری «قرض و بدهی» را باز کن.\n۲. مورد جدید بساز و نوع رابطه را مشخص کن: پولی که به دیگری قرض داده‌ای یا پولی که از دیگری گرفته‌ای.\n۳. نام شخص، مبلغ اولیه و توضیح کوتاه را وارد کن؛ تاریخ و جهت بدهی را بررسی کن.\n۴. ذخیره را بزن و مطمئن شو مورد در فهرست ظاهر شده است.\n۵. هر بار بخشی از پول را پس دادی یا دریافت کردی، همان پرونده را باز کن و پرداخت/دریافت جدید ثبت کن؛ مورد تازه‌ای برای همان بدهی نساز.\n۶. مانده باقی‌مانده و سوابق را در پرونده بررسی کن. مبلغ پرداختی را بیشتر از مانده ثبت نکن و قبل از تسویه کامل، جمع پرداخت‌ها را کنترل کن."),
        HelpItem("برنامه‌ریزی", "پس‌انداز", "آموزش کامل هدف پس‌انداز\n۱. از منوی برنامه بخش «پس‌انداز» را باز کن.\n۲. گزینه ساخت هدف جدید را بزن و نامی روشن مثل خرید وسیله یا هزینه سفر وارد کن.\n۳. مبلغ هدف و مبلغ اولیه ذخیره‌شده را با دقت وارد و ذخیره کن.\n۴. کارت هدف، موجودی فعلی، مبلغ باقی‌مانده و درصد پیشرفت را نشان می‌دهد.\n۵. هر بار پولی کنار گذاشتی، روی همان هدف «ثبت مبلغ» را بزن؛ مبلغ واریزی جدید را وارد و ثبت کن تا به موجودی قبلی اضافه شود، نه اینکه جایگزین آن شود.\n۶. اگر از پس‌انداز پول برداشتی، عملیات برداشت را برای همان هدف ثبت کن تا موجودی و پیشرفت به‌روز شود.\n۷. پیش از ثبت هر واریز یا برداشت، هدف درست و مبلغ را کنترل کن و تاریخچه را برای پیگیری تغییرات مرور کن."),
        HelpItem("برنامه‌ریزی", "بودجه‌بندی", "آموزش تنظیم بودجه ماهانه\n۱. از منوی برنامه بخش بودجه‌بندی را باز کن.\n۲. دسته هزینه‌ای را که می‌خواهی کنترل کنی انتخاب کن؛ بودجه هر دسته را جداگانه تعریف کن تا هزینه‌ها قابل مقایسه باشند.\n۳. سقف مجاز ماهانه را وارد کن و ماه یا دوره موردنظر را بررسی کن.\n۴. ذخیره را بزن و مطمئن شو بودجه در فهرست دیده می‌شود.\n۵. در طول ماه مقدار خرج‌شده و مانده بودجه را دنبال کن.\n۶. اگر هزینه‌ای در دسته اشتباه ثبت شده، ابتدا دسته تراکنش را اصلاح کن؛ وگرنه محاسبه بودجه آن دسته دقیق نخواهد بود.\n۷. در شروع ماه جدید، دوره بودجه را بررسی کن و سقف را در صورت نیاز آگاهانه تغییر بده."),
        HelpItem("برنامه‌ریزی", "تنظیم هشدارها", "آموزش تنظیم هشدارها\n۱. از منوی کناری بخش تنظیم هشدارها را باز کن.\n۲. برای هشدار بودجه، درصد یا آستانه‌ای را انتخاب کن که می‌خواهی پیش از تمام‌شدن بودجه باخبر شوی.\n۳. نوع اعلان را مطابق گزینه‌های نمایش‌داده‌شده در برنامه انتخاب کن؛ مانند صدا، لرزش یا حالت بی‌صدا، اگر برای آن هشدار ارائه شده باشد.\n۴. تنظیمات را ذخیره کن و برگرد تا مقادیر انتخاب‌شده را بررسی کنی.\n۵. اگر هشدار نمایش داده نمی‌شود، مجوز اعلان برنامه را در تنظیمات اندروید و روشن‌بودن خود هشدار را بررسی کن.\n۶. آستانه را طوری تعیین کن که فرصت واکنش داشته باشی، نه زمانی که بودجه کاملاً مصرف شده است."),
        HelpItem("ابزارها", "گزارش‌ها و PDF", "آموزش تهیه گزارش و PDF\n۱. از منوی برنامه وارد گزارش‌ها یا نمودارها شو.\n۲. بازه زمانی را انتخاب کن؛ قبل از خروجی گرفتن مطمئن شو دوره درست است.\n۳. درآمد، هزینه و نمودارها را مرور کن تا تراکنش اشتباه یا ثبت‌نشده‌ای باقی نمانده باشد.\n۴. گزینه خروجی یا ذخیره PDF را بزن.\n۵. پنجره انتخاب محل ذخیره را کامل کن و پوشه‌ای را انتخاب کن که بعداً پیدایش می‌کنی.\n۶. نام فایل را بررسی و ذخیره را تأیید کن.\n۷. برای اطمینان، از فایل‌منیجر همان پوشه را باز کن و وجود فایل PDF را بررسی کن. اگر گزارش ناقص است، ابتدا بازه تاریخ و فیلترهای انتخابی را کنترل کن."),
        HelpItem("امنیت", "قفل بخش‌های خصوصی", "آموزش فعال‌سازی قفل بخش‌های خصوصی\n۱. از منوی برنامه وارد تنظیم قفل بخش‌های خصوصی شو.\n۲. رمز چهاررقمی تعیین کن و آن را در جای امن نگه دار؛ رمزی انتخاب کن که حدس‌زدنش آسان نباشد.\n۳. بخش‌هایی را که می‌خواهی محافظت شوند انتخاب کن؛ فقط موارد لازم را فعال کن تا استفاده روزمره دشوار نشود.\n۴. تنظیمات را ذخیره کن و با خروج و ورود دوباره به یکی از بخش‌های انتخاب‌شده، عملکرد قفل را بررسی کن.\n۵. اگر قفل نمایش داده نشد، بررسی کن همان بخش در فهرست محافظت‌شده فعال و تنظیمات ذخیره شده باشد.\nنکته: رمز قفل خصوصی را با رمز بازکردن گوشی یا رمز حساب بانکی یکی انتخاب نکن."),
        HelpItem("امنیت", "پشتیبان‌گیری", "آموزش پشتیبان‌گیری امن\n۱. از منوی برنامه بخش پشتیبان‌گیری را باز کن.\n۲. گزینه تهیه نسخه پشتیبان را انتخاب کن و محل ذخیره فایل را مشخص کن.\n۳. صبر کن عملیات پایان یابد و فایل ایجادشده را در پوشه انتخابی بررسی کن.\n۴. نسخه را در محل امنی نگه دار که در صورت خرابی یا تعویض گوشی به آن دسترسی داشته باشی.\n۵. قبل از بازیابی یک فایل دیگر از اطلاعات فعلی تهیه کن؛ بازیابی ممکن است اطلاعات فعلی را جایگزین کند.\n۶. فایل پشتیبان درست را انتخاب کن و فقط پس از اطمینان از انتخاب فایل مناسب، بازیابی را تأیید کن.\n۷. پس از پایان، چند بخش مثل تراکنش‌ها، حساب‌ها و پس‌انداز را بازبینی کن تا داده‌ها درست برگشته باشند."),
        HelpItem("تنظیمات", "شخصی‌سازی ظاهر و آیکون", "از تنظیمات، یکی از سه حالت روشن، تیره یا پیش‌فرض دستگاه را انتخاب کن. پیش‌فرض دستگاه تم سوم نیست و فقط مطابق ظاهر اندروید بین روشن و تیره جابه‌جا می‌شود. آیکون برنامه نیز از همین بخش قابل انتخاب است؛ نام برنامه ثابت می‌ماند."),
        HelpItem("ابزارها", "ماشین‌حساب", "راهنمای ماشین‌حساب\n۱. از منوی برنامه ماشین‌حساب را باز کن.\n۲. عددها و عملگرها را وارد کن؛ برای پاک‌کردن ورودی فعلی از کلید پاک‌کردن و برای دیدن نتیجه از کلید مساوی استفاده کن.\n۳. پس از انجام محاسبه، عبارت و نتیجه در تاریخچه ذخیره می‌شوند.\n۴. برای دیدن محاسبات قبلی، بخش تاریخچه را باز کن؛ با انتخاب یک ردیف می‌توانی نتیجه آن محاسبه را دوباره روی نمایشگر بیاوری.\n۵. پیش از پاک‌کردن سوابق، مطمئن شو دیگر به محاسبات قبلی نیاز نداری."),
        HelpItem("تراکنش‌ها", "ویرایش یا حذف تراکنش", "وارد جستجو و تاریخچه شو، تراکنش موردنظر را با تاریخ، مبلغ یا دسته پیدا کن و آن را باز کن. گزینه ویرایش را برای اصلاح اطلاعات و گزینه حذف را برای پاک‌کردن انتخاب کن. قبل از حذف، مبلغ و تاریخ را دوباره بررسی کن."),
        HelpItem("تراکنش‌ها", "ثبت هزینه با حساب بانکی", "در صفحه ثبت هزینه، مبلغ و دسته‌بندی را وارد کن و حساب بانکی یا نقدی موردنظر را انتخاب کن. پیش از ذخیره، نوع هزینه، حساب و مبلغ را دوباره بررسی کن."),
        HelpItem("تراکنش‌ها", "ثبت درآمد نقدی", "در صفحه ثبت درآمد، نوع یا حساب دریافت را روی نقدی قرار بده، مبلغ و دسته درآمد را وارد کن و در صورت نیاز شخص یا دلیل دریافت را بنویس؛ سپس ذخیره کن."),
        HelpItem("تراکنش‌ها", "ساخت دسته‌بندی سفارشی", "آموزش ساخت دسته‌بندی\n۱. از منوی برنامه بخش دسته‌بندی‌ها را باز کن.\n۲. مشخص کن دسته برای درآمد است یا هزینه؛ نوع اشتباه باعث می‌شود در فرم نامناسب نمایش داده شود.\n۳. نام کوتاه و قابل تشخیص وارد کن.\n۴. رنگ و آیکون مرتبط را انتخاب کن تا تشخیص دسته در فهرست ساده باشد.\n۵. ذخیره را بزن و بررسی کن دسته در گروه درست ظاهر شده باشد.\n۶. هنگام ثبت تراکنش جدید، دسته سفارشی را از فهرست انتخاب کن.\n۷. اگر دسته مشابهی از قبل داری، قبل از ساخت مورد تکراری، دسته‌های موجود را بررسی کن."),
        HelpItem("حساب‌ها", "افزودن حساب نقدی", "از مدیریت بانک‌ها گزینه افزودن حساب را بزن و نوع حساب را نقدی انتخاب کن. نام دلخواه و موجودی اولیه را وارد و ذخیره کن؛ سپس هنگام ثبت درآمد یا هزینه، حساب نقدی را انتخاب کن."),
        HelpItem("برنامه‌ریزی", "چطور موجودی پس‌انداز را ببینم؟", "در صفحه پس‌انداز، هدف موردنظر را باز کن. مبلغ ذخیره‌شده، مبلغ باقی‌مانده و درصد پیشرفت همان‌جا نمایش داده می‌شود؛ برای جزئیات بیشتر، تاریخچه واریز و برداشت را بررسی کن."),
        HelpItem("نمودارها", "تحلیل نمودارها", "آموزش خواندن نمودارهای مالی\n۱. از منوی برنامه وارد نمودارها شو.\n۲. بازه زمانی را انتخاب کن؛ نتیجه نمودارها بر اساس همان بازه محاسبه می‌شود.\n۳. نمودار درآمد و هزینه را با هم مقایسه کن؛ بزرگ‌تر بودن یک بخش به معنی بیشتر بودن مجموع همان نوع در دوره انتخابی است.\n۴. روند هفتگی یا دوره‌ای را برای دیدن تغییرات در طول زمان بررسی کن.\n۵. نمودار دسته‌بندی هزینه‌ها نشان می‌دهد کدام گروه سهم بیشتری از مخارج داشته است.\n۶. اگر نمودار خالی یا غیرمنتظره است، مطمئن شو برای بازه انتخابی تراکنش ثبت کرده‌ای و فیلترها درست‌اند. نمودار جایگزین بررسی فهرست تراکنش‌ها نیست؛ برای اطمینان، ارقام را با تاریخچه مقایسه کن."),
        HelpItem("نمودارها", "چرا نمودارها خالی هستند؟", "ابتدا بازه زمانی نمودار را بررسی کن؛ ممکن است تراکنش‌ها خارج از دوره انتخاب‌شده باشند. سپس در جستجو و تاریخچه وجود تراکنش‌های درآمد و هزینه را کنترل کن. اگر تراکنش‌ها وجود دارند اما نمودار خالی است، فیلتر نوع یا دسته‌بندی را پاک کن و دوباره بازه را انتخاب کن. تراکنش‌های حذف‌شده یا ثبت‌نشده در نمودار ظاهر نمی‌شوند."),
        HelpItem("برنامه‌ریزی", "ثبت واریزی جدید برای هدف پس‌انداز", "۱. وارد صفحه پس‌انداز شو و کارت هدف درست را پیدا کن.\n۲. گزینه «ثبت مبلغ» را روی همان کارت بزن.\n۳. مبلغی را که اکنون به پس‌انداز اضافه کرده‌ای وارد کن؛ این مبلغ باید فقط مقدار واریزی جدید باشد، نه مجموع موجودی.\n۴. «ثبت و افزودن به پس‌انداز» را بزن.\n۵. موجودی فعلی و مبلغ باقی‌مانده را بررسی کن؛ مبلغ جدید باید به موجودی قبلی اضافه شده باشد.\n۶. اگر هدف اشتباه را انتخاب کرده‌ای، پیش از ثبت فرم را ببند و کارت درست را باز کن."),
        HelpItem("برنامه‌ریزی", "چطور هدف پس‌انداز را ویرایش کنم؟", "در صفحه پس‌انداز، کارت هدف موردنظر را پیدا کن و گزینه ویرایش مبلغ یا ویرایش اطلاعات را انتخاب کن؛ فقط فیلدهایی را تغییر بده که قصد اصلاحشان را داری. اگر می‌خواهی پول تازه‌ای کنار بگذاری، از «ثبت مبلغ» استفاده کن، نه ویرایش موجودی؛ ثبت مبلغ، واریزی جدید را به موجودی قبلی اضافه می‌کند."),
        HelpItem("امنیت", "قفل برنامه و قفل بخش خصوصی چه تفاوتی دارند؟", "قفل بخش‌های خصوصی برای محافظت از قسمت‌هایی است که خودت انتخاب می‌کنی؛ مانند گزارش‌ها، تاریخچه یا حساب‌ها، در صورتی که آن بخش در فهرست قفل پشتیبانی شود. این گزینه با قفل کلی گوشی یا قفل صفحه اندروید یکی نیست. اگر نمی‌خواهی بخش خاصی رمز بخواهد، آن را در تنظیمات قفل خصوصی انتخاب نکن."),
        HelpItem("تراکنش‌ها", "چطور تراکنش اشتباه را اصلاح کنم؟", "از جستجو و تاریخچه، تراکنش را با مبلغ، تاریخ و حساب پیدا کن. جزئیاتش را باز کن و ویرایش را انتخاب کن؛ مبلغ، نوع درآمد/هزینه، دسته، تاریخ و حساب را با رسید یا واقعیت پرداخت مقایسه کن و ذخیره کن. اگر تراکنش کاملاً اشتباه و غیرقابل اصلاح است، فقط همان مورد را حذف کن. بعد از اصلاح، مانده حساب و گزارش‌ها را دوباره بررسی کن."),
        HelpItem("حساب‌ها", "تفاوت حساب بانکی و قانون پیامک چیست؟", "حساب بانکی محل نگهداری موجودی و انتخاب منبع یا مقصد تراکنش است. قانون پیامک فقط مشخص می‌کند برنامه چگونه متن پیامک همان بانک را تشخیص دهد و مبلغ و نوع تراکنش را استخراج کند. ساخت حساب به‌تنهایی قانون پیامک نمی‌سازد و ساخت قانون پیامک نیز به معنی ایجاد حساب جدید نیست؛ هر دو بخش را جداگانه تنظیم کن."),
        HelpItem("شروع کار", "از کجا شروع کنم؟", "برای شروع، ابتدا حساب بانکی یا نقدی مورد استفاده‌ات را در مدیریت بانک‌ها بساز. سپس درآمدها و هزینه‌های جدید را با مبلغ، تاریخ، دسته و حساب درست ثبت کن. دسته‌های موردنیازت را شخصی‌سازی کن و اگر می‌خواهی سقف مخارج داشته باشی، بودجه ماهانه تعریف کن. برای هدف مالی، یک هدف پس‌انداز بساز و واریزی‌ها را جداگانه ثبت کن. در پایان، از اطلاعاتت نسخه پشتیبان تهیه کن تا در صورت تعویض یا خرابی گوشی امکان بازیابی داشته باشی."),
        HelpItem("برنامه‌ریزی", "برداشت از پس‌انداز", "وارد بخش پس‌انداز شو، هدف موردنظر را انتخاب کن و گزینه برداشت را بزن. مبلغ برداشت و توضیح را وارد و ثبت کن. پس از ثبت، موجودی و درصد پیشرفت هدف به‌روزرسانی می‌شود."),
        HelpItem("برنامه‌ریزی", "سوابق قرض و بدهی", "در بخش قرض و بدهی، مورد موردنظر را باز کن تا مبلغ اولیه، پرداخت‌ها یا دریافت‌های ثبت‌شده و مانده باقی‌مانده را ببینی. برای تسویه، عملیات پرداخت یا دریافت را از همان پرونده ثبت کن."),
        HelpItem("امنیت", "آیا بازیابی نسخه پشتیبان اطلاعات فعلی را پاک می‌کند؟", "بازیابی ممکن است اطلاعات فعلی را با اطلاعات داخل فایل جایگزین کند. قبل از بازیابی، از اطلاعات فعلی نسخه پشتیبان جداگانه بگیر و مطمئن شو فایل انتخابی درست است."),
        HelpItem("امنیت", "بازیابی نسخه پشتیبان", "در بخش پشتیبان‌گیری گزینه بازیابی را انتخاب و فایل پشتیبان معتبر را مشخص کن. قبل از تأیید، مطمئن شو فایل درست است و از اطلاعات فعلی هم نسخه پشتیبان جداگانه داری؛ بازیابی ممکن است اطلاعات فعلی را جایگزین کند."),
        HelpItem("ابزارها", "چطور اعلان‌ها را پاک یا بخوانم؟", "از مرکز اعلان‌ها، پیام موردنظر را باز کن تا جزئیاتش را ببینی. اگر گزینه مدیریت یا پاک‌کردن برای آن اعلان نمایش داده می‌شود، از همان‌جا استفاده کن."),
        HelpItem("ابزارها", "مرکز اعلان‌ها", "از منوی برنامه وارد مرکز اعلان‌ها شو تا هشدارها و پیام‌های برنامه را ببینی. اعلان را باز کن تا جزئیات و در صورت وجود، مسیر رفتن به بخش مرتبط را مشاهده کنی."),
        HelpItem("شروع کار", "خانه و داشبورد", "راهنمای شروع کار با خانه\n۱. پس از بازکردن برنامه، صفحه اصلی نمای کلی و میانبرهای بخش‌های پرکاربرد را نشان می‌دهد.\n۲. برای ورود سریع، کارت یا گزینه مربوط را لمس کن.\n۳. برای دسترسی به بخش‌های دیگر، منوی کناری را باز کن و نام بخش را انتخاب کن.\n۴. برای بازگشت به خانه، گزینه «خانه» را از منو بزن یا از فلش برگشت صفحه استفاده کن.\n۵. اگر عددهای داشبورد با انتظار تو فرق دارند، بازه زمانی و تراکنش‌هایی را که ثبت کرده‌ای بررسی کن."),
        HelpItem("تنظیمات", "چطور حالت روشن یا تیره را انتخاب کنم؟", "از تنظیمات، حالت روشن یا تیره را انتخاب کن. گزینه پیش‌فرض دستگاه تم جداگانه‌ای نیست و فقط ظاهر برنامه را با حالت روشن یا تیره اندروید هماهنگ می‌کند."),
        HelpItem("تنظیمات", "تنظیمات برنامه", "از منوی کناری وارد «تنظیمات» شو. انتخاب حالت روشن، تیره یا پیش‌فرض دستگاه و تغییر آیکون برنامه در همین بخش انجام می‌شود."),
        HelpItem("ابزارها", "راهنمای پشتیبانی هوشمند", "این نسخه فقط راهنمای آفلاین داخلی دارد و به اینترنت یا سرور هوش مصنوعی وصل نمی‌شود. سؤال را به زبان ساده و با نام بخش یا کاری که می‌خواهی انجام بدهی بنویس؛ پاسخ‌ها از راهنماهای داخلی برنامه پیدا می‌شوند و اگر مسیر مشخصی وجود داشته باشد، می‌توانی مستقیم وارد همان بخش شوی."),
        HelpItem("تنظیمات", "تغییر آیکون برنامه", "از منوی کناری وارد «تنظیمات» شو و از قسمت آیکون برنامه، طرح دلخواه را انتخاب کن. تغییر آیکون فقط ظاهر میانبر برنامه را عوض می‌کند."),
        HelpItem("تنظیمات", "تغییر نام برنامه", "نام برنامه در این نسخه ثابت و «مدیریت مالی» است و گزینه‌ای برای تغییر نام در برنامه وجود ندارد. برای شخصی‌سازی ظاهر، می‌توانی آیکون برنامه و تم را تغییر بدهی."),
        HelpItem("تنظیمات", "خوانایی نوشته‌ها در حالت روشن و تیره", "در حالت روشن، متن‌ها باید روی پس‌زمینه روشن تیره و در حالت تیره، متن‌ها روشن باشند. اگر موردی ناخواناست، نام صفحه و متن موردنظر را گزارش کن تا همان بخش اصلاح شود."),
        HelpItem("حساب‌ها", "مجوز پیامک بانکی", "برای ثبت خودکار پیامک، مجوز پیامک برنامه باید در تنظیمات اندروید فعال باشد. سپس قانون بانک و کلیدواژه فرستنده را در تنظیم پیامک بررسی کن. اگر اندروید یا سازنده گوشی دریافت پیامک در پس‌زمینه را محدود کرده باشد، رفتار ممکن است متفاوت باشد؛ نیازی نیست بدون بررسی، سرویس دائمی یا تغییر بهینه‌سازی باتری را فعال کنی."),
        HelpItem("شروع کار", "قابلیت‌های پشتیبانی آفلاین", "راهنمای آفلاین درباره ثبت درآمد و هزینه، دسته‌بندی‌ها، حساب‌ها، پیامک بانکی، بودجه و هشدار، پس‌انداز، قرض و بدهی، گزارش PDF، پشتیبان‌گیری، قفل بخش‌ها، شخصی‌سازی و ماشین‌حساب راهنمایی می‌کند. اگر پاسخ دقیق نبود، نام صفحه و کاری را که انجام می‌دهی در سؤال بنویس.")
    )

    fun normalizeSupportText(value: String): String =
        value.trim()
            .lowercase()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('ۀ', 'ه')
            .replace('ة', 'ه')
            .replace("‌", " ")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ؤ', 'و')
            .replace('ئ', 'ی')
            .replace(Regex("[ًٌٍَُِّْٰـ؟?!،,؛;:.\\-_/]+"), " ")
            .replace(Regex("\\s+"), " ")

    fun canonicalSupportWord(rawWord: String): String {
        val word = rawWord.trim()
        val aliases = mapOf(
            "خرج" to "هزینه",
            "مخارج" to "هزینه",
            "هزینه‌ای" to "هزینه",
            "خرجی" to "هزینه",
            "مخارج" to "هزینه",
            "هزینهی" to "هزینه",
            "دریافتی" to "درآمد",
            "واریز" to "درآمد",
            "واریزی" to "درآمد",
            "حقوقم" to "درآمد",
            "حقوق" to "درآمد",
            "واریزی" to "درآمد",
            "پیامکها" to "پیامک",
            "اسمس" to "پیامک",
            "اس ام اس" to "پیامک",
            "پیاما" to "پیامک",
            "پیامکهای" to "پیامک",
            "بانکها" to "بانک",
            "بانکی" to "بانک",
            "حساب بانکی" to "بانک",
            "بانکهای" to "بانک",
            "تراکنشها" to "تراکنش",
            "تراکنشی" to "تراکنش",
            "پرداختی" to "هزینه",
            "تراکنشهای" to "تراکنش",
            "حسابها" to "حساب",
            "حسابم" to "حساب",
            "کارت" to "حساب",
            "حسابهای" to "حساب",
            "گزارشها" to "گزارش",
            "پی دی اف" to "گزارش",
            "فاکتور" to "گزارش",
            "هشدارها" to "هشدار",
            "آلارم" to "هشدار",
            "اعلان" to "هشدار"
        )
        aliases[word]?.let { return it }
        return when {
            word.length > 5 && word.endsWith("های") -> word.removeSuffix("های")
            word.length > 4 && word.endsWith("ها") -> word.removeSuffix("ها")
            else -> word
        }
    }

    fun supportWords(value: String): List<String> {
        val ignored = setOf(
            "از", "به", "با", "در", "را", "و", "یا", "برای", "که", "این", "اون",
            "یه", "رو", "هم", "من", "تو", "شما", "میخوام", "میخوام", "میخواهم",
            "آن", "می", "کنم", "کنیم", "کنید", "چطور", "چگونه", "چی", "چه",
            "کجا", "کجاست", "چجوری", "میشه", "میتونم", "باید", "دارم", "دارید",
            "چرا", "لطفا", "لطفاً", "شود", "است", "هست", "بود", "بشه", "بکنم", "بکنم",
            "ها", "های", "یک", "هم", "همه", "لطفا", "الان", "قبلا", "قبلی", "جدید"
        )
        return normalizeSupportText(value)
            .split(" ")
            .map(::canonicalSupportWord)
            .filter { it.length >= 2 && it !in ignored }
            .distinct()
    }

    fun answerFor(question: String): String {
        val normalized = normalizeSupportText(question)
        if (normalized.contains("آموزش کامل استفاده از برنامه") ||
            (normalized.contains("راهنمای کامل") && normalized.contains("مرحله"))
        ) {
            return helpItems.first { it.title == "آموزش کامل استفاده از برنامه" }.answer
        }
        if (normalized in listOf("سلام", "درود", "سلام حاجی", "hi", "hello")) {
            return "سلام، خوش اومدی! 👋 من دستیار مدیریت مالی‌ام. می‌تونم مسیر انجام کارها رو داخل برنامه نشونت بدم، خطاهای رایج رو مرحله‌به‌مرحله بررسی کنم و در صورت وجود، دکمه ورود به صفحه مرتبط رو نمایش بدم.\n\nمثلاً بپرس: «چرا پیامک بانک ثبت نمی‌شه؟»، «چطور هشدار بودجه رو فعال کنم؟» یا «گزارش PDF از کجا بگیرم؟» 💚"
        }
        if (listOf("چه کارهایی بلدی", "چه چیزهایی بلدی", "چه کمکی می کنی", "قابلیت های پشتیبانی").any {
                normalized.contains(normalizeSupportText(it))
            }) {
            return helpItems.first { it.title == "قابلیت‌های پشتیبانی آفلاین" }.answer
        }

        val priorityTitle = when {
            normalized.contains("پیامک") && (normalized.contains("موجودی") || normalized.contains("مانده")) ->
                "چرا موجودی حساب به‌جای مبلغ تراکنش ثبت می‌شود؟"
            normalized.contains("پیامک") && (normalized.contains("دوبار") || normalized.contains("تکراری")) ->
                "چرا پیامک دوبار ثبت می‌شود؟"
            normalized.contains("پیامک") && (normalized.contains("ریال") || normalized.contains("تومان")) ->
                "چرا مبلغ ریال به‌جای تومان ثبت می‌شود؟"
            normalized.contains("پیامک") && (normalized.contains("بلو") || normalized.contains("خرید اینترنت")) ->
                "چرا خرید اینترنت بلو هزینه تشخیص داده نمی‌شود؟"
            (normalized.contains("بکاپ") || normalized.contains("پشتیبان")) && (normalized.contains("بازیابی") || normalized.contains("برگرد")) ->
                "بازیابی نسخه پشتیبان"
            normalized.contains("بکاپ") || normalized.contains("پشتیبان") ->
                "پشتیبان‌گیری"
            normalized.contains("قفل") || normalized.contains("رمز") ->
                "قفل بخش‌های خصوصی"
            normalized.contains("نقدی") && (normalized.contains("حساب") || normalized.contains("افزودن")) ->
                "افزودن حساب نقدی"
            else -> null
        }
        if (priorityTitle != null) {
            helpItems.firstOrNull { it.title == priorityTitle }?.let { return it.answer }
        }

        // گسترش معنایی واژه‌ها برای فهم عبارت‌های محاوره‌ای و نزدیک.
        val queryWords = supportWords(question)
        val synonymGroups = listOf(
            setOf("پاک", "حذف", "برداشتن", "لغو"),
            setOf("اضافه", "افزودن", "ساخت", "ایجاد", "جدید"),
            setOf("درست", "اصلاح", "ویرایش", "تغییر"),
            setOf("نشان", "نمایش", "دیدن", "مشاهده"),
            setOf("نمیاد", "نیست", "پیدا", "نمایش"),
            setOf("ثبت", "ذخیره", "وارد", "اضافه"),
            setOf("پول", "مبلغ", "وجه", "موجودی"),
            setOf("قسط", "پرداخت", "تسویه", "بدهی"),
            setOf("برگرد", "بازیابی", "بازگردانی", "ریکاوری"),
            setOf("قفل", "رمز", "محافظت", "خصوصی")
        )
        val expandedWords = (queryWords + synonymGroups
            .filter { group -> queryWords.any { it in group } }
            .flatten()).distinct()

        fun similarWord(a: String, b: String): Boolean {
            if (a == b) return true
            if (a.length >= 3 && b.length >= 3 &&
                (a.startsWith(b) || b.startsWith(a))) return true
            if (a.length < 4 || b.length < 4 || kotlin.math.abs(a.length - b.length) > 1) return false
            var previous = IntArray(b.length + 1) { it }
            for (i in a.indices) {
                val current = IntArray(b.length + 1)
                current[0] = i + 1
                for (j in b.indices) {
                    current[j + 1] = minOf(
                        current[j] + 1,
                        previous[j + 1] + 1,
                        previous[j] + if (a[i] == b[j]) 0 else 1
                    )
                }
                previous = current
            }
            return previous[b.length] <= 1
        }

        val rankedMatches = helpItems.map { item ->
            val titleWords = supportWords(item.title)
            val answerWords = supportWords(item.answer)
            val titleMatches = expandedWords.count { word -> titleWords.any { similarWord(word, it) } }
            val answerMatches = expandedWords.count { word -> answerWords.any { similarWord(word, it) } }
            val score = when {
                normalizeSupportText(item.title) == normalized -> 300
                normalized.contains(normalizeSupportText(item.title)) -> 250
                titleMatches >= 2 -> 120 + titleMatches * 12 + answerMatches
                titleMatches == 1 && answerMatches >= 2 -> 55 + answerMatches * 5
                answerMatches >= 4 -> 35 + answerMatches * 3
                else -> 0
            }
            item to score
        }.sortedByDescending { it.second }

        val match = rankedMatches.firstOrNull()?.takeIf { it.second >= 42 }?.first
        if (match != null) return match.answer
        if (normalized.length < 3) return "لطفاً سؤال را کمی کامل‌تر بنویس؛ مثلاً بگو «چطور هزینه ثبت کنم؟» یا «چرا پیامک بانک ثبت نمی‌شود؟»"
        val destination = smartSupportDestination(question)
        if (destination != null) return smartSupportAnswer(destination)

        val suggestions = rankedMatches.filter { it.second >= 18 }.take(2)
        if (suggestions.isNotEmpty()) {
            return buildString {
                append("جواب دقیق سؤال را با همین عبارت پیدا نکردم، اما این دو راهنما احتمالاً نزدیک‌اند:\n\n")
                suggestions.forEachIndexed { index, pair ->
                    append("${index + 1}. ${pair.first.title}\n")
                    append(pair.first.answer.take(220))
                    if (pair.first.answer.length > 220) append("…")
                    if (index != suggestions.lastIndex) append("\n\n")
                }
                append("\n\nاگر منظورت چیز دیگری است، اسم صفحه‌ای را که داخلش هستی و کاری را که می‌خواهی انجام بدهی بنویس تا دقیق‌تر راهنمایی کنم. 💚")
            }
        }
        return "برای اینکه راهنمایی اشتباه ندهم، فقط یک چیز را مشخص کن: سؤال مربوط به کدام بخش برنامه است؟ مثلاً تراکنش‌ها، پیامک بانکی، حساب‌ها، بودجه، پس‌انداز، قرض و بدهی یا تنظیمات. 💚"
    }

    fun sendQuestion(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank() || aiBusy) return

        if (messages.isEmpty() && conversationTitle == "گفت‌وگوی جدید") {
            conversationTitle = cleanQuestion.take(32)
        }
        messages.add(cleanQuestion to "")
        val answerIndex = messages.lastIndex
        searchText = ""
        showFaq = false
        supportMode = "chat"
        aiBusy = true
        aiStatus = "در حال بررسی راهنمای داخلی برنامه..."

        // Fully local, app-specific semantic matching. No model download or network call.
        val localAnswer = runCatching { answerFor(cleanQuestion) }.getOrElse {
            "برای اینکه راهنمایی اشتباه ندهم، لطفاً نام بخش برنامه و کاری را که می‌خواهی انجام بدهی بنویس."
        }
        if (answerIndex in messages.indices) {
            messages[answerIndex] = cleanQuestion to localAnswer
        }
        aiStatus = "راهنمای آفلاین مدیریت مالی"
        aiBusy = false
    }

    fun archiveCurrentConversation() {
        if (messages.isNotEmpty()) {
            val item = org.json.JSONObject()
                .put("title", conversationTitle)
                .put("messages", org.json.JSONArray().also { array ->
                    messages.forEach { (question, answer) ->
                        array.put(org.json.JSONObject().put("question", question).put("answer", answer))
                    }
                })
            archivedConversations.add(0, item.toString())
        }
        messages.clear()
        conversationTitle = "گفت‌وگوی جدید"
        showChatMenu = false
        supportMode = "landing"
    }

    fun deleteCurrentConversation() {
        messages.clear()
        conversationTitle = "گفت‌وگوی جدید"
        showChatMenu = false
        supportMode = "landing"
        scope.launch { runCatching { offlineAssistant.startNewConversation() } }
    }

    val isLightSupport = activeTheme.id == "light"
    val supportGreen = if (isLightSupport) Color(0xFF2E7D32) else Color(0xFF36D399)
    val supportDarkGreen = supportGreen
    val supportPaleGreen = if (isLightSupport) Color(0xFFE8F5E9) else Color(0xFF173329)
    val supportSurface = if (isLightSupport) Color.White else Color(0xFF0B1B14)
    val supportText = financeThemeTextPrimary(activeTheme)
    val supportMutedText = financeThemeTextSecondary(activeTheme)
    val supportBackground = if (isLightSupport) Color(0xFFF5FAF5) else Color(0xFF03130C)
    val supportSoftSurface = if (isLightSupport) Color(0xFFE8F5E9) else Color(0xFF10251D)
    val supportBorder = if (isLightSupport) Color(0xFFC8E6C9) else Color(0xFF28513F)
    val supportAccentSoft = if (isLightSupport) Color(0xFFDCEFE0) else Color(0xFF1B3B2D)
    val supportAccentStrong = if (isLightSupport) Color(0xFF1B5E20) else Color(0xFF81C784)
    val supportFieldBorder = if (isLightSupport) Color(0xFFB7D8BC) else Color(0xFF355B49)
    val supportDisabled = if (isLightSupport) Color(0xFFE8E8E8) else Color(0xFF292929)
    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) searchText = spoken
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .background(
                supportBackground
            )
    ) {
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (supportMode == "chat") Modifier else Modifier.verticalScroll(rememberScrollState()))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        if (supportMode == "landing") {
        // کارت خوشامدگویی با تصویر ربات و متن هم‌راستا با مرجع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 205.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(supportAccentSoft, supportSurface, supportAccentSoft)
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_support_mascot),
                    contentDescription = "ربات پشتیبان با هدفون",
                    modifier = Modifier.weight(1.05f).height(184.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
                Column(
                    modifier = Modifier.weight(1f).padding(end = 7.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("سلام! 👋", color = supportText, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "من دستیار هوشمند شما هستم.",
                        color = supportText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                    Text(
                        "هر سؤالی درباره برنامه دارید، در خدمتم.",
                        color = supportMutedText,
                        fontSize = 13.sp,
                        lineHeight = 23.sp,
                        textAlign = TextAlign.End
                    )
                }
            }

        // انتخاب شیوه پاسخگویی
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f).heightIn(min = 120.dp).clickable {
                    supportMode = "chat"
                    showFaq = false
                },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = supportSurface),
                border = BorderStroke(1.5.dp, supportGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(Modifier.clip(CircleShape).background(supportAccentSoft).padding(9.dp)) {
                        Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = supportGreen, modifier = Modifier.size(29.dp))
                    }
                    Text("آفلاین", color = supportText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Card(
                modifier = Modifier.weight(1f).heightIn(min = 120.dp).clickable { showOnlineNotice = true },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = supportSoftSurface),
                border = BorderStroke(1.5.dp, supportGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(Modifier.clip(CircleShape).background(supportAccentSoft).padding(9.dp)) {
                        Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = supportGreen, modifier = Modifier.size(29.dp))
                    }
                    Text("پاسخگوی آنلاین", color = supportText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // کارت سؤالات پرتکرار و میانبرهای دو ستونه
        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(26.dp)).animateContentSize(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = supportSoftSurface),
            border = BorderStroke(1.5.dp, supportBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.horizontalGradient(listOf(supportAccentSoft, supportAccentSoft)))
                        .clickable { showFaq = !showFaq }
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(supportAccentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = supportDarkGreen, modifier = Modifier.size(27.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("سؤالات پرتکرار", color = supportText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("برای راهنمایی سریع، یکی از سؤال‌ها را انتخاب کنید", color = supportMutedText, fontSize = 12.sp)
                    }
                    Icon(
                        if (showFaq) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "باز و بسته کردن سؤالات",
                        tint = supportDarkGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }
                if (showFaq) {
                    val faqTiles = listOf(
                        Triple("چطور درآمد جدید ثبت کنم؟", Icons.Default.AccountBalanceWallet, "چطور درآمد جدید ثبت کنم؟"),
                        Triple("چطور پیامک بانک را تنظیم کنم؟", Icons.Default.Mail, "چطور پیامک بانک را تنظیم کنم؟"),
                        Triple("چطور برای پس‌انداز هدف بسازم؟", Icons.Default.TrackChanges, "چطور برای پس‌انداز هدف بسازم؟"),
                        Triple("چطور گزارش PDF بگیرم؟", Icons.Default.PictureAsPdf, "چطور گزارش PDF بگیرم؟"),
                        Triple("چطور تراکنش را ویرایش یا حذف کنم؟", Icons.Default.Edit, "چطور تراکنش قبلی را ویرایش یا حذف کنم؟"),
                        Triple("چطور یک تراکنش را پیدا کنم؟", Icons.Default.Search, "چطور تراکنش قبلی را پیدا کنم؟"),
                        Triple("چطور هزینه ثبت کنم؟", Icons.Default.AccountBalanceWallet, "چطور هزینه جدید ثبت کنم؟"),
                        Triple("چطور قرض یا بدهی ثبت کنم؟", Icons.Default.People, "چطور قرض و بدهی ثبت کنم؟"),
                        Triple("چطور بودجه ماهانه تعیین کنم؟", Icons.Default.PieChart, "چطور بودجه ماهانه تعیین کنم؟"),
                        Triple("چطور حالت روشن یا تیره را عوض کنم؟", Icons.Default.Settings, "چطور حالت روشن یا تیره را انتخاب کنم؟"),
                        Triple("چطور از اطلاعاتم پشتیبان بگیرم؟", Icons.Default.Backup, "چطور نسخه پشتیبان تهیه کنم؟"),
                        Triple("چطور نسخه پشتیبان را بازیابی کنم؟", Icons.Default.Restore, "چطور نسخه پشتیبان را بازیابی کنم؟"),
                        Triple("چطور بخش‌های خصوصی را قفل کنم؟", Icons.Default.Lock, "چطور قفل بخش‌های خصوصی را فعال کنم؟"),
                        Triple("چطور حساب نقدی اضافه کنم؟", Icons.Default.AccountBalance, "چطور حساب نقدی اضافه کنم؟")
                    )
                    faqTiles.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { tile ->
                                Card(
                                    modifier = Modifier.weight(1f).heightIn(min = 74.dp).clickable { sendQuestion(tile.third) },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = supportSurface),
                                    border = BorderStroke(1.dp, supportBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        Text(
                                            tile.first,
                                            modifier = Modifier.weight(1f),
                                            color = supportText,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End,
                                            lineHeight = 18.sp
                                        )
                                        Box(
                                            Modifier.size(38.dp).clip(CircleShape).background(supportAccentSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(tile.second, contentDescription = null, tint = supportDarkGreen, modifier = Modifier.size(25.dp))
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

        // امکانات پشتیبانی مطابق چیدمان تصویر مرجع
        if (supportMode == "landing") Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = supportSurface),
            border = BorderStroke(1.dp, supportBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("امکانات پشتیبانی", color = supportText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.width(5.dp).height(25.dp).clip(CircleShape).background(supportGreen))
                }
                val supportActions = listOf(
                    Triple("سؤالات متداول", Icons.Default.MenuBook, "faq"),
                    Triple("آموزش استفاده از برنامه", Icons.Default.PlayCircle, "guide"),
                    Triple("تماس با پشتیبانی", Icons.Default.Call, "contact"),
                    Triple("ارسال تیکت پشتیبانی", Icons.Default.Mail, "ticket"),
                    Triple("بایگانی گفتگوها", Icons.Default.Archive, "archive")
                )
                supportActions.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 55.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                when (item.third) {
                                    "faq" -> showFaq = true
                                    "guide" -> sendQuestion("آموزش کامل استفاده از برنامه")
                                    "archive" -> { showArchived = true; supportMode = "archive" }
                                    // این دو ردیف صرفاً تزئینی‌اند؛ هیچ شماره، نشانی یا اطلاعات شخصی دریافت یا ذخیره نمی‌شود.
                                    "contact" -> runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Hajafary")))
                                    }.onFailure {
                                        Toast.makeText(context, "تلگرام در دسترس نیست.", Toast.LENGTH_SHORT).show()
                                    }
                                    "ticket" -> runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Hajafary")))
                                    }.onFailure {
                                        Toast.makeText(context, "تلگرام در دسترس نیست.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                            .padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = supportMutedText, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.weight(1f))
                        Text(item.first, color = supportText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(12.dp))
                        Icon(item.second, contentDescription = null, tint = supportGreen, modifier = Modifier.size(23.dp))
                    }
                    if (index != supportActions.lastIndex) HorizontalDivider(color = supportBorder.copy(alpha = 0.65f))
                }
            }
        }

        if (supportMode == "archive") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { supportMode = "landing"; showArchived = false }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت", tint = supportText)
                }
                Text("بایگانی گفتگوها", color = supportText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (archivedConversations.isEmpty()) {
                Text("هنوز گفت‌وگویی بایگانی نشده است.", color = supportMutedText, modifier = Modifier.padding(16.dp))
            } else {
                archivedConversations.forEachIndexed { index, raw ->
                    val archived = runCatching { org.json.JSONObject(raw) }.getOrNull()
                    val title = archived?.optString("title").orEmpty().ifBlank { "گفت‌وگوی بایگانی‌شده" }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            messages.clear()
                            val savedMessages = archived?.optJSONArray("messages") ?: org.json.JSONArray()
                            for (i in 0 until savedMessages.length()) {
                                val item = savedMessages.optJSONObject(i) ?: continue
                                messages.add(item.optString("question") to item.optString("answer"))
                            }
                            conversationTitle = title
                            archivedConversations.removeAt(index)
                            supportMode = "chat"
                            scope.launch {
                                runCatching { offlineAssistant.startNewConversation(messages.toList()) }
                            }
                        },
                        colors = CardDefaults.cardColors(containerColor = supportSurface),
                        border = BorderStroke(1.dp, supportBorder)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { archivedConversations.removeAt(index) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف از بایگانی", tint = supportMutedText)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(title, color = supportText, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Default.Archive, contentDescription = null, tint = supportGreen)
                        }
                    }
                }
            }
        }

        // گفت‌وگوها
        if (supportMode == "chat") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
                Box {
                    IconButton(onClick = { showChatMenu = true }) { Icon(Icons.Default.Menu, contentDescription = "منوی گفتگو", tint = supportText, modifier = Modifier.size(29.dp)) }
                    DropdownMenu(expanded = showChatMenu, onDismissRequest = { showChatMenu = false }) {
                        DropdownMenuItem(text = { Text("گفت‌وگوی جدید") }, leadingIcon = { Icon(Icons.Default.Add, null) }, onClick = {
                            if (messages.isNotEmpty()) { val prev = org.json.JSONObject().put("title", conversationTitle).put("messages", org.json.JSONArray().also { ar -> messages.forEach { (q,a) -> ar.put(org.json.JSONObject().put("question",q).put("answer",a)) } }); archivedConversations.add(0,prev.toString()) }
                            messages.clear(); conversationTitle="گفت‌وگوی جدید"; showChatMenu=false; showFaq=true; supportMode="landing"
                            scope.launch { runCatching { offlineAssistant.startNewConversation() } }
                        })
                        DropdownMenuItem(text = { Text("گفتگوهای قبلی") }, leadingIcon = { Icon(Icons.Default.Archive, null) }, onClick = { showChatMenu=false; showArchived=true; supportMode="archive" })
                        DropdownMenuItem(text = { Text("ویرایش نام گفتگو") }, leadingIcon = { Icon(Icons.Default.Edit, null) }, onClick = { renameText=conversationTitle; showRenameDialog=true; showChatMenu=false })
                        DropdownMenuItem(text = { Text("حذف گفتگو") }, leadingIcon = { Icon(Icons.Default.DeleteOutline, null) }, onClick = { showChatMenu=false; showDeleteConfirm=true })
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(messageScrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                messages.forEachIndexed { messageIndex, (question, answer) ->
                    if (question != "__sms_support_notice__") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(
                                topStart = 24.dp,
                                topEnd = 24.dp,
                                bottomStart = 24.dp,
                                bottomEnd = 5.dp
                            ),
                            colors = CardDefaults.cardColors(containerColor = supportPaleGreen),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    question,
                                    color = supportText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 24.sp
                                )
                                Text(
                                    "✓✓",
                                    modifier = Modifier.align(Alignment.End),
                                    color = supportText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(7.dp))
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "کاربر",
                            tint = supportGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_support_mascot),
                            contentDescription = "ربات پشتیبان",
                            modifier = Modifier.size(width = 42.dp, height = 58.dp),
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                        )
                        Spacer(Modifier.width(7.dp))
                        Card(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(
                                topStart = 22.dp,
                                topEnd = 22.dp,
                                bottomStart = 5.dp,
                                bottomEnd = 22.dp
                            ),
                            colors = CardDefaults.cardColors(containerColor = supportSurface),
                            border = BorderStroke(1.dp, supportBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    if (answer.isBlank() && aiBusy && messageIndex == messages.lastIndex) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = supportGreen,
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                aiStatus,
                                                color = supportMutedText,
                                                fontSize = 12.sp,
                                                lineHeight = 19.sp
                                            )
                                        }
                                    } else {
                                        Text(
                                            answer,
                                            modifier = Modifier.weight(1f),
                                            color = supportText,
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { messages.removeAt(messageIndex) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف این پیام", tint = supportMutedText, modifier = Modifier.size(17.dp))
                                    }
                                }
                                if (question == "__sms_support_notice__") {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Hajafary")))
                                            }.onFailure {
                                                Toast.makeText(context, "تلگرام در دسترس نیست.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Icon(Icons.Default.Send, null, tint = supportGreen)
                                        Spacer(Modifier.width(6.dp))
                                        Text("ارتباط با پشتیبانی", color = supportGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                                val destination = smartSupportDestination(question)
                                if (destination != null) {
                                    TextButton(
            shape = RoundedCornerShape(16.dp),
                                        onClick = { onNavigate(destination) },
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .clip(CircleShape)
                                            .background(supportPaleGreen)
                                    ) {
                                        Text(
                                            "مشاهده بخش مرتبط  ›",
                                            color = supportText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        }
        
        if (supportMode == "chat") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(supportSoftSurface)
                    .border(1.dp, supportBorder, RoundedCornerShape(30.dp))
                    .padding(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                IconButton(
                    onClick = {
                        try {
                            val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                                putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "سؤال خود را بگویید")
                            }
                            voiceLauncher.launch(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "ورودی صوتی روی این دستگاه در دسترس نیست.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(46.dp).background(supportGreen, CircleShape)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "گفتن سؤال", tint = Color.White, modifier = Modifier.size(23.dp))
                }
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.weight(1f).autoBringIntoViewOnFocus(),
                    placeholder = { Text("از پاسخگوی آفلاین بپرسید...", color = supportMutedText) },
                    singleLine = true,
                    maxLines = 1,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Send
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSend = { sendQuestion(searchText) }
                    ),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = supportText,
                        unfocusedTextColor = supportText,
                        focusedContainerColor = supportSurface,
                        unfocusedContainerColor = supportSurface,
                        focusedBorderColor = supportFieldBorder,
                        unfocusedBorderColor = supportFieldBorder,
                        cursorColor = supportGreen
                    )
                )
                IconButton(
                    onClick = { sendQuestion(searchText) },
                    enabled = searchText.isNotBlank() && !aiBusy,
                    modifier = Modifier.size(46.dp).background(
                        if (searchText.isNotBlank() && !aiBusy) supportAccentSoft else supportDisabled,
                        CircleShape
                    )
                ) {
                    Icon(Icons.Default.Send, contentDescription = "ارسال سؤال", tint = if (searchText.isNotBlank() && !aiBusy) supportDarkGreen else supportMutedText, modifier = Modifier.size(22.dp))
                }
            }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("حذف گفتگو") },
                text = { Text("این گفتگو و پیام‌های داخل آن حذف شوند؟") },
                confirmButton = {
                    TextButton(onClick = {
                        deleteCurrentConversation()
                        showDeleteConfirm = false
                    }) { Text("حذف شود") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("انصراف") }
                },
                containerColor = supportSurface,
                titleContentColor = supportText,
                textContentColor = supportMutedText
            )
        }

        if (showRenameDialog) {
            AlertDialog(
                onDismissRequest = { showRenameDialog = false },
                title = { Text("ویرایش نام گفتگو") },
                text = {
                    OutlinedTextField(
        modifier = Modifier.autoBringIntoViewOnFocus(),
                        value = renameText,
                        onValueChange = { renameText = it },
                        singleLine = true,
                        label = { Text("نام گفتگو") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val newTitle = renameText.trim()
                        if (newTitle.isNotEmpty()) conversationTitle = newTitle.take(48)
                        showRenameDialog = false
                    }) { Text("ذخیره") }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameDialog = false }) { Text("انصراف") }
                },
                containerColor = supportSurface,
                titleContentColor = supportText,
                textContentColor = supportMutedText
            )
        }

        if (showOnlineNotice) {
            AlertDialog(
                onDismissRequest = { showOnlineNotice = false },
                title = { Text("پاسخگوی آنلاین") },
                text = { Text("این قابلیت در آپدیت‌های بعدی فعال می‌شود.") },
                confirmButton = {
                    TextButton(onClick = { showOnlineNotice = false }) {
                        Text("متوجه شدم")
                    }
                },
                containerColor = supportSurface,
                titleContentColor = supportText,
                textContentColor = supportMutedText
            )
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
    focusedLabelColor = financeThemeTextPrimary(activeTheme),
    unfocusedLabelColor = financeThemeTextPrimary(activeTheme),
    cursorColor = activeTheme.primary
)


    val outlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = financeThemeTextPrimary(activeTheme)
    )

    val outlinedButtonBorder = BorderStroke(
        1.dp,
        activeTheme.primary.copy(alpha = 0.65f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "تنظیم پیامک بانک‌ها",
            style = MaterialTheme.typography.headlineSmall,
            letterSpacing = 0.1.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )

        Text(
            "برای تشخیص پیامک هر بانک، کلمات و محدوده مبلغ را مشخص کن.",
            color =LocalFinanceTextColor.current
        )

        if (rulesResult.isFailure) {
            Text(
                "خطا در خواندن تنظیمات بانک‌ها: ${
                    rulesResult.exceptionOrNull()?.message ?: "خطای نامشخص"
                }",
                color =LocalFinanceTextColor.current
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, financeThemeShape(activeTheme, 20)),
            shape = financeThemeShape(activeTheme, 20),
            border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.14f)),
            colors = CardDefaults.cardColors(
                containerColor = activeTheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (editingId > 0) "ویرایش بانک"
                    else "افزودن یا تنظیم بانک",
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("نام بانک") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = senderKeyword,
                    onValueChange = { senderKeyword = it },
                    label = { Text("کلمه شناسایی فرستنده پیامک") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = incomeKeywords,
                    onValueChange = { incomeKeywords = it },
                    label = { Text("کلمات واریز (با ویرگول جدا کن)") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = expenseKeywords,
                    onValueChange = { expenseKeywords = it },
                    label = { Text("کلمات برداشت (با ویرگول جدا کن)") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = amountStart,
                    onValueChange = { amountStart = it },
                    label = { Text("عبارت قبل از مبلغ") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = amountEnd,
                    onValueChange = { amountEnd = it },
                    label = { Text("عبارت بعد از مبلغ") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                Text("واحد مبلغ", color =LocalFinanceTextColor.current)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = unit == "ریال",
                        onClick = { unit = "ریال" },
                        label = { Text("ریال", fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(14.dp),
colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeTheme.primary,
                            selectedLabelColor = financeThemeOnPrimary(activeTheme),
                            containerColor = activeTheme.surface,
                            labelColor = financeThemeTextPrimary(activeTheme)
                        )
                    )

                    FilterChip(
                        selected = unit == "تومان",
                        onClick = { unit = "تومان" },
                        label = { Text("تومان", fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(14.dp),
colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeTheme.primary,
                            selectedLabelColor = financeThemeOnPrimary(activeTheme),
                            containerColor = activeTheme.surface,
                            labelColor = financeThemeTextPrimary(activeTheme)
                        )
                    )
                }

                OutlinedTextField(
                    value = balanceKeyword,
                    onValueChange = { balanceKeyword = it },
                    label = {
                        Text("کلمه موجودی برای نادیده‌گرفتن مبلغ")
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                HorizontalDivider(
                    color = financeThemeTextSecondary(activeTheme)
                )

                Text(
                    "آزمایش تنظیمات با پیامک نمونه",
                    fontWeight = FontWeight.Bold,
                    color =LocalFinanceTextColor.current
                )

                OutlinedTextField(
                    value = sampleSender,
                    onValueChange = { sampleSender = it },
                    label = { Text("شماره یا نام فرستنده نمونه") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = sampleSms,
                    onValueChange = {
                        sampleSms = it
                        testResult = ""
                    },
                    label = { Text("متن کامل پیامک نمونه") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).autoBringIntoViewOnFocus(),
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = fieldColors
                )

                OutlinedButton(
                    shape = RoundedCornerShape(16.dp),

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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = outlinedButtonColors,
                    border = outlinedButtonBorder
                ) {
                    Text("آزمایش پیامک", fontWeight = FontWeight.SemiBold)
                }

                if (testResult.isNotBlank()) {
                    Text(
                        testResult,
                        color =LocalFinanceTextColor.current
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "فعال بودن تشخیص پیامک",
                        color =LocalFinanceTextColor.current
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
                    shape = RoundedCornerShape(16.dp),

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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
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
                    shape = RoundedCornerShape(16.dp),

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
                        color =LocalFinanceTextColor.current
                    )
                }
            }
        }

        Text(
            "بانک‌های ثبت‌شده",
            style = MaterialTheme.typography.titleLarge,
            letterSpacing = 0.1.sp,
            fontWeight = FontWeight.Bold,
            color =LocalFinanceTextColor.current
        )

        rules.groupBy { it.bankName }.forEach { (groupBankName, bankRules) ->
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                shape = financeThemeShape(activeTheme, 20),
                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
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
                            color =LocalFinanceTextColor.current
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
                    shape = RoundedCornerShape(16.dp),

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
                                modifier = Modifier.fillMaxWidth().shadow(2.dp, financeThemeShape(activeTheme, 22)),
                                shape = financeThemeShape(activeTheme, 20),
                                border = BorderStroke(1.dp, activeTheme.secondary.copy(alpha = 0.16f)),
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
                                        color =LocalFinanceTextColor.current
                                    )

                                    Text(
                                        "واحد مبلغ: ${rule.unit}",
                                        color =LocalFinanceTextColor.current
                                    )
                                    Text(
                                        if (rule.enabled) "فعال" else "غیرفعال",
                                        color =LocalFinanceTextColor.current
                                    )

                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                    shape = RoundedCornerShape(16.dp),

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
                    shape = RoundedCornerShape(16.dp),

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



@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SmsBankSettingsReferenceScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onChanged: () -> Unit,
    onOpenReceived: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val context = LocalContext.current
    val rules = remember(refresh) { runCatching { db.getSmsBankRules() }.getOrDefault(emptyList()) }
    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    val accent = Color(0xFF00DDA5)
    val panel = if (activeTheme.id == "light") Color(0xFFF2FCF7) else Color(0xFF061A12)
    val field = if (activeTheme.id == "light") Color.White else Color(0xFF10271E)
    val primary = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = primary, unfocusedTextColor = primary,
        focusedContainerColor = field, unfocusedContainerColor = field,
        focusedBorderColor = accent, unfocusedBorderColor = accent.copy(alpha = 0.32f),
        focusedLabelColor = accent, unfocusedLabelColor = muted, cursorColor = accent
    )
    var generalEnabled by remember { mutableStateOf(prefs.getBoolean("sms_detection_enabled", true)) }
    var editingId by remember { mutableLongStateOf(-1L) }
    var bankName by remember { mutableStateOf("") }
    var senderKeyword by remember { mutableStateOf("") }
    var incomeKeywords by remember { mutableStateOf("") }
    var expenseKeywords by remember { mutableStateOf("") }
    var amountStart by remember { mutableStateOf("") }
    var amountEnd by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("تومان") }
    var balanceKeyword by remember { mutableStateOf("موجودی") }
    var bankEnabled by remember { mutableStateOf(true) }
    var sampleSender by remember { mutableStateOf("") }
    var sampleSms by remember { mutableStateOf("") }
    var sampleDirection by remember { mutableStateOf("برداشت") }
    var testResult by remember { mutableStateOf("") }
    var formMessage by remember { mutableStateOf("") }
    var pageMessage by remember { mutableStateOf("") }
    var template by remember { mutableStateOf(prefs.getString("sms_template", "{نام عزیز}، تراکنش شما با موفقیت ثبت شد.") ?: "{نام عزیز}، تراکنش شما با موفقیت ثبت شد.") }
    var showTemplate by remember { mutableStateOf(false) }
    var expandedForm by remember { mutableStateOf(false) }
    var step by remember { mutableIntStateOf(1) }
    var withdrawalChecked by remember { mutableStateOf(false) }
    var incomeChecked by remember { mutableStateOf(false) }
    var bankMenuExpanded by remember { mutableStateOf(false) }
    var openMenuId by remember { mutableStateOf<Long?>(null) }
    var deleteTarget by remember { mutableStateOf<SmsBankRule?>(null) }
    val bringBankIntoView = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val bankOptions = remember(rules) {
        (listOf("بانک ملت", "بانک پاسارگاد", "بانک ملی", "بانک تجارت", "بانک مهر ایران", "بلو") + rules.map { it.bankName }).distinct()
    }

    fun clearForm() {
        editingId = -1L; bankName = ""; senderKeyword = ""; incomeKeywords = ""; expenseKeywords = ""
        amountStart = ""; amountEnd = ""; unit = "تومان"; balanceKeyword = "موجودی"; bankEnabled = true
        sampleSender = ""; sampleSms = ""; sampleDirection = "برداشت"; testResult = ""; formMessage = ""
        step = 1; withdrawalChecked = false; incomeChecked = false; bankMenuExpanded = false; expandedForm = false
    }
    fun loadRule(rule: SmsBankRule) {
        val saved = runCatching { db.getSmsBankRules().firstOrNull { it.id == rule.id } }.getOrNull() ?: rule
        editingId = saved.id; bankName = saved.bankName; senderKeyword = saved.senderKeyword
        incomeKeywords = saved.incomeKeywords; expenseKeywords = saved.expenseKeywords
        amountStart = saved.amountStart; amountEnd = saved.amountEnd; unit = saved.unit.ifBlank { "تومان" }
        balanceKeyword = saved.balanceKeyword; bankEnabled = saved.enabled; sampleSender = saved.senderKeyword
        sampleSms = ""; sampleDirection = "برداشت"; testResult = ""; formMessage = ""
        step = 3; withdrawalChecked = saved.expenseKeywords.isNotBlank(); incomeChecked = saved.incomeKeywords.isNotBlank()
        expandedForm = true; pageMessage = ""
    }
    fun currentRule() = SmsBankRule(
        id = editingId, bankName = bankName.trim(), senderKeyword = senderKeyword.trim(),
        incomeKeywords = incomeKeywords, expenseKeywords = expenseKeywords, amountStart = amountStart,
        amountEnd = amountEnd, unit = unit, balanceKeyword = balanceKeyword, enabled = bankEnabled,
        isDefault = rules.firstOrNull { it.id == editingId }?.isDefault ?: false
    )
    fun analyzeSample() {
        val body = BankSmsParser.normalizeDigits(sampleSms)
        if (body.isBlank()) { testResult = "ابتدا متن پیامک نمونه را وارد کنید."; return }
        if (sampleSender.isNotBlank()) senderKeyword = sampleSender.trim()
        val incomeWords = listOf("واریز", "دریافت", "شارژ", "وصول", "حقوق", "سود")
        val expenseWords = listOf("برداشت", "خرید", "انتقال", "کسر", "خروج", "پرداخت")
        val foundIncome = incomeWords.filter { body.contains(it, true) }.distinct()
        val foundExpense = expenseWords.filter { body.contains(it, true) }.distinct()
        if (sampleDirection == "واریز") incomeKeywords = foundIncome.joinToString("، ").ifBlank { "واریز" }
        else expenseKeywords = foundExpense.joinToString("، ").ifBlank { "برداشت" }
        val amountMatch = Regex("[0-9][0-9,٬.]*").find(body)
        if (amountMatch != null) {
            val before = body.substring(0, amountMatch.range.first)
            listOf("به مبلغ", "مبلغ", "وجه", "میزان").filter { before.contains(it) }.maxByOrNull { it.length }?.let { amountStart = it }
            val after = body.substring(amountMatch.range.last + 1)
            (Regex("ریال|تومان").find(after) ?: Regex("ریال|تومان").find(body))?.let { amountEnd = it.value; unit = it.value }
        }
        listOf("موجودی", "مانده").firstOrNull { body.contains(it, true) }?.let { balanceKeyword = it }
        testResult = "پیامک تحلیل شد؛ اطلاعات این مرحله تا ثبت نهایی در فرم نگهداری می‌شود."
    }
    fun checkSample(direction: String): Boolean {
        if (bankName.isBlank()) { testResult = "ابتدا نام بانک را انتخاب یا وارد کنید."; return false }
        if (senderKeyword.isBlank()) { testResult = "شماره یا شناسه فرستنده را وارد کنید."; return false }
        if (sampleSms.isBlank()) { testResult = "متن پیامک نمونه را وارد کنید."; return false }
        sampleDirection = direction; sampleSender = senderKeyword; analyzeSample()
        val parsed = runCatching { BankSmsParser.parse(senderKeyword, sampleSms, listOf(currentRule())) }.getOrNull()
        if (parsed == null) { testResult = "پیامک تشخیص داده نشد؛ متن نمونه و کلمات تشخیص را بررسی کنید."; return false }
        val detectedIncome = parsed.type.contains("درآمد") || parsed.type.contains("واریز")
        if (detectedIncome != (direction == "واریز")) {
            testResult = "نوع پیامک با مرحله انتخاب‌شده هماهنگ نیست."
            return false
        }
        testResult = "پیامک $direction با موفقیت بررسی شد."
        return true
    }

    @Composable
    fun Field(label: String, value: String, update: (String) -> Unit, hint: String = "", lines: Int = 1) {
        OutlinedTextField(
            value = value, onValueChange = { update(it); testResult = ""; formMessage = "" },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), label = { Text(label) },
            placeholder = { if (hint.isNotBlank()) Text(hint, color = muted) },
            singleLine = lines == 1, minLines = lines, shape = RoundedCornerShape(14.dp), colors = fieldColors
        )
    }
    @Composable
    fun BankField() {
        Column(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = bankName, onValueChange = { bankName = it; pageMessage = ""; withdrawalChecked = false; incomeChecked = false },
                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), label = { Text("نام بانک") },
                    placeholder = { Text("نام بانک را انتخاب یا وارد کنید") }, singleLine = true,
                    trailingIcon = { IconButton(onClick = { bankMenuExpanded = true }) { Icon(Icons.Default.ArrowDropDown, "انتخاب بانک", tint = accent) } },
                    shape = RoundedCornerShape(14.dp), colors = fieldColors
                )
                DropdownMenu(expanded = bankMenuExpanded, onDismissRequest = { bankMenuExpanded = false }) {
                    bankOptions.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { bankName = option; bankMenuExpanded = false; withdrawalChecked = false; incomeChecked = false }) }
                }
            }
            Text("الزامی", modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, top = 2.dp), color = Color.Red, fontSize = 10.sp)
        }
    }
    @Composable
    fun Stepper() {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                (1..3).forEach { value ->
                    Box(Modifier.size(36.dp).clip(CircleShape)
                        .background(if (value <= step) accent else Color.Transparent)
                        .border(1.5.dp, if (value <= step) accent else muted.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center) {
                        Text(value.toString(), color = if (value <= step) Color.Black else primary, fontWeight = FontWeight.Bold)
                    }
                    if (value < 3) Box(Modifier.weight(1f).height(3.dp).background(if (value < step) accent else muted.copy(alpha = 0.35f)))
                }
            }
        }
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(46.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = accent, modifier = Modifier.size(27.dp)) }
            Text("تنظیم پیامک‌ها", color = primary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            IconButton(onClick = onOpenReceived, modifier = Modifier.size(46.dp)) { Icon(Icons.Default.Mail, "پیامک‌های دریافتی", tint = accent, modifier = Modifier.size(29.dp)) }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(painterResource(R.drawable.ic_support_mascot), "ورود به دستیار هوشمند", Modifier.size(108.dp).clickable {
                    context.getSharedPreferences("smart_support_chat", Context.MODE_PRIVATE)
                        .edit().putBoolean("sms_support_entry", true).apply()
                    onOpenSupport()
                }, contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("دریافت پیام‌های اطلاع‌رسانی", color = primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("دریافت پیامک تراکنش‌ها و هشدارها", color = muted, fontSize = 11.sp)
                }
                Switch(checked = generalEnabled, onCheckedChange = {
                    generalEnabled = it; prefs.edit().putBoolean("sms_detection_enabled", it).apply()
                }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent))
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth().clickable { expandedForm = !expandedForm }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalance, null, tint = accent, modifier = Modifier.size(29.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp), horizontalAlignment = Alignment.End) {
                        Text(if (editingId > 0L) "ویرایش بانک" else "ثبت بانک جدید", color = primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (!expandedForm) Text(if (editingId > 0L) "برای تغییر اطلاعات بانک لمس کنید" else "برای شروع ثبت بانک لمس کنید", color = muted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { if (!expandedForm && editingId < 0L) clearForm(); expandedForm = !expandedForm }) {
                        Icon(if (expandedForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = accent)
                    }
                }

                if (expandedForm && editingId > 0L) {
                    Text("اطلاعات ثبت‌شده بانک", color = accent, fontWeight = FontWeight.Bold)
                    BankField()
                    Field("شماره فرستنده", senderKeyword, { senderKeyword = it })
                    Field("کلمات پیامک واریز", incomeKeywords, { incomeKeywords = it })
                    Field("کلمات پیامک برداشت", expenseKeywords, { expenseKeywords = it })
                    Field("عبارت قبل از مبلغ", amountStart, { amountStart = it })
                    Field("عبارت بعد از مبلغ", amountEnd, { amountEnd = it })
                    Field("کلمه تشخیص موجودی", balanceKeyword, { balanceKeyword = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Text("واحد مبلغ", color = primary, fontWeight = FontWeight.SemiBold); Spacer(Modifier.width(10.dp))
                        FilterChip(selected = unit == "تومان", onClick = { unit = "تومان" }, label = { Text("تومان") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.Black, labelColor = primary))
                        Spacer(Modifier.width(6.dp))
                        FilterChip(selected = unit == "ریال", onClick = { unit = "ریال" }, label = { Text("ریال") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.Black, labelColor = primary))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = bankEnabled, onCheckedChange = { bankEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent))
                        Text("فعال بودن تشخیص این بانک", color = primary)
                    }
                    Button(onClick = {
                        if (bankName.isBlank()) formMessage = "نام بانک را وارد کنید."
                        else if (runCatching { db.saveSmsBankRule(currentRule()) }.getOrDefault(false)) {
                            clearForm(); onChanged(); pageMessage = "تغییرات بانک با موفقیت ذخیره شد."
                        } else formMessage = "ذخیره تغییرات انجام نشد."
                    }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)) {
                        Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("ذخیره تغییرات", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { clearForm() }, modifier = Modifier.align(Alignment.End)) { Text("لغو ویرایش", color = muted) }
                    if (formMessage.isNotBlank()) Text(formMessage, color = Color.Red, fontSize = 12.sp)
                }

                if (expandedForm && editingId <= 0L) {
                    Text("مرحله $step از ۳", color = accent, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.End))
                    Stepper()
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = field), border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            when (step) {
                                1 -> {
                                    Text("مرحله اول: اطلاعات بانک و پیامک برداشت", color = primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("نام بانک و نمونه پیامک برداشت را وارد کنید.", color = muted, fontSize = 12.sp)
                                    BankField()
                                    Field("شماره فرستنده", senderKeyword, { senderKeyword = it; sampleSender = it; withdrawalChecked = false; incomeChecked = false }, "شماره یا شناسه فرستنده...")
                                    Field("نمونه پیامک برداشت", sampleSms, { sampleSms = it; withdrawalChecked = false }, "متن کامل پیامک برداشت را وارد کنید...", 3)
                                }
                                2 -> {
                                    Text("مرحله دوم: ثبت پیامک واریز", color = primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("نمونه پیامک واریز را وارد کنید؛ اطلاعات برداشت حفظ می‌شود.", color = muted, fontSize = 12.sp)
                                    Text("بانک: $bankName", color = primary, fontWeight = FontWeight.SemiBold)
                                    Field("شماره فرستنده", senderKeyword, { senderKeyword = it; sampleSender = it; withdrawalChecked = false; incomeChecked = false })
                                    Field("نمونه پیامک واریز", sampleSms, { sampleSms = it; incomeChecked = false }, "متن کامل پیامک واریز را وارد کنید...", 3)
                                }
                                else -> {
                                    Text("مرحله سوم: بررسی و ثبت نهایی", color = primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("اطلاعات هر دو جهت را بررسی کنید؛ سپس بانک ذخیره می‌شود.", color = muted, fontSize = 12.sp)
                                    Field("شماره فرستنده", senderKeyword, { senderKeyword = it })
                                    Field("کلمات پیامک واریز", incomeKeywords, { incomeKeywords = it })
                                    Field("کلمات پیامک برداشت", expenseKeywords, { expenseKeywords = it })
                                    Field("عبارت قبل از مبلغ", amountStart, { amountStart = it })
                                    Field("عبارت بعد از مبلغ", amountEnd, { amountEnd = it })
                                    Field("کلمه تشخیص موجودی", balanceKeyword, { balanceKeyword = it })
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                        Text("واحد مبلغ", color = primary, fontWeight = FontWeight.SemiBold); Spacer(Modifier.width(10.dp))
                                        FilterChip(selected = unit == "تومان", onClick = { unit = "تومان" }, label = { Text("تومان") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.Black, labelColor = primary))
                                        Spacer(Modifier.width(6.dp))
                                        FilterChip(selected = unit == "ریال", onClick = { unit = "ریال" }, label = { Text("ریال") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.Black, labelColor = primary))
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Switch(checked = bankEnabled, onCheckedChange = { bankEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent))
                                        Text("فعال بودن تشخیص این بانک", color = primary)
                                    }
                                }
                            }
                        }
                    }

                    if ((step == 1 && withdrawalChecked) || (step == 2 && incomeChecked)) {
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.13f)), border = BorderStroke(1.dp, accent)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.CheckCircle, null, tint = accent, modifier = Modifier.size(28.dp))
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text(if (step == 1) "پیامک برداشت با موفقیت بررسی شد" else "پیامک واریز با موفقیت بررسی شد", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(if (step == 1) "اطلاعات برداشت نگه داشته شد؛ مرحله بعد پیامک واریز را ثبت کنید." else "هر دو پیامک آماده ثبت نهایی هستند.", color = muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    if (testResult.isNotBlank()) Text(testResult, color = if (testResult.contains("موفقیت") || testResult.contains("تحلیل شد")) accent else muted, fontSize = 12.sp)
                    if (formMessage.isNotBlank()) Text(formMessage, color = Color.Red, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (step > 1) OutlinedButton(onClick = { step--; sampleSms = ""; testResult = "" }, modifier = Modifier.weight(0.8f).height(50.dp), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, accent), colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)) { Text("مرحله قبل") }
                        Button(
                            onClick = {
                                when (step) {
                                    1 -> if (withdrawalChecked) {
                                        step = 2; sampleDirection = "واریز"; sampleSms = ""; sampleSender = senderKeyword; testResult = ""
                                    } else if (checkSample("برداشت")) { withdrawalChecked = true; formMessage = "" }
                                    2 -> if (incomeChecked) { step = 3; testResult = "" }
                                        else if (checkSample("واریز")) { incomeChecked = true; formMessage = "" }
                                    else -> {
                                        if (bankName.isBlank()) formMessage = "نام بانک را وارد کنید."
                                        else if (incomeKeywords.isBlank() || expenseKeywords.isBlank()) formMessage = "هر دو پیامک واریز و برداشت باید ثبت و بررسی شوند."
                                        else if (runCatching { db.saveSmsBankRule(currentRule()) }.getOrDefault(false)) {
                                            clearForm(); onChanged(); pageMessage = "بانک با هر دو پیامک واریز و برداشت ثبت شد."
                                        } else formMessage = "ثبت نهایی بانک انجام نشد؛ نام بانک ممکن است تکراری باشد."
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.2f).height(50.dp), shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)
                        ) {
                            Text(when (step) {
                                1 -> if (withdrawalChecked) "ادامه و ثبت پیامک واریز" else "ثبت پیامک برداشت"
                                2 -> if (incomeChecked) "ادامه و بررسی نهایی" else "ثبت پیامک واریز"
                                else -> "ثبت نهایی بانک"
                            }, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp)); Icon(Icons.Default.ArrowForward, null)
                        }
                    }
                }
            }
        }

        if (pageMessage.isNotBlank()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f)), border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))) {
                Text(pageMessage, Modifier.fillMaxWidth().padding(12.dp), color = accent, textAlign = TextAlign.End, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Layers, null, tint = accent, modifier = Modifier.size(27.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp), horizontalAlignment = Alignment.End) {
                        Text("بانک‌های ثبت‌شده", color = primary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("مدیریت بانک‌های فعال شما", color = muted, fontSize = 11.sp)
                    }
                }
                if (rules.isEmpty()) Text("هنوز بانکی ثبت نشده است.", Modifier.fillMaxWidth().padding(vertical = 14.dp), color = muted, textAlign = TextAlign.Center, fontSize = 12.sp)
                rules.forEach { rule ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = field), border = BorderStroke(1.dp, accent.copy(alpha = 0.34f))) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                IconButton(onClick = { openMenuId = rule.id }) { Icon(Icons.Default.MoreVert, "گزینه‌های ${rule.bankName}", tint = accent, modifier = Modifier.size(25.dp)) }
                                DropdownMenu(expanded = openMenuId == rule.id, onDismissRequest = { openMenuId = null }) {
                                    DropdownMenuItem(text = { Text("ویرایش") }, leadingIcon = { Icon(Icons.Default.Edit, null, tint = accent) }, onClick = {
                                        openMenuId = null; loadRule(rule); scope.launch { bringBankIntoView.bringIntoView() }
                                    })
                                    if (!rule.isDefault) {
                                        DropdownMenuItem(text = { Text("حذف بانک", color = Color(0xFFFF4B5C)) }, leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF4B5C)) }, onClick = {
                                            openMenuId = null; deleteTarget = rule
                                        })
                                    }
                                }
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { value -> db.setSmsBankRuleEnabled(rule.id, value); onChanged() }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent))
                            Box(Modifier.width(1.dp).height(43.dp).background(accent.copy(alpha = 0.28f)))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(rule.bankName, color = primary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                                val updatedLabel = if (rule.updatedAt > 0L) {
                                    val raw = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(rule.updatedAt))
                                    "آخرین بروزرسانی: " + formatDisplayDate(raw, prefs.getString("date_format", "شمسی") ?: "شمسی")
                                } else "آخرین بروزرسانی: —"
                                Text(updatedLabel, color = muted, fontSize = 10.sp, maxLines = 1)
                            }
                            if (hasAvailableBankLogo(context, rule.bankName)) BankLogoDisplay(rule.bankName, activeTheme, 54.dp)
                            else Box(Modifier.size(54.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AccountBalance, null, tint = accent, modifier = Modifier.size(29.dp))
                            }
                        }
                    }
                }
                OutlinedButton(onClick = {
                    clearForm(); expandedForm = true; pageMessage = ""
                    scope.launch { bringBankIntoView.bringIntoView() }
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.5.dp, accent), colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)) {
                    Icon(Icons.Default.Add, null, tint = accent); Spacer(Modifier.width(8.dp)); Text("افزودن بانک جدید", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))) {
            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth().clickable { showTemplate = !showTemplate }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Icon(if (showTemplate) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = accent)
                    Text("قالب پیام اطلاع‌رسانی", color = primary, fontWeight = FontWeight.SemiBold)
                }
                if (showTemplate) {
                    OutlinedTextField(value = template, onValueChange = { template = it }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), label = { Text("قالب متن پیام") }, minLines = 2, shape = RoundedCornerShape(14.dp), colors = fieldColors)
                    Button(onClick = { prefs.edit().putString("sms_template", template).apply(); pageMessage = "قالب پیام ذخیره شد." }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)) { Text("ذخیره قالب") }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف بانک") },
            text = { Text("بانک «${target.bankName}» و تنظیمات پیامک واریز و برداشت آن حذف شود؟") },
            confirmButton = {
                TextButton(onClick = {
                    val deleted = runCatching { db.deleteSmsBankRule(target.id) }.getOrDefault(false)
                    deleteTarget = null
                    if (deleted) {
                        if (editingId == target.id) clearForm()
                        onChanged()
                        pageMessage = "بانک ${target.bankName} حذف شد."
                    } else pageMessage = "حذف بانک انجام نشد."
                }) { Text("حذف بانک", color = Color(0xFFFF4B5C)) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("انصراف", color = muted) } },
            containerColor = panel, titleContentColor = primary, textContentColor = muted
        )
    }
}

@Composable
private fun ReceivedBankSmsReferenceScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val messages = remember(refresh) { db.getPendingSms() }
    var selected by remember { mutableStateOf<PendingBankSms?>(null) }
    val accent = Color(0xFF00DDA5)
    val panel = if (activeTheme.id == "light") Color(0xFFF4FCF8) else Color(0xFF071A12)
    val primaryText = financeThemeTextPrimary(activeTheme)
    val secondaryText = financeThemeTextSecondary(activeTheme)
    val number = NumberFormat.getInstance(Locale("fa", "IR"))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(46.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = accent, modifier = Modifier.size(27.dp))
            }
            Text("پیامک‌های دریافتی", color = primaryText, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            IconButton(onClick = { messages.forEach { db.deletePendingSms(it.id) }; onChanged() }, enabled = messages.isNotEmpty(), modifier = Modifier.size(46.dp)) {
                Icon(Icons.Default.Delete, "حذف همه پیامک‌ها", tint = accent, modifier = Modifier.size(27.dp))
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(painterResource(R.drawable.ic_support_mascot), null, Modifier.size(112.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("مشاهده و مدیریت", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("پیامک‌های دریافتی شما", color = secondaryText, fontSize = 12.sp)
                }
            }
        }
        if (messages.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = panel)) {
                Text("هنوز پیامک بانکی ثبت‌شده‌ای وجود ندارد.", Modifier.fillMaxWidth().padding(22.dp), color = secondaryText, textAlign = TextAlign.Center)
            }
        }
        messages.forEach { item ->
            val isIncome = item.type.contains("درآمد") || item.type.contains("واریز")
            val title = if (isIncome) "واریز به حساب" else "پرداخت موفق"
            val dateRaw = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(item.receivedAt))
            val dateText = displayDate(dateRaw)
            val timeText = dateText.substringAfterLast(' ')
            val dayText = dateText.substringBeforeLast(' ')
            Card(Modifier.fillMaxWidth().clickable { selected = item }, shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.ChevronLeft, null, tint = primaryText, modifier = Modifier.size(25.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(timeText, color = primaryText, fontSize = 12.sp)
                        Text(dayText, color = secondaryText, fontSize = 11.sp)
                    }
                    Column(Modifier.weight(2f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, color = primaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(item.bankName + " • مبلغ: " + number.format(item.amount) + " تومان", color = secondaryText, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.AccountBalance, null, tint = accent, modifier = Modifier.size(30.dp))
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = panel), border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Info, null, tint = accent, modifier = Modifier.size(30.dp))
                Text("تمام پیامک‌های پردازش‌شده به‌صورت خودکار در این بخش نگهداری می‌شوند.", color = secondaryText, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }
        }
    }
    selected?.let { item ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(item.bankName) },
            text = { Text((if (item.type.contains("درآمد") || item.type.contains("واریز")) "واریز" else "برداشت") + " • " + number.format(item.amount) + " تومان") },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("بستن") } },
            dismissButton = { TextButton(onClick = { db.deletePendingSms(item.id); selected = null; onChanged() }) { Text("حذف پیام") } }
        )
    }
}

@Composable
private fun ReferencePageHeader(
    title: String,
    icon: ImageVector,
    activeTheme: AppThemePreset,
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            Modifier.size(42.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = activeTheme.primary, modifier = Modifier.size(30.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت",
                    tint = activeTheme.primary, modifier = Modifier.size(27.dp))
            }
        } else {
            Spacer(Modifier.size(42.dp))
        }
    }
}

@Composable
private fun ReferenceMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    activeTheme: AppThemePreset,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (activeTheme.id == "light") accent.copy(alpha = 0.08f) else accent.copy(alpha = 0.13f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(23.dp))
                Text(label, color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(value, color = financeThemeTextPrimary(activeTheme), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text("تومان", color = financeThemeTextSecondary(activeTheme), fontSize = 10.sp)
        }
    }
}

@Composable
private fun TransactionDetailScreen(
    item: MoneyTransaction,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val isIncome = item.type == "درآمد"
    val accent = if (isIncome) financeThemeIncomeColor(activeTheme) else financeThemeExpenseColor(activeTheme)
    val number = NumberFormat.getInstance(Locale("fa", "IR"))
    val primary = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = activeTheme.primary) }
            Text("جزئیات تراکنش", color = primary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.size(48.dp))
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface), border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))) {
            Column(Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(76.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(transactionCategoryIcon(item), null, tint = accent, modifier = Modifier.size(38.dp))
                }
                Text(item.category.ifBlank { item.type }, color = primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text((if (isIncome) "+" else "−") + number.format(item.amount) + " تومان", color = accent, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text(item.type, color = secondary, fontSize = 13.sp)
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface), border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.16f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                DetailInfoRow("دسته‌بندی", item.category.ifBlank { "—" }, activeTheme)
                Divider(color = activeTheme.primary.copy(alpha = 0.12f))
                DetailInfoRow("نوع تراکنش", item.type, activeTheme)
                Divider(color = activeTheme.primary.copy(alpha = 0.12f))
                DetailInfoRow("تاریخ و ساعت", displayDate(item.date), activeTheme)
                val bankName = transactionBankName(item.note, context)
                val userDescription = transactionUserDescription(item.note, bankName)
                if (bankName.isNotBlank() || userDescription.isNotBlank()) {
                    Divider(color = activeTheme.primary.copy(alpha = 0.12f))
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("توضیحات", color = secondary, fontSize = 12.sp)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (bankName.isNotBlank()) {
                                BankLogoDisplay(bankName, activeTheme)
                            }
                            if (userDescription.isNotBlank()) {
                                Text(
                                    userDescription,
                                    modifier = Modifier.weight(1f),
                                    color = primary,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, financeThemeExpenseColor(activeTheme)), colors = ButtonDefaults.outlinedButtonColors(contentColor = financeThemeExpenseColor(activeTheme))) {
                Icon(Icons.Default.DeleteOutline, null); Spacer(Modifier.width(6.dp)); Text("حذف تراکنش")
            }
            Button(onClick = onEdit, modifier = Modifier.weight(1f), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))) {
                Icon(Icons.Default.Edit, null); Spacer(Modifier.width(6.dp)); Text("ویرایش تراکنش")
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, activeTheme: AppThemePreset) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(value, color = financeThemeTextPrimary(activeTheme), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = financeThemeTextSecondary(activeTheme), fontSize = 12.sp)
    }
}

@Composable
private fun ReferenceTransactionScreen(
    transactions: List<MoneyTransaction>,
    activeTheme: AppThemePreset,
    initialType: String,
    initialCategory: String = "",
    onBack: () -> Unit,
    onEdit: (MoneyTransaction) -> Unit,
    onDelete: (MoneyTransaction) -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(initialType.takeIf { it in listOf("همه", "درآمد", "هزینه") } ?: "همه") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedPeriod by remember { mutableStateOf("همه") }
    var showPeriodMenu by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<MoneyTransaction?>(null) }
    BackHandler(enabled = selectedTransaction != null) {
        selectedTransaction = null
    }
    LaunchedEffect(initialType) {
        if (initialType in listOf("همه", "درآمد", "هزینه")) selectedType = initialType
    }
    LaunchedEffect(initialCategory) { selectedCategory = initialCategory }
    selectedTransaction?.let { item ->
        TransactionDetailScreen(
            item,
            activeTheme,
            { selectedTransaction = null },
            {
                selectedTransaction = null
                onEdit(item)
            },
            {
                selectedTransaction = null
                onDelete(item)
            }
        )
        return
    }
    val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val today = dateFormat.format(Date())
    val month = today.substringBeforeLast("/")
    val filtered = remember(transactions, search, selectedType, selectedPeriod, today) {
        transactions.filter { item ->
            val query = search.trim()
            val typeMatch = selectedType == "همه" || item.type == selectedType
            val categoryMatch = selectedCategory.isBlank() || item.category == selectedCategory
            val searchMatch = query.isBlank() ||
                item.category.contains(query, true) ||
                item.note.contains(query, true) ||
                item.amount.toString().contains(toEnglishDigits(query))
            val periodMatch = when (selectedPeriod) {
                "امروز" -> item.date.startsWith(today)
                "این ماه" -> item.date.startsWith(month)
                else -> true
            }
            typeMatch && categoryMatch && searchMatch && periodMatch
        }.sortedWith(compareByDescending<MoneyTransaction> { it.date }.thenByDescending { it.id })
    }
    val income = filtered.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expenses = filtered.filter { it.type == "هزینه" }.sumOf { it.amount }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = financeThemeTextPrimary(activeTheme),
        unfocusedTextColor = financeThemeTextPrimary(activeTheme),
        focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.45f),
        focusedLabelColor = financeThemeTextPrimary(activeTheme),
        unfocusedLabelColor = financeThemeTextSecondary(activeTheme),
        cursorColor = activeTheme.primary
    )
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ReferencePageHeader("تراکنش‌ها", Icons.Default.ReceiptLong, activeTheme, onBack)
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
            placeholder = { Text("جست‌وجو در تراکنش‌ها...", color = financeThemeTextSecondary(activeTheme)) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = activeTheme.primary) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = fieldColors
        )
        if (selectedCategory.isNotBlank()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { selectedCategory = "" }) {
                    Text("حذف فیلتر دسته: $selectedCategory  ×", color = activeTheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("همه", "درآمد", "هزینه").forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) },
                    shape = RoundedCornerShape(15.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (type == "هزینه") financeThemeExpenseColor(activeTheme) else activeTheme.primary,
                        selectedLabelColor = Color.White,
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
            }
            Box(Modifier.weight(1f)) {
                FilterChip(
                    selected = selectedPeriod != "همه",
                    onClick = { showPeriodMenu = true },
                    label = { Text(selectedPeriod) },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(17.dp)) },
                    shape = RoundedCornerShape(15.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primary,
                        selectedLabelColor = financeThemeOnPrimary(activeTheme),
                        containerColor = activeTheme.surface,
                        labelColor = financeThemeTextSecondary(activeTheme)
                    )
                )
                DropdownMenu(expanded = showPeriodMenu, onDismissRequest = { showPeriodMenu = false }) {
                    listOf("همه", "امروز", "این ماه").forEach { value ->
                        DropdownMenuItem(text = { Text(value) }, onClick = { selectedPeriod = value; showPeriodMenu = false })
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            ReferenceMetricCard("جمع هزینه", NumberFormat.getInstance(Locale("fa", "IR")).format(expenses), Icons.Default.ShoppingCart, financeThemeExpenseColor(activeTheme), activeTheme, Modifier.weight(1f))
            ReferenceMetricCard("جمع درآمد", NumberFormat.getInstance(Locale("fa", "IR")).format(income), Icons.Default.TrendingUp, financeThemeIncomeColor(activeTheme), activeTheme, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("مشاهده " + filtered.size + " مورد", color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
            Text("تراکنش‌های اخیر", color = financeThemeTextPrimary(activeTheme), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        if (filtered.isEmpty()) {
            EmptyCard("هنوز تراکنشی برای این فیلتر ثبت نشده است.", activeTheme)
        } else {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filtered.forEachIndexed { index, item ->
                    val isIncome = item.type == "درآمد"
                    val tint = if (isIncome) financeThemeIncomeColor(activeTheme) else financeThemeExpenseColor(activeTheme)
                    val categoryIcon = transactionCategoryIcon(item)
                    val bankName = transactionBankName(item.note, context)
                    val userDescription = transactionUserDescription(item.note, bankName)
                    var showActions by remember(item.id) { mutableStateOf(false) }
                    Card(
                        Modifier.fillMaxWidth().clickable { selectedTransaction = item },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.42f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                                        .background(tint.copy(alpha = 0.13f))
                                        .border(1.dp, tint.copy(alpha = 0.48f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(categoryIcon, null, tint = tint, modifier = Modifier.size(25.dp))
                                }
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(item.category.ifBlank { item.type }, color = financeThemeTextPrimary(activeTheme), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                    Text(displayDate(item.date), color = financeThemeTextSecondary(activeTheme), fontSize = 11.sp)
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text((if (isIncome) "+" else "−") + NumberFormat.getInstance(Locale("fa", "IR")).format(item.amount),
                                        color = tint, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                    Text("تومان", color = tint.copy(alpha = 0.85f), fontSize = 10.sp)
                                }
                                Box {
                                    IconButton(onClick = { showActions = true }, modifier = Modifier.size(32.dp).background(activeTheme.background, CircleShape)) {
                                        Icon(Icons.Default.MoreVert, null, tint = financeThemeTextSecondary(activeTheme), modifier = Modifier.size(17.dp))
                                    }
                                    DropdownMenu(expanded = showActions, onDismissRequest = { showActions = false }) {
                                        DropdownMenuItem(
                                            text = { Text("ویرایش تراکنش") },
                                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                                            onClick = { showActions = false; onEdit(item) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("حذف تراکنش") },
                                            leadingIcon = { Icon(Icons.Default.DeleteOutline, null) },
                                            onClick = { showActions = false; onDelete(item) }
                                        )
                                    }
                                }
                            }
                            if (bankName.isNotBlank() || userDescription.isNotBlank()) {
                                Divider(color = tint.copy(alpha = 0.16f))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    if (bankName.isNotBlank()) BankLogoDisplay(bankName, activeTheme, 36.dp)
                                    if (userDescription.isNotBlank()) {
                                        Text(userDescription, modifier = Modifier.weight(1f), color = financeThemeTextSecondary(activeTheme),
                                            fontSize = 11.sp, textAlign = TextAlign.End, maxLines = 2)
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                    Text(if (isIncome) "درآمد" else "هزینه", color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceChartsScreen(
    transactions: List<MoneyTransaction>,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onCategorySelected: (String) -> Unit
) {
    var selectedRange by remember { mutableStateOf("ماه") }
    val ranges = listOf("هفته", "ماه", "سه ماه", "شش ماه", "سال")
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
    val today = formatter.format(Date())
    val dayCount = when (selectedRange) { "هفته" -> 7; "سه ماه" -> 90; "شش ماه" -> 180; "سال" -> 365; else -> 30 }
    val startCalendar = (Calendar.getInstance(Locale("fa", "IR")).clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(dayCount - 1)) }
    val startDate = formatter.format(startCalendar.time)
    val rows = transactions.filter { it.date.take(10) in startDate..today }
    val income = rows.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expenses = rows.filter { it.type == "هزینه" }.sumOf { it.amount }
    val remaining = income - expenses
    val categories = collapseExpenseCategoryTotals(
        rows.filter { it.type == "هزینه" }
            .groupBy { it.category.ifBlank { "سایر" } }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    )
    val palette = listOf(Color(0xFFEC4D83), Color(0xFFFFBD4A), Color(0xFF3D9DFF), Color(0xFF00D6A0), Color(0xFFAB79E8))
    val segmentCount = if (selectedRange == "هفته") 7 else 5
    val buckets = (0 until segmentCount).map { index ->
        val fromOffset = index * dayCount / segmentCount
        val toOffset = ((index + 1) * dayCount / segmentCount - 1).coerceAtLeast(fromOffset)
        val from = (startCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, fromOffset) }
        val to = (startCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, toOffset) }
        val fromKey = formatter.format(from.time)
        val toKey = formatter.format(to.time)
        val selected = rows.filter { it.date.take(10) in fromKey..toKey }
        val label = formatter.format(from.time).substringAfterLast("/")
        Triple(label, selected.filter { it.type == "درآمد" }.sumOf { it.amount }, selected.filter { it.type == "هزینه" }.sumOf { it.amount })
    }
    val maxBar = buckets.maxOfOrNull { maxOf(it.second, it.third) }?.coerceAtLeast(1L) ?: 1L
    val primary = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSubpageHeader("گزارش‌ها و PDF", activeTheme, onBack)
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(settingsCardSurface(activeTheme)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            ranges.forEach { range ->
                val selected = selectedRange == range
                Box(Modifier.weight(1f).clip(CircleShape).background(if (selected) activeTheme.primary else Color.Transparent)
                    .clickable { selectedRange = range }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(range, color = if (selected) financeThemeOnPrimary(activeTheme) else secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme)),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.15f))) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(8.dp).background(financeThemeIncomeColor(activeTheme), CircleShape))
                            Text("درآمد", color = secondary, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(8.dp).background(financeThemeExpenseColor(activeTheme), CircleShape))
                            Text("هزینه", color = secondary, fontSize = 11.sp)
                        }
                    }
                    Text("روند درآمد و هزینه", color = primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Column(
                            Modifier.width(31.dp).height(175.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            (4 downTo 0).forEach { level ->
                                val axisValue = maxBar * level / 4L
                                val axisText = if (maxBar >= 1_000_000L) {
                                    NumberFormat.getInstance(Locale("fa", "IR")).format(axisValue / 1_000_000L) + "M"
                                } else {
                                    NumberFormat.getInstance(Locale("fa", "IR")).format(axisValue)
                                }
                                Text(axisText, color = secondary, fontSize = 8.sp, maxLines = 1)
                            }
                        }
                        androidx.compose.foundation.Canvas(Modifier.weight(1f).height(175.dp)) {
                            val groupWidth = size.width / buckets.size.coerceAtLeast(1)
                            val barWidth = (groupWidth * 0.27f).coerceAtMost(19.dp.toPx())
                            for (line in 0..4) {
                                val y = size.height * line / 4f
                                drawLine(secondary.copy(alpha = 0.14f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
                            }
                            buckets.forEachIndexed { index, entry ->
                                val center = groupWidth * (index + 0.5f)
                                val hIncome = size.height * entry.second.toFloat() / maxBar.toFloat()
                                val hExpense = size.height * entry.third.toFloat() / maxBar.toFloat()
                                drawRect(financeThemeIncomeColor(activeTheme), androidx.compose.ui.geometry.Offset(center - barWidth - 1.dp.toPx(), size.height - hIncome), androidx.compose.ui.geometry.Size(barWidth, hIncome))
                                drawRect(financeThemeExpenseColor(activeTheme), androidx.compose.ui.geometry.Offset(center + 1.dp.toPx(), size.height - hExpense), androidx.compose.ui.geometry.Size(barWidth, hExpense))
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        buckets.forEach { Text(it.first, color = secondary, fontSize = 9.sp) }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.15f))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("دسته‌بندی هزینه‌ها", color = primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (categories.isEmpty()) {
                    Text("در این بازه هزینه‌ای ثبت نشده است.", color = secondary, fontSize = 12.sp)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                        androidx.compose.foundation.Canvas(
                            Modifier.size(156.dp).pointerInput(categories, expenses) {
                                awaitEachGesture {
                                    val down = awaitFirstDown()
                                    val up = waitForUpOrCancellation()
                                    if (up != null) {
                                        val tap = down.position
                                        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                        val dx = tap.x - center.x
                                        val dy = tap.y - center.y
                                        val radius = kotlin.math.sqrt(dx * dx + dy * dy)
                                        val minDimension = minOf(size.width, size.height).toFloat()
                                        val ringRadius = minDimension * 0.36f
                                        if (kotlin.math.abs(radius - ringRadius) <= minDimension * 0.19f) {
                                            var touchAngle = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                            if (touchAngle < 0f) touchAngle += 360f
                                            val total = expenses.coerceAtLeast(1L).toFloat()
                                            var start = 0f
                                            categories.forEach { item ->
                                                val sweep = 360f * item.second.toFloat() / total
                                                if (touchAngle >= start && touchAngle < start + sweep) {
                                                    onCategorySelected(item.first)
                                                }
                                                start += sweep
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            val total = expenses.coerceAtLeast(1L).toFloat()
                            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(25.dp.toPx())
                            var angle = -90f
                            categories.forEachIndexed { index, item ->
                                val sweep = 360f * item.second.toFloat() / total
                                drawArc(palette[index % palette.size], angle, sweep, false, style = stroke)
                                angle += sweep
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEachIndexed { index, item ->
                                val pct = if (expenses > 0) (item.second * 100.0 / expenses).toInt() else 0
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onCategorySelected(item.first) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(8.dp).background(palette[index % palette.size], CircleShape))
                                    Text(item.first, color = primary, fontSize = 11.sp, maxLines = 1)
                                    Spacer(Modifier.weight(1f))
                                    Text(pct.toString() + "٪", color = secondary, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.13f))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("خلاصه مالی این بازه", color = primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(NumberFormat.getInstance(Locale("fa", "IR")).format(income), color = financeThemeIncomeColor(activeTheme), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("درآمد", color = secondary, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(NumberFormat.getInstance(Locale("fa", "IR")).format(expenses), color = financeThemeExpenseColor(activeTheme), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("هزینه", color = secondary, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(NumberFormat.getInstance(Locale("fa", "IR")).format(remaining), color = primary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("مانده", color = secondary, fontSize = 11.sp)
                    }
                }
            }
        }
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth().height(49.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))) {
            Icon(Icons.Default.PictureAsPdf, null)
            Spacer(Modifier.width(8.dp))
            Text("ذخیره گزارش PDF", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReferenceBudgetScreen(
    db: FinanceDb,
    transactions: List<MoneyTransaction>,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onAlerts: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var monthlyBudget by remember { mutableStateOf(prefs.getLong("monthly_budget_limit", 0L).toString().takeUnless { it == "0" } ?: "") }
    var showBudgetEditor by remember { mutableStateOf(false) }
    var dailyExpanded by remember { mutableStateOf(false) }
    var dailyLimit by remember { mutableStateOf(db.getDailyLimit().takeIf { it > 0L }?.toString() ?: "") }
    val today = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR")).format(Date())
    val monthKey = today.substringBeforeLast("/")
    val expenses = transactions.filter { it.type == "هزینه" && it.date.startsWith(monthKey) }
    val todayExpenses = transactions.filter { it.type == "هزینه" && it.date == today }.sumOf { it.amount }
    val totalSpent = expenses.sumOf { it.amount }
    val enabledAlertPercentages = remember(db) { db.getBudgetAlerts().filter { it.enabled }.map { it.percentage }.distinct().sorted() }
    val budgetValue = monthlyBudget.toLongOrNull() ?: 0L
    val dailyValue = dailyLimit.toLongOrNull() ?: db.getDailyLimit()
    val monthlyProgress = if (budgetValue > 0L) (totalSpent.toDouble() / budgetValue.toDouble()).toFloat().coerceAtLeast(0f) else 0f
    val dailyProgress = if (dailyValue > 0L) (todayExpenses.toDouble() / dailyValue.toDouble()).toFloat().coerceAtLeast(0f) else 0f
    val monthlyRemaining = (budgetValue - totalSpent).coerceAtLeast(0L)
    val dailyRemaining = (dailyValue - todayExpenses).coerceAtLeast(0L)
    val reachedAlertPercentage = enabledAlertPercentages.lastOrNull { monthlyProgress * 100f >= it }
    val nextAlertPercentage = enabledAlertPercentages.firstOrNull { monthlyProgress * 100f < it }
    val categories = collapseExpenseCategoryTotals(
        expenses.groupBy { it.category.ifBlank { "سایر" } }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    )
    val text = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    val moneyFormat = remember { NumberFormat.getInstance(Locale("fa", "IR")) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = text, unfocusedTextColor = text, focusedContainerColor = activeTheme.surface,
        unfocusedContainerColor = activeTheme.surface, focusedBorderColor = activeTheme.primary,
        unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.40f), focusedLabelColor = activeTheme.primary,
        unfocusedLabelColor = secondary, cursorColor = activeTheme.primary
    )
    val warningText = when {
        budgetValue <= 0L -> "برای نمایش هشدار، بودجه ماهانه را تعیین کن."
        enabledAlertPercentages.isEmpty() -> "هیچ آستانه هشدار فعالی تنظیم نشده است."
        reachedAlertPercentage != null -> "به آستانه هشدار ${reachedAlertPercentage}٪ رسیده‌ای."
        nextAlertPercentage != null -> "هشدار بعدی در ${nextAlertPercentage}٪ مصرف بودجه فعال می‌شود."
        else -> "مصرف بودجه در محدوده مجاز است."
    }
    val warningGold = Color(0xFFFFC04D)
    val categoryTints = listOf(financeThemeExpenseColor(activeTheme), Color(0xFF20B9D2), warningGold, activeTheme.primary, Color(0xFF9A7CE5))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت",
                    tint = activeTheme.primary, modifier = Modifier.size(27.dp))
            }
            Text(
                "مدیریت بودجه",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = financeThemeTextPrimary(activeTheme),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Icon(Icons.Default.PieChart, contentDescription = null,
                tint = activeTheme.primary, modifier = Modifier.size(30.dp).padding(2.dp))
        }

        Card(
            Modifier.fillMaxWidth().clickable(onClick = onAlerts),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = if (activeTheme.id == "light") Color(0xFFFFF3D2) else Color(0xFF302611)),
            border = BorderStroke(1.dp, warningGold.copy(alpha = 0.72f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, null, tint = warningGold, modifier = Modifier.size(36.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("هشدار بودجه", color = warningGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(warningText, color = text, fontSize = 11.sp, textAlign = TextAlign.End)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable {
                    dailyLimit = db.getDailyLimit().takeIf { it > 0L }?.toString() ?: ""
                    dailyExpanded = true
                },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (activeTheme.id == "light") Color(0xFFE9F8F1) else Color(0xFF0C3025)),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.62f))
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, null, tint = activeTheme.primary, modifier = Modifier.size(19.dp))
                        Text("بودجه روزانه", color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(if (dailyValue > 0L) moneyFormat.format(dailyValue) else "تعیین نشده", color = activeTheme.primary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("تومان  ·  ویرایش", color = secondary, fontSize = 10.sp)
                }
            }
            Card(
                Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable { showBudgetEditor = true },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (activeTheme.id == "light") Color(0xFFE9F8F1) else Color(0xFF0C3025)),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.62f))
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, null, tint = activeTheme.primary, modifier = Modifier.size(19.dp))
                        Text("بودجه ماهانه", color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(if (budgetValue > 0L) moneyFormat.format(budgetValue) else "تعیین نشده", color = activeTheme.primary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("تومان  ·  ویرایش", color = secondary, fontSize = 10.sp)
                }
            }
        }

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (activeTheme.id == "light") Color(0xFFE7F8F0) else Color(0xFF08271E)),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.72f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(Modifier.size(154.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { monthlyProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = if (monthlyProgress >= 0.9f) financeThemeExpenseColor(activeTheme) else activeTheme.primary,
                        trackColor = activeTheme.secondary.copy(alpha = 0.22f),
                        strokeWidth = 13.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (budgetValue > 0L) (monthlyProgress * 100).toInt().toString() + "٪" else "—", color = text, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                        Text("مصرف‌شده", color = secondary, fontSize = 11.sp)
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("بودجه ماهانه", color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.PieChart, null, tint = activeTheme.primary, modifier = Modifier.size(22.dp))
                    }
                    Text(if (budgetValue > 0L) moneyFormat.format(budgetValue) + " تومان" else "بودجه تعیین نشده", color = activeTheme.primary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("خرج‌شده", color = secondary, fontSize = 10.sp)
                        Text(moneyFormat.format(totalSpent), color = financeThemeExpenseColor(activeTheme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("باقی‌مانده", color = secondary, fontSize = 10.sp)
                        Text(if (budgetValue > 0L) moneyFormat.format(monthlyRemaining) else "—", color = text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.38f))
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(categories.size.toString() + " دسته", color = secondary, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("جزئیات مصرف", color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.FormatListBulleted, null, tint = activeTheme.primary, modifier = Modifier.size(21.dp))
                    }
                }
                if (categories.isEmpty()) {
                    Text("در این ماه هزینه‌ای ثبت نشده است.", color = secondary, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), textAlign = TextAlign.Center)
                } else {
                    categories.forEachIndexed { index, entry ->
                        val percent = if (totalSpent > 0L) entry.second.toDouble() / totalSpent else 0.0
                        val tint = categoryTints[index % categoryTints.size]
                        val icon = when {
                            entry.first.contains("خوراک") || entry.first.contains("غذا") || entry.first.contains("رستوران") -> Icons.Default.Restaurant
                            entry.first.contains("خرید") || entry.first.contains("فروشگاه") -> Icons.Default.ShoppingCart
                            entry.first.contains("مسکن") || entry.first.contains("خانه") || entry.first.contains("اجاره") -> Icons.Default.Home
                            entry.first.contains("قبض") || entry.first.contains("برق") -> Icons.Default.Bolt
                            entry.first.contains("حمل") || entry.first.contains("نقل") || entry.first.contains("خودرو") -> Icons.Default.DirectionsCar
                            entry.first.contains("درمان") || entry.first.contains("سلامت") -> Icons.Default.LocalHospital
                            entry.first.contains("آموزش") || entry.first.contains("تحصیل") -> Icons.Default.School
                            entry.first.contains("تفریح") || entry.first.contains("سرگرمی") -> Icons.Default.Movie
                            entry.first.contains("سفر") -> Icons.Default.Flight
                            else -> Icons.Default.MoreHoriz
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text((percent * 100).toInt().toString() + "٪", color = secondary, fontSize = 11.sp, modifier = Modifier.width(34.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(moneyFormat.format(entry.second), color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(entry.first, color = text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                LinearProgressIndicator(
                                    progress = { percent.toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp),
                                    color = tint,
                                    trackColor = activeTheme.secondary.copy(alpha = 0.18f)
                                )
                            }
                            Icon(icon, null, tint = tint, modifier = Modifier.size(27.dp))
                        }
                    }
                }
            }
        }
    }

    if (dailyExpanded) {
        AlertDialog(
            onDismissRequest = { dailyExpanded = false },
            title = { Text("تنظیم بودجه روزانه", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
        modifier = Modifier.autoBringIntoViewOnFocus(),
                        textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = dailyLimit,
                        onValueChange = { dailyLimit = toEnglishDigits(it).filter(Char::isDigit) },
                        label = { Text("مبلغ روزانه به تومان") },
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(dailyLimit)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = dailyLimit.toLongOrNull()
                    if (amount != null && amount > 0L) {
                        db.setDailyLimit(amount)
                        dailyExpanded = false
                    }
                }) { Text("ذخیره", color = activeTheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { dailyExpanded = false }) { Text("انصراف", color = secondary) }
            },
            containerColor = activeTheme.surface
        )
    }
    if (showBudgetEditor) {
        AlertDialog(
            onDismissRequest = { showBudgetEditor = false },
            title = { Text("تنظیم بودجه ماهانه", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
        modifier = Modifier.autoBringIntoViewOnFocus(),
                        textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = monthlyBudget,
                        onValueChange = { monthlyBudget = toEnglishDigits(it).filter(Char::isDigit) },
                        label = { Text("مبلغ به تومان") },
                        singleLine = true,
                        colors = fieldColors
                    )
                    AmountWordsHint(monthlyBudget)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = monthlyBudget.toLongOrNull()
                    if (value != null && value > 0L) {
                        prefs.edit().putLong("monthly_budget_limit", value).apply()
                        showBudgetEditor = false
                    }
                }) { Text("ذخیره", color = activeTheme.primary) }
            },
            dismissButton = { TextButton(onClick = { showBudgetEditor = false }) { Text("انصراف", color = secondary) } },
            containerColor = activeTheme.surface
        )
    }
}

@Composable
private fun ReferenceSavingsScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val context = LocalContext.current
    val goals = remember(refresh) { db.getSavingsGoals() }
    val history = remember(refresh) { db.getSavingsHistoryLast5Months() }
    val totalTarget = goals.sumOf { it.target }
    val totalSaved = goals.sumOf { it.saved }
    val remaining = (totalTarget - totalSaved).coerceAtLeast(0L)
    val overallProgress = if (totalTarget > 0L) {
        (totalSaved.toDouble() / totalTarget.toDouble()).toFloat().coerceIn(0f, 1f)
    } else 0f

    var addOpen by remember { mutableStateOf(false) }
    var goalsOpen by remember { mutableStateOf(true) }
    var historyOpen by remember { mutableStateOf(false) }
    var reportOpen by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editSaved by remember { mutableStateOf("") }
    var depositId by remember { mutableStateOf<Long?>(null) }
    var depositText by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var message by remember { mutableStateOf("") }

    val lightTheme = activeTheme.id == "light"
    val green = activeTheme.primary
    val brightGreen = if (lightTheme) Color(0xFF087F5B) else activeTheme.primary
    val white = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val card = activeTheme.surface
    val deep = if (lightTheme) Color(0xFFEAF4EE) else activeTheme.surface
    val gold = if (lightTheme) Color(0xFF9A6900) else Color(0xFFFFC247)
    val border = activeTheme.secondary
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = white, unfocusedTextColor = white,
        focusedContainerColor = deep, unfocusedContainerColor = deep,
        focusedBorderColor = green, unfocusedBorderColor = green.copy(alpha = 0.45f),
        focusedLabelColor = green, unfocusedLabelColor = muted, cursorColor = green
    )
    val number = { value: Long -> NumberFormat.getInstance(Locale("fa", "IR")).format(value) }

    fun pickDeadline(current: String, onPicked: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        if (current.isNotBlank()) {
            runCatching {
                SimpleDateFormat("yyyy/MM/dd", Locale.US).parse(current)?.let { calendar.time = it }
            }
        }
        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                onPicked(String.format(Locale.US, "%04d/%02d/%02d", year, month + 1, day))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun emojiFor(name: String): String = when {
        name.contains("سفر") || name.contains("مسافرت") -> "✈️"
        name.contains("خانه") || name.contains("مسکن") -> "🏠"
        name.contains("خودرو") || name.contains("ماشین") -> "🚗"
        name.contains("موبایل") || name.contains("گوشی") -> "📱"
        name.contains("کامپیوتر") || name.contains("لپ‌تاپ") -> "💻"
        else -> "🎯"
    }

    val delta = if (history.size >= 2) {
        history.last().totalSaved - history[history.lastIndex - 1].totalSaved
    } else 0L
    val trendText = when {
        delta > 0L -> "افزایش " + number(delta) + " تومان نسبت به ثبت قبلی"
        delta < 0L -> "کاهش " + number(kotlin.math.abs(delta)) + " تومان نسبت به ثبت قبلی"
        else -> "روند موجودی بر اساس تراکنش‌ها"
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Header sits 14dp below the transparent status bar.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.fillMaxWidth().height(44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = green, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.weight(1f))
                Text("پس‌انداز", color = white, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { reportOpen = true }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.TrackChanges, "گزارش اهداف", tint = green, modifier = Modifier.size(29.dp))
                }
            }
        }

        // Hero card: image + live savings total + small trend graph.
        Card(
            Modifier.fillMaxWidth().height(166.dp).shadow(9.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = deep),
            border = BorderStroke(1.2.dp, green.copy(alpha = 0.62f))
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.fillMaxSize()
                        .background(Brush.linearGradient(listOf(activeTheme.primary.copy(alpha = if (lightTheme) 0.18f else 0.28f), deep, activeTheme.surface)))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(Modifier.weight(0.94f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.radialGradient(listOf(green.copy(alpha = 0.18f), Color.Transparent), radius = 240f)
                            )
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_savings_jar_hero),
                            contentDescription = "قلک شیشه‌ای پر از سکه و جوانه",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                        )
                    }
                    Column(
                        Modifier.weight(1.16f).fillMaxHeight().padding(end = 7.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Icon(Icons.Default.AccountBalanceWallet, null, tint = green, modifier = Modifier.size(22.dp))
                                Text("مجموع پس‌اندازها", color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(number(totalSaved), color = white, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text("تومان", color = muted, fontSize = 12.sp)
                            Spacer(Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(
                                    if (delta >= 0L) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                    null, tint = brightGreen, modifier = Modifier.size(17.dp)
                                )
                                Text(trendText, color = muted, fontSize = 8.sp, maxLines = 1)
                            }
                        }
                        val values = history.map { it.totalSaved.toFloat() }
                        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(31.dp).padding(top = 3.dp)) {
                            val left = 2.dp.toPx()
                            val right = size.width - 2.dp.toPx()
                            val top = 3.dp.toPx()
                            val bottom = size.height - 2.dp.toPx()
                            for (i in 0..2) {
                                val y = top + (bottom - top) * i / 2f
                                drawLine(border.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(right, y), 0.7.dp.toPx())
                            }
                            if (values.isNotEmpty()) {
                                val min = values.minOrNull() ?: 0f
                                val max = values.maxOrNull() ?: 1f
                                val span = (max - min).takeIf { it > 0f } ?: 1f
                                val points = values.mapIndexed { index, value ->
                                    androidx.compose.ui.geometry.Offset(
                                        if (values.size == 1) (left + right) / 2f else left + (right - left) * index / (values.size - 1).toFloat(),
                                        bottom - ((value - min) / span).coerceIn(0f, 1f) * (bottom - top)
                                    )
                                }
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    points.forEachIndexed { index, point ->
                                        if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                                    }
                                }
                                drawPath(path, brightGreen, style = androidx.compose.ui.graphics.drawscope.Stroke(2.2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                points.forEach { drawCircle(brightGreen, 2.2.dp.toPx(), it) }
                            } else {
                                drawLine(brightGreen, androidx.compose.ui.geometry.Offset(left, bottom * 0.72f), androidx.compose.ui.geometry.Offset(right, bottom * 0.45f), 2.dp.toPx())
                            }
                        }
                    }
                }
            }
        }

        // The four shortcut cards match the reference and remain functional.
        val shortcuts = listOf(
            "تاریخچه" to Icons.Default.History,
            "گزارش‌ها" to Icons.Default.BarChart,
            "اهداف من" to Icons.Default.TrackChanges,
            "افزودن پس‌انداز" to Icons.Default.Add
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                shortcuts.forEachIndexed { index, item ->
                    Card(
                        Modifier.weight(1f).height(76.dp).clickable {
                            when (index) {
                                0 -> historyOpen = true
                                1 -> reportOpen = true
                                2 -> goalsOpen = !goalsOpen
                                3 -> { addOpen = true; goalsOpen = true }
                            }
                        },
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(containerColor = card),
                        border = BorderStroke(1.dp, green.copy(alpha = 0.46f))
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(item.second, null, tint = brightGreen, modifier = Modifier.size(27.dp))
                            Text(item.first, color = white, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("اهداف پس‌انداز", color = white, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Icon(Icons.Default.Flag, null, tint = green, modifier = Modifier.size(23.dp))
                Spacer(Modifier.weight(1f))
                Text(goals.size.toString() + " هدف", color = muted, fontSize = 10.sp)
            }
        }

        AnimatedVisibility(addOpen) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = card),
                border = BorderStroke(1.dp, green.copy(alpha = 0.58f))
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("افزودن هدف جدید", color = green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("نام هدف") },
                        modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors, shape = RoundedCornerShape(13.dp))
                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = target, onValueChange = { target = toEnglishDigits(it).filter(Char::isDigit) },
                        label = { Text("مبلغ هدف به تومان") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true,
                        colors = fieldColors, shape = RoundedCornerShape(13.dp))
                    AmountWordsHint(target)
                    Surface(
                        Modifier.fillMaxWidth().clickable { pickDeadline(deadline) { deadline = it } },
                        shape = RoundedCornerShape(13.dp), color = deep,
                        border = BorderStroke(1.dp, green.copy(alpha = 0.45f))
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, tint = green)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (deadline.isBlank()) "انتخاب تاریخ پایان هدف (اختیاری)"
                                else "تاریخ پایان: " + formatDisplayDate(deadline + " 00:00", LocalDateFormat.current).substringBefore(" "),
                                color = white, fontSize = 11.sp
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val amount = target.toLongOrNull()
                                if (title.isBlank() || amount == null || amount <= 0L) {
                                    message = "نام و مبلغ معتبر وارد کن."
                                } else if (db.addSavingsGoal(title.trim(), amount, deadline)) {
                                    title = ""; target = ""; deadline = ""
                                    message = "هدف پس‌انداز اضافه شد."
                                    addOpen = false
                                    onChanged()
                                } else message = "ساخت هدف انجام نشد."
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = financeThemeOnPrimary(activeTheme))
                        ) { Text("ثبت هدف") }
                        TextButton(onClick = { addOpen = false }, colors = ButtonDefaults.textButtonColors(contentColor = muted)) {
                            Text("انصراف")
                        }
                    }
                }
            }
        }

        AnimatedVisibility(goalsOpen) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (goals.isEmpty()) {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = card),
                        border = BorderStroke(1.dp, green.copy(alpha = 0.35f))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.TrackChanges, null, tint = green, modifier = Modifier.size(30.dp))
                            Text("هنوز هدف پس‌اندازی ثبت نکرده‌ای.", color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("از دکمهٔ «افزودن پس‌انداز» اولین هدفت را بساز.", color = muted, fontSize = 10.sp)
                        }
                    }
                } else {
                    goals.forEach { goal ->
                        val pct = (goal.saved.toDouble() / goal.target.toDouble()).toFloat().coerceIn(0f, 1f)
                        val expanded = expandedId == goal.id || editingId == goal.id || depositId == goal.id
                        val editing = editingId == goal.id
                        val depositing = depositId == goal.id
                        val complete = pct >= 1f
                        val statusColor = if (complete) green else if (pct == 0f) gold else brightGreen
                        val deadlineText = if (goal.deadline.isBlank()) "بدون تاریخ پایان"
                            else formatDisplayDate(goal.deadline + " 00:00", LocalDateFormat.current).substringBefore(" ")

                        Card(
                            Modifier.fillMaxWidth().clickable { expandedId = if (expandedId == goal.id) null else goal.id },
                            shape = RoundedCornerShape(21.dp),
                            colors = CardDefaults.cardColors(containerColor = card),
                            border = BorderStroke(1.1.dp, green.copy(alpha = 0.52f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        Box(Modifier.size(83.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(
                                                progress = { pct }, modifier = Modifier.fillMaxSize(),
                                                color = brightGreen, trackColor = green.copy(alpha = 0.17f), strokeWidth = 7.dp
                                            )
                                            Text((pct * 100).toInt().toString() + "٪", color = white, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(goal.title, color = white, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                    Text(emojiFor(goal.title), fontSize = 20.sp)
                                                }
                                                Text(number(goal.saved) + " از " + number(goal.target) + " تومان", color = muted, fontSize = 10.sp, maxLines = 1)
                                            }
                                            LinearProgressIndicator(
                                                progress = { pct }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(20.dp)),
                                                color = brightGreen, trackColor = green.copy(alpha = 0.16f)
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(deadlineText, color = muted, fontSize = 9.sp, maxLines = 1)
                                                    Surface(
                                                        shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.12f),
                                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                                                    ) {
                                                        Text(
                                                            if (complete) "تکمیل شده" else if (pct == 0f) "در انتظار" else "در حال انجام",
                                                            color = statusColor, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), fontSize = 9.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Icon(Icons.Default.ChevronRight, null, tint = green, modifier = Modifier.size(22.dp))
                                    }
                                }

                                AnimatedVisibility(expanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HorizontalDivider(color = green.copy(alpha = 0.22f))
                                        if (editing) {
                                            OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                                textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = editSaved,
                                                onValueChange = { editSaved = toEnglishDigits(it).filter(Char::isDigit) },
                                                label = { Text("مبلغ پس‌انداز فعلی") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                                                singleLine = true, colors = fieldColors
                                            )
                                            AmountWordsHint(editSaved)
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                                Button(
                                                    onClick = {
                                                        val amount = editSaved.toLongOrNull()
                                                        if (amount != null && amount >= 0L && db.updateSavingsAmount(goal.id, amount)) {
                                                            editingId = null; editSaved = ""; expandedId = null
                                                            message = "مبلغ هدف به‌روزرسانی شد."
                                                            onChanged()
                                                        } else message = "مبلغ معتبر وارد کن."
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = financeThemeOnPrimary(activeTheme))
                                                ) { Text("ذخیره") }
                                                TextButton(onClick = { editingId = null; editSaved = "" }) { Text("انصراف", color = muted) }
                                                IconButton(onClick = {
                                                    if (db.deleteSavingsGoal(goal.id)) {
                                                        editingId = null; expandedId = null; editSaved = ""
                                                        message = "هدف حذف شد."
                                                        onChanged()
                                                    }
                                                }) { Icon(Icons.Default.DeleteOutline, null, tint = financeThemeExpenseColor(activeTheme)) }
                                            }
                                        } else {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                OutlinedButton(
                                                    onClick = { depositId = if (depositing) null else goal.id; depositText = ""; editingId = null },
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.dp, green),
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = green)
                                                ) { Text("افزودن مبلغ", fontSize = 10.sp) }
                                                TextButton(
                                                    onClick = { editingId = goal.id; editSaved = goal.saved.toString(); depositId = null },
                                                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp)
                                                ) { Text("ویرایش", color = green, fontSize = 10.sp) }
                                                TextButton(
                                                    onClick = {
                                                        pickDeadline(goal.deadline) { selected ->
                                                            if (db.updateSavingsDeadline(goal.id, selected)) {
                                                                message = "تاریخ هدف به‌روزرسانی شد."
                                                                onChanged()
                                                            } else message = "ذخیره تاریخ هدف انجام نشد."
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp)
                                                ) { Text("تاریخ هدف", color = green, fontSize = 10.sp) }
                                            }
                                            if (depositing) {
                                                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = depositText,
                                                    onValueChange = { depositText = toEnglishDigits(it).filter(Char::isDigit) },
                                                    label = { Text("مبلغ واریزی جدید (تومان)") },
                                                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors
                                                )
                                                AmountWordsHint(depositText)
                                                Button(
                                                    onClick = {
                                                        val amount = depositText.toLongOrNull()
                                                        if (amount == null || amount <= 0L || amount > Long.MAX_VALUE - goal.saved) {
                                                            message = "مبلغ معتبر وارد کن."
                                                        } else if (db.updateSavingsAmount(goal.id, goal.saved + amount)) {
                                                            depositId = null; depositText = ""; expandedId = null
                                                            message = "مبلغ به پس‌انداز اضافه شد."
                                                            onChanged()
                                                        } else message = "ثبت مبلغ انجام نشد."
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = financeThemeOnPrimary(activeTheme))
                                                ) { Text("ثبت و افزودن به پس‌انداز") }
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

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = deep),
            border = BorderStroke(1.dp, green.copy(alpha = 0.58f))
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(green.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lightbulb, null, tint = brightGreen, modifier = Modifier.size(31.dp))
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("نکته هوشمندانه", color = white, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                if (remaining > 0L) {
                                    "برای رسیدن به هدف‌ها، ماهانه حداقل " + number((remaining + 11L) / 12L) + " تومان پس‌انداز کن."
                                } else {
                                    "هدف‌هایت تکمیل شده‌اند؛ می‌توانی یک هدف تازه تعریف کنی."
                                },
                                color = muted, fontSize = 10.sp, lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }
        if (message.isNotBlank()) Text(message, color = brightGreen, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 5.dp))
    }

    if (historyOpen) {
        AlertDialog(
            onDismissRequest = { historyOpen = false },
            containerColor = card,
            title = { Text("تاریخچه پس‌انداز", color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (history.isEmpty()) {
                        Text("هنوز سابقه‌ای برای نمایش وجود ندارد.", color = muted)
                    } else {
                        history.forEach { item ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(number(item.totalSaved) + " تومان", color = brightGreen, fontSize = 12.sp)
                                Text(item.label, color = white, fontSize = 12.sp)
                            }
                            HorizontalDivider(color = green.copy(alpha = 0.18f))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { historyOpen = false }) { Text("بستن", color = green) } }
        )
    }

    if (reportOpen) {
        AlertDialog(
            onDismissRequest = { reportOpen = false },
            containerColor = card,
            title = { Text("گزارش پس‌انداز", color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "مجموع هدف‌ها" to totalTarget,
                        "مجموع پس‌انداز شده" to totalSaved,
                        "مانده تا رسیدن به هدف‌ها" to remaining
                    ).forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(number(item.second) + " تومان", color = brightGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(item.first, color = white, fontSize = 11.sp)
                        }
                    }
                    Text("درصد پیشرفت کلی: " + (overallProgress * 100).toInt().toString() + "٪", color = muted, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { reportOpen = false }) { Text("بستن", color = green) } }
        )
    }
}


@Composable
private fun ReferenceDebtScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val debts = remember(refresh) { db.getDebts() }
    val transactions = remember(refresh) { db.all() }
    var selectedFilter by remember { mutableStateOf("طلب‌ها") }
    var showAddChoices by remember { mutableStateOf(false) }
    var showTransactionPicker by remember { mutableStateOf(false) }
    var formStep by remember { mutableIntStateOf(1) }
    var formMode by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var person by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("طلب از دیگران") }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var paidInputs by remember(refresh) { mutableStateOf(debts.associate { it.id to it.paid.toString() }) }
    var message by remember { mutableStateOf("") }
    val text = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    val isLight = activeTheme.id == "light"
    val cardSurface = if (isLight) Color(0xFFF8FCFA) else Color(0xFF00251B)
    val innerSurface = if (isLight) Color.White else Color(0xFF001A12)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = text, unfocusedTextColor = text,
        focusedContainerColor = innerSurface, unfocusedContainerColor = innerSurface,
        focusedBorderColor = accent, unfocusedBorderColor = accent.copy(alpha = 0.4f),
        focusedLabelColor = accent, unfocusedLabelColor = secondary, cursorColor = accent
    )
    val visible = debts.filter {
        (if (selectedFilter == "بدهی‌ها") it.type == "بدهی به دیگران" else it.type == "طلب از دیگران") &&
            (search.isBlank() || it.person.contains(search, true) || it.note.contains(search, true))
    }
    val debtTotal = debts.filter { it.type == "بدهی به دیگران" }.sumOf { it.remaining }
    val claimTotal = debts.filter { it.type == "طلب از دیگران" }.sumOf { it.remaining }
    val numberFormat = NumberFormat.getInstance(Locale("fa", "IR"))
    fun startManual() {
        formMode = "manual"; formStep = 1; person = ""; amount = ""; note = ""
        type = if (selectedFilter == "بدهی‌ها") "بدهی به دیگران" else "طلب از دیگران"
        showAddChoices = false; showTransactionPicker = false
    }
    fun startFromTransaction(item: MoneyTransaction) {
        formMode = "transaction"; formStep = 1
        person = ""; amount = item.amount.toString()
        note = listOf(item.category, item.note).filter { it.isNotBlank() }.distinct().joinToString(" — ")
        type = if (selectedFilter == "بدهی‌ها") "بدهی به دیگران" else "طلب از دیگران"
        showAddChoices = false; showTransactionPicker = false
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 1.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ReferencePageHeader("قرض و بدهی", Icons.Default.Handshake, activeTheme, onBack)

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cardSurface)
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(28.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("طلب‌ها" to "طلبکارم", "بدهی‌ها" to "بدهکارم").forEach { (key, label) ->
                val selected = selectedFilter == key
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                        .background(if (selected) accent else Color.Transparent)
                        .clickable { selectedFilter = key; type = if (key == "بدهی‌ها") "بدهی به دیگران" else "طلب از دیگران" }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
                ) {
                    Text(label, color = if (selected) financeThemeOnPrimary(activeTheme) else text,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(7.dp))
                    Icon(if (key == "طلب‌ها") Icons.Default.Handshake else Icons.Default.AccountBalanceWallet,
                        null, tint = if (selected) financeThemeOnPrimary(activeTheme) else accent, modifier = Modifier.size(22.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple("جمع بدهی‌ها", debtTotal, financeThemeExpenseColor(activeTheme)),
                Triple("جمع طلب‌ها", claimTotal, accent)
            ).forEach { (label, value, color) ->
                Card(
                    Modifier.weight(1f).heightIn(min = 116.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = CardDefaults.cardColors(containerColor = cardSurface),
                    border = BorderStroke(1.3.dp, color.copy(alpha = 0.85f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(if (label == "جمع بدهی‌ها") Icons.Default.AccountBalanceWallet else Icons.Default.Savings,
                            null, tint = color, modifier = Modifier.size(27.dp))
                        Text(label, color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(numberFormat.format(value), color = text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("تومان", color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            onClick = { showAddChoices = !showAddChoices; showTransactionPicker = false },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = financeThemeOnPrimary(activeTheme))
        ) {
            Icon(Icons.Default.Add, null, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(9.dp))
            Text("ثبت مورد جدید", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }

        AnimatedVisibility(showAddChoices) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardSurface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("روش ثبت را انتخاب کن", color = text, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { startManual() }, modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, accent), colors = ButtonDefaults.outlinedButtonColors(contentColor = text)) {
                        Icon(Icons.Default.Edit, null, tint = accent); Spacer(Modifier.width(8.dp)); Text("ثبت دستی")
                    }
                    OutlinedButton(onClick = { showTransactionPicker = true; showAddChoices = false },
                        modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, accent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = text)) {
                        Icon(Icons.Default.ReceiptLong, null, tint = accent); Spacer(Modifier.width(8.dp)); Text("ثبت از روی تراکنش")
                    }
                }
            }
        }

        AnimatedVisibility(showTransactionPicker) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardSurface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تراکنش موردنظر را انتخاب کن", color = text, fontWeight = FontWeight.Bold)
                    if (transactions.isEmpty()) {
                        Text("هنوز تراکنشی برای انتخاب وجود ندارد.", color = secondary, fontSize = 12.sp)
                    } else {
                        transactions.take(40).forEach { item ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(innerSurface).clickable { startFromTransaction(item) }
                                .padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.category.ifBlank { item.type }, color = text, fontWeight = FontWeight.Bold)
                                    Text(item.note.ifBlank { displayDate(item.date) }, color = secondary, fontSize = 11.sp, maxLines = 1)
                                    Text(numberFormat.format(item.amount) + " تومان", color = accent, fontWeight = FontWeight.Bold)
                                }
                                Icon(if (item.type == "درآمد") Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                    null, tint = if (item.type == "درآمد") accent else financeThemeExpenseColor(activeTheme))
                            }
                        }
                    }
                    TextButton(onClick = { showTransactionPicker = false }) { Text("انصراف", color = secondary) }
                }
            }
        }

        if (formMode.isNotBlank() && (formStep == 1 || formStep == 2) && (person.isNotBlank() || amount.isNotBlank() || formMode == "manual" && !showAddChoices && !showTransactionPicker)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = cardSurface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("ثبت مورد جدید", color = text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.weight(1f))
                        Text("مرحله $formStep از ۲", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        IconButton(onClick = { formStep = 1; person = ""; amount = ""; note = ""; formMode = ""; }) {
                            Icon(Icons.Default.Close, null, tint = secondary)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("طلب از دیگران" to "طلب", "بدهی به دیگران" to "بدهی").forEach { (value, label) ->
                            FilterChip(selected = type == value, onClick = { type = value },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent,
                                    selectedLabelColor = financeThemeOnPrimary(activeTheme),
                                    containerColor = innerSurface, labelColor = secondary))
                        }
                    }
                    if (formStep == 1) {
                        Text("نام شخص را وارد کنید", color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = person, onValueChange = { person = it },
                            placeholder = { Text("مثلاً علی محمدی") }, label = { Text("نام شخص") },
                            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                            singleLine = true, colors = fieldColors)
                    } else {
                        Text("مبلغ را وارد کنید", color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
                            value = amount,
                            onValueChange = { amount = toEnglishDigits(it).filter(Char::isDigit) },
                            placeholder = { Text("مبلغ به تومان") },
                            label = { Text("مبلغ به تومان") },
                            textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                            singleLine = true, colors = fieldColors
                        )
                        AmountWordsHint(amount)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(500_000L, 1_000_000L, 5_000_000L, 10_000_000L).forEach { quickAmount ->
                                Surface(
                                    Modifier.weight(1f).height(36.dp).clickable { amount = quickAmount.toString() },
                                    shape = RoundedCornerShape(11.dp),
                                    color = accent.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            if (quickAmount >= 1_000_000L) numberFormat.format(quickAmount / 1_000_000L) + " میلیون"
                                            else numberFormat.format(quickAmount / 1_000L) + " هزار",
                                            color = text, fontSize = 9.sp, fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(value = note, onValueChange = { note = it },
                            label = { Text("توضیحات (اختیاری)") },
                            modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                            minLines = 2, colors = fieldColors)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        if (formStep == 2) {
                            OutlinedButton(onClick = { formStep = 1 }, modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, accent), colors = ButtonDefaults.outlinedButtonColors(contentColor = text)) {
                                Text("بازگشت")
                            }
                        }
                        Button(onClick = {
                            if (formStep == 1) {
                                if (person.isBlank()) message = "نام شخص را وارد کن."
                                else { formStep = 2; message = "" }
                            } else {
                                val value = amount.toLongOrNull()
                                if (value == null || value <= 0L) message = "مبلغ معتبر وارد کن."
                                else if (db.addDebt(person.trim(), type, value, note.trim())) {
                                    selectedFilter = if (type == "بدهی به دیگران") "بدهی‌ها" else "طلب‌ها"
                                    formMode = ""; formStep = 1; person = ""; amount = ""; note = ""
                                    message = "مورد با موفقیت ثبت شد."; onChanged()
                                } else message = "ثبت مورد انجام نشد."
                            }
                        }, modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = financeThemeOnPrimary(activeTheme))) {
                            Text(if (formStep == 1) "ادامه" else "ثبت نهایی", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (message.isNotBlank()) Text(message, color = accent, fontSize = 11.sp)
                }
            }
        }

        OutlinedTextField(
            value = search, onValueChange = { search = it },
            placeholder = { Text("جستجو در لیست...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, colors = fieldColors,
            shape = RoundedCornerShape(25.dp)
        )

        if (visible.isEmpty()) {
            EmptyCard("برای این بخش موردی ثبت نشده است.", activeTheme)
        } else {
            visible.forEach { debt ->
                val expanded = expandedId == debt.id
                val pct = if (debt.amount > 0L) debt.paid.toFloat() / debt.amount.toFloat() else 0f
                Card(Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else debt.id },
                    shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
                    border = BorderStroke(1.2.dp, (if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent).copy(alpha = 0.75f))) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(shape = RoundedCornerShape(18.dp),
                                    color = (if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent).copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent)) {
                                    Text(if (debt.paid >= debt.amount) "تسویه‌شده" else if (debt.paid > 0L) "تسویه جزئی" else "تسویه نشده",
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                        color = if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent,
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(numberFormat.format(debt.remaining), color = text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Text("تومان", color = accent, fontSize = 10.sp)
                            }
                            Column(Modifier.weight(1.5f), horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(debt.person, color = text, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Text(if (debt.type == "بدهی به دیگران") "وام شخصی" else "طلب از دیگران",
                                    color = secondary, fontSize = 11.sp)
                                Text(displayDate(debt.date), color = secondary, fontSize = 10.sp)
                                if (debt.note.isNotBlank()) Text(debt.note, color = secondary, fontSize = 10.sp, maxLines = 1)
                            }
                            Box(Modifier.size(58.dp).clip(CircleShape)
                                .background((if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent).copy(alpha = 0.10f))
                                .border(1.dp, (if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent).copy(alpha = 0.8f), CircleShape),
                                contentAlignment = Alignment.Center) {
                                Icon(if (debt.type == "بدهی به دیگران") Icons.Default.AccountBalanceWallet else Icons.Default.Savings,
                                    null, tint = if (debt.type == "بدهی به دیگران") financeThemeExpenseColor(activeTheme) else accent,
                                    modifier = Modifier.size(29.dp))
                            }
                        }
                        AnimatedVisibility(expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("مبلغ اولیه: ${numberFormat.format(debt.amount)} تومان", color = secondary, fontSize = 11.sp)
                                Text("پرداخت/دریافت‌شده: ${numberFormat.format(debt.paid)} تومان", color = secondary, fontSize = 11.sp)
                                LinearProgressIndicator(progress = { pct.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp), color = accent,
                                    trackColor = accent.copy(alpha = 0.15f))
                                OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
                                    value = paidInputs[debt.id] ?: debt.paid.toString(),
                                    onValueChange = { paidInputs = paidInputs.toMutableMap().apply { put(debt.id, toEnglishDigits(it).filter(Char::isDigit)) } },
                                    label = { Text("مجموع پرداخت یا دریافت‌شده") },
                                    textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(),
                                    singleLine = true, colors = fieldColors)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        val paid = paidInputs[debt.id]?.toLongOrNull()
                                        if (paid == null || paid < 0L || paid > debt.amount) message = "مبلغ باید بین صفر و مبلغ اولیه باشد."
                                        else if (db.updateDebtPaid(debt.id, paid)) { message = "به‌روزرسانی شد."; onChanged() }
                                    }, modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = financeThemeOnPrimary(activeTheme))) { Text("ثبت پرداخت") }
                                    TextButton(onClick = { db.deleteDebt(debt.id); expandedId = null; onChanged() },
                                        modifier = Modifier.weight(1f)) { Text("حذف", color = financeThemeExpenseColor(activeTheme)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (message.isNotBlank() && formMode.isBlank()) Text(message, color = accent, fontSize = 11.sp)
    }
}
@Composable
private fun ReferenceBankManagementScreen(
    db: FinanceDb,
    refresh: Int,
    activeTheme: AppThemePreset,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val banks = remember(refresh) { db.getBanks() }
    val total = banks.sumOf { it.balance }
    var showAddForm by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var name by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("") }
    var initialBalance by remember { mutableStateOf("") }
    var editedBalances by remember(refresh) { mutableStateOf(banks.associate { it.id to it.balance.toString() }) }
    var actualBalances by remember { mutableStateOf(emptyMap<Long, String>()) }
    var message by remember { mutableStateOf("") }
    val text = financeThemeTextPrimary(activeTheme)
    val secondary = financeThemeTextSecondary(activeTheme)
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedTextColor = text, unfocusedTextColor = text,
        focusedContainerColor = activeTheme.surface, unfocusedContainerColor = activeTheme.surface,
        focusedBorderColor = activeTheme.primary, unfocusedBorderColor = activeTheme.secondary.copy(alpha = 0.4f),
        focusedLabelColor = activeTheme.primary, unfocusedLabelColor = secondary, cursorColor = activeTheme.primary)
    val filtered = banks
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ReferencePageHeader("مدیریت بانک‌ها", Icons.Default.AccountBalance, activeTheme, onBack)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
            border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.15f))) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(47.dp).clip(RoundedCornerShape(15.dp)).background(activeTheme.primary.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = activeTheme.primary, modifier = Modifier.size(27.dp))
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("جمع موجودی حساب‌ها", color = secondary, fontSize = 11.sp)
                    Text(NumberFormat.getInstance(Locale("fa", "IR")).format(total), color = text, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                    Text("تومان", color = secondary, fontSize = 10.sp)
                }
            }
        }
        if (filtered.isEmpty()) EmptyCard("حساب بانکی ثبت نشده است.", activeTheme)
        filtered.forEach { bank ->
            val expanded = expandedId == bank.id
            val bankColor = when {
                bank.name.contains("ملی") -> Color(0xFFFFC928)
                bank.name.contains("ملت") -> Color(0xFFE74E72)
                bank.name.contains("سامان") -> Color(0xFF249AE8)
                bank.name.contains("بلو", true) -> Color(0xFF278AD9)
                else -> activeTheme.primary
            }
            Card(Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else bank.id },
                shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface),
                border = BorderStroke(1.dp, activeTheme.primary.copy(alpha = 0.12f))) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(bankColor.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AccountBalance, null, tint = bankColor, modifier = Modifier.size(25.dp))
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(bank.name, color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(if (bank.accountNumber.isBlank()) "حساب ثبت‌شده" else bank.accountNumber, color = secondary, fontSize = 10.sp, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(NumberFormat.getInstance(Locale("fa", "IR")).format(bank.balance), color = text, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text("تومان", color = secondary, fontSize = 9.sp)
                        }
                        IconButton(onClick = { expandedId = if (expanded) null else bank.id }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Edit, null, tint = activeTheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                    AnimatedVisibility(expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = editedBalances[bank.id] ?: bank.balance.toString(), onValueChange = { editedBalances = editedBalances.toMutableMap().apply { put(bank.id, toEnglishDigits(it).filter(Char::isDigit)) } },
                                label = { Text("موجودی ثبت‌شده") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors)
                            AmountWordsHint(editedBalances[bank.id] ?: bank.balance.toString())
                            OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = actualBalances[bank.id] ?: "", onValueChange = { actualBalances = actualBalances.toMutableMap().apply { put(bank.id, toEnglishDigits(it).filter(Char::isDigit)) } },
                                label = { Text("موجودی واقعی (اختیاری)") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors)
                            AmountWordsHint(actualBalances[bank.id] ?: "")
                            val actual = actualBalances[bank.id]?.toLongOrNull()
                            if (actual != null) {
                                val difference = actual - bank.balance
                                Text(if (difference == 0L) "موجودی‌ها برابرند." else "اختلاف: " + NumberFormat.getInstance(Locale("fa", "IR")).format(kotlin.math.abs(difference)) + " تومان",
                                    color = if (difference == 0L) activeTheme.primary else financeThemeExpenseColor(activeTheme), fontSize = 11.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Button(onClick = {
                                    val value = (actualBalances[bank.id]?.toLongOrNull() ?: editedBalances[bank.id]?.toLongOrNull())
                                    if (value == null || value < 0L) message = "موجودی معتبر وارد کن."
                                    else if (db.updateBankBalance(bank.id, value)) { message = "موجودی ذخیره شد."; onChanged() }
                                }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))) { Text("ذخیره موجودی") }
                                TextButton(onClick = { db.deleteBank(bank.id); expandedId = null; onChanged() }, modifier = Modifier.weight(1f)) { Text("حذف حساب", color = financeThemeExpenseColor(activeTheme)) }
                            }
                        }
                    }
                }
            }
        }
        Button(onClick = { showAddForm = !showAddForm }, modifier = Modifier.fillMaxWidth().height(47.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(7.dp))
            Text(if (showAddForm) "بستن فرم حساب" else "افزودن حساب جدید", fontWeight = FontWeight.Bold)
        }
        AnimatedVisibility(showAddForm) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = activeTheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام بانک یا حساب") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors)
                    OutlinedTextField(value = account, onValueChange = { account = it }, label = { Text("شماره حساب یا کارت (اختیاری)") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors)
                    OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = initialBalance, onValueChange = { initialBalance = toEnglishDigits(it).filter(Char::isDigit) }, label = { Text("موجودی اولیه به تومان") }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, colors = fieldColors)
                    AmountWordsHint(initialBalance)
                    Button(onClick = {
                        val value = initialBalance.toLongOrNull() ?: 0L
                        if (name.isBlank()) message = "نام حساب را وارد کن."
                        else if (db.addBank(name.trim(), account.trim(), value)) { name = ""; account = ""; initialBalance = ""; showAddForm = false; message = "حساب اضافه شد."; onChanged() }
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = activeTheme.primary, contentColor = financeThemeOnPrimary(activeTheme))) { Text("ثبت حساب") }
                }
            }
        }
        if (message.isNotBlank()) Text(message, color = activeTheme.primary, fontSize = 11.sp)
    }
}


@Composable
private fun DisplaySettingsSubpage(
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    onBack: () -> Unit
) {
    val light = activeTheme.id == "light"
    val card = if (light) Color(0xFFEAEAEA) else Color(0xFF191919)
    val main = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val accent = if (light) Color(0xFF8067E8) else Color(0xFFB7A8FF)
    var live by remember { mutableStateOf(preferences.getBoolean("display_live_preview", true)) }
    var night by remember { mutableStateOf(preferences.getBoolean("display_night_light", false)) }
    var rotate by remember { mutableStateOf(preferences.getBoolean("display_auto_rotate", false)) }
    var textSize by remember { mutableStateOf(preferences.getString("display_text_size", "معمولی") ?: "معمولی") }
    var contrast by remember { mutableStateOf(preferences.getString("display_contrast", "پیش‌فرض") ?: "پیش‌فرض") }
    var detail by remember { mutableStateOf<String?>(null) }

    @Composable
    fun RowOption(title: String, subtitle: String = "", icon: ImageVector, tint: Color, trailing: @Composable () -> Unit = { Icon(Icons.Default.ChevronLeft, null, tint = muted) }, click: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(onClick = click).padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            trailing()
            Spacer(Modifier.weight(1f))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = main, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) Text(subtitle, color = muted, fontSize = 12.sp, lineHeight = 20.sp)
            }
            Icon(icon, null, tint = tint, modifier = Modifier.size(25.dp))
        }
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth().height(78.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
            Text("صفحه نمایش", color = main, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(20.dp))
            Box(Modifier.size(54.dp).clip(CircleShape).background(card).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = accent, modifier = Modifier.size(27.dp))
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = card)) {
            RowOption("اندازه نمایش و نوشتار", icon = Icons.Default.TextFields, tint = accent, click = { detail = "اندازه نمایش و نوشتار" })
        }
        Text("رنگ", color = accent, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 28.dp, end = 12.dp, bottom = 8.dp), textAlign = TextAlign.End)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = card)) {
            Column {
                RowOption("نمایش زنده", "بهینه‌سازی صفحه نمایش بر اساس زمان روز و شرایط محیطی برای بهبود خوانایی و کاهش خستگی چشم", Icons.Default.Visibility, Color(0xFF69A7FF), { Switch(live, { live = it; preferences.edit().putBoolean("display_live_preview", it).apply() }) }) { live = !live; preferences.edit().putBoolean("display_live_preview", live).apply() }
                HorizontalDivider(color = muted.copy(alpha = 0.12f))
                RowOption("نور شب", "در ساعت ۱۹:۰۰ به‌طور خودکار روشن می‌شود", Icons.Default.NightsStay, Color(0xFF9B80E8), { Switch(night, { night = it; preferences.edit().putBoolean("display_night_light", it).apply() }) }) { night = !night; preferences.edit().putBoolean("display_night_light", night).apply() }
                HorizontalDivider(color = muted.copy(alpha = 0.12f))
                RowOption("کنتراست رنگ", contrast, Icons.Default.Contrast, Color(0xFFB7A0F0)) { detail = "کنتراست رنگ" }
            }
        }
        Text("دیگر کنترل‌های نمایشگر", color = accent, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 28.dp, end = 12.dp, bottom = 8.dp), textAlign = TextAlign.End)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = card)) {
            Column {
                RowOption("چرخش خودکار صفحه", icon = Icons.Default.ScreenRotation, tint = Color(0xFFD4A0C9), trailing = { Switch(rotate, { rotate = it; preferences.edit().putBoolean("display_auto_rotate", it).apply() }) }) { rotate = !rotate; preferences.edit().putBoolean("display_auto_rotate", rotate).apply() }
                HorizontalDivider(color = muted.copy(alpha = 0.12f))
                RowOption("نرخ تازه‌سازی", "به دلیل روشن بودن «بهینه‌سازی باتری» موقتاً غیرفعال شده است", Icons.Default.Speed, muted.copy(alpha = 0.55f), trailing = {}) { }
                HorizontalDivider(color = muted.copy(alpha = 0.12f))
                RowOption("برنامه‌های تمام صفحه", "اجبار برنامه‌های قدیمی به استفاده از نسبت تصویر تمام صفحه", Icons.Default.Fullscreen, Color(0xFF43B96B)) { detail = "برنامه‌های تمام صفحه" }
            }
        }
        if (detail != null) {
            AlertDialog(
                onDismissRequest = { detail = null },
                title = { Text(detail!!, color = main) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        val choices = if (detail == "اندازه نمایش و نوشتار") listOf("کوچک", "معمولی", "بزرگ", "خیلی بزرگ") else if (detail == "کنتراست رنگ") listOf("پیش‌فرض", "زیاد", "بیشترین") else listOf("پیش‌فرض سیستم", "فعال", "غیرفعال")
                        val selected = if (detail == "اندازه نمایش و نوشتار") textSize else contrast
                        choices.forEach { choice ->
                            Row(Modifier.fillMaxWidth().clickable {
                                if (detail == "اندازه نمایش و نوشتار") { textSize = choice; preferences.edit().putString("display_text_size", choice).apply() }
                                else if (detail == "کنتراست رنگ") { contrast = choice; preferences.edit().putString("display_contrast", choice).apply() }
                            }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected == choice, onClick = {
                                    if (detail == "اندازه نمایش و نوشتار") { textSize = choice; preferences.edit().putString("display_text_size", choice).apply() }
                                    else if (detail == "کنتراست رنگ") { contrast = choice; preferences.edit().putString("display_contrast", choice).apply() }
                                })
                                Text(choice, color = main)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { detail = null }) { Text("بستن", color = accent) } },
                containerColor = card
            )
        }
    }
}


private fun settingsCardSurface(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFFF0F0F0) else Color(0xFF191919)

private fun settingsSearchSurface(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFFF3EFED) else Color(0xFF190F0D)

private fun settingsPageBackground(theme: AppThemePreset): Color =
    if (theme.id == "light") Color(0xFFF6F6F6) else Color.Black

@Composable
private fun SettingsSubpageHeader(title: String, activeTheme: AppThemePreset, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(54.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            Modifier.size(54.dp).clip(CircleShape)
                .background(settingsCardSurface(activeTheme))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = activeTheme.primary, modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.width(20.dp))
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = financeThemeTextPrimary(activeTheme),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
private fun DeveloperContactScreen(activeTheme: AppThemePreset, onBack: () -> Unit) {
    val context = LocalContext.current
    val primary = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val accent = Color(0xFF229ED9)
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsSubpageHeader("تماس با پشتیبانی", activeTheme, onBack)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.SupportAgent, null, tint = accent, modifier = Modifier.size(46.dp))
                Text("پشتیبانی و ارتباط با سازنده", color = primary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("برای ارسال پیشنهاد، گزارش مشکل یا دریافت راهنمایی، از طریق تلگرام پیام بده.", color = muted, textAlign = TextAlign.Center, lineHeight = 23.sp)
                Text("@Hajafary", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Button(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Hajafary"))) }
                        .onFailure { Toast.makeText(context, "تلگرام در دسترس نیست.", Toast.LENGTH_SHORT).show() }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)) {
                    Icon(Icons.Default.Send, null); Spacer(Modifier.width(8.dp)); Text("گفت‌وگو در تلگرام")
                }
            }
        }
    }
}

@Composable
private fun SettingsInfoSubpage(title: String, body: String, activeTheme: AppThemePreset, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsSubpageHeader(title, activeTheme, onBack)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))) {
            Text(body, modifier = Modifier.padding(20.dp), color = financeThemeTextPrimary(activeTheme), fontSize = 14.sp, lineHeight = 25.sp)
        }
    }
}

@Composable
private fun GeneralSettingsSubpage(
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    currency: String, onCurrencyChange: (String) -> Unit,
    startPage: String, onStartPageChange: (String) -> Unit,
    confirmDelete: Boolean, onConfirmDeleteChange: (Boolean) -> Unit,
    dateFormat: String, onDateFormatChange: (String) -> Unit,
    language: String, onLanguageChange: (String) -> Unit,
    onContact: () -> Unit,
    onBack: () -> Unit
) {
    val light = activeTheme.id == "light"
    val accent = if (light) Color(0xFF078B65) else Color(0xFF00DDA5)
    val mainText = financeThemeTextPrimary(activeTheme)
    val secondaryText = financeThemeTextSecondary(activeTheme)
    val cardSurface = Color(0xFF080B0A)
    val innerSurface = Color(0xFF101513)
    val screenBrush = Brush.verticalGradient(listOf(Color.Black, Color.Black))
    val sectionBrush = Brush.verticalGradient(listOf(cardSurface, cardSurface))
    val pages = listOf("خانه", "ثبت درآمد", "ثبت هزینه", "مدیریت بانک‌ها", "قرض و بدهی", "پس‌انداز")
    fun pageIcon(page: String): ImageVector = when (page) {
        "خانه" -> Icons.Default.Home
        "ثبت درآمد" -> Icons.Default.TrendingUp
        "ثبت هزینه" -> Icons.Default.ReceiptLong
        "مدیریت بانک‌ها" -> Icons.Default.AccountBalance
        "قرض و بدهی" -> Icons.Default.Handshake
        else -> Icons.Default.Savings
    }
    @Composable
    fun SelectionPill(modifier: Modifier, label: String, selected: Boolean, onClick: () -> Unit) {
        Surface(
            modifier = modifier.height(44.dp).padding(2.dp).clickable(onClick = onClick),
            shape = RoundedCornerShape(28.dp),
            color = if (selected) accent else Color.Transparent,
            border = if (selected) null else BorderStroke(1.dp, accent.copy(alpha = 0.24f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, color = if (selected) Color(0xFF00251B) else mainText,
                    fontSize = 15.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium)
            }
        }
    }
    Column(
        Modifier.fillMaxSize().background(screenBrush).verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(48.dp))
                Spacer(Modifier.weight(1f))
                Text("تنظیمات عمومی", color = mainText, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "بازگشت", tint = accent, modifier = Modifier.size(31.dp))
                }
            }
        }
        Card(
            Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.85f))
        ) {
            Column(Modifier.fillMaxWidth().background(sectionBrush).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Payments, null, tint = accent, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("واحد پول", color = mainText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Palette, null, tint = accent, modifier = Modifier.size(29.dp))
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(innerSurface)
                        .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(32.dp)).padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    SelectionPill(Modifier.weight(1f), "تومان", currency == "تومان") {
                        onCurrencyChange("تومان"); preferences.edit().putString("currency", "تومان").apply()
                    }
                    SelectionPill(Modifier.weight(1f), "ریال", currency == "ریال") {
                        onCurrencyChange("ریال"); preferences.edit().putString("currency", "ریال").apply()
                    }
                }
            }
        }
        Card(
            Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.85f))
        ) {
            Column(Modifier.fillMaxWidth().background(sectionBrush).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, null, tint = accent, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("صفحه شروع برنامه", color = mainText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                pages.forEach { page ->
                    val selected = startPage == page
                    Row(
                        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(17.dp))
                            .background(if (selected) accent.copy(alpha = if (light) 0.12f else 0.10f) else innerSurface)
                            .border(1.dp, accent.copy(alpha = if (selected) 0.70f else 0.32f), RoundedCornerShape(17.dp))
                            .clickable { onStartPageChange(page); preferences.edit().putString("start_page", page).apply() }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(pageIcon(page), null, tint = accent, modifier = Modifier.size(27.dp))
                        RadioButton(
                            selected = selected,
                            onClick = { onStartPageChange(page); preferences.edit().putString("start_page", page).apply() },
                            colors = RadioButtonDefaults.colors(selectedColor = accent, unselectedColor = secondaryText)
                        )
                        Text(page, modifier = Modifier.weight(1f), color = mainText, fontSize = 14.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.End)
                    }
                }
            }
        }
        Card(
            Modifier.fillMaxWidth().shadow(7.dp, RoundedCornerShape(23.dp)),
            shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))
        ) {
            Row(
                Modifier.fillMaxWidth().background(sectionBrush).padding(horizontal = 15.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.NotificationsActive, null, tint = accent, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Text("تأیید قبل از حذف اطلاعات", modifier = Modifier.weight(1f), color = mainText,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Switch(
                    checked = confirmDelete,
                    onCheckedChange = { onConfirmDeleteChange(it); preferences.edit().putBoolean("confirm_delete", it).apply() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                )
            }
        }
        Card(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))) {
            Column(Modifier.fillMaxWidth().background(sectionBrush).padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, null, tint = accent, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("زبان برنامه", color = mainText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                listOf("system" to "پیش‌فرض دستگاه", "fa" to "فارسی", "en" to "English").forEach { (code, label) ->
                    val selected = language == code
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                        .background(if (selected) accent.copy(alpha = 0.12f) else innerSurface)
                        .border(1.dp, accent.copy(alpha = if (selected) 0.7f else 0.25f), RoundedCornerShape(15.dp))
                        .clickable { if (language != code) onLanguageChange(code) }
                        .padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected, onClick = { if (language != code) onLanguageChange(code) },
                            colors = RadioButtonDefaults.colors(selectedColor = accent, unselectedColor = secondaryText))
                        Spacer(Modifier.width(8.dp))
                        Text(label, modifier = Modifier.weight(1f), color = mainText, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))) {
            Column(Modifier.fillMaxWidth().background(sectionBrush).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = accent, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("فرمت تاریخ", color = mainText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(innerSurface)
                    .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(32.dp)).padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    SelectionPill(Modifier.weight(1f), "شمسی", dateFormat == "شمسی") {
                        onDateFormatChange("شمسی"); preferences.edit().putString("date_format", "شمسی").apply()
                    }
                    SelectionPill(Modifier.weight(1f), "میلادی", dateFormat == "میلادی") {
                        onDateFormatChange("میلادی"); preferences.edit().putString("date_format", "میلادی").apply()
                    }
                }
            }
        }
        Card(
            Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = cardSurface),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))
        ) {
            Column(
                Modifier.fillMaxWidth().background(sectionBrush).padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SupportAgent, null, tint = accent, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ارتباط و پشتیبانی", color = mainText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onContact,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF00251B))
                ) {
                    Icon(Icons.Default.Send, null)
                    Spacer(Modifier.width(8.dp))
                    Text("تماس با پشتیبانی", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TransactionTierSettingsSubpage(
    preferences: android.content.SharedPreferences,
    activeTheme: AppThemePreset,
    thresholds: List<String>, onThresholdsChange: (List<String>) -> Unit,
    heights: List<Float>, onHeightsChange: (List<Float>) -> Unit,
    onBack: () -> Unit
) {
    val main = financeThemeTextPrimary(activeTheme)
    val muted = financeThemeTextSecondary(activeTheme)
    val accent = activeTheme.primary
    var selected by remember { mutableStateOf<Int?>(null) }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SettingsSubpageHeader("تنظیمات نمودار", activeTheme, onBack)
        Text("برای ویرایش سقف مبلغ و ارتفاع، هر پله را انتخاب کن.", color = muted, fontSize = 12.sp)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until 7).forEach { index ->
                    val amount = thresholds[index].toLongOrNull()?.let { NumberFormat.getInstance(Locale("fa","IR")).format(it) } ?: "—"
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = if (selected == index) 0.15f else 0.05f)).clickable { selected = if (selected == index) null else index }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (selected == index) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = accent)
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("پله ${index + 1} — حداکثر مبلغ", color = main, fontWeight = FontWeight.Bold)
                            Text("$amount تومان  |  ارتفاع: ${heights[index].toInt()}", color = muted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        androidx.compose.foundation.Canvas(Modifier.size(width = 34.dp, height = 52.dp)) {
                            val x = size.width / 2f
                            val bodyHeight = (heights[index] / 48f * size.height * 0.78f).coerceAtLeast(3.dp.toPx())
                            val bodyWidth = 9.dp.toPx()
                            val bodyTop = (size.height - bodyHeight) / 2f
                            val candleColor = financeThemeIncomeColor(activeTheme)
                            drawLine(candleColor, androidx.compose.ui.geometry.Offset(x, 2.dp.toPx()), androidx.compose.ui.geometry.Offset(x, size.height - 2.dp.toPx()), 2.dp.toPx())
                            drawRoundRect(candleColor, androidx.compose.ui.geometry.Offset(x - bodyWidth / 2f, bodyTop), androidx.compose.ui.geometry.Size(bodyWidth, bodyHeight), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                        }
                    }
                    if (selected == index) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
            visualTransformation = GroupedAmountVisualTransformation(),textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    value = thresholds[index], onValueChange = { value ->
                                if (value.all(Char::isDigit) && value.length <= 15) onThresholdsChange(thresholds.toMutableList().also { it[index] = value })
                            }, modifier = Modifier.fillMaxWidth().autoBringIntoViewOnFocus(), singleLine = true, label = { Text("حداکثر مبلغ به تومان") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                            AmountWordsHint(thresholds[index])
                            Text("ارتفاع کندل: ${heights[index].toInt()} از ۴۸", color = muted, fontSize = 12.sp)
                            Slider(value = heights[index], onValueChange = { v ->
                                val h = (8f + kotlin.math.round((v - 8f) / 5f) * 5f).coerceIn(8f,48f)
                                onHeightsChange(heights.toMutableList().also { it[index] = h })
                            }, valueRange = 8f..48f, steps = 7)
                        }
                    }
                }
            }
        }
        Button(onClick = {
            val edit = preferences.edit()
            for (i in 0 until 7) {
                thresholds[i].toLongOrNull()?.let { edit.putLong("transaction_candle_threshold_${i+1}", it) }
                edit.putFloat("transaction_candle_height_${i+1}", heights[i])
            }
            edit.apply(); saved = true
        }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Default.Check, null); Spacer(Modifier.width(8.dp)); Text(if (saved) "تغییرات ذخیره شد" else "ثبت تغییرات")
        }
    }
}


@Composable
private fun AppearanceSettingsSubpage(
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit,
    selectedIconId: String,
    onIconSelected: (String) -> Unit,
    activeTheme: AppThemePreset,
    onPersonalizationChanged: () -> Unit,
    onBack: () -> Unit
) {
    val main = financeThemeTextPrimary(activeTheme)
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSubpageHeader("ظاهر برنامه", activeTheme, onBack)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = settingsCardSurface(activeTheme))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("حالت نمایش", color = main, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                listOf("light" to "روشن", "dark" to "تیره", "system" to "پیش‌فرض دستگاه").forEach { (id, label) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onThemeSelected(id) }
                        .padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedThemeId == id, onClick = { onThemeSelected(id) },
                            colors = RadioButtonDefaults.colors(selectedColor = activeTheme.primary,
                                unselectedColor = financeThemeTextSecondary(activeTheme)))
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = main, fontWeight = if (selectedThemeId == id) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }
        AppThemeScreen(selectedIconId, onIconSelected, activeTheme, onPersonalizationChanged)
    }
}
