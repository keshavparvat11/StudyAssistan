package com.example.studyassistant.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.example.studyassistant.presentation.auth.login.LoginScreen
import com.example.studyassistant.presentation.auth.register.RegisterScreen
import com.example.studyassistant.presentation.chat.ChatScreen
import com.example.studyassistant.presentation.dashboard.DashboardScreen
import com.example.studyassistant.presentation.flashcards.FlashcardsScreen
import com.example.studyassistant.presentation.quiz.QuizScreen
import com.example.studyassistant.presentation.sessions.SessionsScreen
import com.studyassistant.presentation.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Chat : Screen("chat")
    object Sessions : Screen("sessions")
    object Flashcards : Screen("flashcards")
    object Quiz : Screen("quiz")
    object Settings : Screen("settings")
}

@Composable
fun StudyAssistantNavHost() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val startDestination = if (auth.currentUser != null) Screen.Dashboard.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToChat = { navController.navigate(Screen.Chat.route) },
                onNavigateToSessions = { navController.navigate(Screen.Sessions.route) },
                onNavigateToFlashcards = { navController.navigate(Screen.Flashcards.route) },
                onNavigateToQuiz = { navController.navigate(Screen.Quiz.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Sessions.route) {
            SessionsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Flashcards.route) {
            FlashcardsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Quiz.route) {
            QuizScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
