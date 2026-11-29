package iecxiv.videoreel.features.ext.memories.di

import org.koin.core.module.dsl.scopedOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier._q
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.api.config.service.PhotoPrismClientConfigService
import iecxiv.videoreel.base.data.storage.ObjectPersistence
import iecxiv.videoreel.db.AppDatabase
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.di.EnvPhotoPrismClientConfigServiceParams
import iecxiv.videoreel.di.ioModules
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesDbDao
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesPreferences
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesPreferencesOnPrefs
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesRepository
import iecxiv.videoreel.features.ext.memories.data.storage.UpdateMemoriesWorkerStatusPersistenceOnPrefs
import iecxiv.videoreel.features.ext.memories.logic.CancelDailyMemoriesUpdatesUseCase
import iecxiv.videoreel.features.ext.memories.logic.GetMemoriesUseCase
import iecxiv.videoreel.features.ext.memories.logic.ScheduleDailyMemoriesUpdatesUseCase
import iecxiv.videoreel.features.ext.memories.logic.UpdateMemoriesUseCase
import iecxiv.videoreel.features.ext.memories.logic.UpdateMemoriesWorker
import iecxiv.videoreel.features.ext.memories.view.MemoriesNotificationsManager
import iecxiv.videoreel.features.ext.memories.view.model.GalleryMemoriesListViewModel

val memoriesFeatureModule = module {
    includes(ioModules)

    single {
        get<AppDatabase>().memories()
    } bind MemoriesDbDao::class

    single {
        ScheduleDailyMemoriesUpdatesUseCase(
            workManager = get(),
            startingFromHour = 8, // Start from 8:00
        )
    } bind ScheduleDailyMemoriesUpdatesUseCase::class

    singleOf(::CancelDailyMemoriesUpdatesUseCase)

    single<ObjectPersistence<UpdateMemoriesWorker.Status>>(_q<UpdateMemoriesWorker.Status>()) {
        UpdateMemoriesWorkerStatusPersistenceOnPrefs(
            key = "update_memories_worker_status",
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            jsonObjectMapper = get(),
        )
    }

    single {
        MemoriesPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            keyPrefix = "ext_memories",
        )
    } bind MemoriesPreferences::class

    scope<EnvSession> {
        scoped {
            val session = get<EnvSession>()
            val photoPrismClientConfigService: PhotoPrismClientConfigService =
                get(_q<EnvPhotoPrismClientConfigServiceParams>()) {
                    EnvPhotoPrismClientConfigServiceParams(
                        envConnectionParams = session.envConnectionParams,
                        sessionId = session.id,
                    )
                }
            GetMemoriesUseCase(
                photoPrismClientConfigService = photoPrismClientConfigService,
                galleryMediaRepositoryFactory = get(),
                memoriesPreferences = get(),
            )
        } bind GetMemoriesUseCase::class

        scopedOf(::MemoriesRepository)

        scopedOf(::UpdateMemoriesUseCase)

        scopedOf(::GalleryMemoriesListViewModel)

        scopedOf(::MemoriesNotificationsManager)
    }
}
