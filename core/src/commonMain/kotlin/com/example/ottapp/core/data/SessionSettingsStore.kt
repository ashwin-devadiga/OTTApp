package com.example.ottapp.core.data

import com.example.ottapp.core.domain.model.UserSession
import com.russhwolf.settings.Settings

class SessionSettingsStore(
    private val settings: Settings,
) {
    fun save(session: UserSession) {
        settings.putString(KEY_SESSION_TOKEN, session.token)
        settings.putString(KEY_SESSION_USER_ID, session.userId)
        settings.putString(KEY_SESSION_EMAIL, session.email)
        settings.putString(KEY_SESSION_DISPLAY_NAME, session.displayName)
    }

    fun read(): UserSession? {
        val token = settings.getStringOrNull(KEY_SESSION_TOKEN)?.takeIf { it.isNotBlank() }
            ?: return null
        val userId = settings.getStringOrNull(KEY_SESSION_USER_ID)?.takeIf { it.isNotBlank() }
            ?: return null
        val email = settings.getStringOrNull(KEY_SESSION_EMAIL)?.takeIf { it.isNotBlank() }
            ?: return null
        val displayName = settings.getStringOrNull(KEY_SESSION_DISPLAY_NAME)?.takeIf { it.isNotBlank() }
            ?: return null
        return UserSession(
            token = token,
            userId = userId,
            email = email,
            displayName = displayName,
        )
    }

    fun clear() {
        settings.remove(KEY_SESSION_TOKEN)
        settings.remove(KEY_SESSION_USER_ID)
        settings.remove(KEY_SESSION_EMAIL)
        settings.remove(KEY_SESSION_DISPLAY_NAME)
    }

    private companion object {
        const val KEY_SESSION_TOKEN = "session_token"
        const val KEY_SESSION_USER_ID = "session_user_id"
        const val KEY_SESSION_EMAIL = "session_email"
        const val KEY_SESSION_DISPLAY_NAME = "session_display_name"
    }
}
