@file:OptIn(UnstableApi::class)

package iecxiv.videoreel.features.viewer

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import org.koin.core.module.dsl.scopedOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier._q
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.EnvHttpClientParams
import iecxiv.videoreel.di.HttpClient
import iecxiv.videoreel.di.VIDEO_CACHE_DIRECTORY
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.gallery.galleryFeatureModule
import iecxiv.videoreel.features.viewer.logic.DefaultVideoPlayerFactory
import iecxiv.videoreel.features.viewer.logic.UpdateGalleryMediaAttributesUseCase
import iecxiv.videoreel.features.viewer.logic.VideoPlayerFactory
import iecxiv.videoreel.features.viewer.view.model.GalleryMediaViewerViewModel
import iecxiv.videoreel.features.viewer.view.model.Panorama3DViewerViewModel
import iecxiv.videoreel.features.viewer.view.model.VideoPlayerCacheViewModel
import iecxiv.videoreel.util.CacheConstraints
import java.io.File

val mediaViewerFeatureModule = module {
    includes(galleryFeatureModule)

    // Shared ExoPlayer cache.
    // Must be single instance per directory.
    single {
        val cacheDir: File = get(named(VIDEO_CACHE_DIRECTORY))
        SimpleCache(
            cacheDir,
            LeastRecentlyUsedCacheEvictor(
                CacheConstraints.getOptimalSize(cacheDir)
            ),
            StandaloneDatabaseProvider(get())
        )
    } bind Cache::class

    scope<EnvSession> {
        viewModelOf(::GalleryMediaViewerViewModel)

        scoped {
            val session = get<EnvSession>()

            // Own HTTP client is used for video player to enable mTLS and HTTP basic auth.
            // It should not have a cache, as it is managed by the player.
            val httpClient = get<HttpClient>(_q<EnvHttpClientParams>()) {
                EnvHttpClientParams(
                    sessionAwareness = null,
                    clientCertificateAlias = session.envConnectionParams.clientCertificateAlias,
                    authorization = session.envConnectionParams.httpAuth,
                    withLogging = false,
                )
            }

            DefaultVideoPlayerFactory(
                httpClient = httpClient,
                sharedCache = get(),
                context = get(),
            )
        } bind VideoPlayerFactory::class

        viewModelOf(::VideoPlayerCacheViewModel)

        scopedOf(::UpdateGalleryMediaAttributesUseCase)

        viewModelOf(::Panorama3DViewerViewModel)
    }
}
