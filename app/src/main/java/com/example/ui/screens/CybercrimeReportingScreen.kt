package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IncidentReport
import com.example.data.model.UiState
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityBadge
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CybercrimeReportingScreen(
    reportsState: UiState<List<IncidentReport>>,
    onSubmitReport: (
        incidentType: String,
        description: String,
        incidentDate: String,
        financialLoss: String?,
        contactEmail: String?,
        onResult: (Result<String>) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val incidentTypes = listOf(
        "UPI / QR Payment Scam",
        "OTP / Banking Fraud",
        "Phishing Link / Smishing",
        "Job / Task Offer Scam",
        "Investment / Crypto Fraud",
        "Fake Shopping Website",
        "Social Media Impersonation / Harassment",
        "Instant Loan App Extortion",
        "Other Cyber Incident"
    )
    var typeExpanded by remember { mutableStateOf(false) }
    var incidentType by remember { mutableStateOf(incidentTypes.first()) }
    var description by remember { mutableStateOf("") }
    var incidentDate by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var financialLoss by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var lastReferenceCode by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Cybercrime Reporting",
                subtitle = "Incident Tracker & Official Portals",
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
                    title = "Important Official Filing Notice",
                    message = stringResource(R.string.reporting_disclaimer),
                    icon = Icons.Default.ReportProblem,
                    accentColor = CyberWarningAmber
                )
            }

            item {
                WarningBanner(
                    title = "NEVER Enter Authentication Secrets",
                    message = "Never type OTPs, UPI PINs, ATM PINs, CVVs, or banking passwords into this or any reporting form.",
                    icon = Icons.Default.GppBad,
                    accentColor = CyberDangerRed
                )
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Official Government Reporting", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930"))) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberDangerRed),
                            modifier = Modifier.weight(1f).testTag("report_call_1930")
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Call 1930")
                        }
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cybercrime.gov.in"))) },
                            modifier = Modifier.weight(1f).testTag("report_open_portal")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("cybercrime.gov.in")
                        }
                    }
                }
            }

            // Incident Submission Form
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Log Incident in Your Cyber Tracker", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = !typeExpanded }
                    ) {
                        OutlinedTextField(
                            value = incidentType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Incident Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("incident_type_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            incidentTypes.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        incidentType = option
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Incident Description (min 10 chars, no OTP/PIN)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("incident_description_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = incidentDate,
                        onValueChange = { incidentDate = it },
                        label = { Text("Date of Incident (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("incident_date_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = financialLoss,
                        onValueChange = { financialLoss = it },
                        label = { Text("Approximate Financial Loss (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("incident_loss_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = contactEmail,
                        onValueChange = { contactEmail = it },
                        label = { Text("Contact Email (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("incident_email_input")
                    )

                    if (!feedbackError.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(feedbackError!!, color = CyberDangerRed, style = MaterialTheme.typography.bodySmall)
                    }

                    if (!lastReferenceCode.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        WarningBanner(
                            title = "Incident Logged: $lastReferenceCode",
                            message = "Status: Submitted. Please also report financial fraud via 1930 or https://cybercrime.gov.in.",
                            icon = Icons.Default.CheckCircle,
                            accentColor = CyberSafeGreen
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (description.trim().length < 10) {
                                feedbackError = "Please describe the incident in at least 10 characters."
                                return@Button
                            }
                            isSubmitting = true
                            feedbackError = null
                            onSubmitReport(
                                incidentType,
                                description,
                                incidentDate,
                                financialLoss.ifBlank { null },
                                contactEmail.ifBlank { null }
                            ) { res ->
                                isSubmitting = false
                                res.onSuccess { code ->
                                    lastReferenceCode = code
                                    description = ""
                                    financialLoss = ""
                                }.onFailure { err ->
                                    feedbackError = err.message ?: "Failed to submit report."
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_incident_report_button")
                    ) {
                        if (isSubmitting) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        else Text("Submit Incident Log to Firestore")
                    }
                }
            }

            // Submitted Reports History
            item {
                SectionHeader(
                    title = "Your Submitted Reports",
                    subtitle = "Live status synced with Firestore"
                )
            }

            when (reportsState) {
                is UiState.Loading -> {
                    item {
                        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(reportsState.message, color = CyberDangerRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
                is UiState.Success -> {
                    if (reportsState.data.isEmpty()) {
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "No incident logs submitted yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(reportsState.data, key = { it.id }) { report ->
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        report.referenceCode.ifBlank { "CYB-LOG" },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CyberBlue
                                    )
                                    SeverityBadge(report.status)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(report.incidentType, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Date: ${report.incidentDate}" +
                                        if (report.financialLoss.isNotBlank()) " • Loss: ${report.financialLoss}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(report.description, style = MaterialTheme.typography.bodySmall)
                                if (report.adminNotes.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Admin Guidance: ${report.adminNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberSafeGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
