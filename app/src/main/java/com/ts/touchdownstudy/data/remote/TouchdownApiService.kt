package com.ts.touchdownstudy.data.remote

import com.ts.touchdownstudy.model.*
import retrofit2.http.*

interface TouchdownApiService {

    @POST("users/")
    suspend fun createUser(@Body request: UserCreateRequest): UserResponse

    @POST("users/{id}/follow/")
    suspend fun followUser(
        @Path("id") id: Int,
        @Body request: FollowRequest
    ): FollowResponse

    @HTTP(method = "DELETE", path = "users/{id}/follow/", hasBody = true)
    suspend fun unfollowUser(
        @Path("id") id: Int,
        @Body request: FollowRequest
    ): FollowResponse

    @POST("sessions/")
    suspend fun startSession(@Body request: StartSessionRequest): SessionResponse

    @POST("sessions/{id}/end/")
    suspend fun endSession(@Path("id") sessionId: Int): SessionResponse

    @GET("users/{id}/table/")
    suspend fun getTable(@Path("id") id: Int): TableResponse

    @GET("users/{id}/leaderboard/")
    suspend fun getLeaderboard(
        @Path("id") id: Int,
        @Query("period") period: String = "today"
    ): LeaderboardResponse

    @GET("users/{id}/stats/")
    suspend fun getUserStats(@Path("id") id: Int): UserStatsResponse
}
