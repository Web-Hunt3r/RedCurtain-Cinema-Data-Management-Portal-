package com.example.redcurtains.data

import com.example.redcurtains.model.*
import java.time.LocalDateTime

/**
 * Dummy Data Manager for testing mode
 * Toggle USE_DUMMY_DATA to switch between real API and dummy data
 */
object DummyDataManager {
    
    // ==================== CONFIGURATION ====================
    
    /**
     * Runtime flag for switching between dummy data and real API
     * Can be changed via UI toggle
     */
    private var USE_DUMMY_DATA = true
    
    // ==================== DUMMY DATA STORAGE ====================
    
    private val dummyUsers = mutableListOf<User>()
    private var currentUser: User? = null
    private val dummyPolls = mutableListOf<DummyPoll>()
    private val dummyRewards = mutableListOf<DummyReward>()
    
    // ==================== INITIALIZATION ====================
    
    init {
        if (USE_DUMMY_DATA) {
            setupDummyData()
        }
    }
    
    private fun setupDummyData() {
        // Setup dummy users
        dummyUsers.addAll(listOf(
            User(
                id = 1L,
                email = "john.doe@example.com",
                firstName = "John",
                lastName = "Doe",
                phoneNumber = "+1234567890",
                loyaltyPoints = 750,
                loyaltyTier = LoyaltyTier.GOLD
            ),
            User(
                id = 2L,
                email = "jane.smith@example.com",
                firstName = "Jane",
                lastName = "Smith",
                phoneNumber = "+1987654321",
                loyaltyPoints = 1200,
                loyaltyTier = LoyaltyTier.PLATINUM
            ),
            User(
                id = 3L,
                email = "mike.wilson@example.com",
                firstName = "Mike",
                lastName = "Wilson",
                phoneNumber = "+1555123456",
                loyaltyPoints = 250,
                loyaltyTier = LoyaltyTier.SILVER
            )
        ))
        
        // Setup dummy polls
        dummyPolls.addAll(listOf(
            DummyPoll(
                id = 1L,
                question = "Which movie are you most excited to see this week?",
                options = listOf("The Last Frontier", "Echoes of the Past", "Starlight Symphony", "Crimson Tide"),
                votes = mapOf("The Last Frontier" to 45, "Echoes of the Past" to 32, "Starlight Symphony" to 28, "Crimson Tide" to 15),
                category = "Action",
                isActive = true
            ),
            DummyPoll(
                id = 2L,
                question = "What's your favorite movie genre?",
                options = listOf("Action", "Comedy", "Drama", "Sci-Fi", "Thriller"),
                votes = mapOf("Action" to 120, "Comedy" to 95, "Drama" to 78, "Sci-Fi" to 65, "Thriller" to 52),
                category = "General",
                isActive = true
            )
        ))
        
        // Setup dummy rewards
        dummyRewards.addAll(listOf(
            DummyReward(
                id = 1L,
                name = "Free Popcorn",
                description = "Enjoy a free medium popcorn with any movie ticket purchase",
                pointsRequired = 100,
                isAvailable = true
            ),
            DummyReward(
                id = 2L,
                name = "Free Soda",
                description = "Get a free medium soda with any movie ticket",
                pointsRequired = 150,
                isAvailable = true
            ),
            DummyReward(
                id = 3L,
                name = "20% Off Ticket",
                description = "Get 20% off on your next movie ticket",
                pointsRequired = 300,
                isAvailable = true
            ),
            DummyReward(
                id = 4L,
                name = "VIP Seating",
                description = "Upgrade to premium seating for your next movie",
                pointsRequired = 500,
                isAvailable = false
            )
        ))
    }
    
    // ==================== PUBLIC METHODS ====================
    
    /**
     * Check if dummy data mode is enabled
     */
    fun isDummyDataMode(): Boolean = USE_DUMMY_DATA
    
    /**
     * Set dummy data mode (can be called from UI)
     */
    fun setDummyDataMode(enabled: Boolean) {
        USE_DUMMY_DATA = enabled
    }
    
    /**
     * Toggle dummy data mode
     */
    fun toggleDummyDataMode(): Boolean {
        USE_DUMMY_DATA = !USE_DUMMY_DATA
        return USE_DUMMY_DATA
    }
    
    /**
     * Get dummy authentication response
     */
    fun getDummyAuthResponse(email: String, password: String, isLogin: Boolean = true): AuthResponse {
        // In Development Mode, accept any email/password combination
        if (USE_DUMMY_DATA) {
            // Check if user already exists in dummy data
            val existingUser = dummyUsers.find { it.email == email }
            
            val user = if (existingUser != null) {
                // Use existing user
                existingUser
            } else {
                // Create new user with provided email
                val newUser = User(
                    id = (dummyUsers.size + 1).toLong(),
                    email = email,
                    firstName = email.split("@").firstOrNull()?.capitalize() ?: "User",
                    lastName = "Doe",
                    phoneNumber = "+1234567890",
                    loyaltyPoints = 100, // Start with some points
                    loyaltyTier = LoyaltyTier.BRONZE
                )
                // Add to dummy users list
                dummyUsers.add(newUser)
                newUser
            }
            
            currentUser = user
            return AuthResponse(
                success = true,
                message = if (isLogin) "Login successful (Development Mode)" else "Registration successful (Development Mode)",
                token = "dummy_jwt_token_${user.id}",
                refreshToken = "dummy_refresh_token_${user.id}",
                user = user,
                expiresIn = 3600L
            )
        } else {
            // Fallback to original logic for production mode
            val user = dummyUsers.find { it.email == email }
            
            return if (user != null && (password == "password123" || isLogin)) {
                currentUser = user
                AuthResponse(
                    success = true,
                    message = if (isLogin) "Login successful" else "Registration successful",
                    token = "dummy_jwt_token_${user.id}",
                    refreshToken = "dummy_refresh_token_${user.id}",
                    user = user,
                    expiresIn = 3600L
                )
            } else {
                AuthResponse(
                    success = false,
                    message = if (isLogin) "Invalid email or password" else "Email already exists",
                    user = null
                )
            }
        }
    }
    
    /**
     * Get dummy user by email
     */
    fun getDummyUserByEmail(email: String): User? {
        return dummyUsers.find { it.email == email }
    }
    
    /**
     * Get dummy user by ID
     */
    fun getDummyUserById(id: Long): User? {
        return dummyUsers.find { it.id == id }
    }
    
    /**
     * Get all dummy users
     */
    fun getAllDummyUsers(): List<User> {
        return dummyUsers.toList()
    }
    
    /**
     * Get current logged in user
     */
    fun getCurrentUser(): User? = currentUser
    
    /**
     * Set current user
     */
    fun setCurrentUser(user: User?) {
        currentUser = user
    }
    
    /**
     * Get dummy polls
     */
    fun getDummyPolls(): List<DummyPoll> {
        return dummyPolls.toList()
    }
    
    /**
     * Get dummy rewards
     */
    fun getDummyRewards(): List<DummyReward> {
        return dummyRewards.toList()
    }
    
    /**
     * Add loyalty points to current user
     */
    fun addLoyaltyPoints(points: Int): User? {
        currentUser?.let { user ->
            val updatedUser = user.copy(
                loyaltyPoints = user.loyaltyPoints + points,
                loyaltyTier = calculateLoyaltyTier(user.loyaltyPoints + points)
            )
            currentUser = updatedUser
            
            // Update in dummy users list
            val index = dummyUsers.indexOfFirst { it.id == user.id }
            if (index != -1) {
                dummyUsers[index] = updatedUser
            }
            
            return updatedUser
        }
        return null
    }
    
    /**
     * Vote in a poll
     */
    fun voteInPoll(pollId: Long, option: String): Boolean {
        val poll = dummyPolls.find { it.id == pollId }
        poll?.let {
            val currentVotes = it.votes.toMutableMap()
            currentVotes[option] = (currentVotes[option] ?: 0) + 1
            
            val updatedPoll = it.copy(votes = currentVotes)
            val index = dummyPolls.indexOfFirst { p -> p.id == pollId }
            if (index != -1) {
                dummyPolls[index] = updatedPoll
                return true
            }
        }
        return false
    }
    
    /**
     * Get dummy health response
     */
    fun getDummyHealthResponse(): HealthResponse {
        return HealthResponse(
            status = "UP",
            timestamp = LocalDateTime.now().toString(),
            version = "1.0.0",
            database = "Dummy Data Mode"
        )
    }
    
    // ==================== PRIVATE HELPER METHODS ====================
    
    private fun calculateLoyaltyTier(points: Int): LoyaltyTier {
        return when {
            points >= 1000 -> LoyaltyTier.PLATINUM
            points >= 500 -> LoyaltyTier.GOLD
            points >= 100 -> LoyaltyTier.SILVER
            else -> LoyaltyTier.BRONZE
        }
    }
}

// ==================== DUMMY DATA MODELS ====================

/**
 * Dummy poll model
 */
data class DummyPoll(
    val id: Long,
    val question: String,
    val options: List<String>,
    val votes: Map<String, Int>,
    val category: String,
    val isActive: Boolean
)

/**
 * Dummy reward model
 */
data class DummyReward(
    val id: Long,
    val name: String,
    val description: String,
    val pointsRequired: Int,
    val isAvailable: Boolean
) 