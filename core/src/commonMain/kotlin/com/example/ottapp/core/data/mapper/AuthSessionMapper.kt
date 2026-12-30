package com.example.ottapp.core.data.mapper

import com.example.ottapp.core.common.mapper.Mapper
import com.example.ottapp.core.data.dto.AuthResponseDto
import com.example.ottapp.core.domain.model.UserSession

class AuthSessionMapper : Mapper<AuthResponseDto, UserSession> {
    override fun map(from: AuthResponseDto): UserSession =
        UserSession(
            token = from.token,
            userId = from.user.id,
            email = from.user.email,
            displayName = from.user.displayName,
        )
}
