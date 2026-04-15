package com.rosssh.anonymous.data.model

/**
 * User preferences for matchmaking filters and app behavior.
 */
data class UserPreferences(
    val gender: String = "any",           // "male", "female", "any"
    val preferredGender: String = "any",  // "male", "female", "any"
    val countryCode: String = "",         // ISO country code, empty = any
    val autoCameraOn: Boolean = true,
    val autoMicOn: Boolean = true,
    val agreedToTerms: Boolean = false
)
