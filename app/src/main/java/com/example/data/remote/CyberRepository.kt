package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AwarenessTip
import com.example.data.model.CyberAlert
import com.example.data.model.IncidentReport
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResult
import com.example.data.model.SafetyGuide
import com.example.data.model.UserProfile
import com.example.data.seed.CyberSeedEducationalData
import com.example.data.seed.CyberSeedQuizData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CyberRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun checkIsAdmin(userId: String): Boolean {
        val currentUser = auth.currentUser ?: return false
        if (currentUser.uid != userId) return false
        if (currentUser.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && currentUser.isEmailVerified) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(userId).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$userId")
            false
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun isUsernameAvailable(username: String): Result<Boolean> {
        val normalized = username.trim()
        val path = "usernames/$normalized"
        return try {
            requireUserId()
            require(USERNAME_REGEX.matches(normalized)) { "Username must be exactly 5 alphanumeric/underscore characters." }
            val snap = db.collection("usernames").document(normalized).get().await()
            Result.success(!snap.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun registerUserProfile(
        fullName: String,
        username: String,
        email: String,
        mobile: String
    ): Result<Unit> {
        val trimmedName = fullName.trim()
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()
        val trimmedMobile = mobile.trim()
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userPath = "users/$uid"
        return try {
            require(trimmedName.length in 2..100) { "Full name must be between 2 and 100 characters." }
            require(USERNAME_REGEX.matches(trimmedUsername)) { "Username must contain exactly 5 letters, numbers, or underscores." }
            require(trimmedEmail.contains("@") && trimmedEmail.length in 3..150) { "Please enter a valid email address." }
            require(trimmedMobile.length in 7..20) { "Mobile number must be 7 to 20 digits." }

            val usernameRef = db.collection("usernames").document(trimmedUsername)
            if (usernameRef.get().await().exists()) {
                return Result.failure(IllegalStateException("Username '$trimmedUsername' is already taken. Choose another 5-character username."))
            }

            val currentUser = auth.currentUser
            val role = if (currentUser?.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && currentUser?.isEmailVerified == true) {
                "ADMIN"
            } else {
                "USER"
            }

            val batch = db.batch()
            batch.set(
                usernameRef,
                mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("users").document(uid),
                mapOf(
                    "userId" to uid,
                    "fullName" to trimmedName,
                    "username" to trimmedUsername,
                    "email" to trimmedEmail,
                    "mobile" to trimmedMobile,
                    "role" to role,
                    "awarenessScore" to 10L,
                    "completedModules" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        fullName: String,
        mobile: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val trimmedName = fullName.trim()
            val trimmedMobile = mobile.trim()
            require(trimmedName.length in 2..100) { "Full name must be 2–100 characters." }
            require(trimmedMobile.length in 7..20) { "Mobile number must be 7–20 characters." }
            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to trimmedName,
                    "mobile" to trimmedMobile,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markModuleCompleted(
        userId: String,
        moduleId: String,
        currentModules: List<String>,
        currentScore: Long,
        points: Long = 15L
    ): Result<Unit> {
        if (currentModules.contains(moduleId)) return Result.success(Unit)
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user update." }
            val updatedModules = (currentModules + moduleId).distinct().take(30)
            val newScore = (currentScore + points).coerceAtMost(1000L)
            db.collection("users").document(uid).update(
                mapOf(
                    "completedModules" to updatedModules,
                    "awarenessScore" to newScore,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAwarenessTips(isAdmin: Boolean): Flow<List<AwarenessTip>> = flow {
        val uid = requireUserId()
        val path = "awareness_tips"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AwarenessTip::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.priority }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSafetyGuides(isAdmin: Boolean): Flow<List<SafetyGuide>> = flow {
        val uid = requireUserId()
        val path = "safety_guides"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SafetyGuide::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCyberAlerts(isAdmin: Boolean): Flow<List<CyberAlert>> = flow {
        val uid = requireUserId()
        val path = "cyber_alerts"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CyberAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.publishedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeQuizQuestions(isAdmin: Boolean): Flow<List<QuizQuestion>> = flow {
        val uid = requireUserId()
        val path = "quiz_questions"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizQuestion::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserQuizResults(userId: String): Flow<List<QuizResult>> = flow {
        val path = "quiz_results"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.completedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveQuizResult(
        userId: String,
        category: String,
        score: Int,
        totalQuestions: Int,
        currentAwarenessScore: Long?
    ): Result<Unit> {
        val docRef = db.collection("quiz_results").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user quiz write." }
            val safeTotal = totalQuestions.coerceIn(1, 100)
            val safeScore = score.coerceIn(0, safeTotal)
            val percentage = ((safeScore.toDouble() / safeTotal.toDouble()) * 100.0).toInt().coerceIn(0, 100)

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "category" to category.take(60),
                    "score" to safeScore.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "percentage" to percentage.toLong(),
                    "completedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (currentAwarenessScore != null) {
                val bonus = (percentage / 5).toLong().coerceAtLeast(5L)
                val updatedScore = (currentAwarenessScore + bonus).coerceAtMost(1000L)
                db.collection("users").document(uid).update(
                    mapOf(
                        "awarenessScore" to updatedScore,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserIncidentReports(userId: String): Flow<List<IncidentReport>> = flow {
        val path = "incident_reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        IncidentReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitIncidentReport(
        userId: String,
        incidentType: String,
        description: String,
        incidentDate: String,
        financialLoss: String?,
        contactEmail: String?
    ): Result<String> {
        val docRef = db.collection("incident_reports").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user report write." }
            val trimmedType = incidentType.trim()
            val trimmedDesc = description.trim()
            val trimmedDate = incidentDate.trim()
            require(trimmedType.length in 2..80) { "Incident type must be 2–80 characters." }
            require(trimmedDesc.length in 10..2000) { "Description must be 10–2000 characters." }
            require(trimmedDate.length in 4..40) { "Please provide a valid date." }

            val lowerDesc = trimmedDesc.lowercase()
            require(!lowerDesc.contains("upi pin") && !lowerDesc.contains("cvv")) {
                "Never include UPI PIN, CVV, OTP, or banking passwords in an incident report."
            }

            val refCode = "CYB-${(100000..999999).random()}"
            val cleanLoss = financialLoss?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val cleanEmail = contactEmail?.trim()?.takeIf { it.isNotEmpty() }?.take(120)

            val payload = mapOf(
                "referenceCode" to refCode,
                "userId" to uid,
                "incidentType" to trimmedType,
                "description" to trimmedDesc,
                "incidentDate" to trimmedDate,
                "financialLoss" to cleanLoss,
                "contactEmail" to cleanEmail,
                "status" to "Submitted",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(refCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS (Enforced by Firestore Rules isAdmin()) ---

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.awarenessScore }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllIncidentReportsAdmin(): Flow<List<IncidentReport>> = flow {
        val uid = requireUserId()
        val path = "incident_reports"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(
                        IncidentReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateIncidentReportStatusAdmin(
        reportId: String,
        newStatus: String,
        adminNotes: String?
    ): Result<Unit> {
        val path = "incident_reports/$reportId"
        return try {
            requireUserId()
            require(newStatus in listOf("Submitted", "Under Review", "Resolved"))
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanedNotes = adminNotes?.trim()?.take(500)
            if (!cleanedNotes.isNullOrEmpty()) {
                updates["adminNotes"] = cleanedNotes
            }
            db.collection("incident_reports").document(reportId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addAwarenessTipAdmin(title: String, description: String, category: String): Result<Unit> {
        val docRef = db.collection("awareness_tips").document()
        val path = docRef.path
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "description" to description.trim().take(1000),
                    "category" to category.trim().take(60),
                    "priority" to 1L,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addSafetyGuideAdmin(title: String, summary: String, content: String, category: String): Result<Unit> {
        val docRef = db.collection("safety_guides").document()
        val path = docRef.path
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "title" to title.trim().take(150),
                    "summary" to summary.trim().take(300),
                    "content" to content.trim().take(8000),
                    "category" to category.trim().take(60),
                    "readTimeMinutes" to 4L,
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishCyberAlertAdmin(title: String, description: String, severity: String, category: String): Result<Unit> {
        val docRef = db.collection("cyber_alerts").document()
        val path = docRef.path
        return try {
            requireUserId()
            require(severity in listOf("Low", "Medium", "High", "Critical"))
            docRef.set(
                mapOf(
                    "title" to title.trim().take(150),
                    "description" to description.trim().take(1500),
                    "severity" to severity,
                    "category" to category.trim().take(60),
                    "published" to true,
                    "publishedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addQuizQuestionAdmin(
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        category: String
    ): Result<Unit> {
        val docRef = db.collection("quiz_questions").document()
        val path = docRef.path
        return try {
            requireUserId()
            require(options.size == 4 && options.all { it.isNotBlank() })
            require(correctIndex in 0..3)
            docRef.set(
                mapOf(
                    "question" to question.trim().take(500),
                    "options" to options.map { it.trim() },
                    "correctAnswerIndex" to correctIndex.toLong(),
                    "explanation" to explanation.trim().take(600),
                    "category" to category.trim().take(60),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultContentAdmin(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            val batch1 = db.batch()
            CyberSeedEducationalData.defaultAwarenessTips.forEach { tip ->
                batch1.set(
                    db.collection("awareness_tips").document(tip.id),
                    mapOf(
                        "title" to tip.title,
                        "description" to tip.description,
                        "category" to tip.category,
                        "priority" to tip.priority,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            CyberSeedEducationalData.defaultSafetyGuides.forEach { guide ->
                batch1.set(
                    db.collection("safety_guides").document(guide.id),
                    mapOf(
                        "title" to guide.title,
                        "summary" to guide.summary,
                        "content" to guide.content,
                        "category" to guide.category,
                        "readTimeMinutes" to guide.readTimeMinutes,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            CyberSeedEducationalData.defaultCyberAlerts.forEach { alert ->
                batch1.set(
                    db.collection("cyber_alerts").document(alert.id),
                    mapOf(
                        "title" to alert.title,
                        "description" to alert.description,
                        "severity" to alert.severity,
                        "category" to alert.category,
                        "published" to true,
                        "publishedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch1.commit().await()

            val batch2 = db.batch()
            CyberSeedQuizData.defaultQuizQuestions.forEach { q ->
                batch2.set(
                    db.collection("quiz_questions").document(q.id),
                    mapOf(
                        "question" to q.question,
                        "options" to q.options,
                        "correctAnswerIndex" to q.correctAnswerIndex,
                        "explanation" to q.explanation,
                        "category" to q.category,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch2.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedDefaultContentAdmin")
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "kishannkishann14@gmail.com"
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{5}$")
    }
}
