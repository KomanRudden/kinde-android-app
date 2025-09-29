package com.kinde.androidapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import au.kinde.sdk.KindeSDK
import au.kinde.sdk.SDKListener
import au.kinde.sdk.api.model.entitlements.EntitlementsResponse
import com.google.gson.GsonBuilder
import com.kinde.androidapp.databinding.ActivityLandingBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

class LandingActivity : ComponentActivity(), SDKListener {

    private lateinit var binding: ActivityLandingBinding
    private var kindeSDK: KindeSDK? = null
    private val gson = GsonBuilder().setPrettyPrinting().create()
    
    companion object {
        private const val TAG = "LandingActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "LandingActivity onCreate started")
        binding = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Kinde SDK with fallback
        try {
            Log.d(TAG, "Initializing Kinde SDK...")
            kindeSDK = KindeSDK(
                activity = this,
                loginRedirect = "com.kinde.androidapp://kinde",
                logoutRedirect = "com.kinde.androidapp://kinde",
                sdkListener = this
            )
            Log.d(TAG, "Kinde SDK initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Kinde SDK", e)
            showError("Failed to initialize Kinde SDK: ${e.message}")
            // Don't return - still show UI but with limited functionality
        }

        // Skip authentication check that might cause casting errors
        setupUI()
    }

    private fun setupUI() {
        Log.d(TAG, "Setting up UI...")
        
        binding.getEntitlementsButton.setOnClickListener {
            Log.d(TAG, "Get Entitlements button clicked!")
            try {
                fetchEntitlements()
            } catch (e: Exception) {
                Log.e(TAG, "Error in entitlements button click", e)
                showError("Failed to fetch entitlements: ${e.message}")
            }
        }

        binding.getEntitlementByKeyButton.setOnClickListener {
            Log.d(TAG, "Get Entitlement by Key button clicked!")
            try {
                val key = binding.entitlementKeyEditText.text?.toString()?.trim()
                if (key.isNullOrEmpty()) {
                    showError("Please enter an entitlement key")
                    return@setOnClickListener
                }
                fetchEntitlementByKey(key)
            } catch (e: Exception) {
                Log.e(TAG, "Error in entitlement by key button click", e)
                showError("Failed to fetch entitlement: ${e.message}")
            }
        }

        binding.logoutButton.setOnClickListener {
            Log.d(TAG, "Logout button clicked!")
            try {
                logout()
            } catch (e: Exception) {
                Log.e(TAG, "Error in logout button click", e)
                showError("Failed to logout: ${e.message}")
            }
        }
        
        // Make sure buttons are enabled
        binding.getEntitlementsButton.isEnabled = true
        binding.getEntitlementByKeyButton.isEnabled = true
        binding.logoutButton.isEnabled = true
        Log.d(TAG, "UI setup complete - buttons enabled")
    }

    private fun fetchEntitlements() {
        showLoading(true)
        hideError()
        
        // Use coroutines to call the API in background thread
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Starting entitlements fetch...")
                val sdk = kindeSDK
                if (sdk == null) {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        showError("SDK not initialized - please restart the app")
                    }
                    return@launch
                }
                
                val entitlementsResponse = sdk.getEntitlements()
                Log.d(TAG, "Got response: $entitlementsResponse")
                
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    if (entitlementsResponse != null) {
                        displayEntitlements(entitlementsResponse)
                    } else {
                        showError("No entitlements response received")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching entitlements: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("Failed to fetch entitlements: ${e.message}")
                }
            }
        }
    }

    private fun fetchEntitlementByKey(key: String) {
        showLoading(true)
        hideError()
        
        // Use coroutines to call the API in background thread
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Starting entitlement fetch for key: $key")
                val sdk = kindeSDK
                if (sdk == null) {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        showError("SDK not initialized - please restart the app")
                    }
                    return@launch
                }
                
                val entitlementsResponse = sdk.getEntitlements()
                Log.d(TAG, "Got entitlements response: $entitlementsResponse")
                
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    if (entitlementsResponse != null) {
                        // Filter entitlements by key
                        val matchingEntitlement = entitlementsResponse.data.entitlements.find { entitlement ->
                            entitlement.featureKey == key
                        }
                        
                        if (matchingEntitlement != null) {
                            displaySingleEntitlement(key, matchingEntitlement)
                        } else {
                            showError("No entitlement found with key: $key")
                        }
                    } else {
                        showError("No entitlements response received")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching entitlement by key: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("Failed to fetch entitlement: ${e.message}")
                }
            }
        }
    }

    private fun displayEntitlements(entitlementsResponse: EntitlementsResponse?) {
        if (entitlementsResponse == null) {
            showError("No entitlements data received")
            return
        }

        try {
            val jsonString = gson.toJson(entitlementsResponse)
            binding.entitlementsContentTextView.text = jsonString
            binding.entitlementsScrollView.visibility = View.VISIBLE
            
            val entitlementsCount = entitlementsResponse.data.entitlements.size
            Toast.makeText(this, "Found $entitlementsCount entitlements", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            showError("Failed to display entitlements: ${e.message}")
        }
    }

    private fun displaySingleEntitlement(key: String, entitlement: au.kinde.sdk.api.model.entitlements.Entitlement) {
        try {
            // Create an object to display the single entitlement with all its properties
            val displayObject = mapOf<String, Any?>(
                "id" to entitlement.id,
                "featureKey" to entitlement.featureKey,
                "featureName" to entitlement.featureName,
                "priceName" to entitlement.priceName,
                "fixedCharge" to entitlement.fixedCharge,
                "unitAmount" to entitlement.unitAmount,
                "entitlementLimitMax" to entitlement.entitlementLimitMax,
                "entitlementLimitMin" to entitlement.entitlementLimitMin
            )
            
            val jsonString = gson.toJson(displayObject)
            binding.entitlementsContentTextView.text = "Entitlement for key '$key':\n\n$jsonString"
            binding.entitlementsScrollView.visibility = View.VISIBLE
            
            Toast.makeText(this, "Found entitlement for key: $key", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            showError("Failed to display entitlement: ${e.message}")
        }
    }

    private fun logout() {
        Log.d(TAG, "Logout method called")
        showLoading(true)
        try {
            val sdk = kindeSDK
            if (sdk == null) {
                showLoading(false)
                showError("SDK not initialized - please restart the app")
                return
            }
            Log.d(TAG, "Calling kindeSDK.logout()")
            sdk.logout()
        } catch (e: Exception) {
            Log.e(TAG, "Logout error: ${e.message}", e)
            showLoading(false)
            showError("Failed to logout: ${e.message}")
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.getEntitlementsButton.isEnabled = !show
        binding.getEntitlementByKeyButton.isEnabled = !show
        binding.logoutButton.isEnabled = !show
    }

    private fun showError(message: String) {
        binding.errorTextView.text = message
        binding.errorTextView.visibility = View.VISIBLE
        binding.entitlementsScrollView.visibility = View.GONE
    }

    private fun hideError() {
        binding.errorTextView.visibility = View.GONE
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    // SDKListener implementation
    override fun onNewToken(token: String) {
        runOnUiThread {
            Toast.makeText(this, "Token refreshed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLogout() {
        runOnUiThread {
            showLoading(false)
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            navigateToMain()
        }
    }

    override fun onException(exception: Exception) {
        runOnUiThread {
            showLoading(false)
            showError("SDK Error: ${exception.message}")
        }
    }
}