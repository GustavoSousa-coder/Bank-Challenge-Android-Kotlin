
package com.example.bankchellengemobileapp.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.network.OnboardingManager
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import com.example.bankchellengemobileapp.ui.register.AccountSetupActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        lifecycleScope.launch {
            delay(900L.milliseconds)

            val destination = when {
                TokenManager.getToken(this@SplashActivity) != null &&
                        OnboardingManager.getPendingClientUuid(this@SplashActivity) != null -> {
                    AccountSetupActivity::class.java
                }

                else -> {
                    LoginActivity::class.java
                }
            }

            if (!isFinishing && !isDestroyed) {
                startActivity(
                    Intent(this@SplashActivity, destination)
                )
                finish()
            }
        }
    }
}
