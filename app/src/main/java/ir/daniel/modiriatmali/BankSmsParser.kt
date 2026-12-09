
package ir.daniel.modiriatmali

data class BankSmsProfile(
    val bankName: String,
    val keywords: List<String>
)

data class ParsedBankSms(
    val bankName: String,
    val type: String,
    val amountToman: Long
)

object BankSmsParser {

    private val defaultIncomeWords = listOf(
        "واریز",
        "دریافت وجه",
        "افزایش موجودی"
    )

    private val defaultExpenseWords = listOf(
        "برداشت",
        "خرید",
        "پرداخت",
        "کسر",
        "انتقال وجه"
    )

    private val numberRegex = Regex(
        """(?<!\d)\d[\d,٬.]*"""
    )

    // Prefer explicit transaction-amount labels over card, trace and date numbers.
    private val amountLabels = listOf(
        "مبلغ تراکنش",
        "مبلغ واریزی",
        "مبلغ دریافتی",
        "مبلغ واریز",
        "مبلغ برداشت",
        "مبلغ خرید",
        "مبلغ انتقال",
        "مبلغ پرداخت",
        "مبلغ کسر شده",
        "به مبلغ",
        "مبلغ"
    )

    private val balanceMarkers = listOf(
        "مانده حساب",
        "موجودی حساب",
        "موجودی",
        "مانده"
    )

    private val nonAmountNumberLabels = listOf(
        "شماره کارت",
        "شماره حساب",
        "شماره پیگیری",
        "کد پیگیری",
        "شماره مرجع",
        "شناسه",
        "شبا"
    )

    private val signedAmountRegex = Regex(
        """(?<!\d)(\d[\d,٬.]*)\s*([+-])\s*$"""
    )

    private val mehrAmountRegex = Regex(
        """(?m)^\s*\d[\d,٬]*-\s*$"""
    )

    private val mehrDateRegex = Regex(
        """(?m)^\s*\d{4}/\d{1,2}/\d{1,2}-\d{1,2}:\d{2}\s*$"""
    )

    fun normalizeDigits(value: String): String {
        val persian = "۰۱۲۳۴۵۶۷۸۹"
        val arabic = "٠١٢٣٤٥٦٧٨٩"

        return value.map { char ->
            when {
                char in persian ->
                    ('0'.code + persian.indexOf(char)).toChar()

                char in arabic ->
                    ('0'.code + arabic.indexOf(char)).toChar()

                char == 'ي' -> 'ی'
                char == 'ك' -> 'ک'
                else -> char
            }
        }.joinToString("")
            .replace("\u200e", "")
            .replace("\u200f", "")
            .replace("\u202a", "")
            .replace("\u202c", "")
    }

    private fun splitKeywords(value: String): List<String> {
        return value
            .split(",", "،", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    private fun amountToToman(
        amount: Long,
        unit: String
    ): Long? {
        val result = when (unit) {
            // از بریدن رقم‌های ریالی جلوگیری می‌کنیم؛ تبدیل فقط وقتی دقیق است
            // که مبلغ ریالی مضرب ۱۰ باشد.
            "ریال" -> {
                if (amount % 10L != 0L) return null
                amount / 10L
            }
            "تومان" -> amount
            else -> return null
        }

        return result.takeIf { it > 0L }
    }

    private fun resolveAmountUnit(
        amountText: String,
        configuredUnit: String
    ): String? {
        val hasRial = amountText.contains("ریال")
        val hasToman = amountText.contains("تومان")

        // اگر خود پیامک هر دو واحد را ذکر کرده باشد، از ثبت مبلغ مبهم جلوگیری می‌کنیم.
        if (hasRial && hasToman) return null

        return when {
            hasRial -> "ریال"
            hasToman -> "تومان"
            else -> configuredUnit
        }
    }

    fun parse(
        sender: String,
        message: String,
        rules: List<SmsBankRule>
    ): ParsedBankSms? {

        val normalized = normalizeDigits(message)
        val senderNormalized = normalizeDigits(sender)

        val enabledRules = rules.filter { it.enabled }

        val matchingRules = enabledRules.filter { item ->

    val senderKeyword =
        normalizeDigits(item.senderKeyword.trim())

    val bankName =
        normalizeDigits(item.bankName.trim())

    (
        senderKeyword.isNotBlank() &&
        (
            senderNormalized.contains(
                senderKeyword,
                ignoreCase = true
            ) ||
            normalized.contains(
                senderKeyword,
                ignoreCase = true
            )
        )
    ) ||
    (
        bankName.isNotBlank() &&
        (
            senderNormalized.contains(
                bankName,
                ignoreCase = true
            ) ||
            normalized.contains(
                bankName,
                ignoreCase = true
            )
        )
    )
}

var rule = matchingRules.sortedWith(
    compareByDescending<SmsBankRule> {
        normalizeDigits(it.senderKeyword.trim()).length
    }.thenBy {
        if (it.isDefault) 1 else 0
    }
).firstOrNull()

        // شناسایی مهر ایران بدون وابستگی به شماره فرستنده ثابت
        if (rule == null) {

            val senderDigits =
                senderNormalized.filter { it.isDigit() }

            val senderLooksNumeric =
                senderDigits.length >= 8 &&
                senderNormalized.all {
                    it.isDigit() || it == '+' || it.isWhitespace()
                }

            val hasMehrFormat =
                senderLooksNumeric &&
                mehrAmountRegex.containsMatchIn(normalized) &&
                mehrDateRegex.containsMatchIn(normalized)

            if (hasMehrFormat) {
                rule = enabledRules.firstOrNull { item ->
                    item.isDefault &&
                    normalizeDigits(item.bankName).contains("مهر")
                }
            }
        }

        val selectedRule = rule ?: return null

        val balanceKeyword =
            normalizeDigits(selectedRule.balanceKeyword.trim())

        // اگر موجودی در ادامه همان خط پیامک آمده باشد، فقط بخش بعد از
        // کلیدواژه موجودی را کنار می‌گذاریم؛ خود مبلغ تراکنش حفظ می‌شود.
        val activeBalanceMarkers = (balanceMarkers + balanceKeyword)
            .map { normalizeDigits(it.trim()) }
            .filter { it.isNotBlank() }
            .distinct()

        val lines = normalized.lines().mapNotNull { line ->
            if (line.isBlank()) {
                null
            } else {
                val marker = activeBalanceMarkers.firstOrNull {
                    line.contains(it, ignoreCase = true)
                }
                (marker?.let { line.substringBefore(it) } ?: line)
                    .takeIf { it.isNotBlank() }
            }
        }

        // تشخیص مبلغ علامت‌دار برای بانک ملی و مهر ایران
        if (selectedRule.isDefault) {

            val bankName =
                normalizeDigits(selectedRule.bankName)

            val isNationalOrMehr =
                bankName.contains("ملی") ||
                bankName.contains("مهر")

            if (isNationalOrMehr) {

                for (line in lines) {

                    val match =
                        signedAmountRegex.find(line)
                            ?: continue

                    val rawAmount = match.groupValues[1]
                    val sign = match.groupValues[2]

                    val amount = rawAmount
                        .replace(",", "")
                        .replace("٬", "")
                        .replace(".", "")
                        .toLongOrNull()
                        ?: continue

                    if (amount <= 0L) continue

                    val amountUnit =
                        resolveAmountUnit(line, selectedRule.unit)
                            ?: return null
                    val amountToman =
                        amountToToman(amount, amountUnit)
                            ?: return null

                    return ParsedBankSms(
                        bankName = selectedRule.bankName,
                        type = if (sign == "+") "درآمد" else "هزینه",
                        amountToman = amountToman
                    )
                }
            }
        }

        // روش عمومی برای سایر بانک‌ها و الگوهای دستی
        val incomeWords =
            splitKeywords(selectedRule.incomeKeywords)
                .ifEmpty { defaultIncomeWords }

        val expenseWords =
            splitKeywords(selectedRule.expenseKeywords)
                .ifEmpty { defaultExpenseWords }

        val isIncome = incomeWords.any {
            normalized.contains(it, ignoreCase = true)
        }

        val isExpense = expenseWords.any {
            normalized.contains(it, ignoreCase = true)
        }

        if (isIncome == isExpense) return null

        val type =
            if (isIncome) "درآمد" else "هزینه"

        val startKeyword =
            normalizeDigits(selectedRule.amountStart.trim())

        val endKeyword =
            normalizeDigits(selectedRule.amountEnd.trim())

        val transactionWords =
            if (isIncome) incomeWords else expenseWords

        val candidateLines =
            if (startKeyword.isNotBlank()) {

                lines.filter {
                    it.contains(startKeyword, ignoreCase = true)
                }

            } else {

                val triggerIndex = lines.indexOfFirst { line ->
                    transactionWords.any {
                        line.contains(it, ignoreCase = true)
                    }
                }

                if (triggerIndex < 0) return null

                lines.drop(triggerIndex).take(3)
            }

        var amount: Long? = null
        var amountUnitSource: String? = null

        for (line in candidateLines) {

            var candidate = line

            if (startKeyword.isNotBlank()) {
                candidate = candidate.substringAfter(
                    startKeyword,
                    ""
                )
            }

            if (endKeyword.isNotBlank()) {

                if (!candidate.contains(
                        endKeyword,
                        ignoreCase = true
                    )
                ) {
                    continue
                }

                candidate = candidate.substringBefore(endKeyword)
            }

            val normalizedCandidate = normalizeDigits(candidate)
            val amountLabel = amountLabels.firstOrNull {
                normalizedCandidate.contains(it, ignoreCase = true)
            }
            val amountSource = if (amountLabel != null) {
                normalizedCandidate.substringAfter(amountLabel, "")
            } else {
                normalizedCandidate
            }

            val hasExplicitAmountLabel = amountLabel != null
            val safeAmountSource = if (hasExplicitAmountLabel) {
                amountSource
            } else {
                var cleaned = amountSource
                nonAmountNumberLabels.forEach { label ->
                    cleaned = cleaned.replace(
                        Regex(
                            Regex.escape(label) +
                                """\s*[:：]?\s*\d[\d\s,٬-]*""",
                            RegexOption.IGNORE_CASE
                        ),
                        " "
                    )
                }
                cleaned
                    .replace(Regex("""\d{4}/\d{1,2}/\d{1,2}"""), " ")
                    .replace(Regex("""\d{1,2}:\d{2}"""), " ")
            }

            val amountText = if (hasExplicitAmountLabel) {
                numberRegex.find(safeAmountSource)?.value
            } else {
                numberRegex.findAll(safeAmountSource)
                    .map { it.value }
                    .lastOrNull { candidate ->
                        candidate.count(Char::isDigit) in 1..12
                    }
            } ?: continue

            val parsedNumber = amountText
                .replace(",", "")
                .replace("٬", "")
                .replace(".", "")
                .toLongOrNull()

            if (parsedNumber != null && parsedNumber > 0L) {
                amount = parsedNumber
                amountUnitSource = candidate
                break
            }
        }

        val finalAmount = amount ?: return null

        val amountUnit =
            resolveAmountUnit(amountUnitSource.orEmpty(), selectedRule.unit)
                ?: return null
        val amountToman =
            amountToToman(finalAmount, amountUnit)
                ?: return null

        return ParsedBankSms(
            bankName = selectedRule.bankName,
            type = type,
            amountToman = amountToman
        )
    }
}
