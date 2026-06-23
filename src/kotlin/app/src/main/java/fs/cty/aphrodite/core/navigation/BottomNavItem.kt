package fs.cty.aphrodite.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import fs.cty.aphrodite.R

sealed class BottomNavItem(
    val screen: Screen,
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int
) {
    data object Home : BottomNavItem(Screen.Home, R.drawable.ic_round_home, R.string.home)
    data object Network : BottomNavItem(Screen.Network, R.drawable.ic_round_network, R.string.network)
    data object Account : BottomNavItem(Screen.Account, R.drawable.ic_round_network, R.string.email)
}