package iecxiv.videoreel.features.gallery.search

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier._q
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.db.AppDatabase
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.di.INTERNAL_EXPORT_DIRECTORY
import iecxiv.videoreel.di.ioModules
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.albums.albumsFeatureModule
import iecxiv.videoreel.features.albums.data.model.Album
import iecxiv.videoreel.features.gallery.ImportSearchBookmarksUseCaseParams
import iecxiv.videoreel.features.gallery.data.storage.SearchBookmarksRepository
import iecxiv.videoreel.features.gallery.search.albums.view.model.GallerySearchAlbumSelectionViewModel
import iecxiv.videoreel.features.gallery.search.albums.view.model.GallerySearchAlbumsViewModel
import iecxiv.videoreel.features.gallery.search.data.storage.SearchPreferences
import iecxiv.videoreel.features.gallery.search.data.storage.SearchPreferencesOnPrefs
import iecxiv.videoreel.features.gallery.search.logic.ExportSearchBookmarksUseCase
import iecxiv.videoreel.features.gallery.search.logic.ImportSearchBookmarksUseCase
import iecxiv.videoreel.features.gallery.search.logic.JsonSearchBookmarksBackup
import iecxiv.videoreel.features.gallery.search.logic.SearchBookmarksBackup
import iecxiv.videoreel.features.gallery.search.logic.SearchPredicates
import iecxiv.videoreel.features.gallery.search.people.view.model.GallerySearchPeopleViewModel
import iecxiv.videoreel.features.gallery.search.view.model.SearchBookmarkDialogViewModel
import iecxiv.videoreel.features.people.peopleFeatureModule

val gallerySearchFeatureModules: List<Module> = listOf(
    // Bookmarks.
    module {
        single {
            SearchBookmarksRepository(
                bookmarksDbDao = get<AppDatabase>().bookmarks(),
            )
        } bind SearchBookmarksRepository::class

        viewModelOf(::SearchBookmarkDialogViewModel)

        // Import/export.
        singleOf(::JsonSearchBookmarksBackup) bind SearchBookmarksBackup::class

        factory {
            ExportSearchBookmarksUseCase(
                exportDir = get(named(INTERNAL_EXPORT_DIRECTORY)),
                backupStrategy = get(),
                fileReturnIntentCreator = get(),
                searchBookmarksRepository = get(),
            )
        } bind ExportSearchBookmarksUseCase::class

        factory(_q<ImportSearchBookmarksUseCaseParams>()) { params ->
            params as ImportSearchBookmarksUseCaseParams

            ImportSearchBookmarksUseCase(
                fileUri = params.fileUri,
                backupStrategy = get(),
                searchBookmarksRepository = get(),
                contentResolver = androidContext().contentResolver,
            )
        } bind ImportSearchBookmarksUseCase::class
    },

    // Albums.
    module {
        includes(albumsFeatureModule)

        scope<EnvSession> {
            viewModelOf(::GallerySearchAlbumsViewModel)

            viewModel {
                GallerySearchAlbumSelectionViewModel(
                    albumsRepositoryFactory = get(),
                    defaultSort = get(),
                    searchPredicate = { album: Album, query: String ->
                        SearchPredicates.generalCondition(query, album.title)
                    },
                    searchPreferences = get(),
                    previewUrlFactory = get(),
                )
            }
        }
    },

    // People.
    module {
        includes(peopleFeatureModule)

        scope<EnvSession> {
            viewModelOf(::GallerySearchPeopleViewModel)
        }
    },

    // Preferences.
    module {
        includes(ioModules)

        single {
            SearchPreferencesOnPrefs(
                preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
                keyPrefix = "search",
            )
        } bind SearchPreferences::class
    },
)
