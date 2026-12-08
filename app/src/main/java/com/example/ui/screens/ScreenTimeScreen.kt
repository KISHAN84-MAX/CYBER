package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber
import com.example.util.AppUsageEntry
import com.example.util.ScreenTimeStatsHelper
import kotlin.math.roundToInt

@Composable
fun ScreenTimeScreen(
    dailyGoalMinutes: Int,
    manualScreenTimeLog: Map<String, Int>,
    onUpdateDailyGoal: (Int) -> Unit,
    onSaveManualEntry: (String, Int) -> Unit,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasUsageAccess by remember { mutableStateOf(ScreenTimeStatsHelper.hasUsageStatsPermission(context)) }
    var systemStats by remember { mutableStateOf(ScreenTimeStatsHelper.queryTodayAppUsage(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsageAccess = ScreenTimeStatsHelper.hasUsageStatsPermission(context)
                systemStats = ScreenTimeStatsHelper.queryTodayAppUsage(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var goalSlider by remember(dailyGoalMinutes) { mutableFloatStateOf(dailyGoalMinutes.toFloat()) }
    var manualAppName by remember { mutableStateOf("") }
    var manualMinutes by remember { mutableStateOf("") }

    val displayedEntries: List<AppUsageEntry> = if (hasUsageAccess && systemStats.isNotEmpty()) {
        systemStats
    } else {
        manualScreenTimeLog.entries.map { (name, mins) ->
            AppUsageEntry(name, "manual", mins, false)
        }.sortedByDescending { it.minutesToday }
    }

    val totalMinutesToday = displayedEntries.sumOf { it.minutesToday }
    val goalProgress = (totalMinutesToday.toFloat() / dailyGoalMinutes.coerceAtLeast(30)).coerceIn(0f, 1.5f)
    val overGoal = totalMinutesToday > dailyGoalMinutes

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Screen Time Control",
                subtitle = if (hasUsageAccess) "Live UsageStatsManager" else "Manual Tracking Mode",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WarningBanner(
                    title = if (hasUsageAccess) "Usage Access Granted" else "Optional UsageStatsManager Permission",
                    message = if (hasUsageAccess) {
                        "Live foreground app duration is queried locally via Android UsageStatsManager. Nothing is uploaded."
                    } else {
                        "To read automatic Android app usage statistics, Android requires special 'Usage Access' approval in Settings. You can grant it below or use the built-in Manual Screen-Time Tracker."
                    },
                    icon = Icons.Default.Info,
                    accentColor = if (hasUsageAccess) CyberSafeGreen else CyberBlue
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        },
                        modifier = Modifier.weight(1f).testTag("usage_access_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (hasUsageAccess) "Usage Settings" else "Grant Usage Access")
                    }
                    OutlinedButton(
                        onClick = {
                            hasUsageAccess = ScreenTimeStatsHelper.hasUsageStatsPermission(context)
                            systemStats = ScreenTimeStatsHelper.queryTodayAppUsage(context)
                        },
                        modifier = Modifier.testTag("refresh_usage_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            }

            // Daily Goal & Progress Summary
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = CyberWarningAmber)
                            Spacer(Modifier.width(8.dp))
                            Text("Today's Screen Time", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${totalMinutesToday / 60}h ${totalMinutesToday % 60}m / ${dailyGoalMinutes / 60}h ${dailyGoalMinutes % 60}m",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (overGoal) CyberDangerRed else CyberSafeGreen
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress.coerceAtMost(1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = if (overGoal) CyberDangerRed else CyberBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Daily Screen-Time Goal: ${goalSlider.roundToInt()} minutes", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = goalSlider,
                        onValueChange = { goalSlider = it },
                        onValueChangeFinished = {
                            onUpdateDailyGoal(goalSlider.roundToInt())
                            onMarkCompleted()
                        },
                        valueRange = 60f..480f
                    )
                }
            }

            // Usage Chart
            if (displayedEntries.isNotEmpty()) {
                item {
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Text("App Usage Breakdown", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        val maxMins = (displayedEntries.maxOfOrNull { it.minutesToday } ?: 60).coerceAtLeast(1)
                        val barPrimary = CyberBlue
                        val barSecondary = CyberPurple
                        displayedEntries.take(6).forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = entry.appName,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.width(110.dp),
                                    maxLines = 1
                                )
                                Canvas(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(16.dp)
                                ) {
                                    val ratio = entry.minutesToday.toFloat() / maxMins
                                    drawRoundRect(
                                        color = barSecondary.copy(alpha = 0.2f),
                                        size = Size(size.width, size.height),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawRoundRect(
                                        color = if (idx % 2 == 0) barPrimary else barSecondary,
                                        topLeft = Offset.Zero,
                                        size = Size((size.width * ratio).coerceAtLeast(8f), size.height),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${entry.minutesToday}m",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Manual Tracking Fallback
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Manual Usage Log (Alternative Tracker)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Log or adjust daily app minutes manually if Usage Access is disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualAppName,
                            onValueChange = { manualAppName = it },
                            label = { Text("App / Category") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f).testTag("manual_app_name_input")
                        )
                        OutlinedTextField(
                            value = manualMinutes,
                            onValueChange = { manualMinutes = it.filter(Char::isDigit) },
                            label = { Text("Mins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f).testTag("manual_app_mins_input")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val mins = manualMinutes.toIntOrNull()
                            if (manualAppName.isNotBlank() && mins != null) {
                                onSaveManualEntry(manualAppName.trim(), mins)
                                manualAppName = ""
                                manualMinutes = ""
                                onMarkCompleted()
                            }
                        },
                        enabled = manualAppName.isNotBlank() && (manualMinutes.toIntOrNull() ?: 0) > 0,
                        modifier = Modifier.fillMaxWidth().testTag("save_manual_screen_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Log Screen Time Entry")
                    }
                }
            }

            // Digital Wellbeing Recommendations
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Digital Wellbeing Recommendations", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    val recs = listOf(
                        "Enable Grayscale / Bedtime mode 45 minutes before sleeping to curb doom-scrolling.",
                        "Set per-app timers (e.g., 30–45 mins) on short-video and social platforms.",
                        "Disable non-essential promotional push notifications to prevent attention hijacking.",
                        "Follow the 20-20-20 eye rule: every 20 minutes, look 20 feet away for 20 seconds."
                    )
                    recs.forEach { rec ->
                        Text("• $rec", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}
