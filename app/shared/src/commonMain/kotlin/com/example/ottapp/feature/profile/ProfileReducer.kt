package com.example.ottapp.feature.profile

import com.example.ottapp.core.common.mvi.Reducer

class ProfileReducer : Reducer<ProfileState, ProfileAction> {
    override fun reduce(state: ProfileState, action: ProfileAction): ProfileState = when (action) {
        ProfileAction.Load,
        ProfileAction.LoginClicked,
        ProfileAction.LogoutClicked,
        -> state

        is ProfileAction.SessionLoaded -> state.copy(
            isLoggedIn = action.isLoggedIn,
            displayName = action.displayName,
            email = action.email,
        )
    }
}
