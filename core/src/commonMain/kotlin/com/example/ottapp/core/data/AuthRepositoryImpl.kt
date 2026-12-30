package com.example.ottapp.core.data

import com.example.ottapp.core.data.mapper.AuthSessionMapper
import com.example.ottapp.core.domain.AuthRepository
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.UserSession

class AuthRepositoryImpl(
    private val ottApiClient: OttApiClient,
    private val sessionStore: SessionSettingsStore,
    private val authSessionMapper: AuthSessionMapper,
) : AuthRepository {
    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): Result<UserSession> =
        when (
            val result = ottApiClient.register(
                displayName = displayName,
                email = email,
                password = password,
            )
        ) {
            is Result.Success -> {
                val session = authSessionMapper.map(result.value)
                sessionStore.save(session)
                Result.Success(session)
            }
            is Result.Error -> result
        }

    override suspend fun login(
        email: String,
        password: String,
    ): Result<UserSession> =
        when (val result = ottApiClient.login(email = email, password = password)) {
            is Result.Success -> {
                val session = authSessionMapper.map(result.value)
                sessionStore.save(session)
                Result.Success(session)
            }
            is Result.Error -> result
        }

    override fun getSession(): UserSession? = sessionStore.read()

    override fun clearSession() {
        sessionStore.clear()
    }

    override suspend fun logout(): Result<Unit> {
        val token = sessionStore.read()?.token
        if (token != null) {
            ottApiClient.logout(token)
        }
        sessionStore.clear()
        return Result.Success(Unit)
    }
}
