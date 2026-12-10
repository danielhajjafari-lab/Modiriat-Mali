package ir.daniel.modiriatmali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorPanelMotionTest {

    @Test
    fun tapCyclesThroughAllThreeStagesAndReturnsToClosed() {
        assertEquals(CalculatorPanelMotion.PREVIEW, CalculatorPanelMotion.nextTapStage(0))
        assertEquals(CalculatorPanelMotion.EXPANDED, CalculatorPanelMotion.nextTapStage(1))
        assertEquals(CalculatorPanelMotion.CLOSED, CalculatorPanelMotion.nextTapStage(2))
    }

    @Test
    fun tapClampsUnexpectedStageBeforeCycling() {
        assertEquals(CalculatorPanelMotion.PREVIEW, CalculatorPanelMotion.nextTapStage(-5))
        assertEquals(CalculatorPanelMotion.CLOSED, CalculatorPanelMotion.nextTapStage(12))
    }

    @Test
    fun downwardDragOpensHistoryOneStageAtATime() {
        assertEquals(1, CalculatorPanelMotion.stageAfterDrag(0, 64f, 64f))
        assertEquals(2, CalculatorPanelMotion.stageAfterDrag(1, 64f, 64f))
    }

    @Test
    fun upwardDragClosesHistoryOneStageAtATime() {
        assertEquals(1, CalculatorPanelMotion.stageAfterDrag(2, -64f, 64f))
        assertEquals(0, CalculatorPanelMotion.stageAfterDrag(1, -64f, 64f))
    }

    @Test
    fun longDragCanMoveTwoStages() {
        assertEquals(2, CalculatorPanelMotion.stageAfterDrag(0, 128f, 64f))
        assertEquals(0, CalculatorPanelMotion.stageAfterDrag(2, -128f, 64f))
    }

    @Test
    fun shortDragDoesNotChangeStage() {
        assertEquals(1, CalculatorPanelMotion.stageAfterDrag(1, 25f, 64f))
        assertEquals(1, CalculatorPanelMotion.stageAfterDrag(1, -25f, 64f))
    }

    @Test
    fun dragMustCrossTheEntireThresholdBeforeChangingStage() {
        assertEquals(0, CalculatorPanelMotion.dragSteps(31.9f, 64f))
        assertEquals(0, CalculatorPanelMotion.dragSteps(-31.9f, 64f))
        assertEquals(0, CalculatorPanelMotion.dragSteps(63.9f, 64f))
        assertEquals(0, CalculatorPanelMotion.dragSteps(-63.9f, 64f))
        assertEquals(1, CalculatorPanelMotion.dragSteps(64f, 64f))
        assertEquals(-1, CalculatorPanelMotion.dragSteps(-64f, 64f))
    }

    @Test
    fun stageNeverMovesOutsideItsThreeValidValues() {
        assertEquals(0, CalculatorPanelMotion.stageAfterDrag(0, -400f, 64f))
        assertEquals(2, CalculatorPanelMotion.stageAfterDrag(2, 400f, 64f))
        assertEquals(0, CalculatorPanelMotion.clampStage(-1))
        assertEquals(2, CalculatorPanelMotion.clampStage(3))
    }

    @Test
    fun invalidThresholdDoesNotMoveThePanel() {
        assertEquals(0, CalculatorPanelMotion.dragSteps(100f, 0f))
        assertEquals(0, CalculatorPanelMotion.dragSteps(100f, -1f))
        assertEquals(1, CalculatorPanelMotion.stageAfterDrag(1, 100f, 0f))
    }

    @Test
    fun nonFiniteDragValuesAreIgnored() {
        assertEquals(0, CalculatorPanelMotion.dragSteps(Float.NaN, 64f))
        assertEquals(0, CalculatorPanelMotion.dragSteps(Float.POSITIVE_INFINITY, 64f))
        assertEquals(0f, CalculatorPanelMotion.clampDragOffset(Float.NaN, 64f), 0f)
    }

    @Test
    fun dragOffsetIsClampedToTwoStageTravelInBothDirections() {
        assertEquals(137.6f, CalculatorPanelMotion.clampDragOffset(1000f, 64f), 0.001f)
        assertEquals(-137.6f, CalculatorPanelMotion.clampDragOffset(-1000f, 64f), 0.001f)
        assertEquals(40f, CalculatorPanelMotion.clampDragOffset(40f, 64f), 0f)
    }

    @Test
    fun zeroOrInvalidOffsetBoundsReturnRestPosition() {
        assertEquals(0f, CalculatorPanelMotion.clampDragOffset(40f, 0f), 0f)
        assertEquals(0f, CalculatorPanelMotion.clampDragOffset(40f, 64f, 0f), 0f)
        assertEquals(0f, CalculatorPanelMotion.clampDragOffset(Float.NaN, 64f), 0f)
    }

    @Test
    fun historyAndKeypadVisibilityMatchEachStage() {
        assertFalse(CalculatorPanelMotion.showsHistory(0))
        assertTrue(CalculatorPanelMotion.showsHistory(1))
        assertTrue(CalculatorPanelMotion.showsHistory(2))
        assertTrue(CalculatorPanelMotion.showsDisplay(0))
        assertTrue(CalculatorPanelMotion.showsDisplay(1))
        assertFalse(CalculatorPanelMotion.showsDisplay(2))
        assertTrue(CalculatorPanelMotion.showsKeypad(0))
        assertTrue(CalculatorPanelMotion.showsKeypad(1))
        assertFalse(CalculatorPanelMotion.showsKeypad(2))
    }

    @Test
    fun expandedHistoryUsesFullPanelAndPreviewIsCompact() {
        assertFalse(CalculatorPanelMotion.fillsHistoryPanel(1))
        assertTrue(CalculatorPanelMotion.fillsHistoryPanel(2))
        assertTrue(CalculatorPanelMotion.isCompactHistory(1))
        assertFalse(CalculatorPanelMotion.isCompactHistory(2))
    }
}
