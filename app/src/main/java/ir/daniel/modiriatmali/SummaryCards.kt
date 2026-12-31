package ir.daniel.modiriatmali

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// اندازه هر کارت در تصویر اصلی؛ همه مختصات بر همین اساس است
private const val W = 955f
private const val H = 697f

private class CardColors(
    val top: Color, val middle: Color, val bottom: Color,
    val border: List<Color>, val wave: Color, val accent: Color, val button: Color
)

private val SavingsColors = CardColors(
    top = Color(0xFF03A030), middle = Color(0xFF013B11), bottom = Color(0xFF01280F),
    border = listOf(Color(0xFF1FF96A), Color(0xFF1FF9AA), Color(0xFF28FAC6)),
    wave = Color(0xFF02782A), accent = Color(0xFF05F9B4), button = Color(0xFF027A32)
)

private val DebtColors = CardColors(
    top = Color(0xFF9E0246), middle = Color(0xFF33001A), bottom = Color(0xFF2D0019),
    border = listOf(Color(0xFFFD40B1), Color(0xFFFF1481), Color(0xFFFD2A95)),
    wave = Color(0xFFD6015E), accent = Color(0xFFFD3DA7), button = Color(0xFF8C0242)
)

@Composable
fun SummaryCards(
    savingsCount: Int,
    debtCount: Int,
    onSavingsClick: () -> Unit,
    onDebtClick: () -> Unit,
    modifier: Modifier = Modifier,
    savingsTotal: String = "",
    debtBalance: String = "",
    fontFamily: FontFamily = FontFamily.Default
) {
    val language = LocalAppLanguage.current
    // چیدمان ثابت: پس‌انداز سمت چپ، قرض و بدهی سمت راست
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCard(
                colors = SavingsColors, isSavings = true,
                title = translateAppText("پس‌انداز", language),
                count = translateAppText("${savingsCount.toPersian()} باکس", language),
                label = translateAppText(if (savingsTotal.isBlank()) "مجموع موجودی پس‌انداز" else "مجموع موجودی پس‌انداز: $savingsTotal", language),
                action = translateAppText("مشاهده باکس‌ها ←", language),
                image = R.drawable.ic_savings_pig,
                textX = 95f, fontFamily = fontFamily,
                onClick = onSavingsClick, modifier = Modifier.weight(1f)
            )
            SummaryCard(
                colors = DebtColors, isSavings = false,
                title = translateAppText("قرض و بدهی", language),
                count = translateAppText("${debtCount.toPersian()} مورد", language),
                label = translateAppText(if (debtBalance.isBlank()) "مانده حساب‌ها" else "مانده حساب‌ها: $debtBalance", language),
                action = translateAppText("مشاهده جزئیات ←", language),
                image = R.drawable.ic_debt_hand,
                textX = 78f, fontFamily = fontFamily,
                onClick = onDebtClick, modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryCard(
    colors: CardColors, isSavings: Boolean,
    title: String, count: String, label: String, action: String,
    image: Int, textX: Float, fontFamily: FontFamily,
    onClick: () -> Unit, modifier: Modifier
) {
    BoxWithConstraints(
        modifier
            .aspectRatio(W / H)
            .drawBehind { drawCardBackground(colors, isSavings) }
            .clip(RoundedCornerShape(percent = 12))
            .clickable(onClick = onClick)
    ) {
        val u: Dp = maxWidth / W   // یک پیکسل تصویر اصلی

        // تصویر سه‌بعدی
        Image(
            painter = painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = if (isSavings) {
                Modifier.offset(u * 595, u * 48).size(u * 315, u * 315)
            } else {
                Modifier.offset(u * 600, u * 53).size(u * 305, u * 265)
            }
        )

        CardText(title, u, textX, 140f, 76f, FontWeight.Bold, fontFamily)
        CardText(count, u, textX, 308f, 98f, FontWeight.Bold, fontFamily)
        CardText(label, u, textX, 452f, 45f, FontWeight.Normal, fontFamily)

        // دکمه
        Box(
            Modifier
                .offset(u * 86, u * 529)
                .size(u * 782, u * 123)
                .drawBehind {
                    val r = CornerRadius(size.height / 2)
                    drawRoundRect(colors.button.copy(alpha = 0.45f), cornerRadius = r)
                    drawRoundRect(colors.accent.copy(alpha = 0.18f), cornerRadius = r,
                        style = Stroke(size.height * 0.11f))
                    drawRoundRect(colors.accent, cornerRadius = r,
                        style = Stroke(size.height * 0.032f))
                },
            contentAlignment = Alignment.Center
        ) {
            val textSize = with(LocalDensity.current) { (u * 50).toSp() }
            Text(
                action, color = colors.accent, fontSize = textSize,
                lineHeight = textSize * 1.4f, maxLines = 1, softWrap = false,
                fontWeight = FontWeight.Bold, fontFamily = fontFamily,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
        }
    }
}

@Composable
private fun CardText(
    text: String, u: Dp, x: Float, centerY: Float, px: Float,
    weight: FontWeight, fontFamily: FontFamily
) {
    val size = with(LocalDensity.current) { (u * px).toSp() }
    val boxHeight = px * 1.8f
    Box(
        Modifier.offset(u * x, u * (centerY - boxHeight / 2)).height(u * boxHeight),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text, color = Color.White, fontSize = size, lineHeight = size * 1.4f,
            fontWeight = weight, fontFamily = fontFamily,
            maxLines = 1, softWrap = false,
            style = TextStyle(
                textDirection = TextDirection.Rtl,
                shadow = Shadow(Color(0x99000000), Offset(0f, 4f), 10f)
            )
        )
    }
}

private fun DrawScope.drawCardBackground(c: CardColors, isSavings: Boolean) {
    val s = size.width / W
    val radius = CornerRadius(85f * s)

    // هاله نئونی دور کارت
    for (i in 6 downTo 1) {
        val spread = i * 4f * s
        drawRoundRect(
            color = c.border[1].copy(alpha = 0.045f),
            topLeft = Offset(-spread / 2, -spread / 2),
            size = Size(size.width + spread, size.height + spread),
            cornerRadius = CornerRadius(85f * s + spread / 2),
            style = Stroke(spread)
        )
    }

    // پس‌زمینه
    drawRoundRect(
        brush = Brush.linearGradient(
            0f to c.top, 0.38f to c.middle, 1f to c.bottom,
            start = Offset.Zero, end = Offset(size.width, size.height)
        ),
        cornerRadius = radius
    )

    // موج‌ها
    val clip = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, radius)
        )
    }
    clipPath(clip) {
        scale(s, pivot = Offset.Zero) {
            val back = Path().apply {
                if (isSavings) {
                    moveTo(480f, 480f)
                    cubicTo(640f, 455f, 670f, 350f, 780f, 355f)
                    cubicTo(860f, 360f, 900f, 390f, W, 390f)
                } else {
                    moveTo(470f, 500f)
                    cubicTo(690f, 525f, 730f, 420f, 800f, 390f)
                    cubicTo(860f, 365f, 890f, 320f, W, 335f)
                }
                lineTo(W, H); lineTo(470f, H); close()
            }
            val front = Path().apply {
                moveTo(200f, H)
                cubicTo(420f, 620f, 560f, 490f, 700f, 485f)
                cubicTo(810f, 480f, 860f, 440f, W, 455f)
                lineTo(W, H); close()
            }
            drawPath(back, Brush.verticalGradient(
                listOf(c.wave.copy(alpha = 0.85f), c.wave.copy(alpha = 0.15f)), 330f, H))
            drawPath(front, Brush.verticalGradient(
                listOf(c.wave.copy(alpha = 0.55f), c.wave.copy(alpha = 0.25f)), 440f, H))
        }
    }

    // حاشیه
    drawRoundRect(
        brush = Brush.linearGradient(c.border),
        cornerRadius = radius,
        style = Stroke(6f * s)
    )
}

private fun Int.toPersian(): String =
    toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
