package com.example.bankchellengemobileapp.ui.main

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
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
import com.example.bankchellengemobileapp.ui.statement.StatementFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val homeFragment = HomeFragment()
    private val statementFragment = StatementFragment()
    private val cardFragment = CardFragment()
    private val profileFragment = ProfileFragment()

    private var activeFragment: Fragment = homeFragment

    private val homeViewModel: HomeViewModel by viewModels()

    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHome: LinearLayout = findViewById(R.id.nav_home)
        val navStatement: LinearLayout = findViewById(R.id.nav_statement)
        val navCards: LinearLayout = findViewById(R.id.nav_cards)
        val navProfile: LinearLayout = findViewById(R.id.nav_profile)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, profileFragment, "profile").hide(profileFragment)
                .add(R.id.fragment_container, cardFragment, "cards").hide(cardFragment)
                .add(R.id.fragment_container, statementFragment, "statement").hide(statementFragment)
                .add(R.id.fragment_container, homeFragment, "home")
                .commit()

            val selectTab = intent.getStringExtra("SELECT_TAB")
            if (selectTab == "cards") {
                updateSelected(R.id.nav_cards)
                trocarFragment(cardFragment)
            } else {
                updateSelected(R.id.nav_home)
            }
        }

        navHome.setOnClickListener {
            updateSelected(R.id.nav_home)
            trocarFragment(homeFragment)
        }

        navStatement.setOnClickListener {
            updateSelected(R.id.nav_statement)
            trocarFragment(statementFragment)
        }

        navCards.setOnClickListener {
            updateSelected(R.id.nav_cards)
            trocarFragment(cardFragment)
        }

        navProfile.setOnClickListener {
            updateSelected(R.id.nav_profile)
            trocarFragment(profileFragment)
        }

        setupDrawer()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getStringExtra("SELECT_TAB") == "cards") {
            updateSelected(R.id.nav_cards)
            trocarFragment(cardFragment)
        }
    }

    fun openMenu() {
        drawerLayout.openDrawer(GravityCompat.START)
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
            updateSelected(R.id.nav_profile)
            trocarFragment(profileFragment)
        }

        OptionRow.bind(
            row = findViewById(R.id.option_menu_settings),
            icon = R.drawable.ic_lock,
            title = R.string.drawer_option_settings,
            onDark = true
        ) {
            drawerLayout.closeDrawer(GravityCompat.START)
            Toast.makeText(this, R.string.drawer_settings_soon, Toast.LENGTH_SHORT).show()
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

        drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: android.view.View) {
                backCallback.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: android.view.View) {
                backCallback.isEnabled = false
            }
        })

        val drawerName: TextView = findViewById(R.id.drawer_user_name)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.uiState.collect { state ->
                    state.client?.let { drawerName.text = it.fullName }
                }
            }
        }
    }

    private fun showLogoutDialog() {
        val view = layoutInflater.inflate(R.layout.view_profile_confirm_dialog, null)

        view.findViewById<TextView>(R.id.confirm_title).setText(R.string.profile_logout_title)
        view.findViewById<TextView>(R.id.confirm_desc).setText(R.string.profile_logout_desc)

        val btnCancel = view.findViewById<TextView>(R.id.btn_cancel_confirm)
        val btnOk = view.findViewById<TextView>(R.id.btn_ok_confirm)
        btnCancel.setText(R.string.profile_dialog_cancel)
        btnOk.setText(R.string.profile_logout_confirm)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(view)
        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnOk.setOnClickListener {
            dialog.dismiss()
            logout()
        }

        dialog.show()
    }

    private fun logout() {
        TokenManager.clearToken(this)
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    private fun trocarFragment(fragment: Fragment) {
        if (fragment == activeFragment) return

        supportFragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(fragment)
            .commit()

        activeFragment = fragment
    }

    private fun updateSelected(idSelected: Int) {
        val ids = listOf(R.id.nav_home, R.id.nav_statement, R.id.nav_cards, R.id.nav_profile)
        ids.forEach { id ->
            findViewById<LinearLayout>(id).isSelected = (id == idSelected)
        }
    }
}
