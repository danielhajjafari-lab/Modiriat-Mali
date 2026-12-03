package ir.daniel.modiriatmali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmartSupportRoutingTest {

    @Test
    fun routesCommonFinancialQuestionsToTheirRelatedSections() {
        val cases = listOf(
            "صفحه اصلی کجاست؟" to "خانه",
            "تنظیمات برنامه کجاست؟" to "تنظیمات",
            "ماشین‌حساب کجاست؟" to "ماشین‌حساب",
            "چطور برای آینده پول جمع کنم؟" to "پس‌انداز",
            "قرض جدید ثبت کنم" to "قرض و بدهی",
            "چرا پیامک بانکی ثبت نمی‌شود؟" to "تنظیم پیامک بانک‌ها",
            "چطور دسته هزینه جدید بسازم؟" to "دسته‌بندی‌ها",
            "موجودی حساب بانکی را اصلاح کنم" to "مدیریت بانک‌ها",
            "اعلان‌های خوانده نشده کجاست؟" to "مرکز اعلان‌ها",
            "هشدار بودجه را چطور تنظیم کنم؟" to "تنظیم هشدارها",
            "بودجه ماهانه تعیین کنم" to "بودجه‌بندی",
            "گزارش PDF بگیرم" to "گزارش‌ها و PDF",
            "فایل پشتیبان را بازیابی کنم" to "پشتیبان‌گیری",
            "روی بخش خصوصی قفل بگذارم" to "قفل بخش‌های خصوصی",
            "تم برنامه را عوض کنم" to "شخصی‌سازی",
            "تراکنش قبلی را حذف کنم" to "جستجو و تاریخچه",
            "درآمد نقدی ثبت کنم" to "ثبت درآمد",
            "هزینه روزانه ثبت کنم" to "ثبت هزینه"
        )

        cases.forEach { (question, expectedDestination) ->
            assertEquals(
                "Question: $question",
                expectedDestination,
                smartSupportDestination(question)
            )
        }
    }

    @Test
    fun normalizesPersianArabicLettersSpacingAndPunctuation() {
        assertEquals(
            "ماشین‌حساب",
            smartSupportDestination("  ماشین‌حساب کجاست؟؟  ")
        )
        assertEquals(
            "تنظیم پیامک بانک‌ها",
            smartSupportDestination("چرا پیامك بانكي ثبت نمي‌شود؟")
        )
    }

    @Test
    fun prioritizesSpecificBankSmsAndDebtIntentsOverGenericExpenseWords() {
        assertEquals(
            "تنظیم پیامک بانک‌ها",
            smartSupportDestination("خرید اینترنت بلو در پیامک ثبت نشده")
        )
        assertEquals(
            "قرض و بدهی",
            smartSupportDestination("پول قرض گرفتم و باید پس بدهم")
        )
    }

    @Test
    fun returnsNullForBlankOrUnrecognizedQuestions() {
        assertNull(smartSupportDestination("   ؟؟  "))
        assertNull(smartSupportDestination("آب و هوای فردا چطور است؟"))
    }
}
