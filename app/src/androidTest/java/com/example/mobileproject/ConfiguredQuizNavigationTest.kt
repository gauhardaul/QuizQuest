package com.example.mobileproject

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.data.QuizDifficulty
import com.example.mobileproject.data.questionsFor
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ConfiguredQuizNavigationTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedConfigurationSurvivesRetryAndTheAttemptAppearsInHistory() {
        val requests = mutableListOf<Pair<String, QuizConfig>>()
        compose.setQuizTestContent { topic, config ->
            requests += topic to config
            questionsFor(topic).take(1)
        }

        compose.onNodeWithText("Hard").performClick()
        compose.onNodeWithText("10").performClick()
        compose.onNodeWithText("Math").performClick()
        compose.onNodeWithText("Question 1 of 1").assertExists()
        compose.onNodeWithText("4").performClick()
        compose.onNodeWithText("Finish Quiz").performClick()
        compose.onNodeWithText("1 / 1").assertExists()

        compose.onNodeWithText("Try Again").performClick()
        compose.onNodeWithText("Question 1 of 1").assertExists()
        val request = "Math" to QuizConfig(QuizDifficulty.Hard, 10)
        compose.runOnIdle { assertEquals(listOf(request, request), requests) }

        compose.onNodeWithText("Back").performClick()
        compose.onNodeWithText("History").performClick()
        compose.onNodeWithText("1/1").assertExists()
    }
}
