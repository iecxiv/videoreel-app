package iecxiv.videoreel.features.gallery.view.model

import iecxiv.videoreel.features.gallery.data.storage.SimpleGalleryMediaRepository

interface GalleryMediaRemoteActionsViewModelDelegate : GalleryMediaRemoteActionsViewModel {

    fun deleteGalleryMedia(
        mediaUids: Collection<String>,
        currentMediaRepository: SimpleGalleryMediaRepository,
        onStarted: () -> Unit = {},
    )

    fun archiveGalleryMedia(
        mediaUids: Collection<String>,
        currentMediaRepository: SimpleGalleryMediaRepository,
        onStarted: () -> Unit = {},
    )

    fun addGalleryMediaToAlbum(
        mediaUids: Collection<String>,
        onStarted: () -> Unit = {},
    )

    fun removeGalleryMediaFromAlbum(
        mediaUids: Collection<String>,
        albumUid: String,
        onStarted: () -> Unit = {},
    )

    fun updateGalleryMediaAttributes(
        mediaUids: Collection<String>,
        currentMediaRepository: SimpleGalleryMediaRepository,
        isFavorite: Boolean? = null,
        isPrivate: Boolean? = null,
        onStarted: () -> Unit = {},
        onUpdated: () -> Unit = {},
    )
}
