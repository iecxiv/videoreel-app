package iecxiv.videoreel.features.albums

import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.APP_NO_BACKUP_PREFERENCES
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.albums.data.model.Album
import iecxiv.videoreel.features.albums.data.model.DestinationAlbum
import iecxiv.videoreel.features.albums.data.storage.AlbumsPreferences
import iecxiv.videoreel.features.albums.data.storage.AlbumsPreferencesOnPrefs
import iecxiv.videoreel.features.albums.data.storage.AlbumsRepository
import iecxiv.videoreel.features.albums.view.model.AlbumSort
import iecxiv.videoreel.features.albums.view.model.AlbumsViewModel
import iecxiv.videoreel.features.albums.view.model.DestinationAlbumSelectionViewModel
import iecxiv.videoreel.features.gallery.search.logic.SearchPredicates

val albumsFeatureModule = module {
    single {
        AlbumSort(
            order = AlbumSort.Order.NAME,
            areFavoritesFirst = true,
        )
    } bind AlbumSort::class

    single {
        AlbumsPreferencesOnPrefs(
            defaultSort = get(),
            defaultMonthSort = AlbumSort(
                order = AlbumSort.Order.NEWEST_FIRST,
                areFavoritesFirst = false,
            ),
            preferences = get(named(APP_NO_BACKUP_PREFERENCES)),
            jsonObjectMapper = get(),
        )
    } bind AlbumsPreferences::class

    scope<EnvSession> {
        scoped {
            AlbumsRepository.Factory(
                photoPrismAlbumsService = get(),
            )
        } bind AlbumsRepository.Factory::class

        factory {
            get<AlbumsRepository.Factory>().albums
        } bind AlbumsRepository::class

        viewModel {
            AlbumsViewModel(
                albumsRepositoryFactory = get(),
                preferences = get(),
                searchPredicate = { album: Album, query: String ->
                    val fields = buildList {
                        add(album.title)
                        album.path
                            ?.split('/')
                            ?.filterNot(String::isEmpty)
                            ?.also(::addAll)
                    }

                    SearchPredicates.generalCondition(query, fields)
                },
                previewUrlFactory = get(),
            )
        }

        viewModel {
            DestinationAlbumSelectionViewModel(
                albumsRepository = get(),
                preferences = get(),
                searchPredicate = { album: DestinationAlbum, query: String ->
                    SearchPredicates.generalCondition(query, album.title)
                },
                exactMatchPredicate = { album: DestinationAlbum, query: String ->
                    album.title.equals(query, ignoreCase = true)
                },
            )
        }
    }
}
