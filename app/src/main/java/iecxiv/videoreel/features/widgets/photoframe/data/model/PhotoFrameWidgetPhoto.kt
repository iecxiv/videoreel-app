package iecxiv.videoreel.features.widgets.photoframe.data.model

import com.fasterxml.jackson.annotation.JsonCreator
import iecxiv.videoreel.features.gallery.data.model.GalleryMedia
import iecxiv.videoreel.features.gallery.logic.MediaPreviewUrlFactory
import iecxiv.videoreel.util.LocalDate

data class PhotoFrameWidgetPhoto
@JsonCreator
constructor(
    /**
     * Decent size preview URL of this photo.
     */
    val previewUrl: String,

    /**
     * [GalleryMedia.uid] of this photo.
     */
    val uid: String,

    /**
     * [GalleryMedia.takenAtLocal] of this photo.
     */
    val takenAtLocal: LocalDate,
) {
    constructor(
        photo: GalleryMedia,
        previewUrlFactory: MediaPreviewUrlFactory,
    ) : this(
        previewUrl = previewUrlFactory.getImagePreviewUrl(
            previewHash = photo.hash,
            viewWidthPx = PREVIEW_SIZE_PX,
            viewHeightPx = PREVIEW_SIZE_PX,
        ),
        uid = photo.uid,
        takenAtLocal = photo.takenAtLocal,
    )

    private companion object {
        private const val PREVIEW_SIZE_PX = 720
    }
}
