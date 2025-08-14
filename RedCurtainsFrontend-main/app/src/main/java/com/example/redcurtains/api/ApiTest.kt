package com.example.redcurtains.api

import android.util.Log
import com.example.redcurtains.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Simple test class to verify API setup
 * This can be called from any activity to test the connection
 */
object ApiTest {
    
    private const val TAG = "ApiTest"
    private val repository = UserRepository()
    
    /**
     * Test the connection to the backend
     */
    fun testConnection() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Testing API connection...")
                
                // Test basic connection
                val connectionResult = repository.testConnection()
                if (connectionResult.isSuccess) {
                    Log.d(TAG, "✅ Connection successful: ${connectionResult.getOrNull()}")
                } else {
                    Log.e(TAG, "❌ Connection failed: ${connectionResult.exceptionOrNull()?.message}")
                }
                
                // Test health check
                val healthResult = repository.healthCheck()
                if (healthResult.isSuccess) {
                    val health = healthResult.getOrNull()
                    Log.d(TAG, "✅ Health check successful: ${health?.status}")
                } else {
                    Log.e(TAG, "❌ Health check failed: ${healthResult.exceptionOrNull()?.message}")
                }
                
                // Test getting all users
                val usersResult = repository.getAllUsers()
                if (usersResult.isSuccess) {
                    val users = usersResult.getOrNull()
                    Log.d(TAG, "✅ Users retrieved: ${users?.size ?: 0} users found")
                } else {
                    Log.e(TAG, "❌ Failed to get users: ${usersResult.exceptionOrNull()?.message}")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ API test failed with exception: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Test user registration
     */
    fun testRegistration(email: String, password: String, firstName: String, lastName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Testing user registration...")
                
                val result = repository.register(email, password, firstName, lastName)
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    Log.d(TAG, "✅ Registration successful: ${response?.message}")
                    Log.d(TAG, "User ID: ${response?.user?.id}")
                } else {
                    Log.e(TAG, "❌ Registration failed: ${result.exceptionOrNull()?.message}")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Registration test failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Test user login
     */
    fun testLogin(email: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Testing user login...")
                
                val result = repository.login(email, password)
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    Log.d(TAG, "✅ Login successful: ${response?.message}")
                    Log.d(TAG, "Token: ${response?.token?.take(20)}...")
                } else {
                    Log.e(TAG, "❌ Login failed: ${result.exceptionOrNull()?.message}")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Login test failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
} 