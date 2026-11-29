package iecxiv.videoreel.env.data.storage

import org.koin.core.Koin
import org.koin.core.qualifier.named
import iecxiv.videoreel.di.DI_SCOPE_SESSION
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.extension.kLogger

class KoinScopeEnvSessionHolder(
    private val koin: Koin,
) : EnvSessionHolder {
    private val log = kLogger("KoinScopeEnvSessionHolder")

    override fun set(session: EnvSession) = with(koin) {
        closeExistingScope()

        createScope(
            scopeId = DI_SCOPE_SESSION,
            qualifier = named<EnvSession>(),
            source = session
        )

        log.debug {
            "set(): created_new_scope:" +
                    "\nscopeId=$DI_SCOPE_SESSION"
        }
    }

    override fun clear() {
        closeExistingScope()
    }

    private fun closeExistingScope() = with(koin) {
        getScopeOrNull(DI_SCOPE_SESSION)?.close()?.also {
            log.debug { "closeExistingScope(): scope_closed" }
        }
    }

    override val isSet: Boolean
        get() = with(koin) {
            return getScopeOrNull(DI_SCOPE_SESSION)?.isNotClosed() == true
        }
}
