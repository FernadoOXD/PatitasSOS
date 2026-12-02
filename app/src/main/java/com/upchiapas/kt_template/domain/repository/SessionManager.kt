package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

interface SessionManager {
    val sessionFlow: Flow<UserSession?>
    val unauthorizedEvents: SharedFlow<Unit>
    suspend fun saveSession(session: UserSession)
    suspend fun clearSession()
    suspend fun emitUnauthorized()
}
