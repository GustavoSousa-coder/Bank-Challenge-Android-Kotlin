
package com.example.bankchellengemobileapp.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class ProfileFragment : Fragment() {

    private val viewModel: DemoBankViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameText = view.findViewById<TextView>(R.id.text_name)
        val emailText = view.findViewById<TextView>(R.id.text_email)
        val cardsCountText = view.findViewById<TextView>(R.id.text_cards_count)
        val memberSinceText = view.findViewById<TextView>(R.id.text_member_since)

        view.findViewById<View>(R.id.btn_logout).setOnClickListener {
            TokenManager.clearToken(requireContext())

            startActivity(
                Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )

            requireActivity().finish()
        }

        val optionIds = listOf(
            R.id.option_personal_data,
            R.id.option_security,
            R.id.option_notifications,
            R.id.option_help
        )

        optionIds.forEach { id ->
            view.findViewById<View>(id).setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Opção ainda não implementada",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        if (!DemoMode.enabled) return

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    nameText.text = state.client.fullName
                    emailText.text = state.client.email
                    cardsCountText.text = state.cards.size.toString()

                    memberSinceText.text = state.client.memberSince.format(
                        DateTimeFormatter.ofPattern("yyyy")
                    )
                }
            }
        }
    }
}
