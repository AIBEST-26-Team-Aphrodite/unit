package fs.cty.aphrodite.core.di

import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.features.auth.ui.AuthScreenRoute
import fs.cty.aphrodite.features.eventdetail.ui.EventDetailScreenRoute
import fs.cty.aphrodite.features.eventregistrations.ui.EventRegistrationsScreenRoute
import fs.cty.aphrodite.features.events.ui.EventsScreenRoute
import fs.cty.aphrodite.features.registrations.ui.RegistrationsScreenRoute
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import kotlin.uuid.ExperimentalUuidApi

@OptIn(KoinExperimentalAPI::class, ExperimentalUuidApi::class)
val navigationModule = module {
    navigation<Screen.Auth> {
        AuthScreenRoute()
    }

    navigation<Screen.Events> {
        EventsScreenRoute()
    }

    navigation<Screen.Registrations> {
        RegistrationsScreenRoute()
    }

    navigation<Screen.EventDetail> { entry ->
        EventDetailScreenRoute(entry.eventId)
    }

    navigation<Screen.EventRegistrations> { entry ->
        EventRegistrationsScreenRoute(entry.eventId)
    }
}