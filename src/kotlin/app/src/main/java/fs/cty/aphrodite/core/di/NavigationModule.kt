package fs.cty.aphrodite.core.di

import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.features.home.data.HomeScreenRoute
import fs.cty.aphrodite.features.network.data.NetworkScreenRoute
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val navigationModule = module {
    navigation<Screen.Home> {
        HomeScreenRoute()
    }

    navigation<Screen.Network> {
        NetworkScreenRoute()
    }
}