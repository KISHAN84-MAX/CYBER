package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.seed.CyberSeedEducationalData
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber

@Composable
fun CyberSafetyScreen(
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val topics = CyberSeedEducationalData.cyberSafetyTopics
    var expandedId by remember { mutableStateOf<String?>(topics.first().id) }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Cyber Safety",
                subtitle = "10 Core Security Pillars",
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
            items(topics, key = { it.id }) { topic ->
                val isExpanded = expandedId == topic.id
                CyberCard(
                    onClick = { expandedId = if (isExpanded) null else topic.id },
                    borderColor = if (isExpanded) CyberBlue.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = CyberBlue)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(topic.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    topic.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle details"
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(topic.overview, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(10.dp))
                            SeverityBadge("Real-World Example")
                            Spacer(Modifier.height(4.dp))
                            Text(
                                topic.realWorldExample,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberWarningAmber
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("Prevention Methods:", style = MaterialTheme.typography.titleSmall, color = CyberSafeGreen)
                            Spacer(Modifier.height(4.dp))
                            topic.preventionSteps.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("complete_cyber_safety_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Module Completed (+15 Score Earned)" else "Mark Cyber Safety Module Learned (+15 Score)")
                }
            }
        }
    }
}
