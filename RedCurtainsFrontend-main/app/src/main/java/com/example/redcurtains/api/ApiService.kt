package com.example.redcurtains.api

import com.example.redcurtains.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * API Service interface for communicating with the Red Curtains backend
 * All endpoints match the UserController in the Spring Boot backend
 */
interface ApiService {
    
    // ==================== USER MANAGEMENT ====================
    
    /**
     * Get all users
     */
    @GET("api/users")
    suspend fun getAllUsers(): Response<List<User>>
    
    /**
     * Get user by ID
     */
    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): Response<User>
    
    /**
     * Get user by email
     */
    @GET("api/users/email/{email}")
    suspend fun getUserByEmail(@Path("email") email: String): Response<User>
    
    /**
     * Create a new user
     */
    @POST("api/users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<User>
    
    /**
     * Update user
     */
    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: UpdateUserRequest
    ): Response<User>
    
    /**
     * Add loyalty points to user
     */
    @PUT("api/users/{id}/loyalty-points")
    suspend fun addLoyaltyPoints(
        @Path("id") id: Long,
        @Body request: AddLoyaltyPointsRequest
    ): Response<User>
    
    /**
     * Verify user email
     */
    @PUT("api/users/{id}/verify-email")
    suspend fun verifyEmail(@Path("id") id: Long): Response<User>
    
    /**
     * Deactivate user
     */
    @PUT("api/users/{id}/deactivate")
    suspend fun deactivateUser(@Path("id") id: Long): Response<User>
    
    /**
     * Get users by loyalty tier
     */
    @GET("api/users/loyalty-tier/{tier}")
    suspend fun getUsersByLoyaltyTier(@Path("tier") tier: String): Response<List<User>>
    
    /**
     * Get active users
     */
    @GET("api/users/active")
    suspend fun getActiveUsers(): Response<List<User>>
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * User login
     */
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    /**
     * User registration
     */
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    /**
     * Refresh token
     */
    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponse>
    
    /**
     * Logout
     */
    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Unit>
    
    // ==================== HEALTH CHECK ====================
    
    /**
     * Health check endpoint
     */
    @GET("api/health")
    suspend fun healthCheck(): Response<HealthResponse>
    
    /**
     * Hello endpoint (for testing)
     */
    @GET("hello")
    suspend fun hello(): Response<String>
} 