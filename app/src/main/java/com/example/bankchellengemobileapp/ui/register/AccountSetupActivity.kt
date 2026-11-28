
package com.example.bankchellengemobileapp.ui.register

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.network.OnboardingManager
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import com.example.bankchellengemobileapp.ui.main.MainActivity
import kotlinx.coroutines.launch

class AccountSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (DemoMode.enabled) {
            openMain()
            return
        }

        setContentView(R.layout.activity_account_setup)

        val btnConfirm: Button = findViewById(R.id.btnConfirmar)

        val clientUuid = TokenManager.getClientUuid(this)
            ?: OnboardingManager.getPendingClientUuid(this)

        if (clientUuid == null) {
            Toast.makeText(
                this,
                "Nenhum cadastro pendente encontrado",
                Toast.LENGTH_SHORT
            ).show()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        btnConfirm.setOnClickListener {
            lifecycleScope.launch {
                btnConfirm.isEnabled = false

                try {
                    val response = RetrofitClient
                        .getAccountApi(this@AccountSetupActivity)
                        .save(clientUuid)

                    val account = response.body()

                    if (response.isSuccessful && account != null) {
                        TokenManager.saveAccountId(
                            this@AccountSetupActivity,
                            account.uuid
                        )
                        OnboardingManager.clearPendingClientUuid(
                            this@AccountSetupActivity
                        )

                        Toast.makeText(
                            this@AccountSetupActivity,
                            "Conta criada com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        openMain()
                    } else {
                        Toast.makeText(
                            this@AccountSetupActivity,
                            "Erro ao criar conta",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@AccountSetupActivity,
                        "Erro de conexão: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    btnConfirm.isEnabled = true
                }
            }
        }
    }

    private fun openMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
