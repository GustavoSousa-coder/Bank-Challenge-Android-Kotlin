package com.example.bankchellengemobileapp.ui.transactions

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.ui.card.PaymentCardActivity
import com.example.bankchellengemobileapp.ui.main.MainActivity
import com.example.bankchellengemobileapp.ui.pix.PaymentPixActivity
import com.example.bankchellengemobileapp.ui.pix.PixKeyManagementActivity

class TransactionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transactions)

        val payWithPix: View = findViewById(R.id.card_payment_pix)
        payWithPix.setOnClickListener {
            startActivity(Intent(this, PaymentPixActivity::class.java))
        }

        val payWithCard: View = findViewById(R.id.card_payment_virtual)
        payWithCard.setOnClickListener {
            startActivity(Intent(this, PaymentCardActivity::class.java))
        }

        val registerPixKey: Button = findViewById(R.id.btn_manage_pix_keys)
        registerPixKey.setOnClickListener {
            startActivity(Intent(this, PixKeyManagementActivity::class.java))
        }

        val registerCard: Button = findViewById(R.id.btn_manage_virtual_cards)
        registerCard.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("SELECT_TAB", "cards")
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }

}