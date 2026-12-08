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
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.seed.OnlineScamDetail
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineScamScreen(
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedScam by remember { mutableStateOf<OnlineScamDetail?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filteredScams = remember(searchQuery) {
        val all = CyberSeedEducationalData.onlineScams
        if (searchQuery.isBlank()) all
        else all.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Online Scam Awareness",
                subtitle = "12 Fraud Playbooks",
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search scam type (e.g., QR, OTP, Job, Loan)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("scam_search_input")
                )
            }

            items(filteredScams, key = { it.id }) { scam ->
                CyberCard(
                    onClick = { selectedScam = scam },
                    borderColor = CyberDangerRed.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth().testTag("scam_card_${scam.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.GppMaybe, contentDescription = null, tint = CyberDangerRed)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(scam.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    scam.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberBlue
                                )
                            }
                        }
                        SeverityBadge("Inspect")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        scam.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_scams_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Module Completed (+15 Score Earned)" else "Mark Online Scams Module Learned")
                }
            }
        }
    }

    if (selectedScam != null) {
        val scam = selectedScam!!
        ModalBottomSheet(
            onDismissRequest = { selectedScam = null },
            sheetState = sheetState
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(scam.title, style = MaterialTheme.typography.headlineMedium)
                    Text(scam.category, style = MaterialTheme.typography.labelMedium, color = CyberBlue)
                }
                item {
                    Text("1. Description", style = MaterialTheme.typography.titleSmall, color = CyberBlue)
                    Text(scam.description, style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Text("2. How the Scam Works", style = MaterialTheme.typography.titleSmall, color = CyberBlue)
                    Text(scam.howItWorks, style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Text("3. Warning Signs", style = MaterialTheme.typography.titleSmall, color = CyberWarningAmber)
                    scam.warningSigns.forEach { sign ->
                        Text("• $sign", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    Text("4. Real-World Example", style = MaterialTheme.typography.titleSmall, color = CyberWarningAmber)
                    Text(scam.realWorldExample, style = MaterialTheme.typography.bodySmall)
                }
                item {
                    Text("5. Prevention Methods", style = MaterialTheme.typography.titleSmall, color = CyberSafeGreen)
                    scam.preventionMethods.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    Text("6. What to Do If You Become a Victim", style = MaterialTheme.typography.titleSmall, color = CyberDangerRed)
                    scam.victimActionSteps.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
