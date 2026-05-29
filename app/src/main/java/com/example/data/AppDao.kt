package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Jobs ---
    @Query("SELECT * FROM jobs ORDER BY lastDate ASC")
    fun getAllJobs(): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE isRecommended = 1 ORDER BY lastDate ASC")
    fun getRecommendedJobs(): Flow<List<Job>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: Job)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<Job>)

    @Delete
    suspend fun deleteJob(job: Job)

    @Query("DELETE FROM jobs WHERE id = :jobId")
    suspend fun deleteJobById(jobId: Int)

    // --- Current Affairs ---
    @Query("SELECT * FROM current_affairs ORDER BY date DESC")
    fun getAllCurrentAffairs(): Flow<List<CurrentAffairs>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrentAffairs(currentAffairs: List<CurrentAffairs>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleCurrentAffairs(item: CurrentAffairs)

    @Query("DELETE FROM current_affairs WHERE id = :id")
    suspend fun deleteCurrentAffairsById(id: Int)

    // --- Calendar Events ---
    @Query("SELECT * FROM calendar_events ORDER BY date ASC")
    fun getAllCalendarEvents(): Flow<List<CalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarEvents(events: List<CalendarEvent>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleCalendarEvent(event: CalendarEvent)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteCalendarEventById(id: Int)

    // --- Mock Tests ---
    @Query("SELECT * FROM mock_tests ORDER BY totalQuestions DESC")
    fun getAllMockTests(): Flow<List<MockTest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTests(tests: List<MockTest>)

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)
}
