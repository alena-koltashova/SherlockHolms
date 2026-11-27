package com.example.sherlock.navigation

import android.content.Context
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sherlock.SherlockApplication
import com.example.sherlock.ui.screens.cases.CaseSelectionScreen
import com.example.sherlock.ui.screens.clue.ClueDetailScreen
import com.example.sherlock.ui.screens.location.LocationScreen
import com.example.sherlock.ui.screens.login.LoginScreen
import com.example.sherlock.ui.screens.main.MainScreen
import com.example.sherlock.ui.screens.registry.ClueRegistryScreen
import com.example.sherlock.ui.screens.result.ResultScreen
import com.example.sherlock.ui.screens.settings.SettingsScreen
import com.example.sherlock.ui.screens.version.VersionCheckScreen
import com.example.sherlock.ui.screens.version.VersionSelectionScreen
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.LocalLanguage
import com.example.sherlock.utils.t
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("sherlock_prefs", Context.MODE_PRIVATE)
    val application = context.applicationContext as SherlockApplication

    val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
    val startDestination = if (isLoggedIn) "main" else "login"

    var currentLanguage by remember { mutableStateOf(sharedPreferences.getString("app_language", "ru") ?: "ru") }
    var showAllCompletedDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLanguage provides currentLanguage) {
        NavHost(navController = navController, startDestination = startDestination) {

            composable("login") {
                LoginScreen(onSuccessLogin = {
                    sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
                    navController.navigate("main") { popUpTo("login") { inclusive = true } }
                })
            }

            composable("main") {
                MainScreen(
                    onContinue = {
                        CoroutineScope(Dispatchers.IO).launch {
                            val allCases = application.database.caseDao().getAllCasesFlow().first()

                            // Ищем активное дело
                            val activeCase = allCases.find { it.status == "IN_PROGRESS" }
                            // Проверяем, все ли дела раскрыты
                            val allSolved = allCases.isNotEmpty() && allCases.all { it.status == "SOLVED" }

                            withContext(Dispatchers.Main) {
                                if (activeCase != null) {
                                    navController.navigate("location/${activeCase.id}")
                                } else if (allSolved) {
                                    showAllCompletedDialog = true
                                } else {
                                    // Если нет активного и не все решены, значит есть нерешенные
                                    val firstUnstarted = allCases.find { it.status == "NOT_STARTED" }
                                    if (firstUnstarted != null) {
                                        navController.navigate("location/${firstUnstarted.id}")
                                    } else {
                                        val msg = if (currentLanguage == "en") "No active cases. Choose a new one!" else "Нет активных дел. Выберите новое!"
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    },
                    onNewCases = { navController.navigate("case_selection") },
                    onClueRegistry = { navController.navigate("registry") },
                    onSettings = { navController.navigate("settings") }
                )
            }

            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    currentLanguage = currentLanguage,
                    onLanguageChange = { newLang ->
                        currentLanguage = newLang
                        sharedPreferences.edit().putString("app_language", newLang).apply()
                    },
                    onResetProgress = {
                        sharedPreferences.edit().putBoolean("is_logged_in", false).apply()
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                )
            }

            composable("case_selection") {
                CaseSelectionScreen(
                    onBack = { navController.popBackStack() },
                    onCaseClick = { caseId -> navController.navigate("location/$caseId") },
                    onCluesTabClick = { navController.navigate("registry") },
                    onVersionsTabClick = { activeCaseId -> navController.navigate("versions/$activeCaseId") }
                )
            }

            composable("location/{caseId}", arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getInt("caseId") ?: 1
                LocationScreen(
                    caseId = caseId,
                    onBack = { navController.popBackStack() },
                    onClueClick = { clueId -> navController.navigate("clue/$clueId") },
                    onGoToVersions = { id -> navController.navigate("versions/$id") }
                )
            }

            composable("clue/{clueId}", arguments = listOf(navArgument("clueId") { type = NavType.IntType })) { backStackEntry ->
                val clueId = backStackEntry.arguments?.getInt("clueId") ?: 1
                ClueDetailScreen(clueId = clueId, onBack = { navController.popBackStack() })
            }

            composable("registry") {
                ClueRegistryScreen(
                    onBack = { navController.popBackStack() },
                    onClueClick = { clueId -> navController.navigate("clue/$clueId") }
                )
            }

            composable("versions/{caseId}", arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getInt("caseId") ?: 1
                VersionSelectionScreen(
                    caseId = caseId,
                    onBack = { navController.popBackStack() },
                    onVersionSelected = { versionId -> navController.navigate("check/$caseId/$versionId") }
                )
            }

            composable(
                "check/{caseId}/{versionId}",
                arguments = listOf(navArgument("caseId") { type = NavType.IntType }, navArgument("versionId") { type = NavType.IntType })
            ) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getInt("caseId") ?: 1
                val versionId = backStackEntry.arguments?.getInt("versionId") ?: 1

                VersionCheckScreen(
                    caseId = caseId,
                    versionId = versionId,
                    onBack = { navController.popBackStack() },
                    onSaveResult = { isCorrect -> navController.navigate("result/$isCorrect/$caseId") }
                )
            }

            composable(
                "result/{isCorrect}/{caseId}",
                arguments = listOf(navArgument("isCorrect") { type = NavType.BoolType }, navArgument("caseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val isCorrect = backStackEntry.arguments?.getBoolean("isCorrect") ?: false
                val currentCaseId = backStackEntry.arguments?.getInt("caseId") ?: 1

                ResultScreen(
                    isCorrect = isCorrect,
                    onContinue = {
                        CoroutineScope(Dispatchers.IO).launch {
                            val caseDao = application.database.caseDao()
                            val currentCase = caseDao.getCaseById(currentCaseId)

                            if (currentCase != null) caseDao.updateCase(currentCase.copy(status = "SOLVED"))

                            // Открываем следующее дело по ID, если оно есть
                            val nextCaseId = currentCaseId + 1
                            val nextCase = caseDao.getCaseById(nextCaseId)
                            if (nextCase != null && nextCase.status == "NOT_STARTED") {
                                caseDao.updateCase(nextCase.copy(status = "IN_PROGRESS"))
                            }

                            withContext(Dispatchers.Main) {
                                navController.navigate("main") { popUpTo("main") { inclusive = true } }
                            }
                        }
                    },
                    onTryOtherClues = { navController.popBackStack() }
                )
            }
        }

        // Окно, если все дела раскрыты
        if (showAllCompletedDialog) {
            AlertDialog(
                onDismissRequest = { showAllCompletedDialog = false },
                title = { Text(t("Поздравляем!", "Congratulations!"), color = Yellow) },
                text = { Text(t("Вы раскрыли все доступные дела! Спасибо за игру.", "You have solved all available cases! Thank you for playing."), color = Color.White) },
                confirmButton = {
                    TextButton(onClick = { showAllCompletedDialog = false }) {
                        Text(t("ОК", "OK"), color = Yellow)
                    }
                },
                containerColor = DarkBlue
            )
        }
    }
}