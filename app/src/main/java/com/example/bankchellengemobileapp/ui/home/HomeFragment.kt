
package com.example.bankchellengemobileapp.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.preferences.AppPreferences
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.card.PaymentCardActivity
import com.example.bankchellengemobileapp.ui.common.DemoTransactionAdapter
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import com.example.bankchellengemobileapp.ui.main.MainActivity
import com.example.bankchellengemobileapp.ui.notifications.NotificationsActivity
import com.example.bankchellengemobileapp.ui.pix.PaymentPixActivity
import com.example.bankchellengemobileapp.ui.transactions.TransactionsActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var transactionAdapter: DemoTransactionAdapter

    private var balanceVisible = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        balanceVisible = AppPreferences.showBalanceOnStartup(requireContext())

        val textGreeting = view.findViewById<TextView>(R.id.text_greeting)
        val textName = view.findViewById<TextView>(R.id.text_user_name)
        val textBalance = view.findViewById<TextView>(R.id.balance_value)
        val textAccount = view.findViewById<TextView>(R.id.text_account_value)

        val textNoTransactions = view.findViewById<TextView>(
            R.id.text_no_transactions
        )

        val transactionsList = view.findViewById<RecyclerView>(
            R.id.transactions_list
        )

        transactionAdapter = DemoTransactionAdapter()
        transactionsList.adapter = transactionAdapter

        textGreeting.text = getString(
            R.string.home_greeting_format,
            getString(currentPeriod())
        )

        view.findViewById<View>(R.id.btn_transfer).setOnClickListener {
            startActivity(
                Intent(requireContext(), TransactionsActivity::class.java)
            )
        }

        view.findViewById<View>(R.id.btn_pix).setOnClickListener {
            startActivity(
                Intent(requireContext(), PaymentPixActivity::class.java)
            )
        }

        view.findViewById<View>(R.id.btn_virtual_card).setOnClickListener {
            startActivity(
                Intent(requireContext(), PaymentCardActivity::class.java)
            )
        }

        view.findViewById<View>(R.id.btn_menu).setOnClickListener {
            (activity as? MainActivity)?.openMenu()
        }

        view.findViewById<View>(R.id.btn_notifications).setOnClickListener {
            startActivity(
                Intent(requireContext(), NotificationsActivity::class.java)
            )
        }

        val toggleBalance = view.findViewById<MaterialButton>(
            R.id.btn_toggle_balance
        )

        toggleBalance.setIconResource(
            if (balanceVisible) R.drawable.ic_eye
            else R.drawable.ic_eye_off
        )

        toggleBalance.setOnClickListener {
            balanceVisible = !balanceVisible

            AppPreferences.setShowBalanceOnStartup(
                requireContext(),
                balanceVisible
            )

            val currentBalance =
                viewModel.uiState.value.account?.balance ?: 0.0

            textBalance.text = if (balanceVisible) {
                NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR")
                ).format(currentBalance)
            } else {
                "••••••"
            }

            toggleBalance.setIconResource(
                if (balanceVisible) R.drawable.ic_eye
                else R.drawable.ic_eye_off
            )
        }

        if (DemoMode.enabled) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(
                    Lifecycle.State.STARTED
                ) {
                    DemoBankRepository.state.collect { state ->
                        transactionAdapter.submitList(
                            state.transactions
                        )

                        textNoTransactions.visibility =
                            if (state.transactions.isEmpty()) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.uiState.collect { state ->
                    if (state.sessionExpired) {
                        goToLogin()
                        return@collect
                    }

                    state.client?.let {
                        textName.text = it.firstName
                    }

                    state.account?.let { account ->
                        val money = NumberFormat.getCurrencyInstance(
                            Locale.forLanguageTag("pt-BR")
                        )

                        textBalance.text = if (balanceVisible) {
                            money.format(account.balance)
                        } else {
                            "••••••"
                        }

                        val hasAccountData =
                            account.agency.isNotBlank() &&
                                    account.accountNumber.isNotBlank()

                        (textAccount.parent as View).visibility =
                            if (hasAccountData) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                        if (hasAccountData) {
                            textAccount.text = getString(
                                R.string.home_account_format,
                                account.agency,
                                account.accountNumber
                            )
                        }
                    }

                    state.errorMessage?.let { message ->
                        Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT
                        ).show()

                        viewModel.errorShown()
                    }
                }
            }
        }
    }

    private fun currentPeriod(): Int {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return when {
            hour < 12 -> R.string.period_morning
            hour < 18 -> R.string.period_afternoon
            else -> R.string.period_night
        }
    }

    private fun goToLogin() {
        TokenManager.clearToken(requireContext())

        startActivity(
            Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )

        requireActivity().finish()
    }
}
