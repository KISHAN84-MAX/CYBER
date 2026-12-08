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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.seed.CyberSeedEducationalData
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber

@Composable
fun SocialMediaAwarenessScreen(
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val topics = CyberSeedEducationalData.socialMediaTopics

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Social Media Awareness",
                subtitle = "Privacy & Account Hardening",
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
            items(topics, key = { it.id }) { item ->
                CyberCard(
                    borderColor = CyberPurple.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = CyberPurple)
                        Spacer(Modifier.width(10.dp))
                        Text(item.platformOrTopic, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(item.riskSummary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Real-World Scenario:", style = MaterialTheme.typography.titleSmall, color = CyberWarningAmber)
                    Text(item.realWorldExample, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Text("Safety Recommendations:", style = MaterialTheme.typography.titleSmall, color = CyberSafeGreen)
                    item.safetyRecommendations.forEach { rec ->
                        Text("• $rec", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_social_media_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Module Completed (+15 Score Earned)" else "Mark Social Media Awareness Learned")
                }
            }
        }
    }
}
