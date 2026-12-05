package ir.daniel.modiriatmali

import kotlin.math.roundToInt

/**
 * Deterministic three-stage motion rules for the calculator history drawer.
 * Positive drag distance means the finger moves down and opens the history.
 */
internal object CalculatorPanelMotion {
    const val CLOSED = 0
    const val PREVIEW = 1
    const val EXPANDED = 2

    fun clampStage(stage: Int): Int = stage.coerceIn(CLOSED, EXPANDED)

    fun nextTapStage(stage: Int): Int = when (clampStage(stage)) {
        CLOSED -> PREVIEW
        PREVIEW -> EXPANDED
        else -> CLOSED
    }

    fun dragSteps(distancePx: Float, thresholdPx: Float): Int {
        if (!distancePx.isFinite() || !thresholdPx.isFinite() || thresholdPx <= 0f) {
            return 0
        }
        return (distancePx / thresholdPx).roundToInt()
    }

    fun stageAfterDrag(
        currentStage: Int,
        distancePx: Float,
        thresholdPx: Float
    ): Int = clampStage(clampStage(currentStage) + dragSteps(distancePx, thresholdPx))

    fun clampDragOffset(
        offsetPx: Float,
        thresholdPx: Float,
        maxStages: Float = 2.15f
    ): Float {
        if (
            !offsetPx.isFinite() ||
            !thresholdPx.isFinite() ||
            thresholdPx <= 0f ||
            !maxStages.isFinite() ||
            maxStages <= 0f
        ) {
            return 0f
        }
        val limit = thresholdPx * maxStages
        return offsetPx.coerceIn(-limit, limit)
    }

    fun showsHistory(stage: Int): Boolean = clampStage(stage) > CLOSED

    fun showsDisplay(stage: Int): Boolean = clampStage(stage) < EXPANDED

    fun showsKeypad(stage: Int): Boolean = clampStage(stage) < EXPANDED

    fun fillsHistoryPanel(stage: Int): Boolean = clampStage(stage) == EXPANDED

    fun isCompactHistory(stage: Int): Boolean = clampStage(stage) == PREVIEW
}
