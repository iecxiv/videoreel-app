package iecxiv.videoreel.features.ext.store.data.storage

import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import iecxiv.videoreel.base.data.storage.SimpleCollectionRepository
import iecxiv.videoreel.extension.mapSuccessful
import iecxiv.videoreel.extension.toSingle
import iecxiv.videoreel.features.ext.api.OfflineLicenseKeyService
import iecxiv.videoreel.features.ext.store.data.model.GalleryExtensionOnSale

class GalleryExtensionsOnSaleRepository(
    private val offlineLicenseKeyService: OfflineLicenseKeyService,
) : SimpleCollectionRepository<GalleryExtensionOnSale>() {
    override fun getCollection(): Single<List<GalleryExtensionOnSale>> = {
        offlineLicenseKeyService.getFeaturesOnSale()
            .data
            .mapSuccessful(::GalleryExtensionOnSale)
    }.toSingle().subscribeOn(Schedulers.io())
}
