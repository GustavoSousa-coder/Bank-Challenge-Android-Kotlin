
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
import com.example.bankchellengemobileapp.ui.statistics.StatisticsActivity

class TransactionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transactions)

        findViewById<View>(R.id.card_payment_pix).setOnClickListener {
            startActivity(
                Intent(this, PaymentPixActivity::class.java)
            )
        }

        findViewById<View>(R.id.card_payment_virtual).setOnClickListener {
            startActivity(
                Intent(this, PaymentCardActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btn_manage_pix_keys).setOnClickListener {
            startActivity(
                Intent(this, PixKeyManagementActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btn_manage_virtual_cards).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra(
                    MainActivity.EXTRA_SELECT_TAB,
                    MainActivity.VALUE_CARDS
                )

                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            startActivity(intent)
            finish()
        }

        findViewById<View>(R.id.card_transactions_overview).setOnClickListener {
            startActivity(
                Intent(this, StatisticsActivity::class.java)
            )
        }
    }
}
