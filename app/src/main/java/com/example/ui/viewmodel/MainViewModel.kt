package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CachedGuideEntity
import com.example.data.local.CachedTipEntity
import com.example.data.local.CyberLocalDao
import com.example.data.local.LocalQuizHistoryEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.model.AwarenessTip
import com.example.data.model.CyberAlert
import com.example.data.model.IncidentReport
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResult
import com.example.data.model.SafetyGuide
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.CyberRepository
import com.example.data.seed.CyberSeedEducationalData
import com.example.data.seed.CyberSeedQuizData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: CyberRepository,
    private val localDao: CyberLocalDao,
    private val preferencesManager: PreferencesManager,
    val currentUserId: String
) : ViewModel() {

    private val _isAdminVerified = MutableStateFlow(false)
    val isAdminVerified: StateFlow<Boolean> = _isAdminVerified.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserPreferences())

    init {
        viewModelScope.launch {
            _isAdminVerified.value = repository.checkIsAdmin(currentUserId)
        }
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load profile")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val awarenessTips: StateFlow<List<AwarenessTip>> = isAdminVerified
        .flatMapLatest { admin ->
            repository.observeAwarenessTips(admin)
                .onEach { tips ->
                    if (tips.isNotEmpty()) {
                        localDao.insertTips(
                            tips.map {
                                CachedTipEntity(it.id, it.title, it.description, it.category, it.priority.toInt())
                            }
                        )
                    }
                }
                .map { tips -> tips.ifEmpty { CyberSeedEducationalData.defaultAwarenessTips } }
                .catch { error ->
                    val firestoreError = unwrapFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Using local/seed tips fallback: ${firestoreError?.message ?: error.message}")
                    emit(CyberSeedEducationalData.defaultAwarenessTips)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CyberSeedEducationalData.defaultAwarenessTips)

    val safetyGuides: StateFlow<List<SafetyGuide>> = isAdminVerified
        .flatMapLatest { admin ->
            repository.observeSafetyGuides(admin)
                .onEach { guides ->
                    if (guides.isNotEmpty()) {
                        localDao.insertGuides(
                            guides.map {
                                CachedGuideEntity(it.id, it.title, it.summary, it.content, it.category, it.readTimeMinutes.toInt())
                            }
                        )
                    }
                }
                .map { guides -> guides.ifEmpty { CyberSeedEducationalData.defaultSafetyGuides } }
                .catch { error ->
                    val firestoreError = unwrapFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Using local/seed guides fallback: ${firestoreError?.message ?: error.message}")
                    emit(CyberSeedEducationalData.defaultSafetyGuides)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CyberSeedEducationalData.defaultSafetyGuides)

    val cyberAlerts: StateFlow<List<CyberAlert>> = isAdminVerified
        .flatMapLatest { admin ->
            repository.observeCyberAlerts(admin)
                .map { alerts -> alerts.ifEmpty { CyberSeedEducationalData.defaultCyberAlerts } }
                .catch { error ->
                    val firestoreError = unwrapFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Using default alerts fallback: ${firestoreError?.message ?: error.message}")
                    emit(CyberSeedEducationalData.defaultCyberAlerts)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CyberSeedEducationalData.defaultCyberAlerts)

    val quizQuestions: StateFlow<List<QuizQuestion>> = isAdminVerified
        .flatMapLatest { admin ->
            repository.observeQuizQuestions(admin)
                .map { questions ->
                    if (questions.size >= 50) questions else CyberSeedQuizData.defaultQuizQuestions + questions
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Using 55-question seed bank: ${firestoreError?.message ?: error.message}")
                    emit(CyberSeedQuizData.defaultQuizQuestions)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CyberSeedQuizData.defaultQuizQuestions)

    val quizResultsState: StateFlow<UiState<List<QuizResult>>> = repository.observeUserQuizResults(currentUserId)
        .map<List<QuizResult>, UiState<List<QuizResult>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load quiz history")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val localQuizHistory: StateFlow<List<LocalQuizHistoryEntity>> = localDao.observeQuizHistory(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val incidentReportsState: StateFlow<UiState<List<IncidentReport>>> = repository.observeUserIncidentReports(currentUserId)
        .map<List<IncidentReport>, UiState<List<IncidentReport>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load incident reports")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Admin streams (gated by verified admin flag so regular users never fire admin list queries)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> = isAdminVerified
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllUsersAdmin()
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFlowError(error, "Failed to load users")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminReportsState: StateFlow<UiState<List<IncidentReport>>> = isAdminVerified
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllIncidentReportsAdmin()
                .map<List<IncidentReport>, UiState<List<IncidentReport>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFlowError(error, "Failed to load all reports")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun registerProfile(
        fullName: String,
        username: String,
        email: String,
        mobile: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.registerUserProfile(fullName, username, email, mobile)
            if (res.isSuccess) {
                onComplete(true, null)
            } else {
                onComplete(false, res.exceptionOrNull()?.message ?: "Registration failed")
            }
        }
    }

    fun updateProfile(fullName: String, mobile: String, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.updateUserProfile(currentUserId, fullName, mobile)
            _actionMessage.value = if (res.isSuccess) "Profile updated successfully." else res.exceptionOrNull()?.message
            onDone(res)
        }
    }

    fun markModuleCompleted(moduleId: String) {
        val currentProfile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.markModuleCompleted(
                userId = currentUserId,
                moduleId = moduleId,
                currentModules = currentProfile.completedModules,
                currentScore = currentProfile.awarenessScore
            )
        }
    }

    fun saveQuizAttempt(category: String, score: Int, totalQuestions: Int) {
        val currentScore = (userProfileState.value as? UiState.Success)?.data?.awarenessScore
        viewModelScope.launch {
            val pct = ((score.toDouble() / totalQuestions.coerceAtLeast(1)) * 100.0).toInt().coerceIn(0, 100)
            localDao.insertQuizHistory(
                LocalQuizHistoryEntity(
                    userId = currentUserId,
                    category = category,
                    score = score,
                    totalQuestions = totalQuestions,
                    percentage = pct,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            val res = repository.saveQuizResult(currentUserId, category, score, totalQuestions, currentScore)
            if (res.isFailure) {
                _actionMessage.value = "Saved locally; cloud sync pending: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun submitIncidentReport(
        incidentType: String,
        description: String,
        incidentDate: String,
        financialLoss: String?,
        contactEmail: String?,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.submitIncidentReport(
                userId = currentUserId,
                incidentType = incidentType,
                description = description,
                incidentDate = incidentDate,
                financialLoss = financialLoss,
                contactEmail = contactEmail
            )
            onResult(res)
        }
    }

    // Preferences
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { preferencesManager.setDarkMode(enabled) }
    fun setRememberMe(enabled: Boolean) = viewModelScope.launch { preferencesManager.setRememberMe(enabled) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { preferencesManager.setNotificationsEnabled(enabled) }
    fun setAlertNotifications(enabled: Boolean) = viewModelScope.launch { preferencesManager.setAlertNotifications(enabled) }
    fun setTipNotifications(enabled: Boolean) = viewModelScope.launch { preferencesManager.setTipNotifications(enabled) }
    fun setQuizReminders(enabled: Boolean) = viewModelScope.launch { preferencesManager.setQuizReminders(enabled) }
    fun setDailyScreenGoal(minutes: Int) = viewModelScope.launch { preferencesManager.setDailyScreenGoalMinutes(minutes) }
    fun saveManualScreenEntry(appName: String, minutes: Int) = viewModelScope.launch { preferencesManager.saveManualScreenEntry(appName, minutes) }
    fun markAlertNotified(alertId: String) = viewModelScope.launch { preferencesManager.setLastNotifiedAlertId(alertId) }

    // Admin actions
    fun adminUpdateReportStatus(reportId: String, status: String, notes: String?) {
        viewModelScope.launch {
            val res = repository.updateIncidentReportStatusAdmin(reportId, status, notes)
            _actionMessage.value = if (res.isSuccess) "Report updated to $status." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddTip(title: String, description: String, category: String) {
        viewModelScope.launch {
            val res = repository.addAwarenessTipAdmin(title, description, category)
            _actionMessage.value = if (res.isSuccess) "Awareness tip published." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddGuide(title: String, summary: String, content: String, category: String) {
        viewModelScope.launch {
            val res = repository.addSafetyGuideAdmin(title, summary, content, category)
            _actionMessage.value = if (res.isSuccess) "Safety guide published." else res.exceptionOrNull()?.message
        }
    }

    fun adminPublishAlert(title: String, description: String, severity: String, category: String) {
        viewModelScope.launch {
            val res = repository.publishCyberAlertAdmin(title, description, severity, category)
            _actionMessage.value = if (res.isSuccess) "Cyber alert broadcasted live." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddQuestion(question: String, options: List<String>, correctIdx: Int, explanation: String, category: String) {
        viewModelScope.launch {
            val res = repository.addQuizQuestionAdmin(question, options, correctIdx, explanation, category)
            _actionMessage.value = if (res.isSuccess) "Quiz question added." else res.exceptionOrNull()?.message
        }
    }

    fun adminSeedDefaultContent() {
        viewModelScope.launch {
            val res = repository.seedDefaultContentAdmin()
            _actionMessage.value = if (res.isSuccess) {
                "Seeded ${res.getOrNull() ?: 0} items (tips, guides, alerts, 55 quiz questions) to Firestore."
            } else {
                res.exceptionOrNull()?.message
            }
        }
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun unwrapFlowError(error: Throwable, fallback: String): UiState.Error {
        val firestoreError = unwrapFirestoreException(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallback, rootError)
        return UiState.Error(rootError.message ?: fallback)
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
