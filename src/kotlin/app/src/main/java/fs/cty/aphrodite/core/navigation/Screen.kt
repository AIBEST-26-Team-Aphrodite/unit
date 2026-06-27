package fs.cty.aphrodite.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Auth : Screen

    @Serializable
    data object Events : Screen

    @Serializable
    data object Registrations : Screen

    @Serializable
    data object Account : Screen
}