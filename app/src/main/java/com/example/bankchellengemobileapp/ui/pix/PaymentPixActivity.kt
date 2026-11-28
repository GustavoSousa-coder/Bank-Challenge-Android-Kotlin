
package com.example.bankchellengemobileapp.ui.pix

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.demo.DemoOperationResult
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import com.example.bankchellengemobileapp.data.transactions.dto.TransactionRequestDTO
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class PaymentPixActivity : AppCompatActivity() {

    private val demoViewModel: DemoBankViewModel by viewModels()

    private lateinit var amountInput: TextInputEditText
    private lateinit var keyInput: TextInputEditText
    private lateinit var errorText: TextView
    private lateinit var progress: ProgressBar
    private lateinit var submitButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_pix)

        amountInput = findViewById(R.id.edit_payment_pix_amount)
        keyInput = findViewById(R.id.edit_payment_pix_key)
        errorText = findViewById(R.id.text_pix_payment_error)
        progress = findViewById(R.id.progress_pix_payment)
        submitButton = findViewById(R.id.btn_submit_pix_payment)

        submitButton.setOnClickListener {
            performPayment()
        }
    }

    private fun performPayment() {
        val amountText = amountInput.text
            .toString()
            .trim()
            .replace(",", ".")

        val amount = amountText.toBigDecimalOrNull()
        val key = keyInput.text.toString().trim()

        if (amount == null || amount <= BigDecimal.ZERO) {
            showError(getString(R.string.payment_error_amount))
            return
        }

        if (key.isBlank()) {
            showError(getString(R.string.payment_error_key))
            return
        }

        errorText.visibility = View.GONE

        if (DemoMode.enabled) {
            val result = demoViewModel.makePayment(
                amount = amount,
                recipientKey = key,
                method = TransactionMethod.PIX
            )

            when (result) {
                DemoOperationResult.SUCCESS -> {
                    val formatted = NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("pt-BR")
                    ).format(amount)

                    Toast.makeText(
                        this,
                        amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString(),
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }

                DemoOperationResult.INSUFFICIENT_BALANCE ->
                    showError("Saldo insuficiente para realizar o pagamento.")

                DemoOperationResult.INVALID_AMOUNT ->
                    showError(getString(R.string.payment_error_amount))

                else ->
                    showError(getString(R.string.payment_error_generic))
            }

            return
        }

        val accountId = TokenManager.getAccountId(this)

        if (accountId == null) {
            showError(getString(R.string.payment_error_account))
            return
        }

        val request = TransactionRequestDTO(
            amount = amount,
            key = key,
            method = TransactionMethod.PIX,
            cardDto = null
        )

        lifecycleScope.launch {
            setLoading(true)

            try {
                val response = RetrofitClient
                    .getTransactionApi(this@PaymentPixActivity)
                    .transfer(accountId, request)

                if (response.isSuccessful && response.body() != null) {
                    Toast.makeText(
                        this@PaymentPixActivity,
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
        submitButton.isEnabled = !loading
        submitButton.text = if (loading) {
            getString(R.string.carregando)
        } else {
            getString(R.string.payment_confirm)
        }
    }
}
