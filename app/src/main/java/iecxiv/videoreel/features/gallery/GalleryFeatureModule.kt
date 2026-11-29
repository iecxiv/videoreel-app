package iecxiv.videoreel.features.gallery

import android.net.Uri
import org.koin.core.module.dsl.scopedOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.BuildConfig
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.di.EXTERNAL_DOWNLOADS_DIRECTORY
import iecxiv.videoreel.di.INTERNAL_DOWNLOADS_DIRECTORY
import iecxiv.videoreel.di.SelfParameterHolder
import iecxiv.videoreel.di.dateFormatModule
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.envconnection.di.envConnectionFeatureModule
import iecxiv.videoreel.features.gallery.data.storage.DownloadPreferences
import iecxiv.videoreel.features.gallery.data.storage.DownloadPreferencesOnPrefs
import iecxiv.videoreel.features.gallery.data.storage.GalleryPreferences
import iecxiv.videoreel.features.gallery.data.storage.GalleryPreferencesOnPrefs
import iecxiv.videoreel.features.gallery.data.storage.SimpleGalleryMediaRepository
import iecxiv.videoreel.features.gallery.logic.AddGalleryMediaToAlbumUseCase
import iecxiv.videoreel.features.gallery.logic.ArchiveGalleryMediaUseCase
import iecxiv.videoreel.features.gallery.logic.DeleteGalleryMediaUseCase
import iecxiv.videoreel.features.gallery.logic.DownloadFileUseCase
import iecxiv.videoreel.features.gallery.logic.FileReturnIntentCreator
import iecxiv.videoreel.features.gallery.logic.MediaCodecVideoFormatSupport
import iecxiv.videoreel.features.gallery.logic.MediaFileDownloadUrlFactory
import iecxiv.videoreel.features.gallery.logic.MediaPreviewUrlFactory
import iecxiv.videoreel.features.gallery.logic.MediaWebUrlFactory
import iecxiv.videoreel.features.gallery.logic.PhotoPrismMediaFileDownloadUrlFactory
import iecxiv.videoreel.features.gallery.logic.PhotoPrismMediaPreviewUrlFactory
import iecxiv.videoreel.features.gallery.logic.PhotoPrismMediaWebUrlFactory
import iecxiv.videoreel.features.gallery.logic.RemoveGalleryMediaFromAlbumUseCase
import iecxiv.videoreel.features.gallery.search.gallerySearchFeatureModules
import iecxiv.videoreel.features.gallery.search.logic.TvDetector
import iecxiv.videoreel.features.gallery.search.logic.TvDetectorImpl
import iecxiv.videoreel.features.gallery.search.view.model.GallerySearchViewModel
import iecxiv.videoreel.features.gallery.view.model.GalleryFastScrollViewModel
import iecxiv.videoreel.features.gallery.view.model.GalleryListViewModel
import iecxiv.videoreel.features.gallery.view.model.GalleryListViewModelImpl
import iecxiv.videoreel.features.gallery.view.model.GalleryMediaDownloadActionsViewModelDelegate
import iecxiv.videoreel.features.gallery.view.model.GalleryMediaDownloadActionsViewModelDelegateImpl
import iecxiv.videoreel.features.gallery.view.model.GalleryMediaRemoteActionsViewModelDelegate
import iecxiv.videoreel.features.gallery.view.model.GalleryMediaRemoteActionsViewModelDelegateImpl
import iecxiv.videoreel.features.gallery.view.model.GallerySingleRepositoryViewModel
import iecxiv.videoreel.features.gallery.view.model.GalleryViewModel
import iecxiv.videoreel.features.viewer.logic.BackgroundMediaFileDownloadManager
import iecxiv.videoreel.features.viewer.logic.ThreadPoolBackgroundMediaFileDownloadManager
import iecxiv.videoreel.util.downloader.ObservableDownloader
import iecxiv.videoreel.util.downloader.OkHttpObservableDownloader

class ImportSearchBookmarksUseCaseParams(
    val fileUri: Uri,
) : SelfParameterHolder()

val galleryFeatureModule = module {
    includes(envConnectionFeatureModule)
    includes(dateFormatModule)
    includes(gallerySearchFeatureModules)

    single {
        FileReturnIntentCreator(
            fileProviderAuthority = BuildConfig.FILE_PROVIDER_AUTHORITY,
            context = get(),
        )
    } bind FileReturnIntentCreator::class

    singleOf(::TvDetectorImpl) bind TvDetector::class

    single {
        GalleryPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            keyPrefix = "gallery"
        )
    } bind GalleryPreferences::class

    single {
        DownloadPreferencesOnPrefs(
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
        )
    } bind DownloadPreferences::class

    scope<EnvSession> {
        scoped {
            PhotoPrismMediaPreviewUrlFactory(
                session = get(),
                videoFormatSupport = MediaCodecVideoFormatSupport()
            )
        } bind MediaPreviewUrlFactory::class

        scoped {
            PhotoPrismMediaFileDownloadUrlFactory(
                session = get(),
            )
        } bind MediaFileDownloadUrlFactory::class

        scoped {
            val session = get<EnvSession>()

            PhotoPrismMediaWebUrlFactory(
                webLibraryUrl = session.envConnectionParams.webLibraryUrl,
            )
        } bind MediaWebUrlFactory::class

        scopedOf(::DownloadFileUseCase)

        // Downloader must be session-scoped to have the correct
        // HTTP client (e.g. for mTLS)
        scopedOf(::OkHttpObservableDownloader) bind ObservableDownloader::class

        scoped {
            SimpleGalleryMediaRepository.Factory(
                photoPrismPhotosService = get(),
            )
        } bind SimpleGalleryMediaRepository.Factory::class

        scoped {
            ThreadPoolBackgroundMediaFileDownloadManager(
                downloadFileUseCase = get(),
                downloadUrlFactory = get(),
                poolSize = 6,
            )
        } bind BackgroundMediaFileDownloadManager::class

        viewModelOf(::GallerySearchViewModel)

        viewModelOf(::GalleryFastScrollViewModel)

        viewModelOf(::GalleryListViewModelImpl) bind GalleryListViewModel::class

        viewModel {
            GalleryMediaDownloadActionsViewModelDelegateImpl(
                internalDownloadsDir = get(named(INTERNAL_DOWNLOADS_DIRECTORY)),
                externalDownloadsDir = get(named(EXTERNAL_DOWNLOADS_DIRECTORY)),
                backgroundMediaFileDownloadManager = get(),
                downloadFileUseCase = get(),
                downloadUrlFactory = get(),
                galleryPreferences = get(),
                downloadPreferences = get(),
            )
        } bind GalleryMediaDownloadActionsViewModelDelegate::class

        viewModelOf(::GalleryMediaRemoteActionsViewModelDelegateImpl) bind GalleryMediaRemoteActionsViewModelDelegate::class

        viewModel {
            GalleryViewModel(
                galleryMediaRepositoryFactory = get(),
                connectionParams = get<EnvSession>().envConnectionParams,
                searchViewModel = get(),
                fastScrollViewModel = get(),
                disconnectFromEnvUseCase = get(),
                memoriesListViewModel = get(),
                listViewModel = get(),
                galleryMediaDownloadActionsViewModel = get(),
                galleryMediaRemoteActionsViewModel = get(),
                featureFlags = get(),
            )
        }

        viewModelOf(::GallerySingleRepositoryViewModel)

        scopedOf(::ArchiveGalleryMediaUseCase)
        scopedOf(::DeleteGalleryMediaUseCase)
        scopedOf(::AddGalleryMediaToAlbumUseCase)
        scopedOf(::RemoveGalleryMediaFromAlbumUseCase)
    }
}
