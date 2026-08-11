package com.example.fragmentlogin

import   android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private var isLoggedIn = false
    private val airplaneModeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
                val isEnabled = intent.getBooleanExtra("state", false)
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Airplane Mode")
                    .setMessage("Airplane Mode is ${if (isEnabled) "Enabled" else "Disabled"}")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        // Set white background and light purple tints for bottom nav as per screenshot
        bottomNav.setBackgroundColor(android.graphics.Color.WHITE)
        bottomNav.itemIconTintList = getColorStateList(R.color.dashboard_button_text)
        bottomNav.itemTextColor = getColorStateList(R.color.dashboard_button_text)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LoginFragment())
                .commit()
            bottomNav.selectedItemId = R.id.nav_login
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_previous -> {
                    Toast.makeText(this, "Previous feature not implemented", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_login -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, LoginFragment())
                        .commit()
                    true
                }
                R.id.nav_dashboard -> {
                    if (isLoggedIn) {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container, DashboardFragment())
                            .commit()
                        true
                    } else {
                        Toast.makeText(this, "Please login first to access Dashboard", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                else -> false
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(airplaneModeReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED), RECEIVER_EXPORTED)
        } else {
            registerReceiver(airplaneModeReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED))
        }
    }

    fun setLoggedIn(status: Boolean) {
        isLoggedIn = status
        if (status) {
            val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.nav_dashboard
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(airplaneModeReceiver)
    }
}
