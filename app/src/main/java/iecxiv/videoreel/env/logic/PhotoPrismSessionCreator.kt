package iecxiv.videoreel.env.logic

import okhttp3.ResponseBody
import retrofit2.HttpException
import iecxiv.videoreel.api.session.model.PhotoPrismSessionCredentials
import iecxiv.videoreel.api.session.model.PhotoPrismSessionError
import iecxiv.videoreel.api.session.service.PhotoPrismSessionService
import iecxiv.videoreel.di.JsonObjectMapper
import iecxiv.videoreel.env.data.model.EnvAuth
import iecxiv.videoreel.env.data.model.EnvConnectionParams
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.env.data.model.InvalidCredentialsException
import iecxiv.videoreel.env.data.model.TfaCodeInvalidException
import iecxiv.videoreel.env.data.model.TfaRequiredException
import iecxiv.videoreel.extension.tryOrNull
import java.net.HttpURLConnection

class PhotoPrismSessionCreator(
    private val sessionService: PhotoPrismSessionService,
    private val envConnectionParams: EnvConnectionParams,
    private val jsonObjectMapper: JsonObjectMapper,
) : SessionCreator {

    override fun createSession(
        auth: EnvAuth,
        tfaCode: String?,
    ): EnvSession {
        return try {
            when (auth) {
                is EnvAuth.Credentials ->
                    sessionService
                        .createSession(
                            PhotoPrismSessionCredentials(
                                username = auth.username,
                                password = auth.password,
                                code = tfaCode,
                            )
                        )
                        .let { photoPrismSession ->
                            EnvSession(
                                photoPrismSession = photoPrismSession,
                                envConnectionParams = envConnectionParams,
                            )
                        }

                EnvAuth.Public ->
                    EnvSession.public(
                        envConnectionParams = envConnectionParams,
                    )
            }
        } catch (e: HttpException) {
            // Only handle genuine PhotoPrism responses.
            // There may be 401s due to the HTTP auth or deployment issues.
            val errorCode = e.code()
            val errorBody: ResponseBody? = e.response()?.errorBody()
            if (errorCode == HttpURLConnection.HTTP_UNAUTHORIZED
                && errorBody?.contentType()?.subtype == "json"
            ) {
                val photoPrismSessionError: PhotoPrismSessionError? = tryOrNull {
                    jsonObjectMapper.readValue(
                        errorBody.byteStream(),
                        PhotoPrismSessionError::class.java
                    )
                }

                when (photoPrismSessionError?.code) {
                    PhotoPrismSessionError.CODE_PASSCODE_REQUIRED ->
                        throw TfaRequiredException()

                    PhotoPrismSessionError.CODE_INVALID_PASSCODE ->
                        throw TfaCodeInvalidException()

                    else ->
                        throw InvalidCredentialsException()
                }
            } else {
                throw e
            }
        }
    }
}
