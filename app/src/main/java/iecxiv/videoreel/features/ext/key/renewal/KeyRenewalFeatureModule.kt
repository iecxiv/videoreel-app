package iecxiv.videoreel.features.ext.key.renewal

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.extension.checkNotNull
import iecxiv.videoreel.features.ext.key.renewal.logic.RenewEnteredKeyUseCase
import iecxiv.videoreel.features.ext.key.renewal.view.model.KeyRenewalViewModel

val keyRenewalFeatureModule = module {
    single {
        RenewEnteredKeyUseCase(
            issuerId = getProperty<String>("offlineLicenseKeySvcIssuerId")
                .checkNotNull { "Missing offline license key service issuer ID" },
            offlineLicenseKeyService = get(),
            hardwareIdentifier = get(),
        )
    } bind RenewEnteredKeyUseCase::class

    viewModelOf(::KeyRenewalViewModel)
}
