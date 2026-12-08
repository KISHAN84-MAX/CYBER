package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AwarenessTip
import com.example.data.model.CyberAlert
import com.example.data.model.QuizResult
import com.example.data.model.UserProfile
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberFeatureTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityBadge
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.ElectricBlue

data class DashboardModuleItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun DashboardScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    tips: List<AwarenessTip>,
    alerts: List<CyberAlert>,
    quizResults: List<QuizResult>,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedModules = profile?.completedModules ?: emptyList()
    val awarenessScore = (profile?.awarenessScore ?: 10L).toInt()
    val progressFraction = (completedModules.size / 10f).coerceIn(0f, 1f)
    val dailyTip = tips.firstOrNull()

    val allModules = listOf(
        DashboardModuleItem("cyber_safety", "Cyber Safety", "Phishing, malware, Wi-Fi & 2FA", AppRoutes.CYBER_SAFETY, Icons.Default.Shield, CyberBlue),
        DashboardModuleItem("fake_news", "Fake News Detector", "Check headlines & URLs", AppRoutes.FAKE_NEWS, Icons.Default.FactCheck, ElectricBlue),
        DashboardModuleItem("password_lab", "Password Security Lab", "Local strength & generator", AppRoutes.PASSWORD_LAB, Icons.Default.Key, CyberSafeGreen),
        DashboardModuleItem("social_media", "Social Media Awareness", "Instagram, WhatsApp & privacy", AppRoutes.SOCIAL_MEDIA, Icons.Default.Share, CyberPurple),
        DashboardModuleItem("screen_time", "Screen Time Control", "Digital wellbeing & limits", AppRoutes.SCREEN_TIME, Icons.Default.HourglassBottom, CyberWarningAmber),
        DashboardModuleItem("online_scams", "Online Scam Awareness", "12 common fraud playbooks", AppRoutes.ONLINE_SCAMS, Icons.Default.GppMaybe, CyberDangerRed),
        DashboardModuleItem("upi_safety", "UPI & Banking Safety", "QR, OTP, PIN & 1930 guide", AppRoutes.UPI_SAFETY, Icons.Default.AccountBalance, CyberSafeGreen),
        DashboardModuleItem("digital_footprint", "Digital Footprint", "Inspect bio privacy risks", AppRoutes.DIGITAL_FOOTPRINT, Icons.Default.Fingerprint, CyberBlue),
        DashboardModuleItem("tips", "Awareness Tips", "10 essential security habits", AppRoutes.AWARENESS_TIPS, Icons.Default.Lightbulb, CyberWarningAmber),
        DashboardModuleItem("guides", "Read Safety Guides", "Deep-dive security articles", AppRoutes.SAFETY_GUIDES, Icons.Default.MenuBook, ElectricBlue),
        DashboardModuleItem("reporting", "Cybercrime Reporting", "Log incidents & 1930 portal", AppRoutes.REPORTING, Icons.Default.ReportProblem, CyberDangerRed),
        DashboardModuleItem("quiz", "Quiz & Assessment", "55+ questions & history", AppRoutes.QUIZ, Icons.Default.Quiz, CyberPurple),
        DashboardModuleItem("about", "About App", "Objectives, policy & terms", AppRoutes.ABOUT, Icons.Default.Info, CyberBlue),
        DashboardModuleItem("settings", "Settings", "Profile, theme & alerts", AppRoutes.SETTINGS, Icons.Default.Settings, ElectricBlue)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Welcome & Awareness Score Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Cyber Dashboard Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome back,",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberBlue
                                )
                                Text(
                                    text = profile?.fullName?.ifBlank { "Cyber Guardian" } ?: "Cyber Guardian",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (!profile?.username.isNullOrBlank()) {
                                    Text(
                                        text = "@${profile?.username} • ${if (isAdmin) "ADMIN" else "MEMBER"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CyberBlue.copy(alpha = 0.18f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$awarenessScore",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = CyberBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "CYBER SCORE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Learning Progress (${completedModules.size}/10 modules)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${quizResults.size} Quizzes Done",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberSafeGreen
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = CyberBlue,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Admin Console Banner (visible when verified by Firebase rules/admins doc)
        if (isAdmin) {
            item {
                CyberCard(
                    borderColor = CyberPurple,
                    containerColor = CyberPurple.copy(alpha = 0.14f),
                    onClick = { onNavigate(AppRoutes.ADMIN_DASHBOARD) },
                    modifier = Modifier.fillMaxWidth().testTag("open_admin_dashboard_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Console",
                                tint = CyberPurple,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Admin Command Console", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Manage alerts, tips, guides, 55+ quiz bank, users & reports",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AssistChip(
                            onClick = { onNavigate(AppRoutes.ADMIN_DASHBOARD) },
                            label = { Text("Open") }
                        )
                    }
                }
            }
        }

        // Daily Awareness Tip
        if (dailyTip != null) {
            item {
                CyberCard(
                    borderColor = CyberWarningAmber.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Daily Tip",
                            tint = CyberWarningAmber
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Daily Awareness Tip", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(dailyTip.title, style = MaterialTheme.typography.titleSmall, color = CyberBlue)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        dailyTip.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onNavigate(AppRoutes.AWARENESS_TIPS) },
                            modifier = Modifier.testTag("dashboard_view_tips_button")
                        ) {
                            Text("All 10 Tips")
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppRoutes.SAFETY_GUIDES) },
                            modifier = Modifier.testTag("dashboard_read_guides_button")
                        ) {
                            Text("Read Safety Guides")
                        }
                    }
                }
            }
        }

        // Live Cybercrime Alerts Carousel
        item {
            SectionHeader(
                title = "Live Cybercrime Alerts",
                subtitle = "Real-time fraud advisories synced from Firestore"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(alerts, key = { it.id }) { alert ->
                    CyberCard(
                        borderColor = CyberDangerRed.copy(alpha = 0.45f),
                        modifier = Modifier.width(290.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SeverityBadge(alert.severity)
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alert",
                                tint = CyberDangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(alert.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            alert.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3
                        )
                    }
                }
            }
        }

        // All 15 Dashboard Modules (14 Feature Grids + Logout Tile)
        item {
            SectionHeader(
                title = "Cyber Safety Modules",
                subtitle = "Every tool & awareness center in one platform"
            )
        }

        items(allModules.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { module ->
                    CyberFeatureTile(
                        title = module.title,
                        subtitle = module.subtitle,
                        icon = module.icon,
                        accentColor = module.accent,
                        isCompleted = completedModules.contains(module.id),
                        testTag = "module_${module.id}",
                        onClick = { onNavigate(module.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Logout Module Card (Module 15)
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("dashboard_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout from Cyber Safety App")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
