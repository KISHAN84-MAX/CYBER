package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.seed.CyberSeedEducationalData
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberSafeGreen

@Composable
fun UpiBankingSafetyScreen(
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sections = CyberSeedEducationalData.upiSafetySections

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "UPI & Banking Safety",
                subtitle = "Indian Digital Payment Security",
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
                WarningBanner(
                    title = "CRITICAL FINANCIAL SAFETY RULE",
                    message = stringResource(R.string.upi_critical_warning),
                    icon = Icons.Default.GppBad,
                    accentColor = CyberDangerRed
                )
            }

            item {
                CyberCard(borderColor = CyberSafeGreen.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Text("Official Cybercrime Reporting Channels", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Report financial fraud within the golden hour to help freeze fraudulent transfers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberDangerRed),
                            modifier = Modifier.weight(1f).testTag("call_1930_button")
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Call 1930")
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cybercrime.gov.in")))
                            },
                            modifier = Modifier.weight(1f).testTag("open_cybercrime_portal_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Portal")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "National Cyber Crime Portal: https://cybercrime.gov.in • Helpline: 1930",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberSafeGreen
                    )
                }
            }

            items(sections, key = { it.id }) { section ->
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = CyberSafeGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(section.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        section.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    section.keyRules.forEach { rule ->
                        Text("• $rule", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_upi_safety_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCompleted) "Module Completed (+15 Score Earned)" else "Mark UPI & Banking Safety Learned")
                }
            }
        }
    }
}
