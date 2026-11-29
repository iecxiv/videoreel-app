package iecxiv.videoreel.features.widgets.photoframe.logic

import android.content.Context
import iecxiv.videoreel.extension.kLogger
import iecxiv.videoreel.extension.setManifestComponentEnabled
import iecxiv.videoreel.featureflags.extension.hasPhotoFrameWidget
import iecxiv.videoreel.featureflags.logic.FeatureFlags
import iecxiv.videoreel.features.widgets.photoframe.view.PhotoFrameWidgetConfigurationActivity
import iecxiv.videoreel.features.widgets.photoframe.view.PhotoFrameWidgetProvider

class UpdatePhotoFrameWidgetManifestComponentsUseCase(
    private val featureFlags: FeatureFlags,
    private val context: Context,
) {
    private val log = kLogger("UpdatePhotoFrameWidgetManifestComponentsUseCase")

    fun invoke() {
        val areComponentsEnabled = featureFlags.hasPhotoFrameWidget

        listOf(
            PhotoFrameWidgetProvider::class.java,
            PhotoFrameWidgetConfigurationActivity::class.java,
        ).forEach { component ->
            log.debug(
                "invoke(): setting_component_enabled:" +
                        "\ncomponent=${component.simpleName}" +
                        "\nisEnabled=$areComponentsEnabled"
            )

            context.setManifestComponentEnabled(component, areComponentsEnabled)
        }
    }
}
