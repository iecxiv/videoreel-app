package iecxiv.videoreel.features.gallery.data.model

sealed interface Viewable {
    interface AsImage : Viewable
    interface AsVideo : Viewable
}
