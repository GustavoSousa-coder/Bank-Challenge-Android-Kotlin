package com.example.bankchellengemobileapp.ui.main

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.network.TokenManager
import com.example.bankchellengemobileapp.ui.card.CardFragment
import com.example.bankchellengemobileapp.ui.common.OptionRow
import com.example.bankchellengemobileapp.ui.home.HomeFragment
import com.example.bankchellengemobileapp.ui.home.HomeViewModel
import com.example.bankchellengemobileapp.ui.login.LoginActivity
import com.example.bankchellengemobileapp.ui.profile.ProfileFragment
import com.example.bankchellengemobileapp.ui.settings.SettingsActivity
import com.example.bankchellengemobileapp.ui.statement.StatementFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var homeFragment: HomeFragment
    private lateinit var statementFragment: StatementFragment
    private lateinit var cardFragment: CardFragment
    private lateinit var profileFragment: ProfileFragment

    private lateinit var activeFragment: Fragment
    private lateinit var drawerLayout: DrawerLayout

    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeFragments(savedInstanceState)

        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            selectTab(R.id.nav_home, homeFragment)
        }

        findViewById<LinearLayout>(R.id.nav_statement).setOnClickListener {
            selectTab(R.id.nav_statement, statementFragment)
        }

        findViewById<LinearLayout>(R.id.nav_cards).setOnClickListener {
            selectTab(R.id.nav_cards, cardFragment)
        }

        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            selectTab(R.id.nav_profile, profileFragment)
        }

        setupDrawer()
        updateSelectedTab()
    }

    private fun initializeFragments(savedInstanceState: Bundle?) {
        val manager = supportFragmentManager

        homeFragment = manager.findFragmentByTag(TAG_HOME) as? HomeFragment
            ?: HomeFragment()

        statementFragment =
            manager.findFragmentByTag(TAG_STATEMENT) as? StatementFragment
                ?: StatementFragment()

        cardFragment = manager.findFragmentByTag(TAG_CARDS) as? CardFragment
            ?: CardFragment()

        profileFragment =
            manager.findFragmentByTag(TAG_PROFILE) as? ProfileFragment
                ?: ProfileFragment()

        if (savedInstanceState == null) {
            manager.beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.fragment_container, profileFragment, TAG_PROFILE)
                .hide(profileFragment)
                .add(R.id.fragment_container, cardFragment, TAG_CARDS)
                .hide(cardFragment)
                .add(R.id.fragment_container, statementFragment, TAG_STATEMENT)
                .hide(statementFragment)
                .add(R.id.fragment_container, homeFragment, TAG_HOME)
                .commitNow()

            activeFragment = homeFragment

            if (intent.getStringExtra(EXTRA_SELECT_TAB) == VALUE_CARDS) {
                selectTab(R.id.nav_cards, cardFragment)
            }
        } else {
            activeFragment = listOf(
                homeFragment,
                statementFragment,
                cardFragment,
                profileFragment
            ).firstOrNull { it.isAdded && !it.isHidden }
                ?: homeFragment

            if (!activeFragment.isAdded) {
                manager.beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container, homeFragment, TAG_HOME)
                    .commitNow()

                activeFragment = homeFragment
            }
        }
    }

    private fun selectTab(
        selectedId: Int,
        fragment: Fragment
    ) {
        updateSelected(selectedId)
        showFragment(fragment)
    }

    private fun showFragment(fragment: Fragment) {
        if (fragment === activeFragment) return

        if (!fragment.isAdded) {
            supportFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.fragment_container, fragment, tagFor(fragment))
                .hide(activeFragment)
                .commit()

            activeFragment = fragment
            return
        }

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(activeFragment)
            .show(fragment)
            .commit()

        activeFragment = fragment
    }

    private fun tagFor(fragment: Fragment): String {
        return when (fragment) {
            homeFragment -> TAG_HOME
            statementFragment -> TAG_STATEMENT
            cardFragment -> TAG_CARDS
            profileFragment -> TAG_PROFILE
            else -> error("Fragmento não reconhecido")
        }
    }

    private fun updateSelectedTab() {
        val selectedId = when (activeFragment) {
            homeFragment -> R.id.nav_home
            statementFragment -> R.id.nav_statement
            cardFragment -> R.id.nav_cards
            profileFragment -> R.id.nav_profile
            else -> R.id.nav_home
        }

        updateSelected(selectedId)
    }

    private fun updateSelected(idSelected: Int) {
        val ids = listOf(
            R.id.nav_home,
            R.id.nav_statement,
            R.id.nav_cards,
            R.id.nav_profile
        )

        ids.forEach { id ->
            findViewById<LinearLayout>(id).isSelected = id == idSelected
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (intent.getStringExtra(EXTRA_SELECT_TAB) == VALUE_CARDS) {
            selectTab(R.id.nav_cards, cardFragment)
        }
    }

    fun openMenu() {
        if (::drawerLayout.isInitialized) {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    private fun setupDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout)
        drawerLayout.setScrimColor(0x99000000.toInt())

        OptionRow.bind(
            row = findViewById(R.id.option_menu_profile),
            icon = R.drawable.ic_user,
            title = R.string.drawer_option_profile,
            onDark = true
        ) {
            drawerLayout.closeDrawer(GravityCompat.START)
            selectTab(R.id.nav_profile, profileFragment)
        }

        OptionRow.bind(
            row = findViewById(R.id.option_menu_settings),
            icon = R.drawable.ic_lock,
            title = R.string.drawer_option_settings,
            onDark = true
        ) {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        OptionRow.bind(
            row = findViewById(R.id.option_menu_logout),
            icon = R.drawable.ic_logout,
            title = R.string.drawer_option_logout,
            onDark = true
        ) {
            drawerLayout.closeDrawer(GravityCompat.START)
            showLogoutDialog()
        }

        val backCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
        }

        onBackPressedDispatcher.addCallback(this, backCallback)

        drawerLayout.addDrawerListener(
            object : DrawerLayout.SimpleDrawerListener() {
                override fun onDrawerOpened(drawerView: View) {
                    backCallback.isEnabled = true
                }

                override fun onDrawerClosed(drawerView: View) {
                    backCallback.isEnabled = false
                }
            }
        )

        val drawerName: TextView = findViewById(R.id.drawer_user_name)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.uiState.collect { state ->
                    state.client?.let {
                        drawerName.text = it.fullName
                    }
                }
            }
        }
    }

    private fun showLogoutDialog() {
        val view = layoutInflater.inflate(
            R.layout.view_profile_confirm_dialog,
            null
        )

        view.findViewById<TextView>(R.id.confirm_title)
            .setText(R.string.profile_logout_title)

        view.findViewById<TextView>(R.id.confirm_desc)
            .setText(R.string.profile_logout_desc)

        val btnCancel = view.findViewById<TextView>(R.id.btn_cancel_confirm)
        val btnOk = view.findViewById<TextView>(R.id.btn_ok_confirm)

        btnCancel.setText(R.string.profile_dialog_cancel)
        btnOk.setText(R.string.profile_logout_confirm)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(view)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnOk.setOnClickListener {
            dialog.dismiss()
            logout()
        }

        dialog.show()

        dialog.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    private fun logout() {
        TokenManager.clearToken(this)

        startActivity(
            Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )

        finish()
    }

    companion object {
        const val EXTRA_SELECT_TAB = "SELECT_TAB"
        const val VALUE_CARDS = "cards"

        private const val TAG_HOME = "home"
        private const val TAG_STATEMENT = "statement"
        private const val TAG_CARDS = "cards"
        private const val TAG_PROFILE = "profile"
    }
}