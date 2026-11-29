
package com.example.bankchellengemobileapp.ui.pix

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.enums.KeyType
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.activity.viewModels
import kotlinx.coroutines.launch

class PixKeyManagementActivity : AppCompatActivity() {

    private val viewModel: DemoBankViewModel by viewModels()

    private lateinit var keyTypeInput: AutoCompleteTextView
    private lateinit var keyValueInput: TextInputEditText
    private lateinit var emptyText: TextView
    private lateinit var containerKeys: LinearLayout

    private val keyTypes = KeyType.entries

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_pix_keys)

        keyTypeInput = findViewById(R.id.input_pix_key_type)
        keyValueInput = findViewById(R.id.input_pix_key_value)
        emptyText = findViewById(R.id.text_pix_empty)
        containerKeys = findViewById(R.id.container_pix_keys)

        val registerButton: MaterialButton =
            findViewById(R.id.btn_register_pix_key)

        keyTypeInput.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                keyTypes.map { it.name }
            )
        )

        registerButton.setOnClickListener {
            registerKey()
        }

        if (!DemoMode.enabled) {
            Toast.makeText(
                this,
                "Gerenciamento conectado ainda não foi implementado nesta tela.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderKeys(state.pixKeys)
                }
            }
        }
    }

    private fun registerKey() {
        if (!DemoMode.enabled) return

        val selectedType = keyTypeInput.text.toString().trim()
        val keyValue = keyValueInput.text.toString().trim()

        val keyType = keyTypes.firstOrNull {
            it.name == selectedType
        }

        if (keyType == null) {
            keyTypeInput.error = "Selecione o tipo da chave"
            return
        }

        if (keyValue.isBlank()) {
            keyValueInput.error = "Informe o valor da chave"
            return
        }

        val result = viewModel.addPixKey(keyType, keyValue)

        when (result) {
            com.example.bankchellengemobileapp.data.demo.DemoOperationResult.SUCCESS -> {
                keyValueInput.text?.clear()
                keyTypeInput.setText("", false)

                Toast.makeText(
                    this,
                    "Chave Pix cadastrada",
                    Toast.LENGTH_SHORT
                ).show()
            }

            com.example.bankchellengemobileapp.data.demo.DemoOperationResult.ALREADY_EXISTS ->
                Toast.makeText(
                    this,
                    "Essa chave já está cadastrada",
                    Toast.LENGTH_SHORT
                ).show()

            else ->
                Toast.makeText(
                    this,
                    "Não foi possível cadastrar a chave",
                    Toast.LENGTH_SHORT
                ).show()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun renderKeys(keys: List<com.example.bankchellengemobileapp.data.demo.DemoPixKey>) {
        containerKeys.removeAllViews()

        emptyText.visibility =
            if (keys.isEmpty()) View.VISIBLE else View.GONE

        keys.forEach { key ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(12, 12, 12, 12)
                setBackgroundResource(R.drawable.bg_pix_key_row)
            }

            val description = TextView(this).apply {
                text = "${key.keyType.name}\n${key.keyValue}"
                textSize = 14f
                setTextColor(
                    getColor(R.color.text_primary)
                )
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val deleteButton = MaterialButton(this).apply {
                text = getString(R.string.pix_delete_button)
                setOnClickListener {
                    viewModel.removePixKey(key.id)
                }
            }

            row.addView(description)
            row.addView(deleteButton)
            containerKeys.addView(row)
        }
    }
}
