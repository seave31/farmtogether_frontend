package com.example.farmtogether.ui.components.tab

data class NavigationTabState(
    val destinations: List<NavigationTabDestination>,
    val selectedRoute: Int
)