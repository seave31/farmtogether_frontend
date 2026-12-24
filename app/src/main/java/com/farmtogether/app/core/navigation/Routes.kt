package com.farmtogether.app.core.navigation

import kotlinx.serialization.Serializable

// Signed out
@Serializable data object AuthGraph
@Serializable data object WelcomeRoute
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

// Signed in
@Serializable data object MainGraph
/** The first farm, right after registering. */
@Serializable data object FarmSetupRoute
@Serializable data object HomeRoute
@Serializable data object LivestockRoute
@Serializable data object MoneyRoute
@Serializable data object CommunityRoute
@Serializable data object ProfileRoute
@Serializable data object FarmListRoute
@Serializable data class FarmDetailRoute(val farmId: String)

/** Creates a farm, or edits [farmId]. */
@Serializable data class FarmFormRoute(val farmId: String? = null)

/** Creates a plot on [farmId], or edits [plotId]. */
@Serializable data class PlotFormRoute(val farmId: String, val plotId: String? = null)
