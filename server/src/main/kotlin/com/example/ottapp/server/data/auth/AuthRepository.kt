package com.example.ottapp.server.data.auth

import org.mindrot.jbcrypt.BCrypt
import java.util.UUID

class AuthRepository(
    private val database: AuthDatabase,
) {
    fun findUserByEmail(email: String): UserRecord? =
        database.connection().use { connection ->
            connection.prepareStatement(
                "SELECT id, email, display_name, password_hash, created_at FROM users WHERE email = ?",
            ).use { statement ->
                statement.setString(1, email.lowercase())
                statement.executeQuery().use { result ->
                    if (!result.next()) return null
                    UserRecord(
                        id = result.getString("id"),
                        email = result.getString("email"),
                        displayName = result.getString("display_name"),
                        passwordHash = result.getString("password_hash"),
                        createdAt = result.getLong("created_at"),
                    )
                }
            }
        }

    fun findUserById(id: String): UserRecord? =
        database.connection().use { connection ->
            connection.prepareStatement(
                "SELECT id, email, display_name, password_hash, created_at FROM users WHERE id = ?",
            ).use { statement ->
                statement.setString(1, id)
                statement.executeQuery().use { result ->
                    if (!result.next()) return null
                    UserRecord(
                        id = result.getString("id"),
                        email = result.getString("email"),
                        displayName = result.getString("display_name"),
                        passwordHash = result.getString("password_hash"),
                        createdAt = result.getLong("created_at"),
                    )
                }
            }
        }

    fun createUser(email: String, displayName: String, password: String): UserRecord {
        val now = System.currentTimeMillis()
        val user = UserRecord(
            id = UUID.randomUUID().toString(),
            email = email.lowercase(),
            displayName = displayName.trim(),
            passwordHash = BCrypt.hashpw(password, BCrypt.gensalt()),
            createdAt = now,
        )
        database.connection().use { connection ->
            connection.prepareStatement(
                """
                INSERT INTO users (id, email, display_name, password_hash, created_at)
                VALUES (?, ?, ?, ?, ?)
                """.trimIndent(),
            ).use { statement ->
                statement.setString(1, user.id)
                statement.setString(2, user.email)
                statement.setString(3, user.displayName)
                statement.setString(4, user.passwordHash)
                statement.setLong(5, user.createdAt)
                statement.executeUpdate()
            }
        }
        return user
    }

    fun verifyPassword(password: String, passwordHash: String): Boolean =
        BCrypt.checkpw(password, passwordHash)

    fun createSession(userId: String): SessionRecord {
        val session = SessionRecord(
            token = UUID.randomUUID().toString().replace("-", "") +
                UUID.randomUUID().toString().replace("-", ""),
            userId = userId,
            expiresAt = System.currentTimeMillis() + SESSION_TTL_MS,
        )
        database.connection().use { connection ->
            connection.prepareStatement(
                "INSERT INTO sessions (token, user_id, expires_at) VALUES (?, ?, ?)",
            ).use { statement ->
                statement.setString(1, session.token)
                statement.setString(2, session.userId)
                statement.setLong(3, session.expiresAt)
                statement.executeUpdate()
            }
        }
        return session
    }

    fun findValidSession(token: String): SessionRecord? =
        database.connection().use { connection ->
            connection.prepareStatement(
                "SELECT token, user_id, expires_at FROM sessions WHERE token = ?",
            ).use { statement ->
                statement.setString(1, token)
                statement.executeQuery().use { result ->
                    if (!result.next()) return null
                    val session = SessionRecord(
                        token = result.getString("token"),
                        userId = result.getString("user_id"),
                        expiresAt = result.getLong("expires_at"),
                    )
                    if (session.expiresAt < System.currentTimeMillis()) return null
                    session
                }
            }
        }

    fun deleteSession(token: String) {
        database.connection().use { connection ->
            connection.prepareStatement(
                "DELETE FROM sessions WHERE token = ?",
            ).use { statement ->
                statement.setString(1, token)
                statement.executeUpdate()
            }
        }
    }

    private companion object {
        const val SESSION_TTL_MS = 30L * 24L * 60L * 60L * 1_000L
    }
}

