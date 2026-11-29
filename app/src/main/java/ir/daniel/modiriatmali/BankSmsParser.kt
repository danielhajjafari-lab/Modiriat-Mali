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

    private val bankProfiles = listOf(
        BankSmsProfile("بلو", listOf("بلو", "بلوبانک")),
        BankSmsProfile("ملت", listOf("بانک ملت", "ملت")),
        BankSmsProfile("ملی", listOf("بانک ملی", "ملی")),
        BankSmsProfile("صادرات", listOf("بانک صادرات", "صادرات")),
        BankSmsProfile("تجارت", listOf("بانک تجارت", "تجارت")),
        BankSmsProfile("سپه", listOf("بانک سپه", "سپه")),
        BankSmsProfile("پاسارگاد", listOf("پاسارگاد")),
        BankSmsProfile("سامان", listOf("بانک سامان", "سامان")),
        BankSmsProfile("شهر", listOf("بانک شهر", "شهر")),
        BankSmsProfile("رفاه", listOf("بانک رفاه", "رفاه")),
        BankSmsProfile("پارسیان", listOf("پارسیان")),
        BankSmsProfile("کشاورزی", listOf("بانک کشاورزی", "کشاورزی"))
    )

    private val depositWords = listOf(
        "واریز", "دریافت وجه", "افزایش موجودی"
    )

    private val withdrawalWords = listOf(
        "برداشت", "خرید", "پرداخت", "کسر", "انتقال وجه"
    )

    private val amountRegex = Regex(
        """(?:مبلغ|واریز|برداشت|خرید|پرداخت)\s*[:：]?\s*([0-9][0-9,٬.]*)"""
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

    fun parse(
        sender: String,
        message: String
    ): ParsedBankSms? {

        val normalized = normalizeDigits(message)
        val senderNormalized = normalizeDigits(sender)

        val profile = bankProfiles.firstOrNull { bank ->
            bank.keywords.any { keyword ->
                senderNormalized.contains(keyword, ignoreCase = true) ||
                normalized.contains(keyword, ignoreCase = true)
            }
        } ?: return null

        val type = when {
            depositWords.any {
                normalized.contains(it, ignoreCase = true)
            } -> "درآمد"

            withdrawalWords.any {
                normalized.contains(it, ignoreCase = true)
            } -> "هزینه"

            else -> return null
        }

        val amountText = amountRegex.find(normalized)
            ?.groupValues
            ?.getOrNull(1)
            ?: return null

        val amount = amountText
            .replace(",", "")
            .replace("٬", "")
            .replace(".", "")
            .toLongOrNull()
            ?: return null

        if (amount <= 0L) return null

        val amountToman = when {
            normalized.contains("ریال") ->
                amount / 10L

            normalized.contains("تومان") ->
                amount

            else -> return null
        }

        if (amountToman <= 0L) return null

        return ParsedBankSms(
            bankName = profile.bankName,
            type = type,
            amountToman = amountToman
        )
    }
}
