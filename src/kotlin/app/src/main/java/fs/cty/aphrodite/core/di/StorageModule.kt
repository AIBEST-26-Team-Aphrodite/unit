package fs.cty.aphrodite.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.google.crypto.tink.Aead
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AesGcmKeyManager
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import fs.cty.aphrodite.core.utils.EncryptedPreferencesSerializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import java.io.File

@Module
class StorageModule {

    @Single
    fun provideAead(context: Context): Aead {
        AeadConfig.register()

        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(context, "tink_master_keyset", "tink_keyset")
            .withKeyTemplate(AesGcmKeyManager.aes256GcmTemplate())
            .withMasterKeyUri("android-keystore://tink_master_key")
            .build()
            .keysetHandle

        return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    @Single
    fun provideSecureDataStore(context: Context, aead: Aead): DataStore<Preferences> {
        return DataStoreFactory.create(
            serializer = EncryptedPreferencesSerializer(aead),
            scope = CoroutineScope(Dispatchers.IO),
            produceFile = { File(context.filesDir, "datastore/auth_prefs.db") }
        )
    }
}