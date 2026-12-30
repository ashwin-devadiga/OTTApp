package com.example.ottapp.feature.profile

import com.example.ottapp.core.domain.GetSessionUseCase
import com.example.ottapp.core.domain.LogoutUseCase
import com.example.ottapp.core.domain.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class ProfileHandler(
    private val getSessionUseCase: GetSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val ioDispatcher: CoroutineDispatcher,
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

    suspend fun logout(): Result<Unit> = withContext(ioDispatcher) {
        logoutUseCase()
    }
}
