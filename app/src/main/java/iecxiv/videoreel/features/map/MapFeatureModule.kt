package iecxiv.videoreel.features.map

import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.di.MAP_CACHE_DIRECTORY
import iecxiv.videoreel.di.retrofitApiModule
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.extension.checkNotNull
import iecxiv.videoreel.features.map.data.storage.MapGeoJsonRepository
import iecxiv.videoreel.features.map.data.storage.MapPreferences
import iecxiv.videoreel.features.map.data.storage.MapPreferencesOnPrefs
import iecxiv.videoreel.features.map.view.MapViewModel

val mapFeatureModule = module {
    includes(
        retrofitApiModule,
    )

    single {
        MapPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            keyPrefix = "map",
        )
    } bind MapPreferences::class

    scope<EnvSession> {
        scoped {
            MapGeoJsonRepository(
                photoPrismGeoService = get(),
            )
        }

        viewModel {
            MapViewModel(
                geoJsonRepository = get(),
                mapCacheDirectory = get(named(MAP_CACHE_DIRECTORY)),
                mapPreferences = get(),
                defaultMapStyleUrl =
                    getProperty<String>("defaultMapStyleUrl")
                        .checkNotNull { "Missing default map style URL" },
                application = androidApplication(),
            )
        }
    }
}
