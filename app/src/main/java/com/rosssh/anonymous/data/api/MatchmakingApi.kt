package com.rosssh.anonymous.data.api

import com.rosssh.anonymous.data.model.MatchResult
import com.rosssh.anonymous.data.model.ReportRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MatchmakingApi {

    @POST("api/match/join")
    suspend fun joinQueue(
        @Query("sessionId") sessionId: String,
        @Query("displayName") displayName: String,
        @Query("gender") gender: String = "any",
        @Query("preferredGender") preferredGender: String = "any",
        @Query("countryCode") countryCode: String = ""
    ): Response<MatchResult>

    @POST("api/match/leave")
    suspend fun leaveQueue(
        @Query("sessionId") sessionId: String
    ): Response<Unit>

    @POST("api/match/next")
    suspend fun skipAndRequeue(
        @Query("sessionId") sessionId: String,
        @Query("currentRoom") currentRoom: String
    ): Response<MatchResult>

    @POST("api/report")
    suspend fun reportUser(
        @Body report: ReportRequest
    ): Response<Unit>

    @GET("api/match/status")
    suspend fun getOnlineCount(): Response<OnlineStatusResponse>
}

data class OnlineStatusResponse(
    val onlineCount: Int,
    val queueCount: Int
)
