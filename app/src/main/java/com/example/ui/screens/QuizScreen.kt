package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalQuizHistoryEntity
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResult
import com.example.data.model.UiState
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberDangerRed
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSafeGreen
import com.example.ui.theme.CyberWarningAmber

private enum class QuizStage { LOBBY, PLAYING, SUMMARY }

@Composable
fun QuizScreen(
    allQuestions: List<QuizQuestion>,
    quizResultsState: UiState<List<QuizResult>>,
    localQuizHistory: List<LocalQuizHistoryEntity>,
    onSaveQuizResult: (category: String, score: Int, totalQuestions: Int) -> Unit,
    onBack: () -> Unit
) {
    val categories = remember(allQuestions) {
        listOf("All Modules") + allQuestions.map { it.category }.distinct().sorted()
    }
    var selectedCategory by remember { mutableStateOf("All Modules") }
    var stage by remember { mutableStateOf(QuizStage.LOBBY) }
    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var missedCategories by remember { mutableStateOf<List<String>>(emptyList()) }

    fun startQuiz(questionLimit: Int) {
        val pool = if (selectedCategory == "All Modules") {
            allQuestions.shuffled()
        } else {
            allQuestions.filter { it.category == selectedCategory }.shuffled()
        }
        activeQuestions = pool.take(questionLimit.coerceAtMost(pool.size))
        currentIndex = 0
        selectedOption = null
        score = 0
        missedCategories = emptyList()
        if (activeQuestions.isNotEmpty()) stage = QuizStage.PLAYING
    }

    Scaffold(
        topBar = {
            CyberTopBar(
                title = "Quiz & Assessment",
                subtitle = "${allQuestions.size} Question Cyber Bank",
                onBack = {
                    if (stage == QuizStage.PLAYING) stage = QuizStage.LOBBY
                    else onBack()
                }
            )
        }
    ) { innerPadding ->
        when (stage) {
            QuizStage.LOBBY -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberCard(borderColor = CyberPurple.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Quiz, contentDescription = null, tint = CyberPurple)
                                Spacer(Modifier.width(10.dp))
                                Text("Select Module & Assessment Mode", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Test your readiness across ${allQuestions.size} curated cybersecurity questions. Results sync automatically to Firestore.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { startQuiz(10) },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("start_quick_quiz_button")
                                ) {
                                    Text("Quick 10 Quiz")
                                }
                                OutlinedButton(
                                    onClick = { startQuiz(allQuestions.size) },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("start_full_quiz_button")
                                ) {
                                    Text("Full Bank (${if (selectedCategory == "All Modules") allQuestions.size else allQuestions.count { it.category == selectedCategory }})")
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = "Quiz History",
                            subtitle = "Synced with Firestore & offline Room cache"
                        )
                    }

                    val cloudResults = (quizResultsState as? UiState.Success)?.data.orEmpty()
                    if (cloudResults.isNotEmpty()) {
                        items(cloudResults, key = { it.id }) { res ->
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(res.category, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Score: ${res.score}/${res.totalQuestions}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    SeverityBadge("${res.percentage}%")
                                }
                            }
                        }
                    } else if (localQuizHistory.isNotEmpty()) {
                        items(localQuizHistory, key = { it.localId }) { res ->
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(res.category, style = MaterialTheme.typography.titleSmall)
                                        Text("Score: ${res.score}/${res.totalQuestions}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    SeverityBadge("${res.percentage}%")
                                }
                            }
                        }
                    } else {
                        item {
                            CyberCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "No completed quizzes yet. Start a Quick 10 Quiz above!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            QuizStage.PLAYING -> {
                val question = activeQuestions[currentIndex]
                val answered = selectedOption != null
                val correctIdx = question.correctAnswerIndex.toInt()

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Question ${currentIndex + 1} of ${activeQuestions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberBlue
                            )
                            SeverityBadge(question.category)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / activeQuestions.size },
                            modifier = Modifier.fillMaxWidth().height(7.dp)
                        )
                    }

                    item {
                        CyberCard(modifier = Modifier.fillMaxWidth()) {
                            Text(question.question, style = MaterialTheme.typography.titleLarge)
                        }
                    }

                    items(question.options.indices.toList()) { idx ->
                        val isSelected = selectedOption == idx
                        val isCorrectOption = idx == correctIdx
                        val borderColor = when {
                            !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            isCorrectOption -> CyberSafeGreen
                            isSelected && !isCorrectOption -> CyberDangerRed
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                        val bgColor = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> CyberSafeGreen.copy(alpha = 0.14f)
                            isSelected && !isCorrectOption -> CyberDangerRed.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            onClick = {
                                if (!answered) {
                                    selectedOption = idx
                                    if (idx == correctIdx) {
                                        score++
                                    } else {
                                        missedCategories = missedCategories + question.category
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier.fillMaxWidth().testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${'A' + idx}. ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberBlue
                                )
                                Text(
                                    text = question.options[idx],
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    if (answered) {
                        item {
                            val gotItRight = selectedOption == correctIdx
                            CyberCard(
                                borderColor = if (gotItRight) CyberSafeGreen else CyberWarningAmber,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (gotItRight) "Correct!" else "Incorrect — Review Explanation",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (gotItRight) CyberSafeGreen else CyberDangerRed
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(question.explanation, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        item {
                            val isLast = currentIndex == activeQuestions.lastIndex
                            Button(
                                onClick = {
                                    if (!isLast) {
                                        currentIndex++
                                        selectedOption = null
                                    } else {
                                        onSaveQuizResult(selectedCategory, score, activeQuestions.size)
                                        stage = QuizStage.SUMMARY
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_next_button")
                            ) {
                                Text(if (isLast) "Finish & View Results" else "Next Question")
                            }
                        }
                    }
                }
            }

            QuizStage.SUMMARY -> {
                val total = activeQuestions.size.coerceAtLeast(1)
                val percentage = ((score.toDouble() / total) * 100.0).toInt()
                val recommendation = when {
                    percentage >= 85 -> "Outstanding cyber awareness! Keep staying updated via Live Cybercrime Alerts."
                    percentage >= 60 -> "Good foundation. Review the modules below where you missed questions."
                    else -> "Recommended: Study Cyber Safety, UPI & Banking Safety, and Online Scam Awareness before retaking."
                }
                val weakAreas = missedCategories.distinct()

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberCard(borderColor = CyberBlue, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = "Results",
                                    tint = CyberWarningAmber,
                                    modifier = Modifier.padding(8.dp)
                                )
                                Text("Quiz Completed!", style = MaterialTheme.typography.headlineMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "$score / $total ($percentage%)",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = CyberBlue,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                SeverityBadge(if (percentage >= 70) "Strong" else "Needs Review")
                            }
                        }
                    }

                    item {
                        CyberCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Learning Recommendations", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(recommendation, style = MaterialTheme.typography.bodyMedium)
                            if (weakAreas.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text("Focus Areas:", style = MaterialTheme.typography.titleSmall, color = CyberWarningAmber)
                                weakAreas.forEach { area ->
                                    Text("• Review $area module", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { startQuiz(10) },
                                modifier = Modifier.weight(1f).testTag("retake_quiz_button")
                            ) {
                                Text("Retake Quiz")
                            }
                            OutlinedButton(
                                onClick = { stage = QuizStage.LOBBY },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("History")
                            }
                        }
                    }
                }
            }
        }
    }
}
