package com.example.redcurtains

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import android.widget.EditText
import android.widget.TextView
import android.widget.ProgressBar
import android.view.View
import com.example.redcurtains.viewmodel.AuthViewModel
import com.example.redcurtains.viewmodel.AuthResult
import com.example.redcurtains.auth.GoogleSignInHelper
import com.example.redcurtains.auth.GoogleUserInfo

class SignUpActivity : AppCompatActivity() {
    
    private val authViewModel: AuthViewModel by viewModels()
    
    private lateinit var backButton: androidx.appcompat.widget.AppCompatImageView
    private lateinit var firstNameText: EditText
    private lateinit var firstNameErrorText: TextView
    private lateinit var lastNameText: EditText
    private lateinit var lastNameErrorText: TextView
    private lateinit var emailText: EditText
    private lateinit var emailErrorText: TextView
    private lateinit var passwordText: EditText
    private lateinit var passwordErrorText: TextView
    private lateinit var continueButton: MaterialButton
    private lateinit var loadingProgressBar: ProgressBar
    private lateinit var googleSignInButton: MaterialButton
    
    private lateinit var googleSignInHelper: GoogleSignInHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        // Make the activity full screen
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContentView(R.layout.activity_sign_up)
        
        // Hide system UI for full screen
        hideSystemUI()
        
        // Set up edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Let the content extend to all edges
            insets
        }
        
        initializeViews()
        setupClickListeners()
        setupEmailValidation()
        observeAuthState()
        initializeGoogleSignIn()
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
        backButton = findViewById(R.id.backButton)
        firstNameText = findViewById(R.id.firstNameText)
        firstNameErrorText = findViewById(R.id.firstNameErrorText)
        lastNameText = findViewById(R.id.lastNameText)
        lastNameErrorText = findViewById(R.id.lastNameErrorText)
        emailText = findViewById(R.id.emailText)
        emailErrorText = findViewById(R.id.emailErrorText)
        passwordText = findViewById(R.id.passwordText)
        passwordErrorText = findViewById(R.id.passwordErrorText)
        continueButton = findViewById(R.id.continueButton)
        loadingProgressBar = findViewById(R.id.loadingProgressBar)
        googleSignInButton = findViewById(R.id.googleSignInButton)
    }
    
    private fun setupClickListeners() {
        backButton.setOnClickListener {
            handleBackButton()
        }
        
        continueButton.setOnClickListener {
            handleContinueButton()
        }
        
        googleSignInButton.setOnClickListener {
            handleGoogleSignIn()
        }
    }
    
    private fun handleBackButton() {
        // Navigate back to sign-in screen
        finish()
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
                    handleRegistrationSuccess(result.response)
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
    
    private fun handleRegistrationSuccess(response: com.example.redcurtains.model.AuthResponse) {
        // Save login state with token
        val token = response.token ?: ""
        val userEmail = response.user?.email ?: ""
        
        AuthManager.saveLoginState(this, userEmail, false, token)
        
        val successMessage = if (userEmail.isNotEmpty()) {
            "Account created successfully!"
        } else {
            "Registration successful!"
        }
        
        Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show()
        
        // Navigate to MainActivity
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun handleContinueButton() {
        val firstName = firstNameText.text.toString().trim()
        val lastName = lastNameText.text.toString().trim()
        val email = emailText.text.toString().trim()
        val password = passwordText.text.toString().trim()
        
        // Validate all fields
        if (!isFirstNameValid(firstName)) {
            return
        }
        
        if (!isLastNameValid(lastName)) {
            return
        }
        
        if (!isEmailValid(email)) {
            return
        }
        
        if (!isPasswordValid(password)) {
            return
        }
        
        // Clear all previous errors
        clearAllErrors()
        
        // Call the ViewModel to handle registration with actual user input
        authViewModel.register(email, password, firstName, lastName)
    }
    
    private fun isFirstNameValid(firstName: String): Boolean {
        if (firstName.isEmpty()) {
            showFirstNameError("Please enter your first name")
            return false
        }
        
        if (firstName.length < 2) {
            showFirstNameError("First name must be at least 2 characters")
            return false
        }
        
        clearFirstNameError()
        return true
    }
    
    private fun isLastNameValid(lastName: String): Boolean {
        if (lastName.isEmpty()) {
            showLastNameError("Please enter your last name")
            return false
        }
        
        if (lastName.length < 2) {
            showLastNameError("Last name must be at least 2 characters")
            return false
        }
        
        clearLastNameError()
        return true
    }
    
    private fun isEmailValid(email: String): Boolean {
        if (email.isEmpty()) {
            showEmailError("Please enter an email address")
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showEmailError("Please enter a valid email address")
            return false
        }
        
        clearEmailError()
        return true
    }
    
    private fun isPasswordValid(password: String): Boolean {
        if (password.isEmpty()) {
            showPasswordError("Please enter a password")
            return false
        }
        
        if (password.length < 6) {
            showPasswordError("Password must be at least 6 characters")
            return false
        }
        
        clearPasswordError()
        return true
    }
    
    private fun showFirstNameError(message: String) {
        firstNameErrorText.text = message
        firstNameErrorText.visibility = View.VISIBLE
    }
    
    private fun showLastNameError(message: String) {
        lastNameErrorText.text = message
        lastNameErrorText.visibility = View.VISIBLE
    }
    
    private fun showEmailError(message: String) {
        emailErrorText.text = message
        emailErrorText.visibility = View.VISIBLE
    }
    
    private fun showPasswordError(message: String) {
        passwordErrorText.text = message
        passwordErrorText.visibility = View.VISIBLE
    }
    
    private fun clearFirstNameError() {
        firstNameErrorText.visibility = View.GONE
        firstNameErrorText.text = ""
    }
    
    private fun clearLastNameError() {
        lastNameErrorText.visibility = View.GONE
        lastNameErrorText.text = ""
    }
    
    private fun clearEmailError() {
        emailErrorText.visibility = View.GONE
        emailErrorText.text = ""
    }
    
    private fun clearPasswordError() {
        passwordErrorText.visibility = View.GONE
        passwordErrorText.text = ""
    }
    
    private fun clearAllErrors() {
        clearFirstNameError()
        clearLastNameError()
        clearEmailError()
        clearPasswordError()
    }
    
    private fun showLoadingState(show: Boolean) {
        if (show) {
            continueButton.isEnabled = false
            continueButton.text = "Creating Account..."
            loadingProgressBar.visibility = View.VISIBLE
            
            // Disable all input fields
            firstNameText.isEnabled = false
            lastNameText.isEnabled = false
            emailText.isEnabled = false
            passwordText.isEnabled = false
            googleSignInButton.isEnabled = false
        } else {
            continueButton.isEnabled = true
            continueButton.text = getString(R.string.continue_text)
            loadingProgressBar.visibility = View.GONE
            
            // Enable all input fields
            firstNameText.isEnabled = true
            lastNameText.isEnabled = true
            emailText.isEnabled = true
            passwordText.isEnabled = true
            googleSignInButton.isEnabled = true
        }
    }
    
    private fun setupEmailValidation() {
        // First Name validation
        firstNameText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val firstName = s.toString().trim()
                if (firstName.isNotEmpty() && firstName.length >= 2) {
                    clearFirstNameError()
                }
            }
        })
        
        // Last Name validation
        lastNameText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val lastName = s.toString().trim()
                if (lastName.isNotEmpty() && lastName.length >= 2) {
                    clearLastNameError()
                }
            }
        })
        
        // Email validation
        emailText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val email = s.toString().trim()
                if (email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    clearEmailError()
                }
            }
        })
        
        // Password validation
        passwordText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val password = s.toString().trim()
                if (password.isNotEmpty() && password.length >= 6) {
                    clearPasswordError()
                }
            }
        })
    }
    
    private fun handleGoogleSignIn() {
        showLoadingState(true)
        googleSignInHelper.signIn()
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
    
    private fun handleGoogleSignInSuccess(userInfo: GoogleUserInfo) {
        showLoadingState(false)
        
        // Create user in backend using Google Sign-In data
        val firstName = userInfo.givenName ?: userInfo.name?.split(" ")?.firstOrNull() ?: ""
        val lastName = userInfo.familyName ?: userInfo.name?.split(" ")?.drop(1)?.joinToString(" ") ?: ""
        
        // Generate a random password for Google users (they'll use Google to sign in)
        val randomPassword = generateRandomPassword()
        
        // Register the user in backend
        authViewModel.register(
            email = userInfo.email,
            password = randomPassword,
            firstName = firstName,
            lastName = lastName
        )
        
        Toast.makeText(this, "Creating account with Google...", Toast.LENGTH_SHORT).show()
    }
    
    private fun generateRandomPassword(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        return (1..16).map { chars.random() }.joinToString("")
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