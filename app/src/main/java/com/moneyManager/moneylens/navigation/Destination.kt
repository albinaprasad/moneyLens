package com.moneyManager.moneylens.navigation

import kotlinx.serialization.Serializable

sealed class AppScreens {
    @Serializable
    data object Splash: AppScreens()
    @Serializable
    data object Walkthrough: AppScreens()
    @Serializable
    data object TopScreen: AppScreens()
    @Serializable
    data object StrategyScreen: AppScreens()
    @Serializable
    data object Charts: AppScreens()
    @Serializable
    data object Wallet: AppScreens()
    @Serializable
    data object Profile: AppScreens()
    @Serializable
    data class SaveScreen(val transcript: String = "", val response: String = ""): AppScreens()
    @Serializable object SettingsScreen: AppScreens()
    @Serializable object InviteRoute: AppScreens()
    @Serializable object RateRoute: AppScreens()
    @Serializable object FeedbackRoute: AppScreens()
    @Serializable object FaqRoute: AppScreens()
    @Serializable object AboutRoute: AppScreens()
    @Serializable object HistoryScreen: AppScreens()

    @Serializable
    data object HistoryGraph: AppScreens()
    @Serializable
    data class HistoryDetailsScreen(
        val categoryId: Int,
        val type: String
    ) : AppScreens()

    @Serializable
    object CategoryEditScreen: AppScreens()
    @Serializable
    data object VoiceScreen: AppScreens()
    @Serializable
    data object CategoryAddScreen: AppScreens()
}
