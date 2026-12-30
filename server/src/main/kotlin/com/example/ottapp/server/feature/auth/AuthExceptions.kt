package com.example.ottapp.server.feature.auth

class AuthValidationException(
    val code: String,
    override val message: String,
) : Exception(message)

class AuthConflictException(
    val code: String,
    override val message: String,
) : Exception(message)

class AuthUnauthorizedException(
    val code: String,
    override val message: String,
) : Exception(message)
