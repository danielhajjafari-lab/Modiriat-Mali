package ir.daniel.modiriatmali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BankSmsParserTest {

    private fun rule(
        income: String = "واریز",
        expense: String = "برداشت,خرید",
        unit: String = "تومان",
        amountStart: String = "مبلغ:"
    ) = SmsBankRule(
        id = 1L,
        bankName = "بانک آزمایشی",
        senderKeyword = "TESTBANK",
        incomeKeywords = income,
        expenseKeywords = expense,
        amountStart = amountStart,
        amountEnd = "",
        unit = unit,
        balanceKeyword = "مانده",
        enabled = true,
        isDefault = false
    )

    @Test
    fun normalizesPersianAndArabicDigits() {
        assertEquals("0123456789", BankSmsParser.normalizeDigits("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("0123456789", BankSmsParser.normalizeDigits("٠١٢٣٤٥٦٧٨٩"))
    }

    @Test
    fun parsesIncomeAndIgnoresBalanceAfterMarker() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵ تومان مانده: ۹۹۹۹۹",
            rules = listOf(rule())
        )

        assertEquals("درآمد", parsed?.type)
        assertEquals(12345L, parsed?.amountToman)
    }

    @Test
    fun parsesPurchaseAsExpense() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "خرید مبلغ: ۴۵۶۷ تومان",
            rules = listOf(rule())
        )

        assertEquals("هزینه", parsed?.type)
        assertEquals(4567L, parsed?.amountToman)
    }

    @Test
    fun rejectsAmbiguousIncomeAndExpenseMessage() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز و برداشت مبلغ: ۱۰۰۰ تومان",
            rules = listOf(rule())
        )

        assertNull(parsed)
    }

    @Test
    fun convertsRialToToman() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵۰ ریال",
            rules = listOf(rule(unit = "ریال"))
        )

        assertEquals(12345L, parsed?.amountToman)
    }

    @Test
    fun rejectsUnknownCurrencyUnit() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۰۰۰ واحد",
            rules = listOf(rule(unit = "واحد"))
        )

        assertNull(parsed)
    }
}
