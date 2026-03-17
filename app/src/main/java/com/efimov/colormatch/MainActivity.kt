package com.efimov.colormatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.efimov.colormatch.domain.repository.CapturedImageRepository
import com.efimov.colormatch.presentation.navigation.AppNavigation
import com.efimov.colormatch.presentation.ui.theme.ColorMatchTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var capturedImageRepository: CapturedImageRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ColorMatchTheme {
                AppNavigation(capturedImageRepository = capturedImageRepository)
            }
        }
    }
}