package fs.cty.aphrodite.core.shell

import fs.cty.aphrodite.core.utils.SessionState

sealed interface RootUIState {
    object Initializing : RootUIState
    object Unauthenticated : RootUIState

    data class Authenticated(val session: SessionState.Authenticated) : RootUIState
}