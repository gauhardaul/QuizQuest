
package com.example.mobileproject.ui.navigation

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.data.QuizDifficulty
import com.example.mobileproject.ui.history.ExportViewModel
import com.example.mobileproject.ui.history.HistoryScreen
import com.example.mobileproject.ui.history.HistoryViewModel
import com.example.mobileproject.ui.quiz.QuizScreen
import com.example.mobileproject.ui.quiz.QuizViewModel
import com.example.mobileproject.ui.results.ResultsScreen
import com.example.mobileproject.ui.statistics.StatisticsScreen
import com.example.mobileproject.ui.statistics.StatisticsViewModel
import com.example.mobileproject.ui.topics.TopicsScreen

private const val quizDestination = "quiz/{topicId}?difficulty={difficulty}&amount={amount}"

private fun quizRoute(topic: String, config: QuizConfig): String =
    "quiz/${Uri.encode(topic)}?difficulty=${config.difficulty.apiValue}&amount=${config.amount}"

@Composable
fun QuizNavHost(
    modifier: Modifier = Modifier,
    quizViewModel: QuizViewModel,
    historyViewModel: HistoryViewModel,
    statisticsViewModel: StatisticsViewModel,
    exportViewModel: ExportViewModel,
    darkTheme: Boolean = false,
    onDarkThemeChange: ((Boolean) -> Unit)? = null
) {

    val navController = rememberNavController()
    var selectedDifficulty by rememberSaveable { mutableStateOf(QuizConfig().difficulty) }
    var selectedAmount by rememberSaveable { mutableStateOf(QuizConfig().amount) }

    NavHost(
        navController = navController,
        startDestination = "topics",
        modifier = modifier
    ) {


        composable("topics") {
            TopicsScreen(
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                config = QuizConfig(selectedDifficulty, selectedAmount),
                onConfigChange = { config ->
                    selectedDifficulty = config.difficulty
                    selectedAmount = config.amount
                },
                onTopicClick = { topic ->
                    val config = QuizConfig(selectedDifficulty, selectedAmount)
                    quizViewModel.startQuiz(topic, config)
                    navController.navigate(quizRoute(topic, config))
                },
                onHistoryClick = {
                    navController.navigate("history")
                }
            )
        }


        composable(
            route = quizDestination,
            arguments = listOf(
                navArgument("difficulty") {
                    type = NavType.StringType
                    defaultValue = QuizConfig().difficulty.apiValue
                },
                navArgument("amount") {
                    type = NavType.IntType
                    defaultValue = QuizConfig().amount
                }
            )
        ) { entry ->
            val topicId = entry.arguments?.getString("topicId") ?: "Math"
            val difficulty = QuizDifficulty.entries.firstOrNull {
                it.apiValue == entry.arguments?.getString("difficulty")
            } ?: QuizConfig().difficulty
            val amount = entry.arguments?.getInt("amount")
                ?.takeIf { it in QuizConfig.supportedAmounts } ?: QuizConfig().amount
            val config = QuizConfig(difficulty, amount)

            LaunchedEffect(topicId, config) {
                val state = quizViewModel.uiState.value
                if (state.topic != topicId || state.config != config) {
                    quizViewModel.startQuiz(topicId, config)
                }
            }

            QuizScreen(
                viewModel = quizViewModel,
                onFinished = {
                    navController.navigate("results") {
                        popUpTo("topics")
                    }
                },
                onBack = {
                    quizViewModel.cancelLoading()
                    navController.navigateUp()
                }
            )
        }

        composable("results") {
            val completedResult by quizViewModel.completedResult.collectAsState()
            val saveFailed by quizViewModel.saveFailed.collectAsState()
            val result = completedResult
            if (result == null) {
                LaunchedEffect(Unit) {
                    if (navController.currentDestination?.route == "results") {
                        navController.popBackStack("topics", false)
                    }
                }
                return@composable
            }

            ResultsScreen(
                topic = result.topic,
                score = result.score,
                total = result.total,
                saveFailed = saveFailed,
                onRetryClick = {
                    val config = quizViewModel.uiState.value.config
                    quizViewModel.startQuiz(result.topic, config)
                    navController.navigate(quizRoute(result.topic, config)) {
                        popUpTo("topics")
                    }
                },
                onBackToTopicsClick = {
                    navController.popBackStack("topics", false)
                }
            )
        }

        composable("history") {
            val history by historyViewModel.history.collectAsState()
            val error by historyViewModel.error.collectAsState()
            val options by historyViewModel.options.collectAsState()
            val exportState by exportViewModel.state.collectAsState()
            val documentPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("text/csv"),
                onResult = exportViewModel::onDocumentSelected
            )

            HistoryScreen(
                history = history,
                onBack = { navController.navigateUp() },
                onSaveNote = historyViewModel::updateNote,
                onDelete = historyViewModel::delete,
                error = error,
                onStatistics = { navController.navigate("statistics") },
                options = options,
                onTopicSelected = historyViewModel::selectTopic,
                onSortSelected = historyViewModel::selectSort,
                exportState = exportState,
                onExport = {
                    if (exportViewModel.beginExport(history.orEmpty())) {
                        try {
                            documentPicker.launch("quiz_history.csv")
                        } catch (_: ActivityNotFoundException) {
                            exportViewModel.onDocumentPickerUnavailable()
                        }
                    }
                }
            )
        }

        composable("statistics") {
            val state by statisticsViewModel.state.collectAsState()
            StatisticsScreen(state = state, onBack = { navController.navigateUp() })
        }
    }
}
