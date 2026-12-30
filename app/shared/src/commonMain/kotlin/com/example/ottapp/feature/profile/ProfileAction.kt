package com.example.ottapp.feature.profile

import com.example.ottapp.core.common.mvi.Action

sealed interface ProfileAction : Action {
    data object Load : ProfileAction
    data class SessionLoaded(
        val isLoggedIn: Boolean,
        val displayName: String,
        val email: String,
    ) : ProfileAction
    data object LoginClicked : ProfileAction
    data object LogoutClicked : ProfileAction
}
