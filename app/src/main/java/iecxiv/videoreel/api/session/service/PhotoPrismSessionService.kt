package iecxiv.videoreel.api.session.service

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import iecxiv.videoreel.api.session.model.PhotoPrismSession
import iecxiv.videoreel.api.session.model.PhotoPrismSessionCredentials
import java.io.IOException

interface PhotoPrismSessionService {
    @kotlin.jvm.Throws(IOException::class)
    @Headers("Accept: application/json")
    @POST("v1/session")
    fun createSession(@Body credentials: PhotoPrismSessionCredentials): PhotoPrismSession

    @kotlin.jvm.Throws(IOException::class)
    @Headers("Accept: application/json")
    @GET("v1/session")
    fun getCurrentSession(): PhotoPrismSession
}
