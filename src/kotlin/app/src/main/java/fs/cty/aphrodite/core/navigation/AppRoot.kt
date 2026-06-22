package fs.cty.aphrodite.core.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import fs.cty.aphrodite.core.ui.elements.NotificationPermissionBanner
import fs.cty.aphrodite.core.ui.helpers.NotificationPermissionStatus
import fs.cty.aphrodite.core.ui.helpers.rememberNotificationPermissionState
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(KoinExperimentalAPI::class)
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    val notificationStatus = rememberNotificationPermissionState()

    val backStack = rememberNavBackStack(Screen.Home)
    val navigator = remember(backStack) { AppNavigator(backStack) }
    val entryProvider = koinEntryProvider<NavKey>()

    CompositionLocalProvider(LocalNavigator provides navigator) {
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            if (notificationStatus != NotificationPermissionStatus.Granted) {
                NotificationPermissionBanner(
                    isPermanentlyDenied = notificationStatus == NotificationPermissionStatus.PermanentlyDenied
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    val currentScreen = backStack.lastOrNull() as? Screen

                    if (currentScreen != null) {
                        AppBottomBar(
                            currentScreen = currentScreen,
                            onTabSelected = { clickedScreen ->
                                if (currentScreen != clickedScreen) {
                                    //backStack.clear()
                                    backStack.add(clickedScreen)
                                }
                            }
                        )
                    }
                }
            ) { structuralPadding ->
                NavDisplay(
                    modifier = Modifier.padding(structuralPadding),
                    backStack = backStack,
                    onBack = { navigator.goBack() },
                    entryProvider = entryProvider,
                    transitionSpec = {
                        slideInHorizontally(initialOffsetX = { it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { -it })
                    },
                    popTransitionSpec = {
                        slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { it })
                    },
                    predictivePopTransitionSpec = {
                        slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { it })
                    },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    )
                )
            }
        }
    }
}