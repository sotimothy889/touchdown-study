package com.ts.touchdownstudy.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserCreateRequest(
    val username: String
)

@Serializable
data class UserResponse(
    val id: Int,
    val username: String
)

@Serializable
data class FollowRequest(
    val username: String
)

@Serializable
data class FollowResponse(
    @SerialName("follower_id") val followerId: Int,
    @SerialName("followed_id") val followedId: Int,
    val username: String
)

@Serializable
data class StartSessionRequest(
    @SerialName("user_id") val userId: Int,
    val subject: String? = null,
    val note: String? = null
)

@Serializable
data class SessionResponse(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    val subject: String? = null,
    val note: String? = null,
    val status: String, // "active" or "ended"
    @SerialName("started_at") val startedAt: String,
    @SerialName("ended_at") val endedAt: String? = null,
    val minutes: Int
)

@Serializable
data class SeatUser(
    val id: Int,
    val username: String,
    val status: String, // "studying", "idle", "not_today"
    val subject: String? = null,
    val note: String? = null,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("minutes_today") val minutesToday: Int
)

@Serializable
data class TableResponse(
    val me: SeatUser,
    val seats: List<SeatUser>,
    @SerialName("studying_count") val studyingCount: Int,
    @SerialName("following_count") val followingCount: Int,
    @SerialName("extra_studying") val extraStudying: Int
)

@Serializable
data class LeaderboardRankingItem(
    val rank: Int,
    val id: Int,
    val username: String,
    val minutes: Int,
    val studying: Boolean
)

@Serializable
data class LeaderboardEntry(
    val userId: String = "",
    val username: String,
    val studyTimeSeconds: Int,
    val rank: Int
)

@Serializable
data class LeaderboardResponse(
    val period: String, // "today" or "week"
    val rankings: List<LeaderboardRankingItem>
)

@Serializable
data class DayStat(
    val day: String,
    val minutes: Int
)

@Serializable
data class UserStatsResponse(
    @SerialName("today_minutes") val todayMinutes: Int,
    @SerialName("week_minutes") val weekMinutes: Int,
    @SerialName("streak_days") val streakDays: Int,
    @SerialName("last_7_days") val last7Days: List<DayStat>,
    @SerialName("recent_sessions") val recentSessions: List<SessionResponse>
)
