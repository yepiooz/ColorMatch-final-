package com.efimov.colormatch.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.efimov.colormatch.domain.repository.CapturedImageRepository
import com.efimov.colormatch.presentation.screens.CameraScreen
import com.efimov.colormatch.presentation.screens.HistoryScreen
import com.efimov.colormatch.presentation.screens.ResultScreen
import com.efimov.colormatch.presentation.screens.SettingsScreen
import com.efimov.colormatch.presentation.viewmodel.AiViewModel
import com.efimov.colormatch.presentation.viewmodel.CameraViewModel
import com.efimov.colormatch.presentation.viewmodel.HistoryViewModel
import com.efimov.colormatch.presentation.viewmodel.ResultViewModel
import com.efimov.colormatch.presentation.viewmodel.SettingsViewModel

sealed class Screen(val route: String) {
    object Camera : Screen("camera")
    object Result : Screen("result")
    object History : Screen("history")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(
    capturedImageRepository: CapturedImageRepository
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Camera.route) {
        composable(Screen.Camera.route) {
            // Каждый экран создаёт свою ViewModel
            val cameraViewModel: CameraViewModel = hiltViewModel()
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            
            CameraScreen(
                navController = navController,
                cameraViewModel = cameraViewModel,
                settingsViewModel = settingsViewModel,
                onCaptureImage = { bitmap, scaleFactor ->
                    // Сохраняем в репозиторий для передачи в ResultViewModel
                    capturedImageRepository.capture(bitmap, scaleFactor)
                }
            )
        }
        
        composable(Screen.Result.route) {
            val resultViewModel: ResultViewModel = hiltViewModel()
            val aiViewModel: AiViewModel = hiltViewModel()
            
            // Загружаем результат при входе на экран
            LaunchedEffect(Unit) {
                resultViewModel.processCapturedImage()
            }
            
            ResultScreen(
                navController = navController,
                viewModel = resultViewModel,
                aiViewModel = aiViewModel
            )
        }
        
        composable(Screen.History.route) {
            val historyViewModel: HistoryViewModel = hiltViewModel()
            
            HistoryScreen(
                navController = navController,
                viewModel = historyViewModel
            )
        }
        
        composable(Screen.Settings.route) {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
