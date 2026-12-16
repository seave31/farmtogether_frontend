package com.example.farmtogether.navigation

sealed interface Screen {
    object Splash : Screen
    object Login : Screen
    object Register : Screen
    data class Home(val userName: String) : Screen
}
