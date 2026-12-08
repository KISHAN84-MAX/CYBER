package com.example.util

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import java.security.SecureRandom
import java.util.Calendar
import kotlin.math.log2

// --- 1. PASSWORD SECURITY LAB (100% LOCAL ON-DEVICE) ---

enum class PasswordStrengthLevel(val label: String, val score: Int) {
    EMPTY("Enter a password", 0),
    WEAK("Weak", 25),
    MEDIUM("Medium", 55),
    STRONG("Strong", 82),
    VERY_STRONG("Very Strong", 100)
}

data class PasswordAnalysisResult(
    val level: PasswordStrengthLevel,
    val length: Int,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean,
    val hasSpecial: Boolean,
    val entropyBits: Int,
    val suggestions: List<String>
)

object PasswordSecurityAnalyzer {
    private val commonWeakPatterns = listOf(
        "password", "123456", "qwerty", "admin", "letmein", "welcome", "india123", "abc123", "iloveyou"
    )

    fun analyze(password: String): PasswordAnalysisResult {
        if (password.isEmpty()) {
            return PasswordAnalysisResult(
                level = PasswordStrengthLevel.EMPTY,
                length = 0,
                hasUppercase = false,
                hasLowercase = false,
                hasDigit = false,
                hasSpecial = false,
                entropyBits = 0,
                suggestions = listOf("Enter a sample password to evaluate locally. Nothing is ever stored or uploaded.")
            )
        }

        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }

        var charsetSize = 0
        if (hasUpper) charsetSize += 26
        if (hasLower) charsetSize += 26
        if (hasDigit) charsetSize += 10
        if (hasSpecial) charsetSize += 32
        val entropy = if (charsetSize > 0) (password.length * log2(charsetSize.toDouble())).toInt() else 0

        val lowerPass = password.lowercase()
        val hasCommonPattern = commonWeakPatterns.any { lowerPass.contains(it) }
        val hasRepeatedChars = Regex("(.)\\1{2,}").containsMatchIn(password)

        val suggestions = mutableListOf<String>()
        if (password.length < 12) suggestions.add("Use at least 12 characters for strong brute-force resistance.")
        if (!hasUpper) suggestions.add("Add uppercase letters (A–Z).")
        if (!hasLower) suggestions.add("Add lowercase letters (a–z).")
        if (!hasDigit) suggestions.add("Include numbers (0–9).")
        if (!hasSpecial) suggestions.add("Add special symbols (e.g., ! @ # $ % & *).")
        if (hasCommonPattern) suggestions.add("Avoid common dictionary words or predictable sequences like '123456' or 'password'.")
        if (hasRepeatedChars) suggestions.add("Avoid repeating the same character 3 or more times in a row.")

        val varietyCount = listOf(hasUpper, hasLower, hasDigit, hasSpecial).count { it }
        val level = when {
            password.length < 8 || hasCommonPattern || varietyCount <= 1 -> PasswordStrengthLevel.WEAK
            password.length < 11 || varietyCount < 3 || entropy < 50 -> PasswordStrengthLevel.MEDIUM
            password.length >= 14 && varietyCount == 4 && entropy >= 75 && !hasRepeatedChars -> PasswordStrengthLevel.VERY_STRONG
            else -> PasswordStrengthLevel.STRONG
        }

        if (suggestions.isEmpty()) {
            suggestions.add("Excellent! Use this unique password for a single account only and pair with 2FA.")
        }

        return PasswordAnalysisResult(
            level = level,
            length = password.length,
            hasUppercase = hasUpper,
            hasLowercase = hasLower,
            hasDigit = hasDigit,
            hasSpecial = hasSpecial,
            entropyBits = entropy,
            suggestions = suggestions
        )
    }

    fun generateSecurePassword(
        length: Int = 16,
        includeUpper: Boolean = true,
        includeLower: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true
    ): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "!@#$%^&*()-_=+[]{}"

        val pools = mutableListOf<String>()
        if (includeUpper) pools.add(upper)
        if (includeLower) pools.add(lower)
        if (includeDigits) pools.add(digits)
        if (includeSymbols) pools.add(symbols)
        if (pools.isEmpty()) pools.add(lower + digits)

        val rng = SecureRandom()
        val chars = mutableListOf<Char>()
        pools.forEach { pool -> chars.add(pool[rng.nextInt(pool.length)]) }
        val combined = pools.joinToString("")
        val targetLength = length.coerceIn(8, 32)
        while (chars.size < targetLength) {
            chars.add(combined[rng.nextInt(combined.length)])
        }
        chars.shuffle(rng)
        return chars.joinToString("")
    }
}

// --- 2. FAKE NEWS INDICATOR ANALYZER ---

data class FakeNewsAnalysisResult(
    val riskLabel: String,
    val indicatorScore: Int,
    val suspiciousIndicators: List<String>,
    val misleadingLanguageFindings: List<String>,
    val verificationSteps: List<String>
)

object FakeNewsHeuristicAnalyzer {
    private val sensationalPhrases = listOf(
        "shocking", "miracle cure", "100% guaranteed", "share before deleted", "doctors hate",
        "secret revealed", "breaking exclusive", "forward to 10 groups", "free money",
        "won lottery", "banned video", "government hiding", "overnight rich", "guaranteed cure"
    )
    private val suspiciousUrlShorteners = listOf("bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "ow.ly")
    private val riskyTlds = listOf(".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".click", ".buzz")

    fun analyze(newsText: String, newsUrl: String): FakeNewsAnalysisResult {
        val indicators = mutableListOf<String>()
        val languageFindings = mutableListOf<String>()
        var riskPoints = 0

        val trimmedText = newsText.trim()
        val trimmedUrl = newsUrl.trim()

        if (trimmedText.isNotEmpty()) {
            val lower = trimmedText.lowercase()
            val matchedPhrases = sensationalPhrases.filter { lower.contains(it) }
            if (matchedPhrases.isNotEmpty()) {
                riskPoints += matchedPhrases.size * 18
                languageFindings.add("Sensational or viral manipulation phrasing detected: ${matchedPhrases.joinToString(", ")}.")
            }

            val exclamations = trimmedText.count { it == '!' }
            if (exclamations >= 3) {
                riskPoints += 15
                languageFindings.add("Excessive exclamation marks ($exclamations) often indicate emotional bait.")
            }

            val letters = trimmedText.filter { it.isLetter() }
            if (letters.length >= 12) {
                val upperRatio = letters.count { it.isUpperCase() }.toFloat() / letters.length
                if (upperRatio > 0.35f) {
                    riskPoints += 15
                    languageFindings.add("Heavy ALL-CAPS usage (${(upperRatio * 100).toInt()}%) suggests alarmist framing.")
                }
            }

            val hasAttribution = listOf("according to", "reuters", "pti", "who", "ministry", "published in", "report by")
                .any { lower.contains(it) }
            if (!hasAttribution && trimmedText.length > 40) {
                riskPoints += 18
                indicators.add("No verifiable primary source, named institution, or date citation found in the text.")
            }

            if (lower.contains("guaranteed") || lower.contains("100%")) {
                riskPoints += 12
                languageFindings.add("Absolute or unsupported certainty claims ('100%', 'guaranteed') require evidence check.")
            }
        }

        if (trimmedUrl.isNotEmpty()) {
            val lowerUrl = trimmedUrl.lowercase()
            if (lowerUrl.startsWith("http://")) {
                riskPoints += 15
                indicators.add("Unencrypted HTTP URL (lacks HTTPS TLS security).")
            }
            if (suspiciousUrlShorteners.any { lowerUrl.contains(it) }) {
                riskPoints += 20
                indicators.add("URL shortener masks the true destination domain.")
            }
            if (riskyTlds.any { lowerUrl.contains(it) }) {
                riskPoints += 20
                indicators.add("Domain uses a high-abuse top-level domain often seen in clickbait or phishing sites.")
            }
            if (lowerUrl.contains("whatsapp") || lowerUrl.contains("blogspot") || lowerUrl.contains("wordpress")) {
                riskPoints += 10
                indicators.add("Unverified blog or social forward link—check if mainstream outlets corroborate.")
            }
        }

        if (indicators.isEmpty() && languageFindings.isEmpty()) {
            indicators.add("No obvious surface clickbait patterns flagged, though subtle misinformation may still exist.")
        }

        val clampedScore = riskPoints.coerceIn(0, 100)
        val label = when {
            clampedScore >= 55 -> "High Suspicion Indicators"
            clampedScore >= 25 -> "Moderate Caution Advised"
            else -> "Low Surface Risk (Still Verify)"
        }

        val verificationSteps = listOf(
            "Search the headline on two independent mainstream news outlets.",
            "Check official government/health portals if the claim mentions policies, schemes, or medicine.",
            "Verify viral images or videos using reverse image search before forwarding.",
            "Cross-check claims on PIB Fact Check, Alt News, BOOM Live, or Reuters Fact Check."
        )

        return FakeNewsAnalysisResult(
            riskLabel = label,
            indicatorScore = clampedScore,
            suspiciousIndicators = indicators,
            misleadingLanguageFindings = languageFindings,
            verificationSteps = verificationSteps
        )
    }
}

// --- 3. DIGITAL FOOTPRINT CHECKER (VOLUNTARY INPUT ONLY) ---

data class FootprintExposureFinding(
    val category: String,
    val detail: String,
    val severity: String
)

data class FootprintAnalysisResult(
    val exposureScore: Int,
    val riskLevel: String,
    val findings: List<FootprintExposureFinding>,
    val recommendations: List<String>
)

object DigitalFootprintAnalyzer {
    private val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
    private val phoneRegex = Regex("(\\+?\\d{1,3}[\\s-]?)?(\\d[\\s-]?){9,12}")
    private val dobRegex = Regex("\\b(\\d{1,2}[/-]\\d{1,2}[/-](19|20)\\d{2}|born\\s+in\\s+(19|20)\\d{2})\\b", RegexOption.IGNORE_CASE)
    private val pinRegex = Regex("\\b[1-9][0-9]{5}\\b")
    private val locationCues = listOf("lives at", "home address", "house no", "flat ", "hostel", "sector ", "street", "college", "school", "work at")

    fun analyzePublicBio(profileText: String): FootprintAnalysisResult {
        val findings = mutableListOf<FootprintExposureFinding>()
        var penalty = 0
        val lower = profileText.lowercase()

        if (emailRegex.containsMatchIn(profileText)) {
            penalty += 22
            findings.add(FootprintExposureFinding("Exposed Email", "Email address detected in public bio—increases spam & targeted phishing risk.", "High"))
        }
        if (phoneRegex.containsMatchIn(profileText)) {
            penalty += 28
            findings.add(FootprintExposureFinding("Exposed Phone Number", "Phone number detected—risks spam calls, WhatsApp scams, and SIM-swap targeting.", "Critical"))
        }
        if (dobRegex.containsMatchIn(profileText)) {
            penalty += 20
            findings.add(FootprintExposureFinding("Birth Date / Year", "Birth date cues help attackers answer security questions or guess PINs.", "High"))
        }
        if (pinRegex.containsMatchIn(profileText)) {
            penalty += 15
            findings.add(FootprintExposureFinding("Postal PIN Code", "Postal PIN code narrows down physical location.", "Medium"))
        }
        val matchedCue = locationCues.firstOrNull { lower.contains(it) }
        if (matchedCue != null) {
            penalty += 15
            findings.add(FootprintExposureFinding("Workplace / Address Cue", "Location or institutional detail ('$matchedCue') increases social-engineering accuracy.", "Medium"))
        }
        if (lower.contains("vacation") || lower.contains("travelling") || lower.contains("out of town")) {
            penalty += 10
            findings.add(FootprintExposureFinding("Live Travel Status", "Broadcasting travel absences can pose physical and social-engineering risks.", "Low"))
        }

        val score = penalty.coerceIn(0, 100)
        val riskLevel = when {
            score >= 55 -> "High Privacy Exposure"
            score >= 25 -> "Moderate Exposure"
            else -> "Low Exposure"
        }

        val recommendations = listOf(
            "Remove personal phone numbers and primary emails from public social bios.",
            "Keep your birth year, address, and daily routine private.",
            "Set old social media posts to 'Friends Only' and review tagged photos.",
            "Use a dedicated secondary email alias for public creator/contact bios."
        )

        return FootprintAnalysisResult(
            exposureScore = score,
            riskLevel = riskLevel,
            findings = findings,
            recommendations = recommendations
        )
    }
}

// --- 4. SCREEN TIME USAGE STATS HELPER ---

data class AppUsageEntry(
    val appName: String,
    val packageName: String,
    val minutesToday: Int,
    val isFromSystemStats: Boolean
)

object ScreenTimeStatsHelper {
    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun queryTodayAppUsage(context: Context): List<AppUsageEntry> {
        if (!hasUsageStatsPermission(context)) return emptyList()
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
            ?: return emptyList()

        val pm = context.packageManager
        return stats
            .filter { it.totalTimeInForeground >= 60_000L }
            .groupBy { it.packageName }
            .mapNotNull { (pkg, entries) ->
                val totalMs = entries.sumOf { it.totalTimeInForeground }
                val mins = (totalMs / 60_000L).toInt()
                if (mins <= 0) return@mapNotNull null
                val label = try {
                    val info = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(info).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    pkg.substringAfterLast('.')
                }
                AppUsageEntry(
                    appName = label,
                    packageName = pkg,
                    minutesToday = mins,
                    isFromSystemStats = true
                )
            }
            .sortedByDescending { it.minutesToday }
            .take(10)
    }
}
