package iecxiv.videoreel.features.welcome.di

import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.di.ioModules
import iecxiv.videoreel.features.welcome.data.storage.WelcomeScreenPreferences
import iecxiv.videoreel.features.welcome.data.storage.WelcomeScreenPreferencesOnPrefs

val welcomeScreenFeatureModule = module {
    includes(ioModules)

    single {
        WelcomeScreenPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            keyPrefix = "welcome"
        )
    } bind WelcomeScreenPreferences::class
}
