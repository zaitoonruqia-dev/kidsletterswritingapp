package com.example.kidsalphbetwriting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kidsalphbetwriting.ui.HistoryScreen
import com.example.kidsalphbetwriting.ui.LetterListScreen
import com.example.kidsalphbetwriting.ui.WritingScreen
import com.example.kidsalphbetwriting.ui.KidsAlphabetWritingTheme
import com.example.kidsalphbetwriting.viewmodel.WritingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidsAlphabetWritingTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: WritingViewModel = viewModel()

    NavHost(navController = navController, startDestination = "letterList") {
        composable("letterList") {
            LetterListScreen(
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
                onSave = {
                    viewModel.savePractice(letter)
                    navController.popBackStack()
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
