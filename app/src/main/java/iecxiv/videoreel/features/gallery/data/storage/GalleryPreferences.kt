package iecxiv.videoreel.features.gallery.data.storage

import io.reactivex.rxjava3.subjects.BehaviorSubject
import iecxiv.videoreel.features.gallery.data.model.RawSharingMode
import iecxiv.videoreel.features.gallery.view.model.GalleryItemScale
import iecxiv.videoreel.features.gallery.data.model.GalleryItemsOrder

interface GalleryPreferences {
    val itemScale: BehaviorSubject<GalleryItemScale>
    val livePhotosAsImages: BehaviorSubject<Boolean>
    val rawSharingMode: BehaviorSubject<RawSharingMode>

    fun getItemsOrderBySearchQuery(searchQuery: String?): BehaviorSubject<GalleryItemsOrder>
}
