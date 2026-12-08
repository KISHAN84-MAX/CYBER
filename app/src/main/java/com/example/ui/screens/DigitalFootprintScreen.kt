package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber
import com.example.util.DigitalFootprintAnalyzer
import com.example.util.FootprintAnalysisResult

@Composable
fun DigitalFootprintScreen(
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    var bioText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<FootprintAnalysisResult?>(null) }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Digital Footprint Checker",
                subtitle = "Voluntary Bio Privacy Inspection",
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
                    title = "Privacy Scope Notice",
                    message = stringResource(R.string.footprint_disclaimer),
                    icon = Icons.Default.PrivacyTip,
                    accentColor = CyberBlue
                )
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = CyberBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("What Is a Digital Footprint?", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Your digital footprint is the trail of public bios, comments, tagged photos, phone numbers, and locations you leave online. Scammers combine small overshared details to craft convincing impersonation or identity-theft attacks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Check Public Profile Text for Exposed PII", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bioText,
                        onValueChange = { bioText = it },
                        label = { Text("Paste public social bio or 'About Me' text") },
                        placeholder = { Text("e.g., CS Student at ABC College | Born in 2004 | Contact: ...") },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("footprint_bio_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (bioText.isNotBlank()) {
                                    result = DigitalFootprintAnalyzer.analyzePublicBio(bioText)
                                    onMarkCompleted()
                                }
                            },
                            enabled = bioText.isNotBlank(),
                            modifier = Modifier.weight(1f).testTag("footprint_check_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Inspect Exposure")
                        }
                        OutlinedButton(
                            onClick = {
                                bioText = "CS Final Year at Tech Campus Hostel, Sector 14, PIN 560001 | Born 14/05/2004 | Call 9876543210 | john.doe@mail.com"
                                result = DigitalFootprintAnalyzer.analyzePublicBio(bioText)
                            }
                        ) {
                            Text("Sample")
                        }
                    }
                }
            }

            if (result != null) {
                val res = result!!
                item {
                    CyberCard(borderColor = CyberWarningAmber.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Exposure Assessment", style = MaterialTheme.typography.titleMedium)
                            SeverityBadge(res.riskLevel)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Exposure Risk Score: ${res.exposureScore}/100", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(10.dp))

                        if (res.findings.isEmpty()) {
                            Text(
                                "No obvious email, phone, DOB, or address patterns were detected in the entered text.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberSafeGreen
                            )
                        } else {
                            res.findings.forEach { finding ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(finding.category, style = MaterialTheme.typography.titleSmall)
                                    SeverityBadge(finding.severity)
                                }
                                Text(finding.detail, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Privacy Recommendations:", style = MaterialTheme.typography.titleSmall, color = CyberSafeGreen)
                        res.recommendations.forEach { rec ->
                            Text("• $rec", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}
