package iecxiv.videoreel.features.gallery.search.view.model

import iecxiv.videoreel.features.gallery.data.model.SearchBookmark
import iecxiv.videoreel.features.gallery.data.model.SearchConfig

sealed class AppliedGallerySearch {
    abstract val config: SearchConfig

    data class Custom(override val config: SearchConfig) : AppliedGallerySearch()

    data class Bookmarked(val bookmark: SearchBookmark) : AppliedGallerySearch() {
        override val config: SearchConfig = bookmark.searchConfig
    }
}
