
package com.example.bankchellengemobileapp.ui.statement

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.example.bankchellengemobileapp.ui.common.DemoTransactionAdapter
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.text.NumberFormat

class StatementFragment : Fragment() {

    private val viewModel: DemoBankViewModel by viewModels()

    private lateinit var adapter: DemoTransactionAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var incomeText: TextView
    private lateinit var expenseText: TextView
    private lateinit var periodGroup: ChipGroup
    private lateinit var customRangeRow: View
    private lateinit var customDateInput: EditText

    private var allTransactions = DemoBankRepository.currentState().transactions

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_statement, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recycler = view.findViewById(R.id.recycler_results)
        emptyText = view.findViewById(R.id.text_empty_results)
        incomeText = view.findViewById(R.id.text_total_income)
        expenseText = view.findViewById(R.id.text_total_expense)
        periodGroup = view.findViewById(R.id.chip_group_period)
        customRangeRow = view.findViewById(R.id.custom_range_row)
        customDateInput = view.findViewById(R.id.edit_date_start)

        adapter = DemoTransactionAdapter()

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        periodGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            customRangeRow.visibility =
                if (checkedIds.contains(R.id.chip_custom)) View.VISIBLE
                else View.GONE

            if (!checkedIds.contains(R.id.chip_custom)) {
                applyCurrentFilter()
            }
        }

        view.findViewById<View>(R.id.btn_search).setOnClickListener {
            applyCurrentFilter()
        }

        if (!DemoMode.enabled) {
            emptyText.visibility = View.VISIBLE
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    allTransactions = state.transactions
                    applyCurrentFilter()
                }
            }
        }
    }

    private fun applyCurrentFilter() {
        val checkedId = periodGroup.checkedChipId
        val now = LocalDate.now()

        val filtered = when (checkedId) {
            R.id.chip_day -> allTransactions.filter {
                it.dateTime.toLocalDate() == now
            }

            R.id.chip_week -> allTransactions.filter {
                !it.dateTime.toLocalDate().isBefore(now.minusDays(7))
            }

            R.id.chip_month -> allTransactions.filter {
                !it.dateTime.toLocalDate().isBefore(now.minusMonths(1))
            }

            R.id.chip_year -> allTransactions.filter {
                !it.dateTime.toLocalDate().isBefore(now.minusYears(1))
            }

            R.id.chip_custom -> {
                val date = try {
                    LocalDate.parse(
                        customDateInput.text.toString(),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    )
                } catch (e: DateTimeParseException) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.statement_error_date_required),
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                if (date.isAfter(now)) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.statement_error_date_future),
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                allTransactions.filter {
                    !it.dateTime.toLocalDate().isBefore(date)
                }
            }

            else -> allTransactions
        }

        adapter.submitList(filtered)
        emptyText.visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE

        updateTotals(filtered)
    }

    private fun updateTotals(
        transactions: List<com.example.bankchellengemobileapp.data.demo.DemoTransaction>
    ) {
        val income = transactions
            .filter { it.incoming }
            .fold(BigDecimal.ZERO) { total, transaction ->
                total.add(transaction.amount)
            }

        val expenses = transactions
            .filterNot { it.incoming }
            .fold(BigDecimal.ZERO) { total, transaction ->
                total.add(transaction.amount)
            }

        val formatter = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("pt-BR")
        )

        incomeText.text = formatter.format(income)
        expenseText.text = formatter.format(expenses)
    }
}
