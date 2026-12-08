package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val mobile: String = "",
    val role: String = "USER",
    val awarenessScore: Long = 0L,
    val completedModules: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AwarenessTip(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "General",
    val priority: Long = 1L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyGuide(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val category: String = "General",
    val readTimeMinutes: Long = 4L,
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CyberAlert(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val severity: String = "High",
    val category: String = "Fraud Alert",
    val published: Boolean = true,
    @ServerTimestamp val publishedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val question: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctAnswerIndex: Long = 0L,
    val explanation: String = "",
    val category: String = "Cyber Safety",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "All Modules",
    val score: Long = 0L,
    val totalQuestions: Long = 10L,
    val percentage: Long = 0L,
    @ServerTimestamp val completedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IncidentReport(
    @DocumentId val id: String = "",
    val referenceCode: String = "",
    val userId: String = "",
    val incidentType: String = "",
    val description: String = "",
    val incidentDate: String = "",
    val financialLoss: String = "",
    val contactEmail: String = "",
    val status: String = "Submitted",
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
