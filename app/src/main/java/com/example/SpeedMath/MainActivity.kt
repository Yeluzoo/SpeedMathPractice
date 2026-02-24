package com.example.SpeedMath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.SpeedMath.navigation.AppNavHost
import com.example.SpeedMath.ui.theme.MyApplicationTheme
import com.example.SpeedMath.model.StatisticsRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        StatisticsRepository.init(applicationContext)
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                AppNavHost()
            }
        }
    }
}
