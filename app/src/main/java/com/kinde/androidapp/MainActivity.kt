package com.kinde.androidapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import au.kinde.sdk.KindeSDK
import au.kinde.sdk.SDKListener
import com.kinde.androidapp.databinding.ActivityMainBinding

class MainActivity : ComponentActivity(), SDKListener {
    
    private lateinit var binding: ActivityMainBinding
    private var kindeSDK: KindeSDK? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Kinde SDK
        try {
            kindeSDK = KindeSDK(
                activity = this,
                loginRedirect = "com.kinde.androidapp://kinde",
                logoutRedirect = "com.kinde.androidapp://kinde",
                sdkListener = this
            )
        } catch (e: Exception) {
            showError("Failed to initialize Kinde SDK: ${e.message}")
            return
        }

        setupUI()
        
        // Delay authentication check to avoid initialization conflicts
        binding.root.postDelayed({
            checkAuthenticationState()
        }, 500)
    }

    private fun setupUI() {
        binding.loginButton.setOnClickListener {
            showLoading(true)
            hideError()
            try {
                val sdk = kindeSDK
                if (sdk == null) {
                    showError("SDK not initialized - please restart the app")
                    return@setOnClickListener
                }
                // Use PKCE for mobile apps (more secure, no client secret needed)
                sdk.login(au.kinde.sdk.GrantType.PKCE)
            } catch (e: Exception) {
                showError("Failed to start login: ${e.message}")
            }
        }
    }

    private fun checkAuthenticationState() {
        try {
            val sdk = kindeSDK
            if (sdk != null && sdk.isAuthenticated()) {
                // User is already authenticated, navigate to landing page
                navigateToLanding()
            }
        } catch (e: Exception) {
            // If there's an issue checking authentication state, just show login screen
            showError("Authentication check failed: ${e.message}")
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.loginButton.isEnabled = !show
    }

    private fun showError(message: String) {
        binding.errorTextView.text = message
        binding.errorTextView.visibility = View.VISIBLE
        showLoading(false)
    }

    private fun hideError() {
        binding.errorTextView.visibility = View.GONE
    }

    private fun navigateToLanding() {
        val intent = Intent(this, LandingActivity::class.java)
        startActivity(intent)
        finish()
    }

    // SDKListener implementation
    override fun onNewToken(token: String) {
        runOnUiThread {
            showLoading(false)
            hideError()
            Toast.makeText(this, "Authentication successful!", Toast.LENGTH_SHORT).show()
            navigateToLanding()
        }
    }

    override fun onLogout() {
        runOnUiThread {
            showLoading(false)
            hideError()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onException(exception: Exception) {
        runOnUiThread {
            showError("Authentication failed: ${exception.message}")
        }
    }
}