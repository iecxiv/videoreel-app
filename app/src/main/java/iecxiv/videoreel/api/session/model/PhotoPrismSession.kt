package iecxiv.videoreel.api.session.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import iecxiv.videoreel.api.config.model.PhotoPrismClientConfig

class PhotoPrismSession
@JsonCreator
constructor(
    @JsonProperty("id")
    val id: String?,
    @JsonProperty("config")
    val config: PhotoPrismClientConfig,
    @JsonProperty("user")
    val user: PhotoPrismUser,
)
