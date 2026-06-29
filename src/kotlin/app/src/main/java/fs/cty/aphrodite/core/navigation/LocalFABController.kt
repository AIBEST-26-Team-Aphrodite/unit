package fs.cty.aphrodite.core.navigation

import androidx.compose.runtime.compositionLocalOf
import fs.cty.aphrodite.core.shell.FABController

val LocalFABController = compositionLocalOf<FABController> {
    error("No FABController provided!")
}