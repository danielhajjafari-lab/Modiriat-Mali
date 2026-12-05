package ir.daniel.modiriatmali

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class FinanceThemeTextColorTest {

    @Test
    fun lightThemeUsesPureBlackForAllTextRoles() {
        val theme = financeThemePreset("light")
        assertEquals(Color.Black, financeThemeTextPrimary(theme))
        assertEquals(Color.Black, financeThemeTextSecondary(theme))
        assertEquals(Color.Black, financeThemeCardText("light"))
        assertEquals(Color.Black, financeThemeOnPrimary(theme))
        assertEquals(Color.Black, financeThemeOnSecondary(theme))
    }

    @Test
    fun darkThemeUsesPureWhiteForAllTextRoles() {
        val theme = financeThemePreset("dark")
        assertEquals(Color.White, financeThemeTextPrimary(theme))
        assertEquals(Color.White, financeThemeTextSecondary(theme))
        assertEquals(Color.White, financeThemeCardText("dark"))
        assertEquals(Color.White, financeThemeOnPrimary(theme))
        assertEquals(Color.White, financeThemeOnSecondary(theme))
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
