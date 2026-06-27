package fs.cty.aphrodite.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class AppNavigator(
    private val backStack: NavBackStack<NavKey>
) {
    fun goTo(destination: NavKey) {
        backStack.add(destination)
    }

    fun goBack() {
        backStack.removeLastOrNull()
    }

    fun switchTab(targetTab: Screen) {
        if (targetTab == Screen.Events) {
            while (backStack.size > 1) goBack()
            return
        }

        val existingIndex = backStack.indexOf(targetTab)
        if (existingIndex != -1) {
            backStack.removeAt(existingIndex)
            backStack.add(targetTab)
        } else {
            while (backStack.size > 1 && backStack.lastOrNull() != Screen.Events) goBack()
            backStack.add(targetTab)
        }
    }
}