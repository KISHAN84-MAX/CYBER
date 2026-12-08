package com.example.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOutUser
import com.example.data.local.CyberRoomDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.UiState
import com.example.data.remote.CyberRepository
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AwarenessTipsScreen
import com.example.ui.screens.CompleteProfileScreen
import com.example.ui.screens.CyberSafetyScreen
import com.example.ui.screens.CybercrimeReportingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DigitalFootprintScreen
import com.example.ui.screens.FakeNewsDetectorScreen
import com.example.ui.screens.OnlineScamScreen
import com.example.ui.screens.PasswordLabScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SafetyGuidesScreen
import com.example.ui.screens.ScreenTimeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialMediaAwarenessScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UpiBankingSafetyScreen
import com.example.ui.theme.CyberSafetyTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CyberNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val CYBER_SAFETY = "cyber_safety"
    const val FAKE_NEWS = "fake_news"
    const val PASSWORD_LAB = "password_lab"
    const val SOCIAL_MEDIA = "social_media"
    const val SCREEN_TIME = "screen_time"
    const val ONLINE_SCAMS = "online_scams"
    const val UPI_SAFETY = "upi_safety"
    const val DIGITAL_FOOTPRINT = "digital_footprint"
    const val AWARENESS_TIPS = "awareness_tips"
    const val SAFETY_GUIDES = "safety_guides"
    const val REPORTING = "reporting"
    const val QUIZ = "quiz"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ABOUT = "about"
    const val SETTINGS = "settings"
}

@Composable
fun CyberSafetyRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferencesManager = remember { PreferencesManager(context.applicationContext) }
    val prefs by preferencesManager.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.local.UserPreferences()
    )

    var showSplash by remember { mutableStateOf(true) }
    var openAdminAfterAuth by remember { mutableStateOf(false) }

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        val initialPrefs = preferencesManager.preferencesFlow.first()
        if (initialPrefs.rememberMe && auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = CredentialManager.create(context),
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    CyberSafetyTheme(darkTheme = prefs.isDarkMode) {
        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else if (currentUser == null) {
            AuthScreen(
                rememberMeInitial = prefs.rememberMe,
                preferencesManager = preferencesManager,
                onAuthSuccess = { adminSelected ->
                    openAdminAfterAuth = adminSelected
                }
            )
        } else {
            val uid = currentUser!!.uid
            androidx.compose.runtime.key(uid) {
                AuthenticatedAppShell(
                    currentUserId = uid,
                    userDisplayName = currentUser?.displayName.orEmpty(),
                    userEmail = currentUser?.email.orEmpty(),
                    openAdminInitially = openAdminAfterAuth,
                    onConsumeAdminFlag = { openAdminAfterAuth = false },
                    preferencesManager = preferencesManager
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    openAdminInitially: Boolean,
    onConsumeAdminFlag: () -> Unit,
    preferencesManager: PreferencesManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                val repo = CyberRepository(db)
                val dao = CyberRoomDatabase.getInstance(app).cyberLocalDao()
                MainViewModel(repo, dao, preferencesManager, currentUserId)
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val isAdminVerified by viewModel.isAdminVerified.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val tips by viewModel.awarenessTips.collectAsStateWithLifecycle()
    val guides by viewModel.safetyGuides.collectAsStateWithLifecycle()
    val alerts by viewModel.cyberAlerts.collectAsStateWithLifecycle()
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val localQuizHistory by viewModel.localQuizHistory.collectAsStateWithLifecycle()
    val reportsState by viewModel.incidentReportsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    // Trigger local Android notification when a brand-new live CyberAlert arrives
    LaunchedEffect(alerts, preferences.notificationsEnabled, preferences.alertNotifications) {
        val newest = alerts.firstOrNull() ?: return@LaunchedEffect
        if (preferences.notificationsEnabled &&
            preferences.alertNotifications &&
            newest.id.isNotBlank() &&
            newest.id != preferences.lastNotifiedAlertId
        ) {
            CyberNotificationHelper.showNotification(
                context = context,
                channelId = CyberNotificationHelper.CHANNEL_ALERTS,
                notificationId = newest.id.hashCode(),
                title = "${newest.severity} Cyber Alert: ${newest.title}",
                body = newest.description
            )
            viewModel.markAlertNotified(newest.id)
        }
    }

    val performLogout: () -> Unit = {
        signOutUser(credentialManager = credentialManager, scope = scope)
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            // Allow profile completion/recovery if profile failed to load cleanly
            CompleteProfileScreen(
                defaultName = userDisplayName,
                defaultEmail = userEmail,
                onSubmitProfile = { fullName, username, email, mobile, cb ->
                    viewModel.registerProfile(fullName, username, email, mobile, cb)
                },
                onSignOut = performLogout
            )
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                CompleteProfileScreen(
                    defaultName = userDisplayName,
                    defaultEmail = userEmail,
                    onSubmitProfile = { fullName, username, email, mobile, cb ->
                        viewModel.registerProfile(fullName, username, email, mobile, cb)
                    },
                    onSignOut = performLogout
                )
            } else {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                LaunchedEffect(openAdminInitially) {
                    if (openAdminInitially) {
                        onConsumeAdminFlag()
                        navController.navigate(AppRoutes.ADMIN_DASHBOARD)
                    }
                }

                val bottomNavRoutes = setOf(
                    AppRoutes.DASHBOARD,
                    AppRoutes.PASSWORD_LAB,
                    AppRoutes.QUIZ,
                    AppRoutes.REPORTING,
                    AppRoutes.SETTINGS
                )

                val navigateTo: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }

                Scaffold(
                    bottomBar = {
                        if (currentRoute in bottomNavRoutes) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.DASHBOARD,
                                    onClick = {
                                        navController.navigate(AppRoutes.DASHBOARD) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.PASSWORD_LAB,
                                    onClick = { navigateTo(AppRoutes.PASSWORD_LAB) },
                                    icon = { Icon(Icons.Default.Build, contentDescription = "Lab") },
                                    label = { Text("Lab") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.QUIZ,
                                    onClick = { navigateTo(AppRoutes.QUIZ) },
                                    icon = { Icon(Icons.Default.Quiz, contentDescription = "Quiz") },
                                    label = { Text("Quiz") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.REPORTING,
                                    onClick = { navigateTo(AppRoutes.REPORTING) },
                                    icon = { Icon(Icons.Default.ReportProblem, contentDescription = "Report") },
                                    label = { Text("Report") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.SETTINGS,
                                    onClick = { navigateTo(AppRoutes.SETTINGS) },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.DASHBOARD,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(AppRoutes.DASHBOARD) {
                            DashboardScreen(
                                profile = profile,
                                isAdmin = isAdminVerified,
                                tips = tips,
                                alerts = alerts,
                                quizResults = (quizResultsState as? UiState.Success)?.data.orEmpty(),
                                onNavigate = navigateTo,
                                onLogout = performLogout
                            )
                        }
                        composable(AppRoutes.CYBER_SAFETY) {
                            CyberSafetyScreen(
                                isCompleted = profile.completedModules.contains("cyber_safety"),
                                onMarkCompleted = { viewModel.markModuleCompleted("cyber_safety") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.FAKE_NEWS) {
                            FakeNewsDetectorScreen(
                                onMarkCompleted = { viewModel.markModuleCompleted("fake_news") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.PASSWORD_LAB) {
                            PasswordLabScreen(
                                onMarkCompleted = { viewModel.markModuleCompleted("password_lab") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.SOCIAL_MEDIA) {
                            SocialMediaAwarenessScreen(
                                isCompleted = profile.completedModules.contains("social_media"),
                                onMarkCompleted = { viewModel.markModuleCompleted("social_media") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.SCREEN_TIME) {
                            ScreenTimeScreen(
                                dailyGoalMinutes = preferences.dailyScreenGoalMinutes,
                                manualScreenTimeLog = preferences.manualScreenTimeLog,
                                onUpdateDailyGoal = viewModel::setDailyScreenGoal,
                                onSaveManualEntry = viewModel::saveManualScreenEntry,
                                onMarkCompleted = { viewModel.markModuleCompleted("screen_time") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.ONLINE_SCAMS) {
                            OnlineScamScreen(
                                isCompleted = profile.completedModules.contains("online_scams"),
                                onMarkCompleted = { viewModel.markModuleCompleted("online_scams") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.UPI_SAFETY) {
                            UpiBankingSafetyScreen(
                                isCompleted = profile.completedModules.contains("upi_safety"),
                                onMarkCompleted = { viewModel.markModuleCompleted("upi_safety") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.DIGITAL_FOOTPRINT) {
                            DigitalFootprintScreen(
                                onMarkCompleted = { viewModel.markModuleCompleted("digital_footprint") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.AWARENESS_TIPS) {
                            AwarenessTipsScreen(
                                tips = tips,
                                isCompleted = profile.completedModules.contains("tips"),
                                onOpenGuides = { navigateTo(AppRoutes.SAFETY_GUIDES) },
                                onMarkCompleted = { viewModel.markModuleCompleted("tips") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.SAFETY_GUIDES) {
                            SafetyGuidesScreen(
                                guides = guides,
                                isCompleted = profile.completedModules.contains("guides"),
                                onMarkCompleted = { viewModel.markModuleCompleted("guides") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.REPORTING) {
                            CybercrimeReportingScreen(
                                reportsState = reportsState,
                                onSubmitReport = viewModel::submitIncidentReport,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.QUIZ) {
                            QuizScreen(
                                allQuestions = questions,
                                quizResultsState = quizResultsState,
                                localQuizHistory = localQuizHistory,
                                onSaveQuizResult = viewModel::saveQuizAttempt,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.ADMIN_DASHBOARD) {
                            AdminDashboardScreen(
                                isAdminVerified = isAdminVerified,
                                usersState = adminUsersState,
                                reportsState = adminReportsState,
                                tips = tips,
                                guides = guides,
                                alerts = alerts,
                                questions = questions,
                                actionMessage = actionMessage,
                                onClearMessage = viewModel::clearMessage,
                                onUpdateReportStatus = viewModel::adminUpdateReportStatus,
                                onPublishAlert = viewModel::adminPublishAlert,
                                onAddTip = viewModel::adminAddTip,
                                onAddGuide = viewModel::adminAddGuide,
                                onAddQuestion = viewModel::adminAddQuestion,
                                onSeedDefaultContent = viewModel::adminSeedDefaultContent,
                                onLogout = performLogout,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.ABOUT) {
                            AboutAppScreen(onBack = { navController.popBackStack() })
                        }
                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(
                                profile = profile,
                                preferences = preferences,
                                onUpdateProfile = viewModel::updateProfile,
                                onToggleDarkMode = viewModel::setDarkMode,
                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                onToggleAlerts = viewModel::setAlertNotifications,
                                onToggleTips = viewModel::setTipNotifications,
                                onToggleQuizReminders = viewModel::setQuizReminders,
                                onOpenAbout = { navigateTo(AppRoutes.ABOUT) },
                                onLogout = performLogout,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
