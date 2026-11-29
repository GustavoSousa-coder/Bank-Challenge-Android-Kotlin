package com.example.bankchellengemobileapp.ui.notifications

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.preferences.AppPreferences
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

class NotificationsActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var emptyMessage: TextView
    private lateinit var summary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        container = findViewById(R.id.notifications_container)
        emptyMessage = findViewById(R.id.text_notifications_empty)
        summary = findViewById(R.id.text_notifications_summary)

        findViewById<TextView>(R.id.btn_notifications_back).setOnClickListener {
            finish()
        }

        if (!AppPreferences.notificationsEnabled(this) ||
            !AppPreferences.transactionAlertsEnabled(this)
        ) {
            showEmptyState(getString(R.string.notifications_disabled))
            return
        }

        if (!DemoMode.enabled) {
            showEmptyState(getString(R.string.notifications_unavailable))
            return
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                DemoBankRepository.state.collect { state ->
                    renderNotifications(state.transactions)
                }
            }
        }
    }

    private fun renderNotifications(
        transactions: List<com.example.bankchellengemobileapp.data.demo.DemoTransaction>
    ) {
        container.removeAllViews()

        if (transactions.isEmpty()) {
            showEmptyState(getString(R.string.notifications_empty))
            return
        }

        emptyMessage.visibility = View.GONE
        summary.visibility = View.VISIBLE

        summary.text = getString(
            R.string.notifications_count,
            transactions.size
        )

        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
        val money = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("pt-BR")
        )

        transactions.forEach { transaction ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    resources.getDimensionPixelSize(R.dimen.space_md),
                    resources.getDimensionPixelSize(R.dimen.space_md),
                    resources.getDimensionPixelSize(R.dimen.space_md),
                    resources.getDimensionPixelSize(R.dimen.space_md)
                )
                setBackgroundResource(R.drawable.bg_notification_item)
            }

            val title = TextView(this).apply {
                text = if (transaction.incoming) {
                    getString(R.string.notification_received)
                } else {
                    getString(R.string.notification_payment)
                }
                setTextColor(getColor(R.color.text_primary))
                textSize = 16f
            }

            val description = TextView(this).apply {
                text = transaction.description
                setTextColor(getColor(R.color.text_secondary))
                textSize = 14f
            }

            val amount = TextView(this).apply {
                val prefix = if (transaction.incoming) "+ " else "- "
                text = prefix + money.format(transaction.amount)
                setTextColor(
                    getColor(
                        if (transaction.incoming) {
                            R.color.state_positive
                        } else {
                            R.color.state_negative
                        }
                    )
                )
                textSize = 17f
            }

            val date = TextView(this).apply {
                text = transaction.dateTime.format(formatter)
                setTextColor(getColor(R.color.text_tertiary))
                textSize = 12f
            }

            item.addView(title)
            item.addView(description)
            item.addView(amount)
            item.addView(date)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = resources.getDimensionPixelSize(R.dimen.space_md)
            }

            container.addView(item, params)
        }
    }

    private fun showEmptyState(message: String) {
        container.removeAllViews()
        summary.visibility = View.GONE
        emptyMessage.visibility = View.VISIBLE
        emptyMessage.text = message
    }
}
