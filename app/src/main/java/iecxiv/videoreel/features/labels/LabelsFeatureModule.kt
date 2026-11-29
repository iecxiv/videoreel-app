package iecxiv.videoreel.features.labels

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.retrofitApiModule
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.gallery.search.logic.SearchPredicates
import iecxiv.videoreel.features.labels.data.storage.LabelsRepository
import iecxiv.videoreel.features.labels.view.model.LabelsViewModel

val labelsFeatureModule = module {
    includes(
        retrofitApiModule,
    )

    scope<EnvSession> {
        scoped {
            LabelsRepository.Factory(
                photoPrismLabelsService = get(),
            )
        } bind LabelsRepository.Factory::class

        viewModel {
            LabelsViewModel(
                labelsRepositoryFactory = get(),
                searchPredicate = { label, query ->
                    SearchPredicates.generalCondition(query, label.name, label.slug)
                },
                previewUrlFactory = get(),
            )
        }
    }
}
