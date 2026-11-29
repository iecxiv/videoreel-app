package iecxiv.videoreel.features.viewer.slideshow.data.storage

import iecxiv.videoreel.features.viewer.slideshow.data.model.SlideshowSpeed

interface SlideshowPreferences {
    var isGuideAccepted: Boolean
    var speed: SlideshowSpeed
}
