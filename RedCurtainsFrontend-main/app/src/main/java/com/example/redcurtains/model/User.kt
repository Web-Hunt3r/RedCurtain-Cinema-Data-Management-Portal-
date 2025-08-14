package com.example.redcurtains.model

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

/**
 * User data model matching the backend User entity
 */
data class User(
    @SerializedName("id")
    val id: Long? = null,
    
    @SerializedName("email")
    val email: String,
    
    @SerializedName("firstName")
    val firstName: String,
    
    @SerializedName("lastName")
    val lastName: String,
    
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerializedName("isActive")
    val isActive: Boolean = true,
    
    @SerializedName("emailVerified")
    val emailVerified: Boolean = false,
    
    @SerializedName("createdAt")
    val createdAt: LocalDateTime? = null,
    
    @SerializedName("updatedAt")
    val updatedAt: LocalDateTime? = null,
    
    @SerializedName("lastLoginAt")
    val lastLoginAt: LocalDateTime? = null,
    
    @SerializedName("loyaltyPoints")
    val loyaltyPoints: Int = 0,
    
    @SerializedName("loyaltyTier")
    val loyaltyTier: LoyaltyTier = LoyaltyTier.BRONZE
) {
    /**
     * Get full name
     */
    fun getFullName(): String = "$firstName $lastName"
    
    /**
     * Check if user is premium
     */
    fun isPremium(): Boolean = loyaltyTier == LoyaltyTier.PLATINUM || loyaltyTier == LoyaltyTier.GOLD
}

/**
 * Loyalty tier enum matching the backend
 */
enum class LoyaltyTier(val displayName: String, val minPoints: Int) {
    @SerializedName("BRONZE")
    BRONZE("Bronze", 0),
    
    @SerializedName("SILVER")
    SILVER("Silver", 100),
    
    @SerializedName("GOLD")
    GOLD("Gold", 500),
    
    @SerializedName("PLATINUM")
    PLATINUM("Platinum", 1000)
} 