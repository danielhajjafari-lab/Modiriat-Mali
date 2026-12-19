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
    fun convertsRialByRemovingLastDigit() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵۰ ریال",
            rules = listOf(rule(unit = "ریال"))
        )

        assertEquals(12345L, parsed?.amountToman)
    }


    @Test
    fun convertsRialByRemovingLastDigitEvenWhenNotDivisibleByTen() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵ ریال",
            rules = listOf(rule(unit = "ریال"))
        )

        assertEquals(1234L, parsed?.amountToman)
    }


    @Test
    fun explicitTomanInSmsIsNotChanged() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵ تومان",
            rules = listOf(rule(unit = "ریال"))
        )

        assertEquals(12345L, parsed?.amountToman)
    }

    @Test
    fun explicitRialInSmsDropsLastDigit() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵۰ ریال",
            rules = listOf(rule(unit = "تومان"))
        )

        assertEquals(12345L, parsed?.amountToman)
    }

    @Test
    fun rejectsMessageWithConflictingUnitLabels() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۲۳۴۵ تومان معادل ۱۲۳۴۵۰ ریال",
            rules = listOf(rule(unit = "تومان"))
        )

        assertNull(parsed)
    }

    @Test
    fun unknownConfiguredUnitIsRejected() {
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
    fun ignoresDefaultBankRuleEvenWhenEnabled() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "واریز مبلغ: ۱۰۰۰ تومان",
            rules = listOf(rule().copy(isDefault = true))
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


    @Test
    fun normalizesSmsBodyWhitespaceForDuplicateDetection() {
        val first = normalizeSmsFingerprintBody("خرید\nمبلغ: ۷۵۰۰۰   تومان")
        val second = normalizeSmsFingerprintBody("خرید   مبلغ: 75000 تومان")

        assertEquals(first, second)
    }

    @Test
    fun normalizesArabicDigitsInSmsFingerprintBody() {
        assertEquals(
            "واریز مبلغ: 12000 تومان",
            normalizeSmsFingerprintBody("واریز\tمبلغ: ١٢٠٠٠ تومان")
        )
    }

    @Test
    fun parsesNationalBankSignedIncomeAndExpenseAmounts() {
        val nationalRule = rule().copy(
            bankName = "بانک ملی",
            senderKeyword = "ملی",
            unit = "ریال",
            isDefault = false
        )

        val income = BankSmsParser.parse(
            sender = "BANK",
            message = "بانک ملی\n۱۲۳۴۵۰+",
            rules = listOf(nationalRule)
        )
        val expense = BankSmsParser.parse(
            sender = "BANK",
            message = "بانک ملی\n۱۲۳۴۵۰-",
            rules = listOf(nationalRule)
        )

        assertEquals("درآمد", income?.type)
        assertEquals(12345L, income?.amountToman)
        assertEquals("هزینه", expense?.type)
        assertEquals(12345L, expense?.amountToman)
    }

    @Test
    fun extractsTransactionDateAndTimeFromSms() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "خرید مبلغ: ۴۵۶۷ تومان\\n۱۴۰۵/۰۹/۱۲ ۱۰:۲۰",
            rules = listOf(rule())
        )

        assertEquals("هزینه", parsed?.type)
        assertEquals(4567L, parsed?.amountToman)
        org.junit.Assert.assertNotNull(parsed?.transactionAtMillis)
    }

    @Test
    fun recognizesMehrIranNumericSenderFormat() {
        val mehrRule = rule().copy(
            bankName = "بانک مهر ایران",
            senderKeyword = "UNMATCHED",
            unit = "ریال",
            isDefault = false
        )

        val parsed = BankSmsParser.parse(
            sender = "09123456789",
            message = "۱۲۳۴۵۰-\n۱۴۰۵/۰۹/۱۲-۱۰:۲۰",
            rules = listOf(mehrRule)
        )

        assertEquals("هزینه", parsed?.type)
        assertEquals(12345L, parsed?.amountToman)
    }

    @Test
    fun parsesBluInternetPurchaseAsExpense() {
        val bluRule = rule().copy(
            bankName = "بلو",
            senderKeyword = "BLU",
            expenseKeywords = "خرید اینترنتی,خرید"
        )

        val parsed = BankSmsParser.parse(
            sender = "BLU",
            message = "خرید اینترنتی مبلغ: ۷۵۰۰۰ تومان",
            rules = listOf(bluRule)
        )

        assertEquals("بلو", parsed?.bankName)
        assertEquals("هزینه", parsed?.type)
        assertEquals(75000L, parsed?.amountToman)
    }

    @Test
    fun doesNotTreatAccountBalanceAsTransactionAmount() {
        val parsed = BankSmsParser.parse(
            sender = "TESTBANK",
            message = "برداشت\nمانده حساب: ۹۹۹۹۹ تومان",
            rules = listOf(rule(amountStart = ""))
        )

        assertNull(parsed)
    }

}
