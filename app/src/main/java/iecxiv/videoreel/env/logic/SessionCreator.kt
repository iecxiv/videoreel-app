package iecxiv.videoreel.env.logic

import iecxiv.videoreel.env.data.model.EnvAuth
import iecxiv.videoreel.env.data.model.EnvConnectionParams
import iecxiv.videoreel.env.data.model.EnvSession

interface SessionCreator {
    fun createSession(
        auth: EnvAuth,
        tfaCode: String? = null,
    ): EnvSession

    fun interface Factory {
        fun get(envConnectionParams: EnvConnectionParams): SessionCreator
    }
}
