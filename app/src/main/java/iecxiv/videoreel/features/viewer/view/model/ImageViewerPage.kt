package iecxiv.videoreel.features.viewer.view.model

import android.util.Size
import android.view.View
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import org.koin.core.component.KoinScopeComponent
import org.koin.core.component.inject
import org.koin.core.scope.Scope
import iecxiv.videoreel.R
import iecxiv.videoreel.databinding.PagerItemMediaViewerImageBinding
import iecxiv.videoreel.di.DI_SCOPE_SESSION
import iecxiv.videoreel.extension.hardwareOr565
import iecxiv.videoreel.features.gallery.data.model.GalleryMedia
import iecxiv.videoreel.features.viewer.view.MediaViewerPageViewHolder
import iecxiv.videoreel.features.viewer.view.ZoomablePhotoView
import iecxiv.videoreel.features.viewer.view.ZoomableView

class ImageViewerPage(
    val previewUrl: String,
    val imageViewSize: Size,
    thumbnailUrl: String,
    source: GalleryMedia?,
) : MediaViewerPage(thumbnailUrl, source) {
    override val type: Int
        get() = R.id.pager_item_media_viewer_image

    override val layoutRes: Int
        get() = R.layout.pager_item_media_viewer_image

    override fun getViewHolder(v: View): ViewHolder =
        ViewHolder(PagerItemMediaViewerImageBinding.bind(v))

    class ViewHolder(
        val view: PagerItemMediaViewerImageBinding,
    ) : MediaViewerPageViewHolder<ImageViewerPage>(view.root),
        KoinScopeComponent,
        ZoomableView by ZoomablePhotoView(view.photoView) {

        override val scope: Scope
            get() = getKoin().getScope(DI_SCOPE_SESSION)

        private val picasso: Picasso by inject()
        private var isLoadingFinished = false

        private val imageLoadingCallback = object : Callback {
            override fun onSuccess() {
                view.progressIndicator.hide()
                isLoadingFinished = true
                onContentPresented()
            }

            override fun onError(e: Exception?) {
                view.progressIndicator.hide()
                view.errorTextView.visibility = View.VISIBLE
                isLoadingFinished = true
                onContentPresented()
            }
        }

        override fun bindView(item: ImageViewerPage, payloads: List<Any>) {
            super.bindView(item, payloads)

            view.progressIndicator.show()
            view.errorTextView.visibility = View.GONE
            isLoadingFinished = false

            picasso
                .load(item.previewUrl)
                .hardwareOr565()
                // Picasso deferred fit is no good when we want to resize the image
                // considering the zoom factor, so the zoom actually makes sense.
                .resize(item.imageViewSize.width, item.imageViewSize.height)
                .centerInside()
                .onlyScaleDown()
                .into(view.photoView, imageLoadingCallback)
        }

        override fun attachToWindow(item: ImageViewerPage) {
            // If attached without re-binding (swipe to a previous page)
            // and the loading is finished, call the content presentation callback.
            if (isLoadingFinished) {
                onContentPresented()
            }
        }

        override fun unbindView(item: ImageViewerPage) {
            picasso.cancelRequest(view.photoView)
        }
    }
}
