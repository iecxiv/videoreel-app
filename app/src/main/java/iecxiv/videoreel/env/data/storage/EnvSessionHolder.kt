package iecxiv.videoreel.env.data.storage

import iecxiv.videoreel.env.data.model.EnvSession

interface EnvSessionHolder {
    fun set(session: EnvSession)
    fun clear()
    val isSet: Boolean
}