package com.farmtogether.app.core.ui.components.tab

data class NavigationTabState(
    val destinations: List<NavigationTabDestination>,
    val selectedRoute: Int
)