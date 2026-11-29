package iecxiv.videoreel.features.gallery.logic

import iecxiv.videoreel.features.gallery.data.model.GalleryMedia

interface MediaPreviewUrlFactory {
    fun getThumbnailUrl(
        thumbnailHash: String,
        sizePx: Int,
    ): String

    fun getImagePreviewUrl(
        previewHash: String,
        viewWidthPx: Int,
        viewHeightPx: Int,
    ): String

    fun getVideoPreviewUrl(
        previewHash: String,
        videoFileHash: String?,
        videoFileCodec: String?,
    ): String

    fun getVideoPreviewUrl(
        galleryMedia: GalleryMedia,
    ): String {
        val videoFile = galleryMedia.videoFile

        return getVideoPreviewUrl(
            previewHash = galleryMedia.hash,
            videoFileHash = videoFile?.hash,
            videoFileCodec = videoFile?.codec,
        )
    }
}
