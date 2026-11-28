
package com.example.bankchellengemobileapp.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.demo.DemoOperationResult
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class CardFragment : Fragment() {

    private val viewModel: DemoBankViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_card, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val generateButton = view.findViewById<View>(R.id.btn_generate_card)
        val emptyText = view.findViewById<TextView>(R.id.text_cards_empty)
        val containerCards = view.findViewById<LinearLayout>(R.id.container_cards)
        val progress = view.findViewById<ProgressBar>(R.id.progress_cards)

        if (!DemoMode.enabled) {
            progress.visibility = View.GONE
            emptyText.visibility = View.VISIBLE
            generateButton.isEnabled = false
            return
        }

        generateButton.setOnClickListener {
            when (viewModel.createCard()) {
                DemoOperationResult.SUCCESS -> Toast.makeText(
                    requireContext(),
                    "Cartão criado com sucesso",
                    Toast.LENGTH_SHORT
                ).show()

                DemoOperationResult.ALREADY_EXISTS -> Toast.makeText(
                    requireContext(),
                    "Já existe um cartão cadastrado",
                    Toast.LENGTH_SHORT
                ).show()

                else -> Unit
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    progress.visibility = View.GONE
                    containerCards.removeAllViews()

                    emptyText.visibility =
                        if (state.cards.isEmpty()) View.VISIBLE else View.GONE

                    generateButton.isEnabled = state.cards.isEmpty()

                    state.cards.forEach { card ->
                        val item = layoutInflater.inflate(
                            R.layout.item_virtual_card,
                            containerCards,
                            false
                        )

                        item.findViewById<TextView>(
                            R.id.text_card_item_status
                        ).text = when (card.status.name) {
                            "ACTIVE" -> getString(R.string.card_status_active)
                            "BLOCKED" -> getString(R.string.card_status_blocked)
                            else -> card.status.name
                        }

                        item.findViewById<TextView>(
                            R.id.text_card_item_number
                        ).text = getString(
                            R.string.card_number_masked,
                            card.cardNumber.takeLast(4)
                        )

                        item.findViewById<TextView>(
                            R.id.text_card_item_holder
                        ).text = card.holderName

                        item.findViewById<TextView>(
                            R.id.text_card_item_expiration
                        ).text = "VALIDADE: ${
                            card.expirationDate.format(
                                DateTimeFormatter.ofPattern("MM/yy")
                            )
                        }"

                        item.findViewById<TextView>(
                            R.id.text_card_item_created
                        ).text = "CRIADO EM: ${
                            card.createdAt.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                            )
                        }"

                        item.findViewById<View>(
                            R.id.btn_delete_card
                        ).setOnClickListener {
                            AlertDialog.Builder(requireContext())
                                .setTitle(R.string.card_delete_title)
                                .setMessage(R.string.card_delete_desc)
                                .setNegativeButton(
                                    R.string.card_delete_cancel,
                                    null
                                )
                                .setPositiveButton(
                                    R.string.card_delete_confirm
                                ) { _, _ ->
                                    viewModel.removeCard(card.id)
                                }
                                .show()
                        }

                        containerCards.addView(item)
                    }
                }
            }
        }
    }
}
