package com.example.bankchellengemobileapp.data.preferences

import android.content.Context
import androidx.core.content.edit

object AppPreferences {

    private const val PREFS_NAME = "app_preferences"

    private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
    private const val KEY_TRANSACTION_ALERTS = "transaction_alerts"
    private const val KEY_SECURITY_ALERTS = "security_alerts"
    private const val KEY_SHOW_BALANCE = "show_balance"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun notificationsEnabled(context: Context): Boolean {
        return preferences(context)
            .getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit {
            putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)
        }
    }

    fun transactionAlertsEnabled(context: Context): Boolean {
        return preferences(context)
            .getBoolean(KEY_TRANSACTION_ALERTS, true)
    }

    fun setTransactionAlertsEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit {
            putBoolean(KEY_TRANSACTION_ALERTS, enabled)
        }
    }

    fun securityAlertsEnabled(context: Context): Boolean {
        return preferences(context)
            .getBoolean(KEY_SECURITY_ALERTS, true)
    }

    fun setSecurityAlertsEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit {
            putBoolean(KEY_SECURITY_ALERTS, enabled)
        }
    }

    fun showBalanceOnStartup(context: Context): Boolean {
        return preferences(context)
            .getBoolean(KEY_SHOW_BALANCE, true)
    }

    fun setShowBalanceOnStartup(context: Context, enabled: Boolean) {
        preferences(context).edit {
            putBoolean(KEY_SHOW_BALANCE, enabled)
        }
    }
}