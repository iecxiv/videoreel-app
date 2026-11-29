package iecxiv.videoreel.features.importt

import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.albums.albumsFeatureModule
import iecxiv.videoreel.features.importt.logic.ImportFilesUseCase
import iecxiv.videoreel.features.importt.logic.ParseImportIntentUseCase
import iecxiv.videoreel.features.importt.view.ImportNotificationsManager
import iecxiv.videoreel.features.importt.view.model.ImportViewModel

val importFeatureModule = module {
    includes(albumsFeatureModule)

    scope<EnvSession> {
        scoped {
            ImportFilesUseCase(
                contentResolver = androidApplication().contentResolver,
                photoPrismSessionService = get(),
                photoPrismUploadService = get(),
                albumsRepository = getOrNull(),
            )
        } bind ImportFilesUseCase::class

        viewModelOf(::ImportViewModel)
    }

    single {
        ParseImportIntentUseCase(
            contentResolver = androidApplication().contentResolver,
        )
    } bind ParseImportIntentUseCase::class

    singleOf(::ImportNotificationsManager)
}
