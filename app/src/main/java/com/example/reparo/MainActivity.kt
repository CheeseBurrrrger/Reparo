package com.example.reparo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.reparo.ui.navigation.AppNavigation
import com.example.reparo.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installSplashScreen().apply {
            //ini bisa buat ngecek seperti apakah token user masih aktif etc
            //contohnya kek dibawah ini
            setKeepOnScreenCondition {
                !viewModel.isReady.value
            }
        }
        actionBar?.hide()
        setContent {
            AppNavigation()
        }
    }
}
