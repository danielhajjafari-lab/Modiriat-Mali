package ir.daniel.modiriatmali

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePresetTest {

    @Test
    fun onlyLightAndDarkPalettesExistForThreeAppearanceModes() {
        assertEquals(2, appThemePresets.size)
        assertEquals(
            listOf("light", "dark"),
            appThemePresets.map { it.id }
        )
        assertEquals(2, appThemePresets.map { it.id }.distinct().size)
        assertEquals(2, appThemePresets.map { it.icon }.distinct().size)
        assertEquals(
            listOf("☀️", "🌙"),
            appThemePresets.map { it.icon }
        )
    }

    @Test
    fun summaryAndHomeActionCardTextMeetsContrastForAllThemes() {
        appThemePresets.forEach { theme ->
            val cardText = financeThemeCardText(theme.id)

            assertTrue(
                "${theme.id}: card text on background",
                contrastRatio(cardText, theme.background) >= 4.5
            )
            assertTrue(
                "${theme.id}: card text on surface",
                contrastRatio(cardText, theme.surface) >= 4.5
            )
        }
    }

    @Test
    fun primaryAndSecondaryTextMeetReadableContrastOnThemeBackgroundAndSurface() {
        appThemePresets.forEach { theme ->
            val primary = financeThemeTextPrimary(theme)
            val secondary = financeThemeTextSecondary(theme)

            assertTrue(
                "${theme.id}: primary text on background",
                contrastRatio(primary, theme.background) >= 4.5
            )
            assertTrue(
                "${theme.id}: primary text on surface",
                contrastRatio(primary, theme.surface) >= 4.5
            )
            assertTrue(
                "${theme.id}: secondary text on background",
                contrastRatio(secondary, theme.background) >= 4.5
            )
            assertTrue(
                "${theme.id}: secondary text on surface",
                contrastRatio(secondary, theme.surface) >= 4.5
            )
        }
    }


    @Test
    fun primaryAccentMeetsReadableContrastOnLightPalette() {
        appThemePresets
            .filter { it.id == "light" }
            .forEach { theme ->
                assertTrue(
                    "${theme.id}: primary accent on background",
                    contrastRatio(theme.primary, theme.background) >= 4.5
                )
                assertTrue(
                    "${theme.id}: primary accent on surface",
                    contrastRatio(theme.primary, theme.surface) >= 4.5
                )
            }
    }

    @Test
    fun buttonForegroundUsesReadableMonochromeTextOnPrimary() {
        appThemePresets.forEach { theme ->
            val foreground = financeThemeOnPrimary(theme)
            assertTrue("${theme.id}: primary button text is black or white",
                foreground == Color.Black || foreground == Color.White)
            assertTrue("${theme.id}: primary button text contrast",
                contrastRatio(foreground, theme.primary) >= 4.5)
        }
    }

    @Test
    fun buttonForegroundUsesReadableMonochromeTextOnSecondary() {
        appThemePresets.forEach { theme ->
            val foreground = financeThemeOnSecondary(theme)
            assertTrue("${theme.id}: secondary button text is black or white",
                foreground == Color.Black || foreground == Color.White)
            assertTrue("${theme.id}: secondary button text contrast",
                contrastRatio(foreground, theme.secondary) >= 4.5)
        }
    }

    @Test
    fun incomeAndExpenseColorsMeetReadableContrastForAllThemes() {
        appThemePresets.forEach { theme ->
            val income = financeThemeIncomeColor(theme)
            val expense = financeThemeExpenseColor(theme)

            assertTrue(
                "${theme.id}: income color on background",
                contrastRatio(income, theme.background) >= 4.5
            )
            assertTrue(
                "${theme.id}: income color on surface",
                contrastRatio(income, theme.surface) >= 4.5
            )
            assertTrue(
                "${theme.id}: expense color on background",
                contrastRatio(expense, theme.background) >= 4.5
            )
            assertTrue(
                "${theme.id}: expense color on surface",
                contrastRatio(expense, theme.surface) >= 4.5
            )
        }
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val lighter = maxOf(relativeLuminance(first), relativeLuminance(second))
        val darker = minOf(relativeLuminance(first), relativeLuminance(second))
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.04045) value / 12.92
            else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }
}
