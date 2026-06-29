package fs.cty.aphrodite.features.eventdetail.data

sealed interface EditEventUIState {
    data object Idle : EditEventUIState
    data object Saving : EditEventUIState
    data object Success : EditEventUIState
    data class Error(val message: String) : EditEventUIState
}