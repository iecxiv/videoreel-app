package iecxiv.videoreel.features.people

import org.koin.core.module.dsl.scopedOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.gallery.search.logic.SearchPredicates
import iecxiv.videoreel.features.people.data.model.Person
import iecxiv.videoreel.features.people.data.storage.PeopleRepository
import iecxiv.videoreel.features.people.view.model.PeopleSelectionViewModel

val peopleFeatureModule = module {

    scope<EnvSession> {
        scopedOf(::PeopleRepository)

        viewModel {
            PeopleSelectionViewModel(
                peopleRepository = get(),
                searchPredicate = { person: Person, query: String ->
                    SearchPredicates.generalCondition(query, person.name)
                },
                previewUrlFactory = get(),
            )
        }
    }
}
