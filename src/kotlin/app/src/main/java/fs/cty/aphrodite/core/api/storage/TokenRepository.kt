package fs.cty.aphrodite.core.api.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AesGcmKeyManager
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import fs.cty.aphrodite.core.utils.EncryptedPreferencesSerializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single
import java.io.File

@Single
class TokenRepository(
    private val context: Context
) {

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "tink_master_keyset", "tink_keyset")
            .withKeyTemplate(AesGcmKeyManager.aes256GcmTemplate())
            .withMasterKeyUri("android-keystore://tink_master_key")
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    private val dataStore: DataStore<Preferences> by lazy {
        DataStoreFactory.create(
            serializer = EncryptedPreferencesSerializer(aead),
            scope = CoroutineScope(Dispatchers.IO),
            produceFile = { File(context.filesDir, "datastore/auth_prefs.db") }
        )
    }

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    val tokensFlow: Flow<Pair<String?, String?>> = dataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN_KEY] to preferences[REFRESH_TOKEN_KEY]
    }.flowOn(Dispatchers.IO)

    suspend fun getAccessToken(): String? =
        withContext(Dispatchers.IO) { dataStore.data.first()[ACCESS_TOKEN_KEY] }

    suspend fun getRefreshToken(): String? =
        withContext(Dispatchers.IO) { dataStore.data.first()[REFRESH_TOKEN_KEY] }

    suspend fun updateTokens(access: String, refresh: String) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = access
            preferences[REFRESH_TOKEN_KEY] = refresh
        }
    }

    suspend fun clearTokens() = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}