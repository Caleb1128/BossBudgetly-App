package com.example.prog7313_poe

import org.junit.Test
import org.junit.Assert.*

class CategoryTest {

    @Test
    fun `category default values are correct`() {
        val category = Category()
        assertEquals("", category.id)
        assertEquals("", category.name)
        assertEquals(0.0, category.spendingLimit, 0.001)
        assertEquals(0.0, category.spent, 0.001)
    }

    @Test
    fun `category stores values correctly`() {
        val category = Category(
            id = "abc123",
            name = "Groceries",
            spendingLimit = 1500.0,
            spent = 300.0
        )
        assertEquals("abc123", category.id)
        assertEquals("Groceries", category.name)
        assertEquals(1500.0, category.spendingLimit, 0.001)
        assertEquals(300.0, category.spent, 0.001)
    }

    @Test
    fun `spent can be updated`() {
        val category = Category(name = "Food", spendingLimit = 1000.0, spent = 0.0)
        category.spent = 450.0
        assertEquals(450.0, category.spent, 0.001)
    }

    @Test
    fun `remaining budget is calculated correctly`() {
        val category = Category(name = "Transport", spendingLimit = 800.0, spent = 200.0)
        val remaining = category.spendingLimit - category.spent
        assertEquals(600.0, remaining, 0.001)
    }

    @Test
    fun `category is over budget when spent exceeds limit`() {
        val category = Category(name = "Entertainment", spendingLimit = 500.0, spent = 650.0)
        val isOverBudget = category.spent > category.spendingLimit
        assertTrue(isOverBudget)
    }

    @Test
    fun `category is not over budget when spent is within limit`() {
        val category = Category(name = "Clothing", spendingLimit = 500.0, spent = 300.0)
        val isOverBudget = category.spent > category.spendingLimit
        assertFalse(isOverBudget)
    }

    @Test
    fun `percentage spent is calculated correctly`() {
        val category = Category(name = "Food", spendingLimit = 1000.0, spent = 750.0)
        val percentage = if (category.spendingLimit > 0)
            (category.spent / category.spendingLimit * 100).toInt()
        else 0
        assertEquals(75, percentage)
    }

    @Test
    fun `percentage is zero when spending limit is zero`() {
        val category = Category(name = "Misc", spendingLimit = 0.0, spent = 0.0)
        val percentage = if (category.spendingLimit > 0)
            (category.spent / category.spendingLimit * 100).toInt()
        else 0
        assertEquals(0, percentage)
    }
}