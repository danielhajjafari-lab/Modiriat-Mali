package ir.daniel.modiriatmali

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetAlertPlaybackTest {
    @Test
    fun soundAlertPlaysOnceAndCanVibrate() {
        assertEquals(
            BudgetAlertPlayback(playSound = true, loopSound = false, vibrate = true),
            budgetAlertPlayback("صدا", true)
        )
    }

    @Test
    fun callLikeAlertLoopsSoundAndCanVibrate() {
        assertEquals(
            BudgetAlertPlayback(playSound = true, loopSound = true, vibrate = true),
            budgetAlertPlayback("تماس‌مانند", true)
        )
    }

    @Test
    fun vibrationAlertDoesNotPlaySound() {
        assertEquals(
            BudgetAlertPlayback(playSound = false, loopSound = false, vibrate = true),
            budgetAlertPlayback("لرزش", true)
        )
    }

    @Test
    fun silentAlertNeverPlaysSoundOrVibrates() {
        assertEquals(
            BudgetAlertPlayback(playSound = false, loopSound = false, vibrate = false),
            budgetAlertPlayback("بی‌صدا", true)
        )
    }
}
