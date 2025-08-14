package com.example.redcurtains.model

import com.google.gson.annotations.SerializedName

/**
 * Request model for creating a new user
 */
data class CreateUserRequest(
    @SerializedName("email")
    val email: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("firstName")
    val firstName: String,
    
    @SerializedName("lastName")
    val lastName: String,
    
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null
)

/**
 * Request model for updating a user
 */
data class UpdateUserRequest(
    @SerializedName("firstName")
    val firstName: String? = null,
    
    @SerializedName("lastName")
    val lastName: String? = null,
    
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null
)

/**
 * Request model for adding loyalty points
 */
data class AddLoyaltyPointsRequest(
    @SerializedName("points")
    val points: Int
)

/**
 * Request model for user login
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("rememberMe")
    val rememberMe: Boolean = false
)

/**
 * Request model for user registration
 */
data class RegisterRequest(
    @SerializedName("email")
    val email: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("firstName")
    val firstName: String,
    
    @SerializedName("lastName")
    val lastName: String,
    
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null
)

/**
 * Request model for refreshing token
 */
data class RefreshTokenRequest(
    @SerializedName("refreshToken")
    val refreshToken: String
) 