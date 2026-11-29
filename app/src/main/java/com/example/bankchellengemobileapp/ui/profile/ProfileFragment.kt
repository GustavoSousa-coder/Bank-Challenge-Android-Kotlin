package com.example.bankchellengemobileapp.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoMode
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.network.RetrofitClient
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.common.DemoBankViewModel
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import com.example.bankchellengemobileapp.ui.notifications.NotificationsActivity
import com.example.bankchellengemobileapp.ui.settings.SettingsActivity
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class ProfileFragment : Fragment() {

    private val viewModel: DemoBankViewModel by viewModels()

    private lateinit var avatar: ImageView

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { saveProfilePhoto(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        avatar = view.findViewById(R.id.img_avatar)

        loadProfilePhoto()

        configureOption(
            view,
            R.id.option_settings,
            R.drawable.ic_lock,
            R.string.profile_settings_option
        )

        configureOption(
            view,
            R.id.option_notifications,
            R.drawable.ic_bell,
            R.string.profile_notifications_option
        )

        view.findViewById<View>(R.id.btn_edit_photo).setOnClickListener {
            photoPicker.launch(arrayOf("image/*"))
        }

        view.findViewById<View>(R.id.option_settings).setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        view.findViewById<View>(R.id.option_notifications).setOnClickListener {
            startActivity(
                Intent(requireContext(), NotificationsActivity::class.java)
            )
        }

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

        if (DemoMode.enabled) {
            observeDemoProfile()
        } else {
            loadRemoteProfile()
        }
    }

    private fun configureOption(
        root: View,
        optionId: Int,
        iconId: Int,
        titleId: Int
    ) {
        val option = root.findViewById<View>(optionId)

        option.findViewById<ImageView>(R.id.option_icon)
            .setImageResource(iconId)

        option.findViewById<TextView>(R.id.option_title)
            .setText(titleId)
    }

    private fun observeDemoProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                DemoBankRepository.state.collect { state ->
                    setText(R.id.text_client_name, state.client.fullName)
                    setText(R.id.text_client_email, state.client.email)
                    setText(R.id.text_client_id_value, state.client.id)

                    setText(
                        R.id.text_client_birth_value,
                        getString(R.string.profile_data_unavailable)
                    )

                    setText(
                        R.id.text_client_status_value,
                        "DEMONSTRAÇÃO"
                    )
                }
            }
        }
    }

    private fun loadRemoteProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val clientUuid = TokenManager.getClientUuid(requireContext())

                if (clientUuid == null) {
                    showProfileError()
                    return@launch
                }

                val response = RetrofitClient
                    .getClientApi(requireContext())
                    .getById(clientUuid)

                val client = response.body()

                if (!response.isSuccessful || client == null) {
                    showProfileError()
                    return@launch
                }

                setText(R.id.text_client_name, client.name)
                setText(R.id.text_client_email, client.email)
                setText(R.id.text_client_id_value, client.uuid.toString())

                setText(
                    R.id.text_client_birth_value,
                    client.dateOfBirth.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    )
                )

                setText(
                    R.id.text_client_status_value,
                    client.clientStatus.name.replace("_", " ")
                )

            } catch (_: Exception) {
                showProfileError()
            }
        }
    }

    private fun setText(viewId: Int, value: String) {
        view?.findViewById<TextView>(viewId)?.text = value
    }

    private fun showProfileError() {
        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            R.string.profile_load_error,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun saveProfilePhoto(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // A imagem ainda pode ser exibida nesta sessão.
        }

        requireContext()
            .getSharedPreferences(PROFILE_PREFS, 0)
            .edit()
            .putString(KEY_PROFILE_PHOTO, uri.toString())
            .apply()

        avatar.setImageURI(uri)
        avatar.imageTintList = null
    }

    private fun loadProfilePhoto() {
        val savedUri = requireContext()
            .getSharedPreferences(PROFILE_PREFS, 0)
            .getString(KEY_PROFILE_PHOTO, null)

        if (savedUri.isNullOrBlank()) return

        try {
            avatar.setImageURI(Uri.parse(savedUri))
            avatar.imageTintList = null
        } catch (_: Exception) {
            avatar.setImageResource(R.drawable.ic_user)
        }
    }

    companion object {
        private const val PROFILE_PREFS = "profile_preferences"
        private const val KEY_PROFILE_PHOTO = "profile_photo_uri"
    }
}