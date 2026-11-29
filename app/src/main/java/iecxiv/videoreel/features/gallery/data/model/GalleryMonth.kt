package iecxiv.videoreel.features.gallery.data.model

import iecxiv.videoreel.util.LocalDate

data class GalleryMonth(
    val firstDay: LocalDate,
    val nextDayAfter: LocalDate,
) : Comparable<GalleryMonth> {

    override fun compareTo(other: GalleryMonth): Int =
        firstDay.compareTo(other.firstDay)
}
