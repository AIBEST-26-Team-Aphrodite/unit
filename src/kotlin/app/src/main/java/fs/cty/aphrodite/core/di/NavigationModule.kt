package fs.cty.aphrodite.core.di

import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.features.account.ui.AccountScreenRoute
import fs.cty.aphrodite.features.auth.ui.AuthScreenRoute
import fs.cty.aphrodite.features.home.ui.HomeScreenRoute
import fs.cty.aphrodite.features.network.ui.NetworkScreenRoute
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val navigationModule = module {
    navigation<Screen.Auth> {
        AuthScreenRoute()
    }

    navigation<Screen.Home> {
        HomeScreenRoute()
    }

    navigation<Screen.Network> {
        NetworkScreenRoute()
    }

    navigation<Screen.Account> {
        AccountScreenRoute()
    }
}