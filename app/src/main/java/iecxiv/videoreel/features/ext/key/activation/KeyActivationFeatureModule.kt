package iecxiv.videoreel.features.ext.key.activation

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.ext.galleryExtensionsFeatureModule
import iecxiv.videoreel.features.ext.key.activation.logic.ActivateParsedKeyUseCase
import iecxiv.videoreel.features.ext.key.activation.logic.ParseEnteredKeyUseCase
import iecxiv.videoreel.features.ext.key.activation.view.model.KeyActivationViewModel
import iecxiv.videoreel.features.ext.key.logic.AndroidHardwareIdentifier
import iecxiv.videoreel.features.ext.key.logic.CreateExtensionsHelpEmailUseCase
import iecxiv.videoreel.features.ext.key.logic.HardwareIdentifier

val keyActivationFeatureModule = module {
    includes(galleryExtensionsFeatureModule)

    single {
        AndroidHardwareIdentifier
    } bind HardwareIdentifier::class

    singleOf(::ParseEnteredKeyUseCase)
    singleOf(::ActivateParsedKeyUseCase)

    single {
        CreateExtensionsHelpEmailUseCase(
            helpEmailAddress = getProperty("helpEmailAddress"),
            hardwareIdentifier = get(),
        )
    } bind CreateExtensionsHelpEmailUseCase::class

    scope<EnvSession> {
        viewModelOf(::KeyActivationViewModel)
    }
}
