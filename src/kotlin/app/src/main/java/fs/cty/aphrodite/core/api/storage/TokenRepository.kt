package fs.cty.aphrodite.core.api.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

sealed interface AuthState {
    object Initializing : AuthState
    object Unauthenticated : AuthState
    object Authenticated : AuthState
}

@Single
class TokenRepository(private val dataStore: DataStore<Preferences>) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }
    val authState: Flow<AuthState> = dataStore.data.map { preferences ->
        val access = preferences[ACCESS_TOKEN_KEY]
        val refresh = preferences[REFRESH_TOKEN_KEY]

        if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
            AuthState.Authenticated
        } else {
            AuthState.Unauthenticated
        }
    }

    suspend fun getAccessToken(): String? = dataStore.data.first()[ACCESS_TOKEN_KEY]

    suspend fun getRefreshToken(): String? = dataStore.data.first()[REFRESH_TOKEN_KEY]

    suspend fun updateTokens(access: String, refresh: String) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = access
            preferences[REFRESH_TOKEN_KEY] = refresh
        }
    }

    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}