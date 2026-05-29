package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val department: String,
    val jobTypeCategory: String, // SSC, UPSC, Railway, Banking, Police, state_gov, Talati, Clerk, Forest, etc.
    val vacancyCount: Int,
    val qualification: String, // 10th Pass, 12th Pass, Graduation, Post-Graduation, B.Com, B.Sc, B.Tech
    val ageLimitMin: Int = 18,
    val ageLimitMax: Int,
    val lastDate: String, // Year-Month-Day
    val examDate: String,
    val applyUrl: String,
    val pdfUrl: String,
    val state: String = "All India", // "All India" or specific state like "Gujarat", "Maharashtra"
    val isRecommended: Boolean = false,
    val description: String = ""
)

@Entity(tableName = "current_affairs")
data class CurrentAffairs(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val summary: String,
    val category: String, // National, Economy, Science, Sports, World
    val date: String,
    val content: String
)

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobTitle: String,
    val eventType: String, // "Exam Date", "Admit Card Out", "Result Declared", "Deadline"
    val date: String, // Year-Month-Day
    val department: String
)

@Entity(tableName = "mock_tests")
data class MockTest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val examName: String, // SSC, Banking, etc.
    val title: String,
    val totalQuestions: Int,
    val durationMinutes: Int,
    val isPremium: Boolean = false
)

data class ChatMessage(
    val id: String,
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Only 1 profile stored
    val age: Int = 22,
    val education: String = "Graduation",
    val state: String = "Gujarat",
    val category: String = "General", // General, OBC, SC, ST
    val gender: String = "Female",
    val isPremium: Boolean = false,
    val onboardingCompleted: Boolean = false
)
