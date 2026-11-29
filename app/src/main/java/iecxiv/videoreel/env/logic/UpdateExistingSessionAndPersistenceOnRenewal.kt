package iecxiv.videoreel.env.logic

import iecxiv.videoreel.base.data.storage.ObjectPersistence
import iecxiv.videoreel.env.data.model.EnvSession

class UpdateExistingSessionAndPersistenceOnRenewal(
    private val existingSession: EnvSession,
    private val sessionPersistence: ObjectPersistence<EnvSession>?,
) {
    operator fun invoke(newSession: EnvSession) {
        existingSession.id = newSession.id
        existingSession.downloadToken = newSession.downloadToken
        existingSession.previewToken = newSession.previewToken
        sessionPersistence?.saveItem(existingSession)
    }
}
