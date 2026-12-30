package com.example.ottapp.feature.profile

import com.example.ottapp.core.domain.ClearSessionUseCase
import com.example.ottapp.core.domain.GetSessionUseCase

class ProfileHandler(
    private val getSessionUseCase: GetSessionUseCase,
    private val clearSessionUseCase: ClearSessionUseCase,
) {
    fun loadSession(): ProfileAction.SessionLoaded {
        val session = getSessionUseCase()
        return if (session == null) {
            ProfileAction.SessionLoaded(
                isLoggedIn = false,
                displayName = "",
                email = "",
            )
        } else {
            ProfileAction.SessionLoaded(
                isLoggedIn = true,
                displayName = session.displayName,
                email = session.email,
            )
        }
    }

    fun logout() {
        clearSessionUseCase()
    }
}
