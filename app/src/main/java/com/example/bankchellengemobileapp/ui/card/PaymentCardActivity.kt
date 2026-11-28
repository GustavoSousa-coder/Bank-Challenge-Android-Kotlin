
package com.example.bankchellengemobileapp.ui.card

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.card.dto.CardResponseDTO
import com.example.bankchellengemobileapp.data.card.dto.CardTransactionRequestDTO
import com.example.bankchellengemobileapp.data.demo.DemoCard
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.demo.DemoOperationResult
import com.example.bankchellengemobileapp.data.enums.CardStatus
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import com.example.bankchellengemobileapp.data.transactions.dto.TransactionRequestDTO
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class PaymentCardActivity : AppCompatActivity() {

    private val demoViewModel: DemoBankViewModel by viewModels()

    private lateinit var cardSpinner: Spinner
    private lateinit var amountInput: TextInputEditText
    private lateinit var keyInput: TextInputEditText
    private lateinit var cvvInput: TextInputEditText
    private lateinit var errorText: TextView
    private lateinit var emptyText: TextView
    private lateinit var progress: ProgressBar
    private lateinit var submitButton: MaterialButton

    private var availableCards: List<CardResponseDTO> = emptyList()
    private var demoCards: List<DemoCard> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_card)

        cardSpinner = findViewById(R.id.spinner_payment_card)
        amountInput = findViewById(R.id.edit_payment_card_amount)
        keyInput = findViewById(R.id.edit_payment_card_key)
        cvvInput = findViewById(R.id.edit_payment_card_cvv)
        errorText = findViewById(R.id.text_card_payment_error)
        emptyText = findViewById(R.id.text_payment_card_empty)
        progress = findViewById(R.id.progress_card_payment)
        submitButton = findViewById(R.id.btn_submit_card_payment)

        submitButton.isEnabled = false
        submitButton.setOnClickListener { performPayment() }

        loadCards()
    }

    private fun loadCards() {
        if (DemoMode.enabled) {
            observeDemoCards()
        } else {
            loadRemoteCards()
        }
    }

    private fun observeDemoCards() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                demoViewModel.uiState.collect { state ->
                    demoCards = state.cards.filter {
                        it.status == CardStatus.ACTIVE
                    }

                    availableCards = emptyList()

                    if (demoCards.isEmpty()) {
                        cardSpinner.adapter = null
                        cardSpinner.isEnabled = false
                        emptyText.visibility = View.VISIBLE
                        submitButton.isEnabled = false
                    } else {
                        emptyText.visibility = View.GONE
                        cardSpinner.isEnabled = true

                        val labels = demoCards.map { card ->
                            "${card.holderName} •••• ${card.cardNumber.takeLast(4)}"
                        }

                        cardSpinner.adapter = ArrayAdapter(
                            this@PaymentCardActivity,
                            android.R.layout.simple_spinner_item,
                            labels
                        ).also {
                            it.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                            )
                        }

                        submitButton.isEnabled = true
                    }
                }
            }
        }
    }

    private fun loadRemoteCards() {
        val accountId = TokenManager.getAccountId(this)

        if (accountId == null) {
            showError(getString(R.string.payment_error_account))
            return
        }

        lifecycleScope.launch {
            setLoading(true)

            try {
                val response = RetrofitClient
                    .getCardApi(this@PaymentCardActivity)
                    .findAll(accountId)

                if (response.isSuccessful) {
                    availableCards = response.body()
                        .orEmpty()
                        .filter { it.status == CardStatus.ACTIVE }

                    if (availableCards.isEmpty()) {
                        emptyText.visibility = View.VISIBLE
                        cardSpinner.isEnabled = false
                    } else {
                        emptyText.visibility = View.GONE
                        cardSpinner.isEnabled = true

                        val labels = availableCards.map { card ->
                            "${card.holderName} •••• ${card.cardNumber.takeLast(4)}"
                        }

                        cardSpinner.adapter = ArrayAdapter(
                            this@PaymentCardActivity,
                            android.R.layout.simple_spinner_item,
                            labels
                        ).also {
                            it.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                            )
                        }
                    }
                } else {
                    showError(getString(R.string.payment_card_load_error))
                }
            } catch (e: Exception) {
                showError(getString(R.string.payment_card_load_error))
            } finally {
                setLoading(false)
                submitButton.isEnabled = availableCards.isNotEmpty()
            }
        }
    }

    private fun performPayment() {
        val amountText = amountInput.text
            .toString()
            .trim()
            .replace(",", ".")

        val amount = amountText.toBigDecimalOrNull()
        val key = keyInput.text.toString().trim()
        val cvv = cvvInput.text.toString().trim()

        if (amount == null || amount <= BigDecimal.ZERO) {
            showError(getString(R.string.payment_error_amount))
            return
        }

        if (key.isBlank()) {
            showError(getString(R.string.payment_error_key))
            return
        }

        if (!cvv.matches(Regex("\\d{3,4}"))) {
            showError(getString(R.string.payment_error_cvv))
            return
        }

        val selectedIndex = cardSpinner.selectedItemPosition

        if (DemoMode.enabled) {
            val selectedCard = demoCards.getOrNull(selectedIndex)

            if (selectedCard == null) {
                showError(getString(R.string.payment_card_empty))
                return
            }

            val result = demoViewModel.makePayment(
                amount = amount,
                recipientKey = key,
                method = TransactionMethod.CARD,
                cardId = selectedCard.id
            )

            handleDemoPaymentResult(result, amount)
            return
        }

        val accountId = TokenManager.getAccountId(this)

        if (accountId == null) {
            showError(getString(R.string.payment_error_account))
            return
        }

        val selectedCard = availableCards.getOrNull(selectedIndex)

        if (selectedCard == null) {
            showError(getString(R.string.payment_card_empty))
            return
        }

        val request = TransactionRequestDTO(
            amount = amount,
            key = key,
            method = TransactionMethod.CARD,
            cardDto = CardTransactionRequestDTO(
                cardNumber = selectedCard.cardNumber,
                cvv = cvv
            )
        )

        lifecycleScope.launch {
            setLoading(true)

            try {
                val response = RetrofitClient
                    .getTransactionApi(this@PaymentCardActivity)
                    .transfer(accountId, request)

                if (response.isSuccessful && response.body() != null) {
                    Toast.makeText(
                        this@PaymentCardActivity,
                        getString(
                            R.string.payment_success_format,
                            response.body()!!.amount.toPlainString()
                        ),
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } else {
                    showError(
                        getString(
                            R.string.payment_error_http,
                            response.code()
                        )
                    )
                }
            } catch (e: Exception) {
                showError(getString(R.string.payment_error_generic))
            } finally {
                setLoading(false)
            }
        }
    }

    private fun handleDemoPaymentResult(
        result: DemoOperationResult,
        amount: BigDecimal
    ) {
        when (result) {
            DemoOperationResult.SUCCESS -> {
                val formatted = NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR")
                ).format(amount)

                Toast.makeText(
                    this,
                    "Pagamento de $formatted realizado com sucesso.",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }

            DemoOperationResult.INSUFFICIENT_BALANCE ->
                showError("Saldo insuficiente para realizar o pagamento.")

            DemoOperationResult.CARD_UNAVAILABLE ->
                showError(getString(R.string.payment_card_empty))

            DemoOperationResult.INVALID_AMOUNT ->
                showError(getString(R.string.payment_error_amount))

            else ->
                showError(getString(R.string.payment_error_generic))
        }
    }

    private fun showError(message: String) {
        errorText.text = message
        errorText.visibility = View.VISIBLE
    }

    private fun setLoading(loading: Boolean) {
        progress.visibility = if (loading) View.VISIBLE else View.GONE

        submitButton.isEnabled = !loading &&
                if (DemoMode.enabled) demoCards.isNotEmpty()
                else availableCards.isNotEmpty()
    }
}
