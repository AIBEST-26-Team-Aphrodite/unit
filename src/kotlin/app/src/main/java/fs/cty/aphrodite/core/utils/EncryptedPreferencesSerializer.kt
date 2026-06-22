package fs.cty.aphrodite.core.utils

import androidx.datastore.core.Serializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import com.google.crypto.tink.Aead
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.buffer
import okio.sink
import okio.source
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

class EncryptedPreferencesSerializer(private val aead: Aead) : Serializer<Preferences> {

    override val defaultValue: Preferences = PreferencesSerializer.defaultValue

    override suspend fun readFrom(input: InputStream): Preferences {
        return try {
            val encryptedBytes = input.readBytes()
            if (encryptedBytes.isEmpty()) return defaultValue

            val decryptedBytes =
                aead.decrypt(encryptedBytes, "auth_tokens_salt".encodeToByteArray())
            ByteArrayInputStream(decryptedBytes).source().buffer().use { bufferedSource ->
                PreferencesSerializer.readFrom(bufferedSource)
            }
        } catch (_: Exception) {
            defaultValue
        }
    }

    override suspend fun writeTo(t: Preferences, output: OutputStream) {
        val baos = ByteArrayOutputStream()

        baos.sink().buffer().use { bufferedSink ->
            PreferencesSerializer.writeTo(t, bufferedSink)
        }

        val serializedBytes = baos.toByteArray()
        val encryptedBytes = aead.encrypt(serializedBytes, "auth_tokens_salt".encodeToByteArray())
        withContext(Dispatchers.IO) {
            output.write(encryptedBytes)
        }
    }
}