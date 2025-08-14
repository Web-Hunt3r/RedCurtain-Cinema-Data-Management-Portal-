package com.example.redcurtains.auth

import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class GoogleSignInHelper(private val activity: AppCompatActivity) {
    
    companion object {
        private const val TAG = "GoogleSignInHelper"
        // Web Client ID - used for requestIdToken()
        private const val WEB_CLIENT_ID = "551190675234-ilu5runh47s714scqgr0p2kot9oiinai.apps.googleusercontent.com"
        
        // Android Client ID - used for package/SHA-1 validation (keep in console only)
        // private const val ANDROID_CLIENT_ID = "551190675234-ndns8i7q69b0k6dk2inpc8fr4rm90jis.apps.googleusercontent.com"
    }
    
    private lateinit var googleSignInClient: GoogleSignInClient
    private var signInLauncher: ActivityResultLauncher<Intent>? = null
    
    init {
        initializeGoogleSignIn()
        setupSignInLauncher()
    }
    
    private fun initializeGoogleSignIn() {
        try {
            Log.d(TAG, "Initializing Google Sign-In with client ID: $WEB_CLIENT_ID")
            
            // Configure Google Sign-In
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(WEB_CLIENT_ID)
                .requestEmail()
                .requestProfile()
                .build()
            
            Log.d(TAG, "GoogleSignInOptions configured successfully")
            
            googleSignInClient = GoogleSignIn.getClient(activity, gso)
            Log.d(TAG, "GoogleSignInClient created successfully")
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Google Sign-In", e)
        }
    }
    
    private fun setupSignInLauncher() {
        signInLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            Log.d(TAG, "Sign-in result received: ${result.resultCode}")
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                Log.d(TAG, "Google Sign-In successful, processing account...")
                handleGoogleSignInSuccess(account)
            } catch (e: ApiException) {
                Log.e(TAG, "Google sign in failed with status code: ${e.statusCode}", e)
                val errorMessage = when (e.statusCode) {
                    10 -> "Developer error: Please check OAuth configuration (Code: ${e.statusCode})"
                    7 -> "Network error: Please check your internet connection (Code: ${e.statusCode})"
                    12500 -> "Sign in was cancelled (Code: ${e.statusCode})"
                    else -> "Google sign in failed: ${e.message} (Code: ${e.statusCode})"
                }
                Log.e(TAG, "Error message: $errorMessage")
                onSignInError?.invoke(errorMessage)
            }
        }
    }
    
    fun signIn() {
        try {
            Log.d(TAG, "Starting Google Sign-In process")
            val signInIntent = googleSignInClient.signInIntent
            Log.d(TAG, "Sign-in intent created, launching...")
            signInLauncher?.launch(signInIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error starting Google sign in", e)
            onSignInError?.invoke("Error starting Google sign in: ${e.message}")
        }
    }
    
    private fun handleGoogleSignInSuccess(account: GoogleSignInAccount) {
        try {
            val userInfo = GoogleUserInfo(
                id = account.id ?: "",
                email = account.email ?: "",
                name = account.displayName,
                givenName = account.givenName,
                familyName = account.familyName,
                picture = account.photoUrl?.toString(),
                idToken = account.idToken ?: ""
            )
            
            Log.d(TAG, "Google sign in successful for user: ${userInfo.email}")
            onSignInSuccess?.invoke(userInfo)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error processing Google sign in result", e)
            onSignInError?.invoke("Error processing sign in result: ${e.message}")
        }
    }
    
    fun signOut() {
        googleSignInClient.signOut()
    }
    
    // Callbacks
    var onSignInSuccess: ((GoogleUserInfo) -> Unit)? = null
    var onSignInError: ((String) -> Unit)? = null
    
    fun cleanup() {
        signInLauncher = null
    }
}

data class GoogleUserInfo(
    val id: String,
    val email: String,
    val name: String?,
    val givenName: String?,
    val familyName: String?,
    val picture: String?,
    val idToken: String
) 