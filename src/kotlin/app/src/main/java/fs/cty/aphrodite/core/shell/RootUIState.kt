package fs.cty.aphrodite.core.shell

sealed interface RootUIState {
    object Initializing: RootUIState
    object Authenticated : RootUIState
    object Unauthenticated : RootUIState
}