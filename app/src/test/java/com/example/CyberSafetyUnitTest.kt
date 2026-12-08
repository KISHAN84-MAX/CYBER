package com.example

import com.example.data.seed.CyberSeedEducationalData
import com.example.data.seed.CyberSeedQuizData
import com.example.ui.screens.validateRegistrationInputs
import com.example.util.DigitalFootprintAnalyzer
import com.example.util.FakeNewsHeuristicAnalyzer
import com.example.util.PasswordSecurityAnalyzer
import com.example.util.PasswordStrengthLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberSafetyUnitTest {

    @Test
    fun registrationValidation_enforcesExactFiveCharUsernameAndPasswordPolicy() {
        val shortUsernameErr = validateRegistrationInputs(
            "Aarav Sharma", "abcd", "aarav@example.com", "9876543210", "Secure@123", "Secure@123"
        )
        assertNotNull(shortUsernameErr)

        val weakPassErr = validateRegistrationInputs(
            "Aarav Sharma", "abc12", "aarav@example.com", "9876543210", "weakpass", "weakpass"
        )
        assertNotNull(weakPassErr)

        val mismatchErr = validateRegistrationInputs(
            "Aarav Sharma", "abc12", "aarav@example.com", "9876543210", "Secure@123", "Secure@124"
        )
        assertNotNull(mismatchErr)

        val valid = validateRegistrationInputs(
            "Aarav Sharma", "abc12", "aarav@example.com", "9876543210", "Secure@123", "Secure@123"
        )
        assertNull(valid)
    }

    @Test
    fun passwordLab_correctlyClassifiesWeakAndStrongPasswordsAndGeneratesSecureRandom() {
        val weak = PasswordSecurityAnalyzer.analyze("password123")
        assertEquals(PasswordStrengthLevel.WEAK, weak.level)

        val strong = PasswordSecurityAnalyzer.analyze("K9#mP2!vQ8@zL4xR")
        assertTrue(strong.level == PasswordStrengthLevel.STRONG || strong.level == PasswordStrengthLevel.VERY_STRONG)

        val generated = PasswordSecurityAnalyzer.generateSecurePassword(18)
        assertEquals(18, generated.length)
        assertTrue(generated.any { it.isUpperCase() })
        assertTrue(generated.any { it.isDigit() })
    }

    @Test
    fun fakeNewsAnalyzer_flagsClickbaitAndSuspiciousUrls() {
        val result = FakeNewsHeuristicAnalyzer.analyze(
            newsText = "SHOCKING!! Share before deleted!! 100% guaranteed cure!!!",
            newsUrl = "http://bit.ly/miracle-claim"
        )
        assertTrue(result.indicatorScore >= 55)
        assertTrue(result.suspiciousIndicators.isNotEmpty())
        assertTrue(result.misleadingLanguageFindings.isNotEmpty())
    }

    @Test
    fun digitalFootprintAnalyzer_detectsExposedPii() {
        val result = DigitalFootprintAnalyzer.analyzePublicBio(
            "Contact me at user@example.com or 9876543210. Born 14/05/2003, PIN 560001."
        )
        assertTrue(result.exposureScore >= 55)
        assertTrue(result.findings.size >= 3)
    }

    @Test
    fun seedContent_containsAtLeastFiftyQuizQuestionsAndAllTwelveScams() {
        assertTrue(CyberSeedQuizData.defaultQuizQuestions.size >= 50)
        assertEquals(12, CyberSeedEducationalData.onlineScams.size)
        assertEquals(10, CyberSeedEducationalData.defaultAwarenessTips.size)
        assertEquals(10, CyberSeedEducationalData.cyberSafetyTopics.size)
    }
}
