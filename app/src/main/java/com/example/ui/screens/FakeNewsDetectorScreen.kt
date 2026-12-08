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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.util.FakeNewsAnalysisResult
import com.example.util.FakeNewsHeuristicAnalyzer

private data class FactCheckerSite(val name: String, val url: String, val focus: String)

@Composable
fun FakeNewsDetectorScreen(
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var newsText by remember { mutableStateOf("") }
    var newsUrl by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<FakeNewsAnalysisResult?>(null) }

    val factCheckers = listOf(
        FactCheckerSite("PIB Fact Check (Govt. of India)", "https://factcheck.pib.gov.in/", "Official government policy & scheme claims"),
        FactCheckerSite("Alt News", "https://www.altnews.in/", "Viral Indian news, photos & social forwards"),
        FactCheckerSite("BOOM Live", "https://www.boomlive.in/", "Independent fact-checking & misinformation alerts"),
        FactCheckerSite("Reuters Fact Check", "https://www.reuters.com/fact-check/", "Global news & viral multimedia verification"),
        FactCheckerSite("Snopes", "https://www.snopes.com/", "Global rumors, hoaxes & urban legends")
    )

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Fake News Detector",
                subtitle = "Misinformation Indicator Check",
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
                    title = "Confidence Limitation & Verification Notice",
                    message = stringResource(R.string.fake_news_disclaimer),
                    icon = Icons.Default.Info,
                    accentColor = CyberWarningAmber
                )
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Inspect Headline, Forward, or URL", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newsText,
                        onValueChange = { newsText = it },
                        label = { Text("News headline or forwarded message") },
                        placeholder = { Text("Paste article text or viral forward here...") },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("fake_news_text_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newsUrl,
                        onValueChange = { newsUrl = it },
                        label = { Text("News URL (optional)") },
                        placeholder = { Text("https://example.com/article") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("fake_news_url_input")
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (newsText.isNotBlank() || newsUrl.isNotBlank()) {
                                    result = FakeNewsHeuristicAnalyzer.analyze(newsText, newsUrl)
                                    onMarkCompleted()
                                }
                            },
                            enabled = newsText.isNotBlank() || newsUrl.isNotBlank(),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("fake_news_analyze_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Analyze Indicators")
                        }
                        OutlinedButton(
                            onClick = {
                                newsText = "SHOCKING!! Share before deleted!! 100% guaranteed free government laptop scheme—click http://bit.ly/free-claim now!!!"
                                newsUrl = "http://bit.ly/free-claim"
                                result = FakeNewsHeuristicAnalyzer.analyze(newsText, newsUrl)
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Sample")
                        }
                    }
                }
            }

            if (result != null) {
                val res = result!!
                item {
                    CyberCard(
                        borderColor = CyberBlue.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Indicator Assessment", style = MaterialTheme.typography.titleMedium)
                            SeverityBadge(res.riskLabel)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Heuristic Indicator Index: ${res.indicatorScore}/100 (Surface language & URL check only)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Suspicious Indicators:", style = MaterialTheme.typography.titleSmall, color = CyberWarningAmber)
                        res.suspiciousIndicators.forEach { ind ->
                            Text("• $ind", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }

                        if (res.misleadingLanguageFindings.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text("Misleading Language & Unsupported Claims:", style = MaterialTheme.typography.titleSmall, color = CyberBlue)
                            res.misleadingLanguageFindings.forEach { finding ->
                                Text("• $finding", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Verification Recommendations:", style = MaterialTheme.typography.titleSmall, color = CyberSafeGreen)
                        res.verificationSteps.forEach { step ->
                            Text("• $step", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FactCheck, contentDescription = null, tint = CyberSafeGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Trusted Fact-Checking Websites", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    factCheckers.forEach { site ->
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.url)))
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(site.name, style = MaterialTheme.typography.titleSmall)
                                Text(site.focus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${site.name}")
                        }
                    }
                }
            }
        }
    }
}
