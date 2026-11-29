package com.example.bankchellengemobileapp.ui.settings

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.preferences.AppPreferences
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<TextView>(R.id.btn_settings_back).setOnClickListener {
            finish()
        }

        val notificationsSwitch =
            findViewById<SwitchMaterial>(R.id.switch_notifications)

        val transactionsSwitch =
            findViewById<SwitchMaterial>(R.id.switch_transaction_alerts)

        val securitySwitch =
            findViewById<SwitchMaterial>(R.id.switch_security_alerts)

        val balanceSwitch =
            findViewById<SwitchMaterial>(R.id.switch_show_balance)

        notificationsSwitch.isChecked =
            AppPreferences.notificationsEnabled(this)

        transactionsSwitch.isChecked =
            AppPreferences.transactionAlertsEnabled(this)

        securitySwitch.isChecked =
            AppPreferences.securityAlertsEnabled(this)

        balanceSwitch.isChecked =
            AppPreferences.showBalanceOnStartup(this)

        updateNotificationOptions(
            notificationsSwitch.isChecked,
            transactionsSwitch,
            securitySwitch
        )

        notificationsSwitch.setOnCheckedChangeListener { _, enabled ->
            AppPreferences.setNotificationsEnabled(this, enabled)

            updateNotificationOptions(
                enabled,
                transactionsSwitch,
                securitySwitch
            )
        }

        transactionsSwitch.setOnCheckedChangeListener { _, enabled ->
            AppPreferences.setTransactionAlertsEnabled(this, enabled)
        }

        securitySwitch.setOnCheckedChangeListener { _, enabled ->
            AppPreferences.setSecurityAlertsEnabled(this, enabled)
        }

        balanceSwitch.setOnCheckedChangeListener { _, enabled ->
            AppPreferences.setShowBalanceOnStartup(this, enabled)
        }
    }

    private fun updateNotificationOptions(
        enabled: Boolean,
        transactionsSwitch: SwitchMaterial,
        securitySwitch: SwitchMaterial
    ) {
        transactionsSwitch.isEnabled = enabled
        securitySwitch.isEnabled = enabled

        transactionsSwitch.alpha = if (enabled) 1f else 0.45f
        securitySwitch.alpha = if (enabled) 1f else 0.45f
    }
}