package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SeverityBadge
import com.example.ui.components.WarningBanner
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber
import com.example.util.PasswordSecurityAnalyzer
import com.example.util.PasswordStrengthLevel
import kotlin.math.roundToInt

@Composable
fun PasswordLabScreen(
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var testPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var genLength by remember { mutableFloatStateOf(16f) }
    var includeUpper by remember { mutableStateOf(true) }
    var includeDigits by remember { mutableStateOf(true) }
    var includeSymbols by remember { mutableStateOf(true) }
    var generatedPassword by remember {
        mutableStateOf(PasswordSecurityAnalyzer.generateSecurePassword(16, true, true, true, true))
    }
    var copiedNotice by remember { mutableStateOf(false) }

    val analysis = remember(testPassword) { PasswordSecurityAnalyzer.analyze(testPassword) }
    val strengthColor = when (analysis.level) {
        PasswordStrengthLevel.EMPTY -> MaterialTheme.colorScheme.outline
        PasswordStrengthLevel.WEAK -> CyberDangerRed
        PasswordStrengthLevel.MEDIUM -> CyberWarningAmber
        PasswordStrengthLevel.STRONG, PasswordStrengthLevel.VERY_STRONG -> CyberSafeGreen
    }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Password Security Lab",
                subtitle = "100% On-Device Local Analysis",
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
                    title = "Zero-Storage Privacy Guarantee",
                    message = "Passwords entered here are evaluated strictly in local device memory and are NEVER stored, logged, or uploaded to any server.",
                    icon = Icons.Default.Lock,
                    accentColor = CyberSafeGreen
                )
            }

            // Password Strength Checker
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Password Strength Checker", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = testPassword,
                        onValueChange = {
                            testPassword = it
                            if (it.length >= 8) onMarkCompleted()
                        },
                        label = { Text("Test a password locally") },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("password_lab_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeverityBadge(analysis.level.label)
                        Text(
                            "Entropy: ~${analysis.entropyBits} bits • ${analysis.length} chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { analysis.level.score / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = strengthColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Security Suggestions:", style = MaterialTheme.typography.titleSmall)
                    analysis.suggestions.forEach { tip ->
                        Text("• $tip", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            // Secure Random Password Generator
            item {
                CyberCard(borderColor = CyberBlue.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                    Text("Secure Random Password Generator", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = generatedPassword,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                        color = CyberBlue,
                        modifier = Modifier.testTag("generated_password_text")
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Length: ${genLength.roundToInt()} characters", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = genLength,
                        onValueChange = { genLength = it },
                        valueRange = 10f..28f
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeUpper, onCheckedChange = { includeUpper = it })
                        Text("A–Z", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = includeDigits, onCheckedChange = { includeDigits = it })
                        Text("0–9", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = includeSymbols, onCheckedChange = { includeSymbols = it })
                        Text("!@#", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                generatedPassword = PasswordSecurityAnalyzer.generateSecurePassword(
                                    length = genLength.roundToInt(),
                                    includeUpper = includeUpper,
                                    includeLower = true,
                                    includeDigits = includeDigits,
                                    includeSymbols = includeSymbols
                                )
                                copiedNotice = false
                                onMarkCompleted()
                            },
                            modifier = Modifier.weight(1f).testTag("generate_password_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Generate")
                        }
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Generated Password", generatedPassword))
                                copiedNotice = true
                            },
                            modifier = Modifier.testTag("copy_password_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (copiedNotice) "Copied" else "Copy")
                        }
                    }
                }
            }

            // Common Attacks & 2FA Education
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = CyberBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Common Password Attacks & 2FA", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    val attacks = listOf(
                        "Brute-Force Attack: Automated software tests billions of combinations per second. Short 6–8 char passwords crack rapidly.",
                        "Dictionary Attack: Tests real words, names, and common substitutions like 'Admin@123'.",
                        "Credential Stuffing: Reuses leaked email/password pairs from breached websites across banking and social accounts.",
                        "Rainbow Table Attack: Precomputed hashes crack unsalted weak passwords instantly.",
                        "Two-Factor Authentication (2FA): Always pair strong unique passwords with an Authenticator app (TOTP) or Passkey."
                    )
                    attacks.forEach { itemText ->
                        Text("• $itemText", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }
    }
}
