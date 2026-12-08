package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AwarenessTip
import com.example.data.model.CyberAlert
import com.example.data.model.IncidentReport
import com.example.data.model.QuizQuestion
import com.example.data.model.SafetyGuide
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSafeGreen
import com.example.util.CyberNotificationHelper

@Composable
fun AdminDashboardScreen(
    isAdminVerified: Boolean,
    usersState: UiState<List<UserProfile>>,
    reportsState: UiState<List<IncidentReport>>,
    tips: List<AwarenessTip>,
    guides: List<SafetyGuide>,
    alerts: List<CyberAlert>,
    questions: List<QuizQuestion>,
    actionMessage: String?,
    onClearMessage: () -> Unit,
    onUpdateReportStatus: (reportId: String, status: String, notes: String?) -> Unit,
    onPublishAlert: (title: String, description: String, severity: String, category: String) -> Unit,
    onAddTip: (title: String, description: String, category: String) -> Unit,
    onAddGuide: (title: String, summary: String, content: String, category: String) -> Unit,
    onAddQuestion: (question: String, options: List<String>, correctIdx: Int, explanation: String, category: String) -> Unit,
    onSeedDefaultContent: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Users", "Reports", "Alerts", "Content", "Quiz Bank")

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Admin Command Console",
                subtitle = if (isAdminVerified) "Role Verified by Backend" else "Access Denied",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Admin Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isAdminVerified) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                WarningBanner(
                    title = "Backend Admin Authorization Required",
                    message = "Your Google account does not have verified Admin privileges in Firebase Security Rules (/admins/{uid}). Standard user access remains active.",
                    icon = Icons.Default.Security,
                    accentColor = CyberDangerRed
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Return to User Dashboard")
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!actionMessage.isNullOrBlank()) {
                CyberCard(
                    borderColor = CyberSafeGreen,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(actionMessage, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onClearMessage) { Text("OK") }
                    }
                }
            }

            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val userCount = (usersState as? UiState.Success)?.data?.size ?: 0
                    val reportCount = (reportsState as? UiState.Success)?.data?.size ?: 0
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CyberCard(borderColor = CyberPurple, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CyberPurple)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Live Platform Statistics", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("• Registered Users: $userCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Submitted Incident Reports: $reportCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Published Awareness Tips: ${tips.size}", style = MaterialTheme.typography.bodyMedium)
                                Text("• Published Safety Guides: ${guides.size}", style = MaterialTheme.typography.bodyMedium)
                                Text("• Live Cybercrime Alerts: ${alerts.size}", style = MaterialTheme.typography.bodyMedium)
                                Text("• Quiz Question Bank Size: ${questions.size}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Initialize Cloud Content Bank", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Push the built-in 10 Tips, 4 Safety Guides, 3 Cyber Alerts, and 55 Quiz Questions into Firestore in one batch so all users receive live database updates.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = onSeedDefaultContent,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_seed_content_button")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sync Default Content & 55 Questions to Firestore")
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (usersState) {
                            is UiState.Loading -> item { CircularProgressIndicator() }
                            is UiState.Error -> item { Text(usersState.message, color = CyberDangerRed) }
                            is UiState.Success -> {
                                items(usersState.data, key = { it.id }) { user ->
                                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(user.fullName, style = MaterialTheme.typography.titleSmall)
                                            SeverityBadge(user.role)
                                        }
                                        Text("@${user.username} • ${user.email}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            "Mobile: ${user.mobile} • Score: ${user.awarenessScore} • Modules: ${user.completedModules.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (reportsState) {
                            is UiState.Loading -> item { CircularProgressIndicator() }
                            is UiState.Error -> item { Text(reportsState.message, color = CyberDangerRed) }
                            is UiState.Success -> {
                                if (reportsState.data.isEmpty()) {
                                    item { Text("No incident reports submitted yet.") }
                                } else {
                                    items(reportsState.data, key = { it.id }) { report ->
                                        var notesInput by remember(report.id) { mutableStateOf(report.adminNotes) }
                                        CyberCard(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(report.referenceCode, style = MaterialTheme.typography.labelLarge, color = CyberBlue)
                                                SeverityBadge(report.status)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(report.incidentType, style = MaterialTheme.typography.titleSmall)
                                            Text(report.description, style = MaterialTheme.typography.bodySmall)
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = notesInput,
                                                onValueChange = { notesInput = it },
                                                label = { Text("Admin Guidance Note") },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { onUpdateReportStatus(report.id, "Under Review", notesInput) },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Review") }
                                                Button(
                                                    onClick = { onUpdateReportStatus(report.id, "Resolved", notesInput) },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Resolve") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    var alertTitle by remember { mutableStateOf("") }
                    var alertDesc by remember { mutableStateOf("") }
                    var severity by remember { mutableStateOf("Critical") }
                    var category by remember { mutableStateOf("UPI & Banking") }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Publish Cybercrime Alert & Push Notification", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = alertTitle,
                                    onValueChange = { alertTitle = it },
                                    label = { Text("Alert Title") },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_alert_title")
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = alertDesc,
                                    onValueChange = { alertDesc = it },
                                    label = { Text("Alert Description & Safety Guidance") },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_alert_desc")
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Low", "Medium", "High", "Critical").forEach { sev ->
                                        FilterChip(
                                            selected = severity == sev,
                                            onClick = { severity = sev },
                                            label = { Text(sev) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (alertTitle.isNotBlank() && alertDesc.isNotBlank()) {
                                            onPublishAlert(alertTitle, alertDesc, severity, category)
                                            CyberNotificationHelper.showNotification(
                                                context = context,
                                                channelId = CyberNotificationHelper.CHANNEL_ALERTS,
                                                notificationId = System.currentTimeMillis().toInt(),
                                                title = "[$severity] $alertTitle",
                                                body = alertDesc
                                            )
                                            alertTitle = ""
                                            alertDesc = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberDangerRed),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_publish_alert_button")
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Publish Live Alert")
                                }
                            }
                        }
                    }
                }

                4 -> {
                    var tipTitle by remember { mutableStateOf("") }
                    var tipDesc by remember { mutableStateOf("") }
                    var guideTitle by remember { mutableStateOf("") }
                    var guideSummary by remember { mutableStateOf("") }
                    var guideContent by remember { mutableStateOf("") }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Add New Awareness Tip", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(tipTitle, { tipTitle = it }, label = { Text("Tip Title") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(tipDesc, { tipDesc = it }, label = { Text("Tip Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (tipTitle.isNotBlank() && tipDesc.isNotBlank()) {
                                            onAddTip(tipTitle, tipDesc, "Cyber Safety")
                                            tipTitle = ""; tipDesc = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Publish Tip") }
                            }
                        }
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Add New Safety Guide Article", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(guideTitle, { guideTitle = it }, label = { Text("Guide Title") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(guideSummary, { guideSummary = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(guideContent, { guideContent = it }, label = { Text("Full Educational Content") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (guideTitle.isNotBlank() && guideSummary.isNotBlank() && guideContent.isNotBlank()) {
                                            onAddGuide(guideTitle, guideSummary, guideContent, "Cyber Safety")
                                            guideTitle = ""; guideSummary = ""; guideContent = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Publish Guide") }
                            }
                        }
                    }
                }

                5 -> {
                    var qText by remember { mutableStateOf("") }
                    var opt0 by remember { mutableStateOf("") }
                    var opt1 by remember { mutableStateOf("") }
                    var opt2 by remember { mutableStateOf("") }
                    var opt3 by remember { mutableStateOf("") }
                    var correctIdx by remember { mutableIntStateOf(0) }
                    var explanation by remember { mutableStateOf("") }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Add Quiz Question (${questions.size} active)", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(qText, { qText = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(opt0, { opt0 = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(opt1, { opt1 = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(opt2, { opt2 = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(opt3, { opt3 = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("A", "B", "C", "D").forEachIndexed { i, label ->
                                        FilterChip(
                                            selected = correctIdx == i,
                                            onClick = { correctIdx = i },
                                            label = { Text("Ans: $label") }
                                        )
                                    }
                                }
                                OutlinedTextField(explanation, { explanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val opts = listOf(opt0, opt1, opt2, opt3)
                                        if (qText.isNotBlank() && opts.all { it.isNotBlank() } && explanation.isNotBlank()) {
                                            onAddQuestion(qText, opts, correctIdx, explanation, "Cyber Safety")
                                            qText = ""; opt0 = ""; opt1 = ""; opt2 = ""; opt3 = ""; explanation = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Add Question to Bank") }
                            }
                        }
                    }
                }
            }
        }
    }
}
