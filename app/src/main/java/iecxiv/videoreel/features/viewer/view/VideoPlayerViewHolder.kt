package iecxiv.videoreel.features.viewer.view

import androidx.lifecycle.Lifecycle
import iecxiv.videoreel.databinding.LayoutVideoPlayerControlsBinding
import iecxiv.videoreel.features.viewer.logic.VideoPlayerCache
import iecxiv.videoreel.features.viewer.view.model.MediaViewerPage

interface VideoPlayerViewHolder {
    val playerControlsLayout: LayoutVideoPlayerControlsBinding?
    var playerCache: VideoPlayerCache

    fun bindPlayerToLifecycle(lifecycle: Lifecycle)
    fun setOnFatalPlaybackErrorListener(listener: (item: MediaViewerPage) -> Unit)
    fun enableFatalPlaybackErrorListener(item: MediaViewerPage)
    fun setOnPlaybackEndListener(listener: () -> Unit)
}
