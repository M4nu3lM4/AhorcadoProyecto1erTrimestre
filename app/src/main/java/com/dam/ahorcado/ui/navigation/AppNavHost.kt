package com.dam.ahorcado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    // Un solo GameViewModel, compartido por Juego y Resultado
    val gameViewModel: GameViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onStartGame = { jugador, categoria, dificultad ->
                    navController.navigate(
                        Routes.game(jugador, categoria.name, dificultad.name)
                    )
                }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("categoria") { type = NavType.StringType },
                navArgument("dificultad") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val jugador = backStackEntry.arguments?.getString("jugador") ?: ""
            val categoria = Category.valueOf(
                backStackEntry.arguments?.getString("categoria") ?: "ANIMALES"
            )
            val dificultad = Difficulty.valueOf(
                backStackEntry.arguments?.getString("dificultad") ?: "FACIL"
            )
            GameScreen(
                jugador = jugador,
                categoria = categoria,
                dificultad = dificultad,
                gameViewModel = gameViewModel,
                settingsViewModel = settingsViewModel,
                onGameFinished = { puntuacion ->
                    navController.navigate(Routes.result(jugador, puntuacion)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onAbandon = {
                    gameViewModel.resetGame()
                    navController.popBackStack(Routes.HOME, false)
                }
            )
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("puntuacion") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val jugador = backStackEntry.arguments?.getString("jugador") ?: ""
            val puntuacion = backStackEntry.arguments?.getInt("puntuacion") ?: 0
            ResultScreen(
                jugador = jugador,
                puntuacion = puntuacion,
                gameViewModel = gameViewModel,
                onPlayAgain = {
                    gameViewModel.resetGame()
                    navController.popBackStack(Routes.HOME, false)
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(settingsViewModel = settingsViewModel)
        }
    }
}