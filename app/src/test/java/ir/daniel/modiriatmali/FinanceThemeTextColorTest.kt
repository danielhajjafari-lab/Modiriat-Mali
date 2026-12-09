package ir.daniel.modiriatmali

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class FinanceThemeTextColorTest {

    @Test
    fun lightThemeUsesDistinctReadablePrimaryAndSecondaryText() {
        val theme = financeThemePreset("light")
        assertEquals(Color.Black, financeThemeTextPrimary(theme))
        assertEquals(Color(0xFF595959), financeThemeTextSecondary(theme))
        assertEquals(Color.Black, financeThemeCardText("light"))
    }

    @Test
    fun darkThemeUsesDistinctReadablePrimaryAndSecondaryText() {
        val theme = financeThemePreset("dark")
        assertEquals(Color.White, financeThemeTextPrimary(theme))
        assertEquals(Color(0xFFB3B3B3), financeThemeTextSecondary(theme))
        assertEquals(Color.White, financeThemeCardText("dark"))
    }

    @Test
    fun changingTextThemeDoesNotReplaceCardBackgrounds() {
        val light = financeThemePreset("light")
        val dark = financeThemePreset("dark")

        assertEquals(Color.White, light.background)
        assertEquals(Color.White, light.surface)
        assertEquals(Color.Black, dark.background)
        assertEquals(Color(0xFF141414), dark.surface)
    }

    @Test
    fun incomeAndExpenseAccentColorsRemainAvailableForColoredCardsAndIndicators() {
        val light = financeThemePreset("light")
        val dark = financeThemePreset("dark")

        assertNotEquals(Color.Black, financeThemeIncomeColor(light))
        assertNotEquals(Color.Black, financeThemeExpenseColor(light))
        assertNotEquals(Color.White, financeThemeIncomeColor(dark))
        assertNotEquals(Color.White, financeThemeExpenseColor(dark))
    }
}
