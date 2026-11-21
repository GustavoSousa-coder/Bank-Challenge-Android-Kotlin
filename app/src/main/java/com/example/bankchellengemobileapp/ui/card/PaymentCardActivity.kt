
package com.example.bankchellengemobileapp.ui.card

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.card.dto.CardResponseDTO
import com.example.bankchellengemobileapp.data.card.dto.CardTransactionRequestDTO
import com.example.bankchellengemobileapp.data.enums.CardStatus
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import com.example.bankchellengemobileapp.data.transactions.dto.TransactionRequestDTO
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.math.BigDecimal

class PaymentCardActivity : AppCompatActivity() {

    private lateinit var cardSpinner: Spinner
    private lateinit var amountInput: TextInputEditText
    private lateinit var keyInput: TextInputEditText
    private lateinit var cvvInput: TextInputEditText
    private lateinit var errorText: TextView
    private lateinit var emptyText: TextView
    private lateinit var progress: ProgressBar
    private lateinit var submitButton: MaterialButton

    private var availableCards: List<CardResponseDTO> = emptyList()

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

        submitButton.setOnClickListener {
            performPayment()
        }

        loadCards()
    }

    private fun loadCards() {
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
                        val labels = availableCards.map { card ->
                            "${card.holderName} •••• ${card.cardNumber.takeLast(4)}"
                        }

                        val adapter = ArrayAdapter(
                            this@PaymentCardActivity,
                            android.R.layout.simple_spinner_item,
                            labels
                        )

                        adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                        )

                        cardSpinner.adapter = adapter
                        submitButton.isEnabled = true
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
        val accountId = TokenManager.getAccountId(this)

        if (accountId == null) {
            showError(getString(R.string.payment_error_account))
            return
        }

        val selectedIndex = cardSpinner.selectedItemPosition

        if (selectedIndex !in availableCards.indices) {
            showError(getString(R.string.payment_card_empty))
            return
        }

        val amountText = amountInput.text.toString().trim().replace(",", ".")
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

        val selectedCard = availableCards[selectedIndex]

        val cardDTO = CardTransactionRequestDTO(
            cardNumber = selectedCard.cardNumber,
            cvv = cvv
        )

        val request = TransactionRequestDTO(
            amount = amount,
            key = key,
            method = TransactionMethod.CARD,
            cardDto = cardDTO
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

    private fun showError(message: String) {
        errorText.text = message
        errorText.visibility = View.VISIBLE
    }

    private fun setLoading(loading: Boolean) {
        progress.visibility = if (loading) View.VISIBLE else View.GONE
        submitButton.isEnabled = !loading && availableCards.isNotEmpty()
    }
}
