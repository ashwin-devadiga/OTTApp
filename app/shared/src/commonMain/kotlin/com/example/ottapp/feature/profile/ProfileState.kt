package com.example.ottapp.feature.profile

import com.example.ottapp.core.common.mvi.State

data class ProfileState(
    val isLoggedIn: Boolean = false,
    val displayName: String = "",
    val email: String = "",
) : State
