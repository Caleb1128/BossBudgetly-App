package com.example.prog7313_poe

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.graphics.toColorInt
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.Chart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.*

class GraphActivity : AppCompatActivity() {

    // (Google 2024) - Firebase service initialization
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var achievementManager: AchievementManager

    private var categoryListener: ListenerRegistration? = null
    private var transactionListener: ListenerRegistration? = null
    private var sharedGoalListener: ListenerRegistration? = null

    private lateinit var btnPeriodWeek: MaterialButton
    private lateinit var btnPeriodMonth: MaterialButton
    private lateinit var btnPeriodAll: MaterialButton

    private lateinit var tvStatSpent: TextView
    private lateinit var tvStatIncome: TextView
    private lateinit var tvStatNet: TextView
    private lateinit var tvStatTxnCount: TextView

    // (PhilJay 2024) - MPAndroidChart component definitions
    private lateinit var pieChartCategories: PieChart
    private lateinit var barChartIncomeExpense: BarChart
    private lateinit var lineChartTrend: LineChart
    private lateinit var llBudgetVsSpent: LinearLayout
    private lateinit var cardSharedGoals: View
    private lateinit var llSharedGoals: LinearLayout
    private lateinit var tvEmptyState: TextView

    private enum class Period { WEEK, MONTH, ALL }
    private var currentPeriod: Period = Period.MONTH

    private val categories = mutableListOf<Category>()
    private val transactions = mutableListOf<TxnLite>()
    private val sharedGoals = mutableListOf<SharedGoalLite>()

    private data class TxnLite(
        val type: String,
        val category: String,
        val amount: Double,
        val date: String
    )

    private data class SharedGoalLite(
        val id: String,
        val title: String,
        val target: Double,
        val current: Double
    )

    private val chartPalette = intArrayOf(
        "#FFD700".toColorInt(),
        "#1DB954".toColorInt(),
        "#4FC3F7".toColorInt(),
        "#FF8A65".toColorInt(),
        "#BA68C8".toColorInt(),
        "#FFB74D".toColorInt(),
        "#81C784".toColorInt(),
        "#F06292".toColorInt()
    )

    private val colorAccentGold  = "#FFD700".toColorInt()
    private val colorAccentGreen = "#1DB954".toColorInt()
    private val colorAccentCoral = "#FF8A65".toColorInt()
    private val colorCardDark    = "#2A4A4A".toColorInt()
    private val colorCardDarker  = "#1A4D4D".toColorInt()
    private val colorTextMuted   = "#CCCCCC".toColorInt()
    private val colorWarning     = "#FFB74D".toColorInt()
    private val colorDanger      = "#FF6B6B".toColorInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_graph)

        achievementManager = AchievementManager(this)
        achievementManager.markGraphInteracted()

        setupToolbar()
        bindViews()
        setupPeriodSelector()
        styleCharts()
        setupNavigation()
    }

    override fun onStart() {
        super.onStart()
        startListeners()
    }

    override fun onStop() {
        super.onStop()
        categoryListener?.remove()
        transactionListener?.remove()
        sharedGoalListener?.remove()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbarGraph)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun bindViews() {
        btnPeriodWeek  = findViewById(R.id.btnPeriodWeek)
        btnPeriodMonth = findViewById(R.id.btnPeriodMonth)
        btnPeriodAll   = findViewById(R.id.btnPeriodAll)

        tvStatSpent    = findViewById(R.id.tvStatSpent)
        tvStatIncome   = findViewById(R.id.tvStatIncome)
        tvStatNet      = findViewById(R.id.tvStatNet)
        tvStatTxnCount = findViewById(R.id.tvStatTxnCount)

        pieChartCategories    = findViewById(R.id.pieChartCategories)
        barChartIncomeExpense = findViewById(R.id.barChartIncomeExpense)
        lineChartTrend        = findViewById(R.id.lineChartTrend)

        llBudgetVsSpent  = findViewById(R.id.llBudgetVsSpent)
        cardSharedGoals  = findViewById(R.id.cardSharedGoals)
        llSharedGoals    = findViewById(R.id.llSharedGoals)
        tvEmptyState     = findViewById(R.id.tvEmptyState)
    }

    private fun setupPeriodSelector() {
        // (Android Developers 2024) - MaterialButton click listeners
        btnPeriodWeek.setOnClickListener  { setPeriod(Period.WEEK) }
        btnPeriodMonth.setOnClickListener { setPeriod(Period.MONTH) }
        btnPeriodAll.setOnClickListener   { setPeriod(Period.ALL) }
        applyPeriodButtonStyles()
    }

    private fun setPeriod(p: Period) {
        if (currentPeriod == p) return
        currentPeriod = p
        applyPeriodButtonStyles()
        refreshAll()
    }

    private fun applyPeriodButtonStyles() {
        styleChip(btnPeriodWeek,  currentPeriod == Period.WEEK)
        styleChip(btnPeriodMonth, currentPeriod == Period.MONTH)
        styleChip(btnPeriodAll,   currentPeriod == Period.ALL)
    }

    private fun styleChip(btn: MaterialButton, selected: Boolean) {
        if (selected) {
            btn.backgroundTintList = ColorStateList.valueOf(colorAccentGold)
            btn.setTextColor("#0D2D2D".toColorInt())
        } else {
            btn.backgroundTintList = ColorStateList.valueOf(colorCardDarker)
            btn.setTextColor(Color.WHITE)
        }
    }

    private fun startListeners() {
        val userId = auth.currentUser?.uid ?: return

        categoryListener?.remove()
        categoryListener = db.collection("categories")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { Log.e(TAG, "Category listen failed.", err); return@addSnapshotListener }
                if (snap != null) {
                    categories.clear()
                    for (doc in snap) {
                        val cat = doc.toObject(Category::class.java)
                        if (cat != null) {
                            cat.id = doc.id
                            categories.add(cat)
                        }
                    }
                    refreshAll()
                }
            }

        transactionListener?.remove()
        transactionListener = db.collection("transactions")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { Log.e(TAG, "Transaction listen failed.", err); return@addSnapshotListener }
                if (snap != null) {
                    transactions.clear()
                    for (doc in snap) {
                        val type = doc.getString("type") ?: continue
                        val cat  = doc.getString("category") ?: "Other"
                        val amt  = doc.getString("amount")?.toDoubleOrNull() ?: 0.0
                        val dt   = doc.getString("date") ?: ""
                        transactions.add(TxnLite(type, cat, amt, dt))
                    }
                    refreshAll()
                }
            }

        sharedGoalListener?.remove()
        sharedGoalListener = db.collection("shared_goals")
            .whereArrayContains("members", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { Log.e(TAG, "Shared-goal listen failed.", err); return@addSnapshotListener }
                if (snap != null) {
                    sharedGoals.clear()
                    for (doc in snap) {
                        sharedGoals.add(
                            SharedGoalLite(
                                id      = doc.id,
                                title   = doc.getString("title") ?: "Goal",
                                target  = doc.getDouble("targetAmount") ?: 0.0,
                                current = doc.getDouble("currentAmount") ?: 0.0
                            )
                        )
                    }
                    renderSharedGoals()
                }
            }
    }

    private fun periodCutoff(): String? {
        // (JetBrains 2024) - Using Calendar and SimpleDateFormat for date manipulation
        val cal = Calendar.getInstance()
        return when (currentPeriod) {
            Period.ALL -> null
            Period.WEEK -> {
                cal.add(Calendar.DAY_OF_YEAR, -6)
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
            }
            Period.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
            }
        }
    }

    private fun txnsInPeriod(): List<TxnLite> {
        val cutoff = periodCutoff() ?: return transactions
        return transactions.filter { it.date.isNotBlank() && it.date >= cutoff }
    }

    private fun refreshAll() {
        val scoped = txnsInPeriod()
        val expenses = scoped.filter { it.type == "expense" }
        val income   = scoped.filter { it.type == "income" }

        tvEmptyState.visibility = if (scoped.isEmpty() && categories.isEmpty())
            View.VISIBLE else View.GONE

        renderStatTiles(expenses, income, scoped.size)
        renderCategoryPie(expenses)
        renderIncomeVsExpense(expenses, income)
        renderTrendLine(expenses)
        renderBudgetVsSpent(expenses)
    }

    private fun renderStatTiles(expenses: List<TxnLite>, income: List<TxnLite>, txnCount: Int) {
        val totalSpent  = expenses.sumOf { it.amount }
        val totalIncome = income.sumOf { it.amount }
        val net = totalIncome - totalSpent

        tvStatSpent.text = getString(R.string.stat_spent_format, formatAmount(totalSpent))
        tvStatIncome.text = getString(R.string.stat_income_format, formatAmount(totalIncome))
        tvStatNet.text = if (net >= 0) {
            getString(R.string.stat_net_plus_format, formatAmount(net))
        } else {
            getString(R.string.stat_net_minus_format, formatAmount(-net))
        }
        tvStatTxnCount.text = getString(R.string.stat_transactions_format, txnCount)

        findViewById<View>(R.id.dotStatNet)?.backgroundTintList = ColorStateList.valueOf(
            if (net >= 0) colorAccentGreen else colorDanger
        )
    }

    private fun renderCategoryPie(expenses: List<TxnLite>) {
        // (PhilJay 2024) - Grouping data and preparing PieEntry for the chart
        val grouped = expenses.groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount } }
            .filter { it.value > 0 }

        if (grouped.isEmpty()) {
            pieChartCategories.clear()
            pieChartCategories.setNoDataText(getString(R.string.no_expenses_period))
            pieChartCategories.setNoDataTextColor(Color.WHITE)
            pieChartCategories.invalidate()
            return
        }

        val entries = grouped.map { (cat, amt) -> PieEntry(amt.toFloat(), cat) }
        val set = PieDataSet(entries, "").apply {
            setColors(*chartPalette)
            sliceSpace = 2f
            valueTextColor = Color.WHITE
            valueTextSize = 12f
            valueFormatter = PercentFormatter(pieChartCategories)
        }

        pieChartCategories.data = PieData(set)
        pieChartCategories.setUsePercentValues(true)
        pieChartCategories.animateY(900, Easing.EaseInOutQuad)
        pieChartCategories.invalidate()
    }

    private fun renderIncomeVsExpense(expenses: List<TxnLite>, income: List<TxnLite>) {
        val totalIncome  = income.sumOf { it.amount }.toFloat()
        val totalExpense = expenses.sumOf { it.amount }.toFloat()

        if (totalIncome == 0f && totalExpense == 0f) {
            barChartIncomeExpense.clear()
            barChartIncomeExpense.setNoDataText(getString(R.string.no_transactions_period))
            barChartIncomeExpense.setNoDataTextColor(Color.WHITE)
            barChartIncomeExpense.invalidate()
            return
        }

        val entries = listOf(BarEntry(0f, totalIncome), BarEntry(1f, totalExpense))
        val set = BarDataSet(entries, "").apply {
            setColors(colorAccentGreen, colorAccentCoral)
            valueTextColor = Color.WHITE
            valueTextSize = 12f
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "R ${this@GraphActivity.formatAmount(value.toDouble())}"
                }
            }
        }

        barChartIncomeExpense.data = BarData(set).apply { barWidth = 0.5f }
        barChartIncomeExpense.xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Income", "Expense"))
        barChartIncomeExpense.setFitBars(true)
        barChartIncomeExpense.animateY(900, Easing.EaseInOutQuad)
        barChartIncomeExpense.invalidate()
    }

    private fun renderTrendLine(expenses: List<TxnLite>) {
        val sdfIn  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfOut = SimpleDateFormat("dd MMM", Locale.getDefault())

        val cal = Calendar.getInstance()
        val dayKeys = mutableListOf<String>()
        val dayLabels = mutableListOf<String>()
        repeat(7) {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -(6 - it))
            dayKeys.add(sdfIn.format(c.time))
            dayLabels.add(sdfOut.format(c.time))
        }

        val totalsPerDay = dayKeys.associateWith { 0.0 }.toMutableMap()
        for (txn in expenses) {
            if (txn.date in totalsPerDay) {
                totalsPerDay[txn.date] = (totalsPerDay[txn.date] ?: 0.0) + txn.amount
            }
        }

        val entries = dayKeys.mapIndexed { idx, k ->
            Entry(idx.toFloat(), (totalsPerDay[k] ?: 0.0).toFloat())
        }

        val set = LineDataSet(entries, "Daily Spend").apply {
            setColor(colorAccentGold)
            lineWidth = 2.5f
            setCircleColor(colorAccentGold)
            circleRadius = 4f
            setDrawCircleHole(false)
            valueTextColor = Color.WHITE
            valueTextSize = 10f
            setDrawFilled(true)
            fillColor = colorAccentGold
            fillAlpha = 60
            mode = LineDataSet.Mode.CUBIC_BEZIER
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return if (value > 0) getString(R.string.trend_daily_format, this@GraphActivity.formatAmount(value.toDouble())) else ""
                }
            }
        }

        lineChartTrend.data = LineData(set)
        lineChartTrend.xAxis.valueFormatter = IndexAxisValueFormatter(dayLabels)
        lineChartTrend.animateX(900, Easing.EaseInOutQuad)
        lineChartTrend.invalidate()
    }

    private fun renderBudgetVsSpent(expenses: List<TxnLite>) {
        for (i in llBudgetVsSpent.childCount - 1 downTo 1) {
            llBudgetVsSpent.removeViewAt(i)
        }

        if (categories.isEmpty()) {
            val empty = TextView(this).apply {
                setText(R.string.empty_categories_hint)
                setTextColor(colorTextMuted)
                textSize = 13f
                setPadding(0, 16, 0, 0)
            }
            llBudgetVsSpent.addView(empty)
            return
        }

        val spentByCat = expenses.groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount } }

        val inflater = LayoutInflater.from(this)

        for ((idx, cat) in categories.withIndex()) {
            val spent = spentByCat[cat.name] ?: 0.0
            val limit = cat.spendingLimit
            val pct   = if (limit > 0) (spent / limit * 100).toInt() else 0

            val row = inflater.inflate(R.layout.item_budget_progress, llBudgetVsSpent, false)
            val tvName = row.findViewById<TextView>(R.id.tvBpName)
            val tvAmt  = row.findViewById<TextView>(R.id.tvBpAmount)
            val pb     = row.findViewById<ProgressBar>(R.id.pbBp)

            tvName.text = cat.name
            tvAmt.text = getString(R.string.budget_spent_format, formatAmount(spent), formatAmount(limit), pct)
            pb.progress = if (pct > 100) 100 else pct

            val barColor = when {
                pct >= 100 -> colorDanger
                pct >= 80  -> colorWarning
                else       -> chartPalette[idx % chartPalette.size]
            }
            pb.progressTintList = ColorStateList.valueOf(barColor)

            llBudgetVsSpent.addView(row)
        }
    }

    private fun renderSharedGoals() {
        for (i in llSharedGoals.childCount - 1 downTo 1) {
            llSharedGoals.removeViewAt(i)
        }

        if (sharedGoals.isEmpty()) {
            cardSharedGoals.visibility = View.GONE
            return
        }
        cardSharedGoals.visibility = View.VISIBLE

        val inflater = LayoutInflater.from(this)
        for ((idx, goal) in sharedGoals.withIndex()) {
            val pct = if (goal.target > 0) (goal.current / goal.target * 100).toInt() else 0

            val row = inflater.inflate(R.layout.item_budget_progress, llSharedGoals, false)
            val tvName = row.findViewById<TextView>(R.id.tvBpName)
            val tvAmt  = row.findViewById<TextView>(R.id.tvBpAmount)
            val pb     = row.findViewById<ProgressBar>(R.id.pbBp)

            tvName.text = goal.title
            tvAmt.text = getString(R.string.budget_spent_format, formatAmount(goal.current), formatAmount(goal.target), pct)
            pb.progress = if (pct > 100) 100 else pct

            val barColor = if (pct >= 100) colorAccentGreen
            else chartPalette[idx % chartPalette.size]
            pb.progressTintList = ColorStateList.valueOf(barColor)

            llSharedGoals.addView(row)
        }
    }

    private fun styleCharts() {
        styleCommonAxes(pieChartCategories)
        styleCommonAxes(barChartIncomeExpense)
        styleCommonAxes(lineChartTrend)

        pieChartCategories.description.isEnabled = false
        pieChartCategories.setDrawHoleEnabled(true)
        pieChartCategories.setHoleColor(colorCardDark)
        pieChartCategories.holeRadius = 55f
        pieChartCategories.transparentCircleRadius = 58f
        pieChartCategories.setEntryLabelColor(Color.WHITE)
        pieChartCategories.setEntryLabelTextSize(11f)
        pieChartCategories.setCenterTextColor(Color.WHITE)
        pieChartCategories.centerText = getString(R.string.chart_center_text)
        pieChartCategories.setCenterTextSize(13f)
        pieChartCategories.legend.apply {
            textColor = Color.WHITE
            isWordWrapEnabled = true
            verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
            horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            orientation = Legend.LegendOrientation.HORIZONTAL
            setDrawInside(false)
        }

        barChartIncomeExpense.description.isEnabled = false
        barChartIncomeExpense.setDrawGridBackground(false)
        barChartIncomeExpense.setDrawBarShadow(false)
        barChartIncomeExpense.setDrawValueAboveBar(true)
        barChartIncomeExpense.legend.isEnabled = false
        barChartIncomeExpense.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            textColor = Color.WHITE
            textSize = 12f
            granularity = 1f
        }
        barChartIncomeExpense.axisLeft.apply {
            textColor = Color.WHITE
            axisMinimum = 0f
            gridColor = colorCardDarker
        }
        barChartIncomeExpense.axisRight.isEnabled = false

        lineChartTrend.description.isEnabled = false
        lineChartTrend.setDrawGridBackground(false)
        lineChartTrend.legend.textColor = Color.WHITE
        lineChartTrend.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            textColor = Color.WHITE
            textSize = 11f
            granularity = 1f
            labelRotationAngle = -25f
        }
        lineChartTrend.axisLeft.apply {
            textColor = Color.WHITE
            axisMinimum = 0f
            gridColor = colorCardDarker
        }
        lineChartTrend.axisRight.isEnabled = false
    }

    private fun styleCommonAxes(chart: Chart<*>) {
        chart.setNoDataTextColor(Color.WHITE)
        chart.setExtraOffsets(8f, 8f, 8f, 12f)
    }

    private fun setupNavigation() {
        // (Android Developers 2024) - BottomNavigationView setup
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java)); true
                }
                R.id.nav_categories -> {
                    startActivity(Intent(this, CategoryActivity::class.java)); true
                }
                R.id.nav_transactions -> {
                    startActivity(Intent(this, TransactionsActivity::class.java)); true
                }
                R.id.nav_shared_budget -> {
                    startActivity(Intent(this, SharedBudget::class.java)); true
                }
                else -> false
            }
        }
    }

    private fun formatAmount(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            "%,d".format(value.toLong()).replace(",", " ")
        } else {
            "%,.2f".format(value).replace(",", " ")
        }
    }

    companion object {
        private const val TAG = "GraphActivity"
    }
}

/**
 * Reference List:
 *
 * Android Developers. (2024). Material Components for Android. [Online]. 
 * Available at: https://github.com/material-components/material-components-android [Accessed 18 May 2024].
 *
 * Google. (2024). Firebase Documentation. [Online]. 
 * Available at: https://firebase.google.com/docs [Accessed 18 May 2024].
 *
 * PhilJay. (2024). MPAndroidChart. [Online]. 
 * Available at: https://github.com/PhilJay/MPAndroidChart [Accessed 18 May 2024].
 *
 * JetBrains. (2024). Kotlin Standard Library. [Online]. 
 * Available at: https://kotlinlang.org/api/latest/jvm/stdlib/ [Accessed 18 May 2024].
 */
