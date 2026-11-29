package iecxiv.videoreel.features.envconnection.logic

import android.app.Application
import io.reactivex.rxjava3.core.Single
import iecxiv.videoreel.api.config.model.PhotoPrismClientConfig
import iecxiv.videoreel.api.config.service.PhotoPrismClientConfigService
import iecxiv.videoreel.base.data.storage.ObjectPersistence
import iecxiv.videoreel.env.data.model.EnvAuth
import iecxiv.videoreel.env.data.model.EnvConnectionParams
import iecxiv.videoreel.env.data.model.EnvIsNotPublicException
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.env.data.model.InvalidCredentialsException
import iecxiv.videoreel.env.data.model.WebPageInteractionRequiredException
import iecxiv.videoreel.env.data.storage.EnvSessionHolder
import iecxiv.videoreel.env.logic.SessionCreator
import iecxiv.videoreel.extension.kLogger
import iecxiv.videoreel.extension.setManifestComponentEnabled
import iecxiv.videoreel.extension.toSingle
import iecxiv.videoreel.features.importt.view.ImportActivity

typealias PhotoPrismConfigServiceFactory =
            (envConnectionParams: EnvConnectionParams, sessionId: String) -> PhotoPrismClientConfigService

/**
 * Creates [EnvSession] for the given [EnvConnectionParams] and [EnvAuth].
 * On success, sets the session to the [envSessionHolder] and [envSessionPersistence]
 * and the auth to the [envAuthPersistence], if present.
 *
 * @see InvalidCredentialsException
 * @see EnvIsNotPublicException
 * @see WebPageInteractionRequiredException
 */
class ConnectToEnvUseCase(
    private val configServiceFactory: PhotoPrismConfigServiceFactory,
    private val sessionCreatorFactory: SessionCreator.Factory,
    private val envSessionHolder: EnvSessionHolder?,
    private val envSessionPersistence: ObjectPersistence<EnvSession>?,
    private val envAuthPersistence: ObjectPersistence<EnvAuth>?,
    private val application: Application,
) {
    private val log = kLogger("ConnectToEnvUseCase")

    operator fun invoke(
        connectionParams: EnvConnectionParams,
        auth: EnvAuth,
        tfaCode: String?,
    ): Single<EnvSession> {
        lateinit var session: EnvSession

        return getSession(
            connectionParams = connectionParams,
            auth = auth,
            tfaCode = tfaCode,
        )
            .doOnSuccess {
                session = it

                log.debug {
                    "perform(): got_session:" +
                            "\nid=${it.id}"
                }
            }
            .flatMap {
                checkEnv(
                    connectionParams = connectionParams,
                    auth = auth,
                    sessionId = session.id,
                )
            }
            .onErrorResumeNext { error ->
                Single.error(
                    if (WebPageInteractionRequiredException.THROWABLE_PREDICATE.test(error))
                        WebPageInteractionRequiredException()
                    else
                        error
                )
            }
            .doOnSuccess {
                log.debug { "perform(): env_checked" }
            }
            .map { session }
            .doOnSuccess {
                log.debug {
                    "perform(): successfully_created_session:" +
                            "\nsession=$session"
                }

                updateHoldersAndPersistence(
                    auth = auth,
                    session = session,
                )
                updateManifestComponents()
            }
    }

    private fun getSession(
        connectionParams: EnvConnectionParams,
        auth: EnvAuth,
        tfaCode: String?,
    ): Single<EnvSession> = {
        sessionCreatorFactory.get(connectionParams).createSession(
            auth = auth,
            tfaCode = tfaCode,
        )
    }
        .toSingle()

    private fun checkEnv(
        connectionParams: EnvConnectionParams,
        auth: EnvAuth,
        sessionId: String,
    ): Single<Boolean> =
        if (auth is EnvAuth.Public)
        // If the auth is public, check that the env is actually public.
            getEnvClientConfig(
                connectionParams = connectionParams,
                sessionId = sessionId,
            )
                .map { photoPrismConfig ->
                    if (!photoPrismConfig.public) {
                        throw EnvIsNotPublicException()
                    } else {
                        true
                    }
                }
        else
        // Otherwise, there is currently nothing to check.
            Single.just(true)

    private fun getEnvClientConfig(
        connectionParams: EnvConnectionParams,
        sessionId: String,
    ): Single<PhotoPrismClientConfig> = {
        configServiceFactory(connectionParams, sessionId).getClientConfig()
    }.toSingle()

    private fun updateHoldersAndPersistence(
        auth: EnvAuth,
        session: EnvSession,
    ) {
        envSessionHolder?.apply {
            set(session)

            log.debug {
                "updateHoldersAndPersistence(): session_holder_set:" +
                        "\nholder=$this"
            }
        }

        envSessionPersistence?.apply {
            saveItem(session)

            log.debug {
                "updateHoldersAndPersistence(): session_saved_to_persistence:" +
                        "\npersistence=$this"
            }
        }

        envAuthPersistence?.apply {
            saveItem(auth)

            log.debug {
                "updateHoldersAndPersistence(): auth_saved_to_persistence:" +
                        "\npersistence=$this"
            }
        }
    }

    private fun updateManifestComponents() {
        application.setManifestComponentEnabled(
            componentClass = ImportActivity::class.java,
            isEnabled = true
        )

        log.debug {
            "updateManifestComponents(): enabled_import"
        }
    }
}
