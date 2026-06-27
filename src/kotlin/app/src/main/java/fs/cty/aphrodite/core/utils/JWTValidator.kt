package fs.cty.aphrodite.core.utils

import com.auth0.android.jwt.JWT
import org.koin.core.annotation.Single

@Single
class JWTValidator {
    fun isExpired(token: String?): Boolean {
        return try {
            val jwt = token?.let { JWT(it) }
            val expiresAt = jwt?.expiresAt ?: return true

            val bufferMillis = 10_000
            val currentTimeWithBuffer = System.currentTimeMillis() + bufferMillis

            currentTimeWithBuffer >= expiresAt.time
        } catch (_: Exception) {
            true
        }
    }

    fun getRoles(token: String?): List<String> {
        return try {
            val jwt = token?.let { JWT(it) } ?: return emptyList()
            jwt.getClaim("roles").asList(String::class.java) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getSub(token: String?): String? {
        return try {
            val jwt = token?.let { JWT(it) } ?: return null
            jwt.subject
        } catch (_: Exception) {
            null
        }
    } // a surprise tool that will help us later
}