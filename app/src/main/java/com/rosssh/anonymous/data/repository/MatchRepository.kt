package com.rosssh.anonymous.data.repository

import com.rosssh.anonymous.data.api.MatchmakingApi
import com.rosssh.anonymous.data.api.RetrofitClient
import com.rosssh.anonymous.data.model.MatchResult
import com.rosssh.anonymous.data.model.ReportRequest

class MatchRepository(
    private val api: MatchmakingApi = RetrofitClient.matchmakingApi
) {

    suspend fun joinQueue(
        sessionId: String,
        displayName: String,
        gender: String = "any",
        preferredGender: String = "any",
        countryCode: String = ""
    ): Result<MatchResult> {
        return try {
            val response = api.joinQueue(sessionId, displayName, gender, preferredGender, countryCode)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to join queue: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveQueue(sessionId: String): Result<Unit> {
        return try {
            val response = api.leaveQueue(sessionId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to leave queue: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun skipAndRequeue(sessionId: String, currentRoom: String): Result<MatchResult> {
        return try {
            val response = api.skipAndRequeue(sessionId, currentRoom)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to skip: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reportUser(report: ReportRequest): Result<Unit> {
        return try {
            val response = api.reportUser(report)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to report: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOnlineCount(): Int {
        return try {
            val response = api.getOnlineCount()
            if (response.isSuccessful) {
                response.body()?.onlineCount ?: 0
            } else 0
        } catch (e: Exception) {
            0
        }
    }
}
