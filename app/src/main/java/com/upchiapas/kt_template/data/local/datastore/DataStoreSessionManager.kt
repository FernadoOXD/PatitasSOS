package com.upchiapas.kt_template.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.upchiapas.kt_template.domain.model.User
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.repository.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSessionManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SessionManager {

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    override val sessionFlow: Flow<UserSession?> = dataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN]
        val userId = prefs[KEY_USER_ID]
        val fullName = prefs[KEY_FULL_NAME]
        val email = prefs[KEY_EMAIL]
        val phone = prefs[KEY_PHONE]
        val roleStr = prefs[KEY_ROLE]

        if (!token.isNullOrBlank() && !userId.isNullOrBlank() && !fullName.isNullOrBlank() && !email.isNullOrBlank()) {
            val role = runCatching { UserRole.valueOf(roleStr.orEmpty()) }
                .getOrDefault(UserRole.DUENO_ADOPTANTE)
            UserSession(
                token = token,
                user = User(
                    id = userId,
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    role = role
                )
            )
        } else {
            null
        }
    }

    override suspend fun saveSession(session: UserSession) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = session.token
            prefs[KEY_USER_ID] = session.user.id
            prefs[KEY_FULL_NAME] = session.user.fullName
            prefs[KEY_EMAIL] = session.user.email
            if (session.user.phone != null) {
                prefs[KEY_PHONE] = session.user.phone
            } else {
                prefs.remove(KEY_PHONE)
            }
            prefs[KEY_ROLE] = session.user.role.name
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    override suspend fun emitUnauthorized() {
        _unauthorizedEvents.emit(Unit)
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_FULL_NAME = stringPreferencesKey("full_name")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_PHONE = stringPreferencesKey("phone")
        private val KEY_ROLE = stringPreferencesKey("role")
    }
}
