package fs.cty.aphrodite.core.shell

import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import fs.cty.aphrodite.core.navigation.AppBottomBar
import fs.cty.aphrodite.core.navigation.AppNavigator
import fs.cty.aphrodite.core.navigation.LocalFABController
import fs.cty.aphrodite.core.navigation.LocalNavigator
import fs.cty.aphrodite.core.navigation.LocalSession
import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.core.ui.elements.NotificationPermissionBanner
import fs.cty.aphrodite.core.ui.elements.NotificationPermissionStatus
import fs.cty.aphrodite.core.ui.elements.rememberNotificationPermissionState
import fs.cty.aphrodite.core.ui.theme.EventBlue
import fs.cty.aphrodite.core.utils.SessionState
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(KoinExperimentalAPI::class)
@Composable
fun AuthenticatedMainScreenLayout(session: SessionState.Authenticated) {
    val notificationStatus = rememberNotificationPermissionState()
    val backStack = rememberNavBackStack(Screen.Events)
    val navigator = remember(backStack) { AppNavigator(backStack) }
    val fabController = remember { FABController() }
    val entryProvider = koinEntryProvider<NavKey>()

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalSession provides session,
        LocalFABController provides fabController
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (notificationStatus != NotificationPermissionStatus.Granted) {
                NotificationPermissionBanner(
                    modifier = Modifier.statusBarsPadding(),
                    isPermanentlyDenied = notificationStatus == NotificationPermissionStatus.PermanentlyDenied
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                floatingActionButton = {
                    fabController.config?.let { config ->
                        FloatingActionButton(
                            onClick = config.onClick,
                            containerColor = EventBlue
                        ) {
                            Icon(
                                painter = painterResource(config.icon),
                                contentDescription = stringResource(config.contentDescription)
                            )
                        }
                    }
                },
                bottomBar = {
                    val currentScreen = backStack.lastOrNull() as? Screen
                    if (currentScreen != null) {
                        AppBottomBar(
                            session = session,
                            currentScreen = currentScreen,
                            onTabSelected = { clickedScreen ->
                                navigator.switchTab(clickedScreen)
                            }
                        )
                    }
                }
            ) { structuralPadding ->
                NavDisplay(
                    modifier = Modifier
                        .padding(structuralPadding),
                    backStack = backStack,
                    onBack = { navigator.goBack() },
                    entryProvider = entryProvider,
                    sizeTransform = SizeTransform(clip = false),
                    transitionSpec = {
                        slideInHorizontally(animationSpec = tween(300)) { it } + fadeIn(
                            tween(
                                300
                            )
                        ) togetherWith
                                slideOutHorizontally(animationSpec = tween(300)) { -it } + fadeOut(
                            tween(300)
                        )
                    },
                    popTransitionSpec = {
                        val transform =
                            slideInHorizontally(animationSpec = tween(300)) { -it } + fadeIn(
                                tween(300)
                            ) togetherWith
                                    slideOutHorizontally(animationSpec = tween(300)) { it } + fadeOut(
                                tween(300)
                            )

                        transform.apply { targetContentZIndex = -1f }
                    },
                    predictivePopTransitionSpec = {
                        val transform =
                            slideInHorizontally(animationSpec = tween(300)) { -it } + fadeIn(
                                tween(300)
                            ) togetherWith
                                    slideOutHorizontally(animationSpec = tween(300)) { it } + fadeOut(
                                tween(300)
                            )

                        transform.apply { targetContentZIndex = -1f }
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