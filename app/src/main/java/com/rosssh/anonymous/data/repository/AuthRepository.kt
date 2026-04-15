package com.rosssh.anonymous.data.repository

import com.rosssh.anonymous.data.model.UserSession
import kotlin.random.Random

class AuthRepository {

    private var currentSession: UserSession? = null

    /**
     * Creates an anonymous session with a random display name.
     * In production, this would use Firebase Anonymous Auth.
     * Currently uses a local session for development without google-services.json.
     */
    suspend fun signInAnonymously(): Result<UserSession> {
        return try {
            // Generate a random session ID and display name
            val sessionId = "session_${System.currentTimeMillis()}_${Random.nextInt(10000)}"
            val displayName = "User${Random.nextInt(1000, 9999)}"

            val session = UserSession(
                sessionId = sessionId,
                displayName = displayName
            )
            currentSession = session

            // TODO: Replace with Firebase Anonymous Auth when google-services.json is added:
            // val authResult = Firebase.auth.signInAnonymously().await()
            // val uid = authResult.user?.uid ?: throw Exception("Auth failed")
            // val session = UserSession(sessionId = uid, displayName = "User${uid.takeLast(4)}")

            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentSession(): UserSession? = currentSession

    fun signOut() {
        currentSession = null
        // TODO: Firebase.auth.signOut()
    }
}
