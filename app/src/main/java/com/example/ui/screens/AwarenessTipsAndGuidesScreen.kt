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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.data.model.AwarenessTip
import com.example.data.model.SafetyGuide
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.ElectricBlue

@Composable
fun AwarenessTipsScreen(
    tips: List<AwarenessTip>,
    isCompleted: Boolean,
    onOpenGuides: () -> Unit,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Awareness Tips",
                subtitle = "${tips.size} Essential Security Habits",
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
                Button(
                    onClick = onOpenGuides,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("read_safety_guides_button")
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Read Safety Guides (Detailed Articles)")
                }
            }

            itemsIndexed(tips, key = { idx, tip -> "${tip.id}_$idx" }) { index, tip ->
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = CyberWarningAmber)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${index + 1}. ${tip.title}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        SeverityBadge(tip.category)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tip.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_tips_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Tips Reviewed (+15 Score Earned)" else "Mark Awareness Tips Reviewed")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyGuidesScreen(
    guides: List<SafetyGuide>,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    var selectedGuide by remember { mutableStateOf<SafetyGuide?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Safety Guides",
                subtitle = "Real-Time Educational Library",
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
            items(guides, key = { it.id }) { guide ->
                CyberCard(
                    onClick = { selectedGuide = guide },
                    borderColor = ElectricBlue.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth().testTag("guide_card_${guide.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeverityBadge(guide.category)
                        Text(
                            "${guide.readTimeMinutes} min read",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberBlue
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        guide.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_guides_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Guides Completed (+15 Score Earned)" else "Mark Safety Guides Read")
                }
            }
        }
    }

    if (selectedGuide != null) {
        val guide = selectedGuide!!
        ModalBottomSheet(
            onDismissRequest = { selectedGuide = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                SeverityBadge(guide.category)
                Spacer(Modifier.height(8.dp))
                Text(guide.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text("${guide.readTimeMinutes} minute read", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                Spacer(Modifier.height(12.dp))
                Text(guide.content, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
