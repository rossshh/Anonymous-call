package com.rosssh.anonymous.data.model

data class UserSession(
    val sessionId: String,
    val displayName: String,
    val gender: String = "any",       // "male", "female", "any"
    val countryCode: String = ""      // ISO country code
)
