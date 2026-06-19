package com.example.phoneaway.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhoneAwayDao {

    // Sessions
    @Insert
    suspend fun insertSession(session: PhoneAwaySession): Long

    @Query("UPDATE phone_away_sessions SET endTime = :endTime, durationSeconds = (:endTime - startTime) / 1000 WHERE id = :id")
    suspend fun endSession(id: Long, endTime: Long)

    @Query("UPDATE phone_away_sessions SET category = :category WHERE id = :id")
    suspend fun updateSessionCategory(id: Long, category: String)

    @Query("UPDATE phone_away_sessions SET startTime = :newStartTime, endTime = null, durationSeconds = null WHERE id = :id")
    suspend fun resumeSession(id: Long, newStartTime: Long)

    @Query("SELECT * FROM phone_away_sessions WHERE endTime IS NOT NULL ORDER BY startTime DESC")
    fun getAllCompletedSessions(): Flow<List<PhoneAwaySession>>

    @Query("SELECT * FROM phone_away_sessions WHERE endTime IS NOT NULL ORDER BY startTime DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 10): Flow<List<PhoneAwaySession>>

    @Query("SELECT SUM(durationSeconds) FROM phone_away_sessions WHERE startTime >= :since AND endTime IS NOT NULL AND (:category = 'GENERAL' OR UPPER(category) = UPPER(:category))")
    fun getTotalDurationSince(since: Long, category: String): Flow<Long?>

    @Query("SELECT COUNT(*) FROM phone_away_sessions WHERE startTime >= :since AND endTime IS NOT NULL AND (:category = 'GENERAL' OR UPPER(category) = UPPER(:category))")
    fun getSessionCountSince(since: Long, category: String): Flow<Int>

    @Query("SELECT MAX(durationSeconds) FROM phone_away_sessions WHERE startTime >= :since AND endTime IS NOT NULL AND (:category = 'GENERAL' OR UPPER(category) = UPPER(:category))")
    fun getLongestSessionSince(since: Long, category: String): Flow<Long?>

    @Query("SELECT * FROM phone_away_sessions WHERE endTime IS NOT NULL ORDER BY startTime DESC LIMIT 1")
    fun getLastCompletedSession(): Flow<PhoneAwaySession?>

    @Query("DELETE FROM phone_away_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    // Goals
    @Insert
    suspend fun insertGoal(goal: UserGoal): Long

    @Update
    suspend fun updateGoal(goal: UserGoal)

    @Query("SELECT * FROM user_goals WHERE isActive = 1 LIMIT 1")
    fun getActiveGoal(): Flow<UserGoal?>

    @Query("UPDATE user_goals SET isActive = 0")
    suspend fun deactivateAllGoals()

    // Phone Use Sessions & App Usage
    @Insert
    suspend fun insertUseSession(session: PhoneUseSession): Long

    @Insert
    suspend fun insertAppUsageDetails(details: List<AppUsageDetail>)

    @Query("SELECT * FROM phone_use_sessions ORDER BY startTime DESC")
    fun getAllUseSessions(): Flow<List<PhoneUseSession>>

    @Query("SELECT packageName, appName, SUM(durationSeconds) as durationSeconds FROM app_usage_details GROUP BY packageName, appName ORDER BY durationSeconds DESC")
    fun getAggregateAppUsage(): Flow<List<AppUsageAggregate>>
}
