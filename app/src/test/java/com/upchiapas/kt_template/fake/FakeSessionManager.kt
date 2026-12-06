package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.repository.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

class FakeSessionManager : SessionManager {

    val _sessionFlow = MutableStateFlow<UserSession?>(null)
    override val sessionFlow: StateFlow<UserSession?> = _sessionFlow

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    override suspend fun saveSession(session: UserSession) {
        _sessionFlow.value = session
    }

    override suspend fun clearSession() {
        _sessionFlow.value = null
    }

    override suspend fun emitUnauthorized() {
        _unauthorizedEvents.emit(Unit)
    }
}
