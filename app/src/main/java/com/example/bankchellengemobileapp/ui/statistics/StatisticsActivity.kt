
package com.example.bankchellengemobileapp.ui.statistics

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoTransaction
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDateTime
import java.util.Locale

class StatisticsActivity : AppCompatActivity() {

    private val viewModel: DemoBankViewModel by viewModels()

    private lateinit var periodGroup: ChipGroup
    private lateinit var countText: TextView
    private lateinit var sumText: TextView
    private lateinit var averageText: TextView
    private lateinit var minText: TextView
    private lateinit var maxText: TextView
    private lateinit var content: View
    private lateinit var emptyState: View
    private lateinit var errorText: TextView
    private lateinit var progress: View

    private var transactions: List<DemoTransaction> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        periodGroup = findViewById(R.id.chip_group_statistics_period)
        countText = findViewById(R.id.text_statistics_count)
        sumText = findViewById(R.id.text_statistics_sum)
        averageText = findViewById(R.id.text_statistics_avg)
        minText = findViewById(R.id.text_statistics_min)
        maxText = findViewById(R.id.text_statistics_max)
        content = findViewById(R.id.statistics_content)
        emptyState = findViewById(R.id.statistics_empty_state)
        errorText = findViewById(R.id.text_statistics_error)
        progress = findViewById(R.id.progress_statistics)

        findViewById<View>(R.id.btn_statistics_search).setOnClickListener {
            updateStatistics()
        }

        periodGroup.setOnCheckedStateChangeListener { _, _ ->
            updateStatistics()
        }

        if (!DemoMode.enabled) {
            errorText.visibility = View.VISIBLE
            content.visibility = View.GONE
            return
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    transactions = state.transactions
                    updateStatistics()
                }
            }
        }
    }

    private fun updateStatistics() {
        if (!DemoMode.enabled) return

        progress.visibility = View.GONE
        errorText.visibility = View.GONE

        val now = LocalDateTime.now()

        val minutes = when (periodGroup.checkedChipId) {
            R.id.chip_statistics_1_min -> 1L
            R.id.chip_statistics_5_min -> 5L
            R.id.chip_statistics_15_min -> 15L
            R.id.chip_statistics_1_hour -> 60L
            R.id.chip_statistics_24_hours -> 1440L
            else -> 1L
        }

        val filtered = transactions.filter {
            !it.dateTime.isBefore(now.minusMinutes(minutes))
        }

        if (filtered.isEmpty()) {
            content.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
            return
        }

        content.visibility = View.VISIBLE
        emptyState.visibility = View.GONE

        val values = filtered.map { it.amount }

        val sum = values.fold(BigDecimal.ZERO) { total, value ->
            total.add(value)
        }

        val average = sum.divide(
            BigDecimal(values.size),
            2,
            java.math.RoundingMode.HALF_UP
        )

        val min = values.minOrNull() ?: BigDecimal.ZERO
        val max = values.maxOrNull() ?: BigDecimal.ZERO

        val formatter = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("pt-BR")
        )

        countText.text = filtered.size.toString()
        sumText.text = formatter.format(sum)
        averageText.text = formatter.format(average)
        minText.text = formatter.format(min)
        maxText.text = formatter.format(max)
    }
}
