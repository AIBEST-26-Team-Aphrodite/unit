package fs.cty.aphrodite.core.navigation

import androidx.compose.runtime.compositionLocalOf

val LocalNavigator = compositionLocalOf<AppNavigator> {
    error("No AppNavigator provided!")
}