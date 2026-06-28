package com.example.prog7313_poe

import org.junit.Test
import org.junit.Assert.*

class GoalProgressTest {

    // Mirrors the logic in HomeActivity.updateGoalProgress()
    private fun getGoalStatus(totalSpent: Double, minGoal: Double, maxGoal: Double): String {
        if (maxGoal <= 0) return "no_goal"
        return when {
            totalSpent > maxGoal -> "exceeded"
            totalSpent >= (maxGoal * 0.8) -> "warning"
            totalSpent < minGoal -> "great"
            else -> "on_track"
        }
    }

    private fun getGoalPercentage(totalSpent: Double, maxGoal: Double): Int {
        if (maxGoal <= 0) return 0
        val percentage = (totalSpent / maxGoal * 100).toInt()
        return if (percentage > 100) 100 else percentage
    }

    @Test
    fun `returns no_goal when maxGoal is zero`() {
        assertEquals("no_goal", getGoalStatus(500.0, 0.0, 0.0))
    }

    @Test
    fun `returns exceeded when spent is above max goal`() {
        assertEquals("exceeded", getGoalStatus(1200.0, 500.0, 1000.0))
    }

    @Test
    fun `returns warning when spent is at 80 percent of max goal`() {
        assertEquals("warning", getGoalStatus(800.0, 300.0, 1000.0))
    }

    @Test
    fun `returns warning when spent is above 80 percent but below max`() {
        assertEquals("warning", getGoalStatus(900.0, 300.0, 1000.0))
    }

    @Test
    fun `returns great when spent is below min goal`() {
        assertEquals("great", getGoalStatus(100.0, 300.0, 1000.0))
    }

    @Test
    fun `returns on_track when spent is between min and 80 percent of max`() {
        assertEquals("on_track", getGoalStatus(500.0, 300.0, 1000.0))
    }

    @Test
    fun `percentage caps at 100 when over budget`() {
        assertEquals(100, getGoalPercentage(2000.0, 1000.0))
    }

    @Test
    fun `percentage is correct at 75 percent spent`() {
        assertEquals(75, getGoalPercentage(750.0, 1000.0))
    }

    @Test
    fun `percentage is zero when no max goal set`() {
        assertEquals(0, getGoalPercentage(500.0, 0.0))
    }
}