package com.example.redcurtains.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redcurtains.model.AuthResponse
import com.example.redcurtains.model.User
import com.example.redcurtains.repository.UserRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for handling authentication operations
 */
class AuthViewModel : ViewModel() {
    
    private val repository = UserRepository()
    
    // LiveData for UI state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _authResult = MutableLiveData<AuthResult>()
    val authResult: LiveData<AuthResult> = _authResult
    
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    
    /**
     * Login user with email and password
     */
    fun login(email: String, password: String, rememberMe: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _authResult.value = AuthResult.Loading
            
            try {
                val result = repository.login(email, password, rememberMe)
                
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    if (response?.success == true) {
                        _authResult.value = AuthResult.Success(response)
                        _currentUser.value = response.user
                    } else {
                        _authResult.value = AuthResult.Error(response?.message ?: "Login failed")
                    }
                } else {
                    _authResult.value = AuthResult.Error(result.exceptionOrNull()?.message ?: "Login failed")
                }
            } catch (e: Exception) {
                _authResult.value = AuthResult.Error(e.message ?: "Login failed")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Register new user
     */
    fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phoneNumber: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _authResult.value = AuthResult.Loading
            
            try {
                val result = repository.register(email, password, firstName, lastName, phoneNumber)
                
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    if (response?.success == true) {
                        _authResult.value = AuthResult.Success(response)
                        _currentUser.value = response.user
                    } else {
                        _authResult.value = AuthResult.Error(response?.message ?: "Registration failed")
                    }
                } else {
                    _authResult.value = AuthResult.Error(result.exceptionOrNull()?.message ?: "Registration failed")
                }
            } catch (e: Exception) {
                _authResult.value = AuthResult.Error(e.message ?: "Registration failed")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Logout user
     */
    fun logout(token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                val result = repository.logout(token)
                if (result.isSuccess) {
                    _currentUser.value = null
                    _authResult.value = AuthResult.Logout
                } else {
                    _authResult.value = AuthResult.Error("Logout failed")
                }
            } catch (e: Exception) {
                _authResult.value = AuthResult.Error(e.message ?: "Logout failed")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Clear authentication result
     */
    fun clearAuthResult() {
        _authResult.value = null
    }
    
    /**
     * Set current user (for when user is already logged in)
     */
    fun setCurrentUser(user: User?) {
        _currentUser.value = user
    }
}

/**
 * Sealed class for authentication results
 */
sealed class AuthResult {
    object Loading : AuthResult()
    data class Success(val response: AuthResponse) : AuthResult()
    data class Error(val message: String) : AuthResult()
    object Logout : AuthResult()
} 