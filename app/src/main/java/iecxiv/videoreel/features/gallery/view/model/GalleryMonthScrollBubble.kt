package iecxiv.videoreel.features.gallery.view.model

import iecxiv.videoreel.features.gallery.data.model.GalleryMonth
import iecxiv.videoreel.util.LocalDate

data class GalleryMonthScrollBubble(
    val localDate: LocalDate,
    val withYear: Boolean,
    val source: GalleryMonth?
)
