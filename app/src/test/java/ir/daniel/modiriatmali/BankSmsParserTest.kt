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

    @Test
    fun rejectsMessageFromUnmatchedSender() {
        val parsed = BankSmsParser.parse(
            sender = "UNKNOWN",
            message = "واریز مبلغ: ۱۰۰۰ تومان",
            rules = listOf(rule())
        )

        assertNull(parsed)
    }

    @Test
    fun ignoresDisabledBankRule() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۰۰۰ تومان",
            rules = listOf(rule().copy(enabled = false))
        )

        assertNull(parsed)
    }

    @Test
    fun ignoresCardNumberAndDateWhenAmountHasNoLabel() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "خرید شماره کارت: ۶۲۱۹۸۶۱۰۳۴۵۶۷۸۹۰\n۱۴۰۵/۰۹/۱۲ ۱۰:۲۰\n۴۵۶۷ تومان",
            rules = listOf(rule(amountStart = ""))
        )

        assertEquals("هزینه", parsed?.type)
        assertEquals(4567L, parsed?.amountToman)
    }

    @Test
    fun prefersExplicitTransactionAmountOverCardNumber() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "خرید شماره کارت: ۶۲۱۹۸۶۱۰۳۴۵۶۷۸۹۰ مبلغ: ۴۵۶۷ تومان",
            rules = listOf(rule())
        )

        assertEquals(4567L, parsed?.amountToman)
    }

    @Test
    fun rejectsZeroTransactionAmount() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۰ تومان",
            rules = listOf(rule())
        )

        assertNull(parsed)
    }

}
