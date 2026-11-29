package iecxiv.videoreel.features.gallery.data.storage

import io.reactivex.rxjava3.subjects.BehaviorSubject
import iecxiv.videoreel.features.gallery.data.model.RawDownloadMode

interface DownloadPreferences {
    val useSeparateFolder: BehaviorSubject<Boolean>
    val separateFolderName: BehaviorSubject<String>
    val rawDownloadMode: BehaviorSubject<RawDownloadMode>
}
