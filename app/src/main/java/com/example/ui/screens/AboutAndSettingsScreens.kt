package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.UserProfile
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberSafeGreen
import com.example.util.CyberNotificationHelper

@Composable
fun AboutAppScreen(onBack: () -> Unit) {
    var showPolicyDialog by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "About Application",
                subtitle = "Version 1.0.0",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CyberCard(borderColor = CyberBlue.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = CyberBlue)
                        Spacer(Modifier.width(10.dp))
                        Text("Cyber Safety and Digital Fraud Awareness App", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Purpose: To educate citizens, students, and digital payment users about cybersecurity, online safety, digital fraud prevention, secure online transactions, and responsible digital behaviour.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Version: 1.0.0 (Production Build)", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Main Objectives & Features", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    val objectives = listOf(
                        "Deliver structured education on phishing, malware, identity theft, social media privacy, and UPI/banking security.",
                        "Provide interactive on-device safety tools: Password Security Lab, Fake News Indicator Analyzer, Digital Footprint Checker, and Screen Time Control.",
                        "Test knowledge with a 55+ question assessment engine synchronized with Cloud Firestore.",
                        "Guide fraud victims with incident tracking and direct access to National Cybercrime Helpline 1930 and https://cybercrime.gov.in.",
                        "Enable real-time fraud alerts, awareness tips, and content administration via Firebase."
                    )
                    objectives.forEach { obj ->
                        Text("• $obj", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Developer & Legal Information", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Developed as a comprehensive Android Cybersecurity & Digital Fraud Awareness Platform using Kotlin, Jetpack Compose Material 3, Room, DataStore, and Firebase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showPolicyDialog = "privacy" },
                            modifier = Modifier.weight(1f)
                        ) { Text("Privacy Policy") }
                        OutlinedButton(
                            onClick = { showPolicyDialog = "terms" },
                            modifier = Modifier.weight(1f)
                        ) { Text("Terms & Conditions") }
                    }
                }
            }
        }
    }

    if (showPolicyDialog != null) {
        val isPrivacy = showPolicyDialog == "privacy"
        AlertDialog(
            onDismissRequest = { showPolicyDialog = null },
            title = { Text(if (isPrivacy) "Privacy Policy" else "Terms & Conditions") },
            text = {
                Text(
                    if (isPrivacy) {
                        "We collect only your Google-authenticated profile details (Name, 5-character Username, Email, Mobile), quiz scores, and voluntary incident logs stored securely in Firebase Firestore with strict per-user access rules. Passwords tested in the Password Security Lab and bio text in the Digital Footprint Checker are processed 100% locally on your device and are never uploaded. We never ask for or store OTPs, UPI PINs, CVVs, or banking passwords."
                    } else {
                        "This application is an educational cybersecurity and digital fraud awareness platform. Automated Fake News and Digital Footprint checks provide heuristic guidance only and do not guarantee factual verification. Submitting an incident log inside this app does not file an official police complaint or FIR; always contact 1930 or https://cybercrime.gov.in for official financial fraud reporting."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    preferences: UserPreferences,
    onUpdateProfile: (fullName: String, mobile: String, onDone: (Result<Unit>) -> Unit) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleAlerts: (Boolean) -> Unit,
    onToggleTips: (Boolean) -> Unit,
    onToggleQuizReminders: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    var hasNotifPermission by remember {
        mutableStateOf(CyberNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        onToggleNotifications(granted)
        statusNotice = if (granted) "Notifications enabled." else "Notification permission denied."
    }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Settings",
                subtitle = "Account, Privacy & Alerts",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!statusNotice.isNullOrBlank()) {
                item {
                    Text(statusNotice!!, color = CyberSafeGreen, style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = CyberBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Account & Security", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Name: ${profile?.fullName ?: "User"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Username: @${profile?.username ?: "-----"} • ${profile?.email ?: ""}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.weight(1f).testTag("settings_edit_profile_button")
                        ) { Text("Edit Profile") }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://myaccount.google.com/security")))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Password")
                        }
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = CyberBlue)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Dark Cyber Theme", style = MaterialTheme.typography.titleSmall)
                                Text("Toggle Dark Navy / Light mode", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(
                            checked = preferences.isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = CyberBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Notification Settings", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingSwitchRow("Master Notifications", preferences.notificationsEnabled) { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleNotifications(enabled)
                        }
                    }
                    SettingSwitchRow("Cybercrime Fraud Alerts", preferences.alertNotifications, onToggleAlerts)
                    SettingSwitchRow("Daily Cybersecurity Tips", preferences.tipNotifications, onToggleTips)
                    SettingSwitchRow("Quiz Reminders", preferences.quizReminders, onToggleQuizReminders)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val shown = CyberNotificationHelper.showNotification(
                                    context = context,
                                    channelId = CyberNotificationHelper.CHANNEL_TIPS,
                                    notificationId = 1001,
                                    title = "Cyber Safety Tip",
                                    body = "Never share your OTP, UPI PIN, or CVV. Receiving money via UPI never requires your PIN."
                                )
                                statusNotice = if (shown) "Test alert notification sent." else "Please allow notification permission."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_test_notification_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Send Test Security Notification")
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = CyberSafeGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Privacy, Help & Info", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showHelpDialog = true }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.HelpOutline, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Help")
                        }
                        OutlinedButton(onClick = onOpenAbout, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("About App")
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Logout")
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var editName by remember { mutableStateOf(profile?.fullName ?: "") }
        var editMobile by remember { mutableStateOf(profile?.mobile ?: "") }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editMobile,
                        onValueChange = { editMobile = it.filter { c -> c.isDigit() || c == '+' } },
                        label = { Text("Mobile Number") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(editName, editMobile) { res ->
                            statusNotice = if (res.isSuccess) "Profile updated." else res.exceptionOrNull()?.message
                            showEditProfileDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Emergency Support") },
            text = {
                Text(
                    "• Financial Fraud Emergency: Call 1930 immediately.\n" +
                        "• Official Portal: https://cybercrime.gov.in\n" +
                        "• Password & Footprint Labs run 100% locally on your device.\n" +
                        "• Screen Time supports UsageStatsManager or Manual Tracking.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
