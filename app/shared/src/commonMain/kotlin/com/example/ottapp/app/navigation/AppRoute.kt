package com.example.ottapp.app.navigation

object AppRoute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val DOWNLOADS = "downloads"
    const val WATCHLIST = "watchlist"
    const val PROFILE = "profile"
    const val DETAIL = "detail/{mediaType}/{id}"

    fun detail(mediaType: String, id: Int): String = "detail/$mediaType/$id"

    val mainTabs: List<String> = listOf(HOME, DOWNLOADS, WATCHLIST, PROFILE)

    fun isMainTab(route: String?): Boolean =
        route != null && mainTabs.any { tab -> route == tab || route.startsWith("$tab/") }
}
