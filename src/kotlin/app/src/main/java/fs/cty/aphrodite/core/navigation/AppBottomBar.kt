package fs.cty.aphrodite.core.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import fs.cty.aphrodite.core.utils.SessionState

@Composable
fun AppBottomBar(
    session: SessionState.Authenticated,
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit
) {
    val items = remember(session.roles) {
        buildList {
            add(BottomNavItem.Events)
            if (session.isStudent) add(BottomNavItem.Registrations)
            add(BottomNavItem.Account)
        }
    }

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentScreen == item.screen,
                onClick = { onTabSelected(item.screen) },
                icon = {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = stringResource(id = item.title)
                    )
                },
                label = {
                    Text(text = stringResource(id = item.title))
                }
            )
        }
    }
}