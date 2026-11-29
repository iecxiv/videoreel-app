package iecxiv.videoreel.features.envconnection.logic

import android.app.Application
import android.webkit.CookieManager
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.kotlin.toCompletable
import io.reactivex.rxjava3.schedulers.Schedulers
import iecxiv.videoreel.base.data.storage.ObjectPersistence
import iecxiv.videoreel.env.data.model.EnvAuth
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.env.data.storage.EnvSessionHolder
import iecxiv.videoreel.extension.kLogger
import iecxiv.videoreel.extension.setManifestComponentEnabled
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesRepository
import iecxiv.videoreel.features.importt.view.ImportActivity
import java.io.File

/**
 * Clears the [envSessionHolder].
 * Clears all the rest storages if present if present.
 */
class DisconnectFromEnvUseCase(
    private val envSessionHolder: EnvSessionHolder,
    private val envSessionPersistence: ObjectPersistence<EnvSession>?,
    private val envAuthPersistence: ObjectPersistence<EnvAuth>?,
    private val cacheDirectories: Iterable<File>?,
    private val cookieManager: CookieManager?,
    private val memoriesRepository: MemoriesRepository?,
    private val application: Application,
) {
    private val log = kLogger("DisconnectFromEnvUseCase")

    operator fun invoke(): Completable = {
        envSessionHolder.clear().also {
            log.debug { "invoke(): session_holder_cleared" }
        }

        envSessionPersistence?.clear()?.also {
            log.debug { "invoke(): session_persistence_cleared" }
        }

        envAuthPersistence?.clear()?.also {
            log.debug { "invoke(): auth_persistence_cleared" }
        }

        cacheDirectories?.forEach { cacheDir ->
            cacheDir.deleteRecursively()

            log.debug {
                "invoke(): cache_dir_deleted:" +
                        "\ndir=$cacheDir"
            }
        }

        cookieManager?.removeAllCookies(null)?.also {
            log.debug { "invoke(): cookie_manager_cleared" }
        }

        memoriesRepository?.clear()?.blockingAwait()?.also {
            log.debug { "invoke(): memories_cleared" }
        }

        application.setManifestComponentEnabled(
            componentClass = ImportActivity::class.java,
            isEnabled = false
        )

        log.debug { "invoke(): disabled_import" }
    }
        .toCompletable()
        .subscribeOn(Schedulers.io())
}
