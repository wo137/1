package com.silverguard.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.silverguard.app.R
import com.silverguard.app.core.NotificationHelper
import com.silverguard.app.databinding.ActivityMainBinding
import com.silverguard.app.ui.widget.FloatingBallService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        // Handle deep link / shortcut intents
        handleIntent(intent)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent?) {
        when (intent?.action) {
            NotificationHelper.ACTION_OPEN_CHAT,
            FloatingBallService.ACTION_OPEN_CHAT,
            ACTION_SHORTCUT_CHAT -> {
                navigateToChat()
            }
            ACTION_SHORTCUT_REPORT -> {
                navigateToMonitor()
            }
        }

        // Handle intervention navigation
        if (intent?.getBooleanExtra(EXTRA_OPEN_CHAT, false) == true) {
            val appName = intent.getStringExtra(EXTRA_INTERVENTION_APP_NAME)
            val minutes = intent.getIntExtra(EXTRA_INTERVENTION_MINUTES, 0)

            val bundle = Bundle().apply {
                if (!appName.isNullOrBlank()) putString("appName", appName)
                if (minutes > 0) putInt("usageMinutes", minutes)
            }

            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment ?: return
            navHostFragment.navController.navigate(R.id.navigation_chat, bundle)
        }
    }

    private fun navigateToChat() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment ?: return
        navHostFragment.navController.navigate(R.id.navigation_chat)
    }

    private fun navigateToMonitor() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment ?: return
        navHostFragment.navController.navigate(R.id.navigation_monitor)
    }

    companion object {
        const val ACTION_SHORTCUT_CHAT = "com.silverguard.app.ACTION_SHORTCUT_CHAT"
        const val ACTION_SHORTCUT_REPORT = "com.silverguard.app.ACTION_SHORTCUT_REPORT"

        const val EXTRA_OPEN_CHAT = "extra_open_chat"
        const val EXTRA_INTERVENTION_APP_NAME = "extra_intervention_app_name"
        const val EXTRA_INTERVENTION_MINUTES = "extra_intervention_minutes"
    }
}
