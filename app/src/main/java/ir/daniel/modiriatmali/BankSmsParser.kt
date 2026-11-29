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

    fun normalizeDigits(value: String): String {
        val persian = "۰۱۲۳۴۵۶۷۸۹"
        val arabic = "٠١٢٣٤٥٦٧٨٩"

        return value.map { char ->
            when {
                char in persian ->
                    ('0'.code + persian.indexOf(char)).toChar()

                char in arabic ->
                    ('0'.code + arabic.indexOf(char)).toChar()

                else -> char
            }
        }.joinToString("")
    }

    private fun splitKeywords(value: String): List<String> {
        return value
            .split(",", "،", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    fun parse(
        sender: String,
        message: String,
        rules: List<SmsBankRule>
    ): ParsedBankSms? {

        val normalized = normalizeDigits(message)
        val senderNormalized = normalizeDigits(sender)

        val enabledRules = rules.filter { it.enabled }

        val rule = enabledRules.firstOrNull { item ->
            val senderKeyword = normalizeDigits(
                item.senderKeyword.trim()
            )

            val bankName = normalizeDigits(
                item.bankName.trim()
            )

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
        } ?: return null

        val incomeWords = splitKeywords(
            rule.incomeKeywords
        ).ifEmpty {
            defaultIncomeWords
        }

        val expenseWords = splitKeywords(
            rule.expenseKeywords
        ).ifEmpty {
            defaultExpenseWords
        }

        val isIncome = incomeWords.any {
            normalized.contains(it, ignoreCase = true)
        }

        val isExpense = expenseWords.any {
            normalized.contains(it, ignoreCase = true)
        }

        if (isIncome == isExpense) return null

        val type = if (isIncome) "درآمد" else "هزینه"

        val balanceKeyword = normalizeDigits(
            rule.balanceKeyword.trim()
        )

        val lines = normalized.lines().filter { line ->
            line.isNotBlank() &&
            (
                balanceKeyword.isBlank() ||
                !line.contains(
                    balanceKeyword,
                    ignoreCase = true
                )
            )
        }

        val startKeyword = normalizeDigits(
            rule.amountStart.trim()
        )

        val endKeyword = normalizeDigits(
            rule.amountEnd.trim()
        )

        val transactionWords = if (isIncome) {
            incomeWords
        } else {
            expenseWords
        }

                var amount: Long? = null

        val candidateLines = if (startKeyword.isNotBlank()) {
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

        for (line in candidateLines) {
            var candidate = line

            if (startKeyword.isNotBlank()) {
                candidate = candidate.substringAfter(
                    startKeyword,
                    ""
                )
            }

            if (endKeyword.isNotBlank()) {
                if (!candidate.contains(endKeyword, ignoreCase = true)) {
                    continue
                }

                candidate = candidate.substringBefore(endKeyword)
            }

            val amountText = numberRegex.find(candidate)
                ?.value
                ?: continue

            val parsedNumber = amountText
                .replace(",", "")
                .replace("٬", "")
                .replace(".", "")
                .toLongOrNull()

            if (parsedNumber != null && parsedNumber > 0L) {
                amount = parsedNumber
                break
            }
        }

        val finalAmount = amount ?: return null

        val amountToman = when (rule.unit) {
            "ریال" -> finalAmount / 10L
            "تومان" -> finalAmount
            else -> return null
        }

        if (amountToman <= 0L) return null

        return ParsedBankSms(
            bankName = rule.bankName,
            type = type,
            amountToman = amountToman
        )
    }
}
