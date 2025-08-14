package com.example.redcurtains.repository

import com.example.redcurtains.api.NetworkService
import com.example.redcurtains.data.DummyDataManager
import com.example.redcurtains.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Repository class for handling user-related API operations
 * Supports both real API and dummy data modes
 */
class UserRepository {
    
    private val apiService = NetworkService.getApiService()
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * Login user
     */
    suspend fun login(email: String, password: String, rememberMe: Boolean = false): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                val dummyResponse = DummyDataManager.getDummyAuthResponse(email, password, true)
                if (dummyResponse.success) {
                    Result.success(dummyResponse)
                } else {
                    Result.failure(Exception(dummyResponse.message))
                }
            } else {
                // Use real API
                try {
                    val request = LoginRequest(email, password, rememberMe)
                    val response = apiService.login(request)
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        Result.failure(Exception("Login failed: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Register new user
     */
    suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phoneNumber: String? = null
    ): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing - accept any registration
                val dummyResponse = DummyDataManager.getDummyAuthResponse(email, password, false)
                Result.success(dummyResponse)
            } else {
                // Use real API
                try {
                    val request = RegisterRequest(email, password, firstName, lastName, phoneNumber)
                    val response = apiService.register(request)
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        // Try to get the actual error message from the response body
                        val errorBody = response.errorBody()?.string()
                        val errorMessage = if (errorBody != null) {
                            try {
                                // Try to parse the error response as AuthResponse
                                val gson = com.google.gson.Gson()
                                val authResponse = gson.fromJson(errorBody, AuthResponse::class.java)
                                authResponse.message ?: "Registration failed: ${response.code()}"
                            } catch (e: Exception) {
                                "Registration failed: ${response.code()}"
                            }
                        } else {
                            "Registration failed: ${response.code()}"
                        }
                        Result.failure(Exception(errorMessage))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Logout user
     */
    suspend fun logout(token: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                DummyDataManager.setCurrentUser(null)
                Result.success(Unit)
            } else {
                // Use real API
                try {
                    val response = apiService.logout("Bearer $token")
                    
                    if (response.isSuccessful) {
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception("Logout failed: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    // ==================== USER MANAGEMENT ====================
    
    /**
     * Get all users
     */
    suspend fun getAllUsers(): Result<List<User>> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                Result.success(DummyDataManager.getAllDummyUsers())
            } else {
                // Use real API
                try {
                    val response = apiService.getAllUsers()
                    
                    if (response.isSuccessful) {
                        Result.success(response.body() ?: emptyList())
                    } else {
                        Result.failure(Exception("Failed to get users: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Get user by ID
     */
    suspend fun getUserById(id: Long): Result<User> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                val user = DummyDataManager.getDummyUserById(id)
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("User not found"))
                }
            } else {
                // Use real API
                try {
                    val response = apiService.getUserById(id)
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        Result.failure(Exception("Failed to get user: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Get user by email
     */
    suspend fun getUserByEmail(email: String): Result<User> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                val user = DummyDataManager.getDummyUserByEmail(email)
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("User not found"))
                }
            } else {
                // Use real API
                try {
                    val response = apiService.getUserByEmail(email)
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        Result.failure(Exception("Failed to get user: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Create new user
     */
    suspend fun createUser(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phoneNumber: String? = null
    ): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val request = CreateUserRequest(email, password, firstName, lastName, phoneNumber)
                val response = apiService.createUser(request)
                
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to create user: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Update user
     */
    suspend fun updateUser(
        id: Long,
        firstName: String? = null,
        lastName: String? = null,
        phoneNumber: String? = null
    ): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val request = UpdateUserRequest(firstName, lastName, phoneNumber)
                val response = apiService.updateUser(id, request)
                
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to update user: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Add loyalty points to user
     */
    suspend fun addLoyaltyPoints(userId: Long, points: Int): Result<User> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                val updatedUser = DummyDataManager.addLoyaltyPoints(points)
                if (updatedUser != null) {
                    Result.success(updatedUser)
                } else {
                    Result.failure(Exception("Failed to add loyalty points"))
                }
            } else {
                // Use real API
                try {
                    val request = AddLoyaltyPointsRequest(points)
                    val response = apiService.addLoyaltyPoints(userId, request)
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        Result.failure(Exception("Failed to add loyalty points: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Verify user email
     */
    suspend fun verifyEmail(userId: Long): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.verifyEmail(userId)
                
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to verify email: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Deactivate user
     */
    suspend fun deactivateUser(userId: Long): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.deactivateUser(userId)
                
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to deactivate user: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Get users by loyalty tier
     */
    suspend fun getUsersByLoyaltyTier(tier: String): Result<List<User>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getUsersByLoyaltyTier(tier)
                
                if (response.isSuccessful) {
                    Result.success(response.body() ?: emptyList())
                } else {
                    Result.failure(Exception("Failed to get users by tier: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Get active users
     */
    suspend fun getActiveUsers(): Result<List<User>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActiveUsers()
                
                if (response.isSuccessful) {
                    Result.success(response.body() ?: emptyList())
                } else {
                    Result.failure(Exception("Failed to get active users: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    // ==================== HEALTH CHECK ====================
    
    /**
     * Health check
     */
    suspend fun healthCheck(): Result<HealthResponse> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                Result.success(DummyDataManager.getDummyHealthResponse())
            } else {
                // Use real API
                try {
                    val response = apiService.healthCheck()
                    
                    if (response.isSuccessful) {
                        Result.success(response.body()!!)
                    } else {
                        Result.failure(Exception("Health check failed: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    /**
     * Test connection
     */
    suspend fun testConnection(): Result<String> {
        return withContext(Dispatchers.IO) {
            if (DummyDataManager.isDummyDataMode()) {
                // Use dummy data for testing
                Result.success("Dummy Data Mode - Connection successful")
            } else {
                // Use real API
                try {
                    val response = apiService.hello()
                    
                    if (response.isSuccessful) {
                        Result.success(response.body() ?: "Connection successful")
                    } else {
                        Result.failure(Exception("Connection test failed: ${response.code()}"))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
} 