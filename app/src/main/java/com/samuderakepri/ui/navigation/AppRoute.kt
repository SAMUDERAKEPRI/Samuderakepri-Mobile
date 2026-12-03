package com.samuderakepri.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object GelarFakta : AppRoute

    @Serializable
    data object Saved : AppRoute

    @Serializable
    data object Profile : AppRoute

    @Serializable
    data class ArticleDetail(val articleId: String) : AppRoute

    @Serializable
    data class WebPortal(val url: String) : AppRoute
}
