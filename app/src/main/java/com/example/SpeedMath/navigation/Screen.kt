package com.example.SpeedMath.navigation

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Practice : Screen("practice/{type}") {
        fun createRoute(type: String) = "practice/$type"
    }
}
