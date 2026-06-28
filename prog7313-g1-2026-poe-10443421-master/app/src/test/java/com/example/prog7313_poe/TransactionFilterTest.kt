package com.example.prog7313_poe

import org.junit.Test
import org.junit.Assert.*
import org.junit.Before

class TransactionFilterTest {

    private lateinit var transactions: List<MutableMap<String, Any>>

    @Before
    fun setUp() {
        transactions = listOf(
            mutableMapOf(
                "id" to "1", "name" to "Woolworths", "description" to "grocery run",
                "type" to "expense", "category" to "Groceries",
                "amount" to "350.0", "date" to "2025-05-10"
            ),
            mutableMapOf(
                "id" to "2", "name" to "Salary", "description" to "monthly salary",
                "type" to "income", "category" to "Income",
                "amount" to "15000.0", "date" to "2025-05-01"
            ),
            mutableMapOf(
                "id" to "3", "name" to "Uber", "description" to "trip to airport",
                "type" to "expense", "category" to "Transport",
                "amount" to "120.0", "date" to "2025-05-15"
            ),
            mutableMapOf(
                "id" to "4", "name" to "Netflix", "description" to "streaming",
                "type" to "expense", "category" to "Entertainment",
                "amount" to "199.0", "date" to "2025-04-01"
            )
        )
    }

    // --- Type filtering ---

    @Test
    fun `filter by expense returns only expenses`() {
        val result = applyFilters(transactions, type = "expense")
        assertTrue(result.all { it["type"] == "expense" })
        assertEquals(3, result.size)
    }

    @Test
    fun `filter by income returns only income`() {
        val result = applyFilters(transactions, type = "income")
        assertTrue(result.all { it["type"] == "income" })
        assertEquals(1, result.size)
    }

    @Test
    fun `filter by All type returns everything`() {
        val result = applyFilters(transactions, type = "All")
        assertEquals(4, result.size)
    }

    // --- Category filtering ---

    @Test
    fun `filter by Groceries category returns only groceries`() {
        val result = applyFilters(transactions, category = "Groceries")
        assertEquals(1, result.size)
        assertEquals("Woolworths", result[0]["name"])
    }

    @Test
    fun `filter by All category returns everything`() {
        val result = applyFilters(transactions, category = "All")
        assertEquals(4, result.size)
    }

    // --- Search filtering ---

    @Test
    fun `search by name is case insensitive`() {
        val result = applyFilters(transactions, search = "uber")
        assertEquals(1, result.size)
        assertEquals("Uber", result[0]["name"])
    }

    @Test
    fun `search by description finds match`() {
        val result = applyFilters(transactions, search = "streaming")
        assertEquals(1, result.size)
        assertEquals("Netflix", result[0]["name"])
    }

    @Test
    fun `search with no match returns empty list`() {
        val result = applyFilters(transactions, search = "xyznotfound")
        assertTrue(result.isEmpty())
    }

    // --- Date range filtering ---

    @Test
    fun `date range filters correctly`() {
        val result = applyFilters(transactions, startDate = "2025-05-01", endDate = "2025-05-31")
        assertEquals(3, result.size)
        assertFalse(result.any { it["name"] == "Netflix" }) // April entry excluded
    }

    @Test
    fun `start date only filters out earlier transactions`() {
        val result = applyFilters(transactions, startDate = "2025-05-10")
        assertEquals(2, result.size)
    }

    @Test
    fun `end date only filters out later transactions`() {
        val result = applyFilters(transactions, endDate = "2025-04-30")
        assertEquals(1, result.size)
        assertEquals("Netflix", result[0]["name"])
    }

    // --- Combined filters ---

    @Test
    fun `combined type and category filter works`() {
        val result = applyFilters(transactions, type = "expense", category = "Transport")
        assertEquals(1, result.size)
        assertEquals("Uber", result[0]["name"])
    }

    @Test
    fun `combined search and date filter works`() {
        val result = applyFilters(
            transactions,
            search = "salary",
            startDate = "2025-05-01",
            endDate = "2025-05-31"
        )
        assertEquals(1, result.size)
        assertEquals("Salary", result[0]["name"])
    }

    // --- Category totals ---

    @Test
    fun `category totals only include expenses`() {
        val totals = calculateCategoryTotals(transactions)
        assertFalse(totals.containsKey("Income")) // income should be excluded
    }

    @Test
    fun `category totals sum correctly`() {
        val totals = calculateCategoryTotals(transactions)

        // The ?: 0.0 is the "safety net" the compiler is demanding
        assertEquals(350.0, totals["Groceries"] ?: 0.0, 0.001)
        assertEquals(120.0, totals["Transport"] ?: 0.0, 0.001)
        assertEquals(199.0, totals["Entertainment"] ?: 0.0, 0.001)
    }

    private fun applyFilters(
        transactions: List<MutableMap<String, Any>>,
        type: String = "All",
        category: String = "All",
        search: String = "",
        startDate: String? = null,
        endDate: String? = null
    ): List<Map<String, Any>> {
        return transactions.filter { item ->
            val typeMatch = type == "All" || item["type"] == type
            val categoryMatch = category == "All" || item["category"] == category
            val searchMatch =
                item["name"].toString().lowercase().contains(search.lowercase()) ||
                        item["description"].toString().lowercase().contains(search.lowercase())
            val date = item["date"].toString()
            val startMatch = startDate == null || date >= startDate
            val endMatch = endDate == null || date <= endDate
            typeMatch && categoryMatch && searchMatch && startMatch && endMatch
        }
    }

    private fun calculateCategoryTotals(list: List<Map<String, Any>>): Map<String, Double> {
        val totals = mutableMapOf<String, Double>()
        for (item in list) {
            val amount = item["amount"].toString().toDoubleOrNull() ?: 0.0
            val category = item["category"].toString()
            val type = item["type"].toString()
            if (type == "expense") {
                totals[category] = (totals[category] ?: 0.0) + amount
            }
        }
        return totals
    }
}