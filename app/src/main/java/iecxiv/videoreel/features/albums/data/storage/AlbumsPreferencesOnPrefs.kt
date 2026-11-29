package iecxiv.videoreel.features.albums.data.storage

import android.content.SharedPreferences
import androidx.core.content.edit
import io.reactivex.rxjava3.subjects.BehaviorSubject
import iecxiv.videoreel.di.JsonObjectMapper
import iecxiv.videoreel.features.albums.view.model.AlbumSort
import iecxiv.videoreel.util.objectPersistenceSubject

class AlbumsPreferencesOnPrefs(
    defaultSort: AlbumSort,
    defaultMonthSort: AlbumSort,
    preferences: SharedPreferences,
    keyPrefix: String = "albums",
    jsonObjectMapper: JsonObjectMapper,
) : AlbumsPreferences {
    init {
        val folderSortKeyV1 = "folders_sort1"
        val folderSortKeyV2 = "${keyPrefix}_folder_sort1"
        preferences.getString(folderSortKeyV1, null)?.also { folderSort ->
            preferences.edit {
                putString(folderSortKeyV2, folderSort)
                putString(folderSortKeyV1, null)
            }
        }
    }

    override val folderSort: BehaviorSubject<AlbumSort> =
        objectPersistenceSubject(
            persistence = AlbumSortPersistenceOnPrefs(
                key = "${keyPrefix}_folder_sort",
                preferences = preferences,
                jsonObjectMapper = jsonObjectMapper,
            ),
            defaultValue = defaultSort,
        )

    override val albumSort: BehaviorSubject<AlbumSort> =
        objectPersistenceSubject(
            persistence = AlbumSortPersistenceOnPrefs(
                key = "${keyPrefix}_album_sort",
                preferences = preferences,
                jsonObjectMapper = jsonObjectMapper,
            ),
            defaultValue = defaultSort,
        )

    override val monthSort: BehaviorSubject<AlbumSort> =
        objectPersistenceSubject(
            persistence = AlbumSortPersistenceOnPrefs(
                key = "${keyPrefix}_month_sort",
                preferences = preferences,
                jsonObjectMapper = jsonObjectMapper,
            ),
            defaultValue = defaultMonthSort,
        )
}
