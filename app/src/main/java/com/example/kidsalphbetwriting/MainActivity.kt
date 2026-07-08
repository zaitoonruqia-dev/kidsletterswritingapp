package com.ruqiazaitoon.kidsalphbetwriting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ruqiazaitoon.kidsalphbetwriting.ads.LetterCompleteAdManager
import com.ruqiazaitoon.kidsalphbetwriting.ui.HistoryScreen
import com.ruqiazaitoon.kidsalphbetwriting.ui.LetterListScreen
import com.ruqiazaitoon.kidsalphbetwriting.ui.WritingScreen
import com.ruqiazaitoon.kidsalphbetwriting.ui.KidsAlphabetWritingTheme
import com.ruqiazaitoon.kidsalphbetwriting.viewmodel.WritingViewModel

class MainActivity : ComponentActivity() {
    private lateinit var letterCompleteAdManager: LetterCompleteAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        letterCompleteAdManager = LetterCompleteAdManager(
            context = this,
            productionAdUnitId = getString(R.string.admob_interstitial_letter_complete)
        )
        letterCompleteAdManager.initialize()
        setContent {
            KidsAlphabetWritingTheme {
                AppNavigation(
                    activity = this,
                    letterCompleteAdManager = letterCompleteAdManager
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    activity: ComponentActivity,
    letterCompleteAdManager: LetterCompleteAdManager
) {
    val navController = rememberNavController()
    val viewModel: WritingViewModel = viewModel()

    NavHost(navController = navController, startDestination = "letterList") {
        composable("letterList") {
            val history by viewModel.history.collectAsState(initial = emptyList())
            val unlockedLetterIndex = highestUnlockedLetterIndex(history.map { it.letter })
            LetterListScreen(
                unlockedLetterIndex = unlockedLetterIndex,
                onLetterSelected = { letter ->
                    navController.navigate("writing/$letter")
                },
                onHistoryClick = {
                    navController.navigate("history")
                }
            )
        }
        composable(
            "writing/{letter}",
            arguments = listOf(navArgument("letter") { type = NavType.StringType })
        ) { backStackEntry ->
            val letter = backStackEntry.arguments?.getString("letter") ?: ""
            WritingScreen(
                letter = letter,
                onBack = { navController.popBackStack() },
                onPracticeComplete = {
                    viewModel.savePractice(letter)
                },
                onFinish = {
                    letterCompleteAdManager.showAfterLetterComplete(activity) {
                        navController.popBackStack()
                    }
                },
                onNextLetter = {
                    val nextLetter = letter.firstOrNull()?.plus(1)?.takeIf { it <= 'Z' }?.toString()
                    letterCompleteAdManager.showAfterLetterComplete(activity) {
                        if (nextLetter != null) {
                            navController.navigate("writing/$nextLetter") {
                                popUpTo("letterList")
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
            )
        }
        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun highestUnlockedLetterIndex(completedLetters: List<String>): Int {
    val completed = completedLetters.mapNotNull { it.firstOrNull() }.toSet()
    var unlocked = 0
    for (index in 0 until 26) {
        val letter = 'A' + index
        if (letter in completed) {
            unlocked = (index + 1).coerceAtMost(25)
        } else {
            break
        }
    }
    return unlocked
}
