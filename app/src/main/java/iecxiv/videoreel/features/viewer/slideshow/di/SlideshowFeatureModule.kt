package iecxiv.videoreel.features.viewer.slideshow.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.viewer.mediaViewerFeatureModule
import iecxiv.videoreel.features.viewer.slideshow.data.storage.SlideshowPreferences
import iecxiv.videoreel.features.viewer.slideshow.data.storage.SlideshowPreferencesOnPrefs
import iecxiv.videoreel.features.viewer.slideshow.view.model.SlideshowViewModel

val slideshowFeatureModule = module {
    includes(mediaViewerFeatureModule)

    single {
        SlideshowPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            keyPrefix = "slideshow"
        )
    } bind SlideshowPreferences::class

    scope<EnvSession> {
        viewModelOf(::SlideshowViewModel)
    }
}
