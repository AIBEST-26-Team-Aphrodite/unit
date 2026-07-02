package fs.cty.aphrodite.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import fs.cty.aphrodite.R

sealed class BottomNavItem(
    val screen: Screen,
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int
) {
    data object Events : BottomNavItem(Screen.Events, R.drawable.ic_round_events, R.string.events)
    data object Registrations :
        BottomNavItem(Screen.Registrations, R.drawable.ic_round_registrations, R.string.my_registrations)

    data object Account : BottomNavItem(Screen.Account, R.drawable.ic_round_account, R.string.account)
}