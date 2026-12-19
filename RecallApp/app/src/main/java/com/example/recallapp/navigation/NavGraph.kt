
package com.example.recallapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recallapp.domain.repository.AuthRepository
import com.example.recallapp.ui.screens.DeckDetailScreen
import com.example.recallapp.ui.screens.DeckListScreen
import com.example.recallapp.ui.screens.StudyScreen
import com.example.recallapp.ui.screens.auth.SignUpScreen
import com.example.recallapp.ui.screens.workout.WorkoutTimerScreen
import org.koin.compose.koinInject

private object Routes {
    const val SIGN_UP = "signUp"
    const val DECK_LIST = "deckList"
    const val DECK_DETAIL = "deckDetail/{deckId}"
    const val STUDY = "study/{deckId}/{dueOnly}"
    const val WORKOUT_TIMER = "workoutTimer"

    fun deckDetail(deckId: String) = "deckDetail/$deckId"
    fun study(deckId: String, dueOnly: Boolean) = "study/$deckId/$dueOnly"
}

@Composable
fun RecallAppNavGraph(navController: NavHostController = rememberNavController()) {
    val authRepository: AuthRepository = koinInject()
    val startDest = if (authRepository.currentUserId != null) Routes.DECK_LIST else Routes.SIGN_UP

    NavHost(navController = navController, startDestination = startDest) {
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onAuthSuccess = {
                    navController.navigate(Routes.DECK_LIST) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DECK_LIST) {
            DeckListScreen(
                onDeckClick = { deckId ->
                    navController.navigate(Routes.deckDetail(deckId))
                },
                onWorkoutClick = {
                    navController.navigate(Routes.WORKOUT_TIMER)
                },
                onSignOut = {
                    authRepository.signOut()
                    navController.navigate(Routes.SIGN_UP) {
                        popUpTo(Routes.DECK_LIST) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DECK_DETAIL,
            arguments = listOf(navArgument("deckId") { type = NavType.StringType })
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getString("deckId")
                ?: return@composable

            DeckDetailScreen(
                deckId = deckId,
                onBack = { navController.popBackStack() },
                onStudyClick = { id, dueOnly ->
                    navController.navigate(Routes.study(id, dueOnly))
                }
            )
        }

        composable(
            route = Routes.STUDY,
            arguments = listOf(
                navArgument("deckId") { type = NavType.StringType },
                navArgument("dueOnly") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getString("deckId")
                ?: return@composable

            val dueOnly = backStackEntry.arguments?.getBoolean("dueOnly") ?: false

            StudyScreen(
                deckId = deckId,
                dueOnly = dueOnly,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.WORKOUT_TIMER) {
            WorkoutTimerScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
