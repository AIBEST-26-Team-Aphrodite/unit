package fs.cty.aphrodite.core.navigation

import androidx.compose.runtime.compositionLocalOf
import fs.cty.aphrodite.core.utils.SessionState

val LocalSession = compositionLocalOf<SessionState.Authenticated> {
    error("No session provided!")
}