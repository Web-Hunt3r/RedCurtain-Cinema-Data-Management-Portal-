package com.example.redcurtains

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.example.redcurtains.viewmodel.AuthViewModel
import com.example.redcurtains.viewmodel.AuthResult
import com.example.redcurtains.auth.GoogleSignInHelper
import com.example.redcurtains.auth.GoogleUserInfo
import com.example.redcurtains.data.DummyDataManager

class SignInActivity : AppCompatActivity() {
    
    private val authViewModel: AuthViewModel by viewModels()
    
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var rememberMeCheckbox: MaterialCheckBox
    private lateinit var signInButton: MaterialButton
    private lateinit var forgotPasswordText: MaterialTextView
    private lateinit var registerText: MaterialTextView
    private lateinit var googleButton: MaterialButton
    private lateinit var loadingIndicator: CircularProgressIndicator
    private lateinit var developmentModeSwitch: SwitchMaterial
    
    private lateinit var googleSignInHelper: GoogleSignInHelper
    
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if user is already logged in
        if (isUserLoggedIn()) {
            // User is already logged in, navigate to MainActivity
            navigateToMainActivity()
            return
        }
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        // Make the activity full screen
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContentView(R.layout.activity_sign_in)
        
        // Hide system UI for full screen
        hideSystemUI()
        
        // Set up edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Let the content extend to all edges
            insets
        }
        
        initializeViews()
        setupClickListeners()
        observeAuthState()
        initializeGoogleSignIn()
        setupDevelopmentModeToggle()
    }
    
    private fun isUserLoggedIn(): Boolean {
        return AuthManager.isLoggedIn(this)
    }
    
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Close the SignInActivity
    }
    
    private fun hideSystemUI() {
        try {
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            
            // Only hide navigation bar, keep status bar visible
            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
            
            // Make the UI immersive
            windowInsetsController.systemBarsBehavior = 
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } catch (e: Exception) {
            // Fallback to legacy method if modern API fails
            forceSemiFullScreen()
        }
    }
    
    private fun forceSemiFullScreen() {
        // Use legacy method as backup - only hide navigation bar
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }
    
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // Re-hide system UI when app gains focus
            hideSystemUI()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Ensure full screen is maintained when resuming
        hideSystemUI()
    }
    
    private fun initializeViews() {
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox)
        signInButton = findViewById(R.id.signInButton)
        forgotPasswordText = findViewById(R.id.forgotPasswordText)
        registerText = findViewById(R.id.registerText)
        googleButton = findViewById(R.id.googleButton)
        loadingIndicator = findViewById(R.id.loadingIndicator)
        developmentModeSwitch = findViewById(R.id.developmentModeSwitch)
    }
    
    private fun setupClickListeners() {
        signInButton.setOnClickListener {
            handleSignIn()
        }
        
        forgotPasswordText.setOnClickListener {
            handleForgotPassword()
        }
        
        registerText.setOnClickListener {
            handleRegister()
        }
        
        googleButton.setOnClickListener {
            handleGoogleSignIn()
        }
        
        // Test API connection button (for development)
        // Note: Removed BuildConfig.DEBUG check and testApiButton reference
        // to fix compilation issues
    }
    
    private fun observeAuthState() {
        authViewModel.isLoading.observe(this) { isLoading ->
            showLoadingState(isLoading)
        }
        
        authViewModel.authResult.observe(this) { result ->
            when (result) {
                is AuthResult.Loading -> {
                    showLoadingState(true)
                }
                is AuthResult.Success -> {
                    showLoadingState(false)
                    handleAuthSuccess(result.response)
                }
                is AuthResult.Error -> {
                    showLoadingState(false)
                    showError(result.message)
                }
                is AuthResult.Logout -> {
                    showLoadingState(false)
                    // Handle logout if needed
                }
                null -> {
                    // No result to handle
                }
            }
        }
    }
    
    private fun showLoadingState(loading: Boolean) {
        loadingIndicator.visibility = if (loading) View.VISIBLE else View.GONE
        signInButton.isEnabled = !loading
        emailInput.isEnabled = !loading
        passwordInput.isEnabled = !loading
        rememberMeCheckbox.isEnabled = !loading
    }
    
    private fun handleAuthSuccess(response: com.example.redcurtains.model.AuthResponse) {
        // Save login state with token
        val token = response.token ?: ""
        AuthManager.saveLoginState(this, response.user?.email ?: "", rememberMeCheckbox.isChecked, token)
        
        Toast.makeText(this, "Sign in successful!", Toast.LENGTH_SHORT).show()
        
        // Navigate to Main screen after successful login
        navigateToMainActivity()
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun handleSignIn() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val rememberMe = rememberMeCheckbox.isChecked
        
        // Basic validation
        if (email.isEmpty()) {
            emailInput.error = "Email is required"
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Please enter a valid email"
            return
        }
        
        if (password.isEmpty()) {
            passwordInput.error = "Password is required"
            return
        }
        
        if (password.length < 6) {
            passwordInput.error = "Password must be at least 6 characters"
            return
        }
        
        // Clear previous errors
        emailInput.error = null
        passwordInput.error = null
        
        // Call the ViewModel to handle authentication
        authViewModel.login(email, password, rememberMe)
    }
    

    
    private fun handleForgotPassword() {
        // Navigate to ForgotPasswordActivity
        val intent = Intent(this, ForgotPasswordActivity::class.java)
        startActivity(intent)
    }
    
    private fun handleRegister() {
        // Navigate to SignUpActivity
        val intent = Intent(this, SignUpActivity::class.java)
        startActivity(intent)
    }
    
    private fun handleSocialLogin(provider: String) {
        Toast.makeText(this, "$provider login coming soon!", Toast.LENGTH_SHORT).show()
    }
    
    // ==================== GOOGLE SIGN-IN METHODS ====================
    
    private fun initializeGoogleSignIn() {
        googleSignInHelper = GoogleSignInHelper(this)
        
        // Set up callbacks
        googleSignInHelper.onSignInSuccess = { userInfo ->
            handleGoogleSignInSuccess(userInfo)
        }
        
        googleSignInHelper.onSignInError = { errorMessage ->
            handleGoogleSignInError(errorMessage)
        }
    }
    
    private fun setupDevelopmentModeToggle() {
        // Set initial state based on current dummy data mode
        developmentModeSwitch.isChecked = DummyDataManager.isDummyDataMode()
        
        // Handle toggle changes
        developmentModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            DummyDataManager.setDummyDataMode(isChecked)
            
            // Show feedback to user
            val mode = if (isChecked) "Development Mode (Dummy Data)" else "Production Mode (Real API)"
            Toast.makeText(this, "Switched to $mode", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun handleGoogleSignIn() {
        showLoadingState(true)
        googleSignInHelper.signIn()
    }
    
    private fun handleGoogleSignInSuccess(userInfo: GoogleUserInfo) {
        showLoadingState(false)
        
        // Save Google Sign-In state
        AuthManager.saveLoginState(
            this, 
            userInfo.email, 
            rememberMeCheckbox.isChecked, 
            userInfo.idToken
        )
        
        Toast.makeText(this, "Google Sign-In successful!", Toast.LENGTH_SHORT).show()
        
        // Navigate to Main screen
        navigateToMainActivity()
    }
    
    private fun handleGoogleSignInError(errorMessage: String) {
        showLoadingState(false)
        showError(errorMessage)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        if (::googleSignInHelper.isInitialized) {
            googleSignInHelper.cleanup()
        }
    }

} 