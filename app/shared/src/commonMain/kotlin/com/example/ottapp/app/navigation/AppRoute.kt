package com.example.ottapp.app.navigation

object AppRoute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val DETAIL = "detail/{mediaType}/{id}"

    fun detail(mediaType: String, id: Int): String = "detail/$mediaType/$id"
}
