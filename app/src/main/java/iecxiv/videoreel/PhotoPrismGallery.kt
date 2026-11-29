package iecxiv.videoreel

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.core.os.ConfigurationCompat
import io.reactivex.rxjava3.exceptions.UndeliverableException
import io.reactivex.rxjava3.plugins.RxJavaPlugins
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidFileProperties
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.qualifier._q
import org.koin.core.qualifier.named
import org.slf4j.impl.HandroidLoggerAdapter
import iecxiv.videoreel.base.data.storage.ObjectPersistence
import iecxiv.videoreel.di.INTERNAL_DOWNLOADS_DIRECTORY
import iecxiv.videoreel.di.appDbModule
import iecxiv.videoreel.di.retrofitApiModule
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.env.data.storage.EnvSessionHolder
import iecxiv.videoreel.extension.kLogger
import iecxiv.videoreel.extension.setManifestComponentEnabled
import iecxiv.videoreel.featureflags.di.devFeatureFlagsModule
import iecxiv.videoreel.featureflags.di.playReleaseFeatureFlagsModule
import iecxiv.videoreel.featureflags.di.releaseFeatureFlagsModule
import iecxiv.videoreel.featureflags.extension.hasMemoriesExtension
import iecxiv.videoreel.featureflags.logic.FeatureFlags
import iecxiv.videoreel.features.envconnection.di.envConnectionFeatureModule
import iecxiv.videoreel.features.ext.key.activation.keyActivationFeatureModule
import iecxiv.videoreel.features.ext.memories.di.memoriesFeatureModule
import iecxiv.videoreel.features.ext.memories.logic.CancelDailyMemoriesUpdatesUseCase
import iecxiv.videoreel.features.ext.memories.logic.ScheduleDailyMemoriesUpdatesUseCase
import iecxiv.videoreel.features.ext.store.galleryExtensionStoreModule
import iecxiv.videoreel.features.gallery.galleryFeatureModule
import iecxiv.videoreel.features.gallery.logic.SearchBookmarkShortcutsManager
import iecxiv.videoreel.features.importt.importFeatureModule
import iecxiv.videoreel.features.importt.view.ImportActivity
import iecxiv.videoreel.features.labels.labelsFeatureModule
import iecxiv.videoreel.features.map.mapFeatureModule
import iecxiv.videoreel.features.viewer.mediaViewerFeatureModule
import iecxiv.videoreel.features.viewer.slideshow.di.slideshowFeatureModule
import iecxiv.videoreel.features.webview.di.webViewFeatureModule
import iecxiv.videoreel.features.welcome.di.welcomeScreenFeatureModule
import iecxiv.videoreel.features.widgets.photoframe.logic.UpdatePhotoFrameWidgetManifestComponentsUseCase
import iecxiv.videoreel.features.widgets.photoframe.photoFrameWidgetFeatureModule
import iecxiv.videoreel.util.LocalizedContextFactory
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlin.concurrent.thread

class PhotoPrismGallery : Application() {
    private val log by lazy {
        kLogger("App")
    }

    @Suppress("KotlinConstantConditions")
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@PhotoPrismGallery)
            androidFileProperties("app.properties")

            @Suppress("SimplifyBooleanWithConstants")
            modules(
                retrofitApiModule
                        + appDbModule
                        + (
                        when {
                            BuildConfig.DEBUG ->
                                devFeatureFlagsModule

                            BuildConfig.BUILD_TYPE == "releasePlay" ->
                                playReleaseFeatureFlagsModule

                            else ->
                                releaseFeatureFlagsModule
                        })
                        + galleryFeatureModule
                        + mediaViewerFeatureModule
                        + envConnectionFeatureModule
                        + webViewFeatureModule
                        + welcomeScreenFeatureModule
                        + slideshowFeatureModule
                        + memoriesFeatureModule
                        + keyActivationFeatureModule
                        + galleryExtensionStoreModule
                        + importFeatureModule
                        + photoFrameWidgetFeatureModule
                        + labelsFeatureModule
                        + mapFeatureModule
            )
        }

        initRxErrorHandler()
        initLogging()
        initShortcuts()
        clearInternalDownloads()

        loadSessionIfPresent()

        initOptionalFeatures()
    }

    private fun initRxErrorHandler() {
        RxJavaPlugins.setErrorHandler {
            var e: Throwable? = it
            if (e is UndeliverableException) {
                e = e.cause
            }
            if (e is IOException) {
                // fine, irrelevant network problem or API that throws on cancellation
                return@setErrorHandler
            }
            if (e is InterruptedException) {
                // fine, some blocking code was interrupted by a dispose call
                return@setErrorHandler
            }
            if ((e is NullPointerException) || (e is IllegalArgumentException)) {
                // that's likely a bug in the application
                Thread.currentThread().uncaughtExceptionHandler
                    ?.uncaughtException(Thread.currentThread(), e)
                return@setErrorHandler
            }
            if (e is IllegalStateException) {
                // that's a bug in RxJava or in a custom operator
                Thread.currentThread().uncaughtExceptionHandler
                    ?.uncaughtException(Thread.currentThread(), e)
                return@setErrorHandler
            }

            log.error(e) { "undeliverable_rx_exception" }
        }
    }

    private fun initLogging() {
        HandroidLoggerAdapter.APP_NAME = "PPG"
        HandroidLoggerAdapter.DEBUG = BuildConfig.DEBUG
        HandroidLoggerAdapter.ANDROID_API_LEVEL = Build.VERSION.SDK_INT
    }

    private fun initOptionalFeatures() = with(get<FeatureFlags>()) {
        if (hasMemoriesExtension) {
            get<ScheduleDailyMemoriesUpdatesUseCase>().invoke()
        } else {
            get<CancelDailyMemoriesUpdatesUseCase>().invoke()
        }

        setManifestComponentEnabled(
            componentClass = ImportActivity::class.java,
            isEnabled = get<EnvSessionHolder>().isSet
        )

        get<UpdatePhotoFrameWidgetManifestComponentsUseCase>().invoke()
    }

    private fun initShortcuts() {
        SearchBookmarkShortcutsManager(this)
            .syncShortcutsWithBookmarks(
                bookmarksRepository = get(),
            )
    }

    override fun attachBaseContext(base: Context) =
        super.attachBaseContext(
            LocalizedContextFactory(base)
                .getLocalizedContext()
                .also { newBase ->
                    // The most important part happens in BaseActivity.attachBaseContext
                    // and in the DI locale module.
                    // Setting Java default locale is the last resort.
                    ConfigurationCompat.getLocales(newBase.resources.configuration)[0]
                        ?.also(Locale::setDefault)
                }
        )

    private fun loadSessionIfPresent() {
        val sessionPersistence =
            get<ObjectPersistence<EnvSession>>(_q<EnvSession>())
        val sessionHolder = get<EnvSessionHolder>()
        val loadedSession = sessionPersistence
            .loadItem()

        if (loadedSession != null) {
            sessionHolder.set(loadedSession)
            log.debug { "loadSessionIfPresent(): loaded_session_from_persistence" }
        } else {
            log.debug { "loadSessionIfPresent(): no_session_found_in_persistence" }
        }
    }

    private fun clearInternalDownloads() {
        thread {
            try {
                // Used to be the internal Downloads directory.
                File(filesDir.absolutePath + "/downloads")
                    .takeIf(File::exists)
                    ?.listFiles()
                    ?.forEach(File::deleteRecursively)

                get<File>(named(INTERNAL_DOWNLOADS_DIRECTORY))
                    .takeIf(File::exists)
                    ?.listFiles()
                    ?.forEach(File::deleteRecursively)
            } catch (e: Throwable) {
                log.error(e) { "clearInternalDownloads(): error_occurred" }
            }
        }
    }
}
