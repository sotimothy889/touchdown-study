package com.ts.touchdownstudy.data.repository

import com.ts.touchdownstudy.data.remote.TouchdownApiService
import com.ts.touchdownstudy.data.remote.UserManager
import com.ts.touchdownstudy.model.*
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepository @Inject constructor(
    private val apiService: TouchdownApiService,
    private val userManager: UserManager
) {
    val currentUserId: Int
        get() = userManager.userId

    val currentUsername: String?
        get() = userManager.username

    val activeSessionId: Int?
        get() = userManager.activeSessionId

    val themeIndexState: StateFlow<Int>
        get() = userManager.themeIndexState

    val selectedThemeIndex: Int
        get() = userManager.selectedThemeIndex

    fun setThemeIndex(index: Int) {
        userManager.selectedThemeIndex = index
    }

    fun formatMinutesToHoursAndMins(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (hours > 0) {
            "${hours}h ${mins}m"
        } else {
            "${mins}m"
        }
    }

    fun parseTimestampToString(timestamp: Long?): String {
        if (timestamp == null || timestamp == 0L) return "N/A"
        val instant = if (timestamp > 10_000_000_000L) {
            java.time.Instant.ofEpochMilli(timestamp)
        } else {
            java.time.Instant.ofEpochSecond(timestamp)
        }
        val zonedDateTime = instant.atZone(java.time.ZoneId.systemDefault())
        val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a")
        return zonedDateTime.format(formatter)
    }

    data class ChartModel(
        val yAxisLabels: List<Int>,
        val bars: List<BarItem>
    )

    data class BarItem(
        val day: String,
        val heightFraction: Float,
        val minutesFormatted: String
    )

    fun calculateChartData(last7Days: List<DayStat>): ChartModel {
        val maxMinutes = last7Days.maxOfOrNull { it.minutes } ?: 0
        val maxHours = maxOf(1, kotlin.math.ceil(maxMinutes / 60.0).toInt())

        // 2 divisions on vertical axis: maxHours and 0
        val yAxisLabels = listOf(maxHours, 0)

        val bars = last7Days.map { dayStat ->
            val fraction = if (maxHours > 0) {
                (dayStat.minutes.toFloat() / (maxHours * 60f)).coerceIn(0f, 1f)
            } else 0f
            BarItem(
                day = dayStat.day.takeLast(5),
                heightFraction = fraction,
                minutesFormatted = formatMinutesToHoursAndMins(dayStat.minutes)
            )
        }

        return ChartModel(
            yAxisLabels = yAxisLabels,
            bars = bars
        )
    }

    suspend fun createUser(username: String): UserResponse {
        val response = apiService.createUser(UserCreateRequest(username))
        // TODO delete dummy data
        // val response = UserResponse(id = 1, username = username)
        userManager.userId = response.id
        userManager.username = response.username
        return response
    }

    // FIXME: Use dummy data for testing sign-up bypass
    fun saveDummyUser(username: String) {
        userManager.userId = 1
        userManager.username = username
    }

    suspend fun followUser(username: String): FollowResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        return apiService.followUser(userId, FollowRequest(username))
        // TODO delete dummy data
        // return FollowResponse(followerId = userId, followedId = 9, username = username)
    }

    suspend fun unfollowUser(username: String): FollowResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        return apiService.unfollowUser(userId, FollowRequest(username))
        // TODO delete dummy data
        // return FollowResponse(followerId = userId, followedId = 9, username = username)
    }

    suspend fun startSession(subject: String?, note: String?): SessionResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        val response = apiService.startSession(StartSessionRequest(userId, subject, note))
        // TODO delete dummy data
        // val response = SessionResponse(id = 42, userId = userId, subject = subject, note = note, status = "active", startedAt = 1733079000L, endedAt = null, minutes = 0)
        userManager.activeSessionId = response.id
        return response
    }

    suspend fun endSession(sessionId: Int): SessionResponse {
        val response = apiService.endSession(sessionId)
        // TODO delete dummy data
        // val response = SessionResponse(id = sessionId, userId = currentUserId, subject = "ECON 2801", note = "pset 6, Olin", status = "ended", startedAt = 1733079000L, endedAt = 1733084100L, minutes = 65)
        userManager.activeSessionId = null
        return response
    }

    suspend fun getTable(): TableResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        return apiService.getTable(userId)
        // TODO delete dummy data
        /* return TableResponse(
            me = SeatUser(id = userId, username = currentUsername ?: "dylan", status = "idle", subject = null, note = null, startedAt = null, minutesToday = 138),
            seats = listOf(
                SeatUser(2, "alex", "studying", "CS 2110", "A3 debugging, send help", 1733076120L, 160),
                SeatUser(5, "ben", "idle", null, null, null, 130),
                SeatUser(7, "maya", "not_today", null, null, null, 0)
            ),
            studyingCount = 3,
            followingCount = 7,
            extraStudying = 0
        ) */
    }

    suspend fun getLeaderboard(period: String = "today"): LeaderboardResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        return apiService.getLeaderboard(userId, period)
        // TODO delete dummy data
        /* return LeaderboardResponse(
            period = period,
            rankings = listOf(
                LeaderboardRankingItem(1, 2, "alex", 160),
                LeaderboardRankingItem(2, userId, currentUsername ?: "dylan", 138),
                LeaderboardRankingItem(3, 5, "ben", 130)
            )
        ) */
    }

    suspend fun getUserStats(): UserStatsResponse {
        val userId = userManager.userId
        require(userId != -1) { "User ID not found" }
        return apiService.getUserStats(userId)
        // TODO delete dummy data
        /* return UserStatsResponse(
            todayMinutes = 138,
            weekMinutes = 863,
            streakDays = 5,
            last7Days = listOf(
                DayStat("2026-11-25", 95),
                DayStat("2026-11-26", 140),
                DayStat("2026-11-27", 60),
                DayStat("2026-11-28", 0),
                DayStat("2026-11-29", 180),
                DayStat("2026-11-30", 210),
                DayStat("2026-12-01", 138)
            ),
            recentSessions = listOf(
                SessionResponse(41, userId, "ECON 2801", "pset 6, Olin", "ended", 1733079000L, 1733084100L, 85)
            )
        ) */
    }
}
