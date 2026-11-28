
package com.example.bankchellengemobileapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.client.dto.AuthenticationRequestDTO
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.enums.AccountStatus
import com.example.bankchellengemobileapp.network.OnboardingManager
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.main.MainActivity
import com.example.bankchellengemobileapp.ui.register.AccountSetupActivity
import com.example.bankchellengemobileapp.ui.register.RegisterActivity
import kotlinx.coroutines.launch
import java.util.UUID

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val login: EditText = findViewById(R.id.editEmail)
        val password: EditText = findViewById(R.id.editSenha)
        val buttonEnter: Button = findViewById(R.id.btnEntrar)
        val txtCadastro: TextView = findViewById(R.id.txtCadastro)

        buttonEnter.setOnClickListener {
            if (DemoMode.enabled) {
                openMain()
                return@setOnClickListener
            }

            val dataEntered = listOf(login, password)
                .all { it.text.toString().isNotBlank() }

            if (!dataEntered) {
                Toast.makeText(
                    this,
                    "Preencha login e senha",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val authRequest = AuthenticationRequestDTO(
                login = login.text.toString().trim(),
                password = password.text.toString()
            )

            lifecycleScope.launch {
                buttonEnter.isEnabled = false

                try {
                    val response = RetrofitClient
                        .getClientLoginApi(this@LoginActivity)
                        .login(authRequest)

                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Login ou senha inválidos",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    val authResponse = response.body()

                    if (authResponse == null) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Resposta inválida do servidor",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    TokenManager.saveSession(
                        this@LoginActivity,
                        authResponse.token,
                        authResponse.uuid
                    )

                    val destination = destinationAfterLogin(authResponse.uuid)

                    if (destination == null) {
                        TokenManager.clearToken(this@LoginActivity)
                        Toast.makeText(
                            this@LoginActivity,
                            "Não foi possível carregar sua conta. Tente novamente.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    startActivity(Intent(this@LoginActivity, destination))
                    finish()
                } catch (e: Exception) {
                    TokenManager.clearToken(this@LoginActivity)
                    Toast.makeText(
                        this@LoginActivity,
                        "Erro de conexão: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    buttonEnter.isEnabled = true
                }
            }
        }

        txtCadastro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private suspend fun destinationAfterLogin(
        clientUuid: UUID
    ): Class<*>? {
        val response = RetrofitClient
            .getAccountApi(this)
            .getAllByClientId(clientUuid)

        if (!response.isSuccessful) return null

        val account = response.body()
            ?.firstOrNull { it.status == AccountStatus.ACTIVE }

        if (account == null) {
            return AccountSetupActivity::class.java
        }

        TokenManager.saveAccountId(this, account.uuid)
        OnboardingManager.clearPendingClientUuid(this)

        return MainActivity::class.java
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
