package iecxiv.videoreel.featureflags.extension

import iecxiv.videoreel.featureflags.logic.FeatureFlags

val FeatureFlags.hasMemoriesExtension: Boolean
    get() = hasFeature(FeatureFlags.Feature.MEMORIES_EXTENSION)

val FeatureFlags.hasExtensionStore: Boolean
    get() = hasFeature(FeatureFlags.Feature.EXTENSION_STORE)

val FeatureFlags.hasPhotoFrameWidget: Boolean
    get() = hasFeature(FeatureFlags.Feature.PHOTO_FRAME_WIDGET)

val FeatureFlags.hasMap: Boolean
    get() = hasFeature(FeatureFlags.Feature.MAP)

val FeatureFlags.hasPanorama3DViewer: Boolean
    get() = hasFeature(FeatureFlags.Feature.PANORAMA_3D_VIEWER)
