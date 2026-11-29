package iecxiv.videoreel.features.gallery.logic

interface MediaFileDownloadUrlFactory {
    fun getDownloadUrl(hash: String): String
}