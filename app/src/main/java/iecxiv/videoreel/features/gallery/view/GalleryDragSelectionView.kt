package iecxiv.videoreel.features.gallery.view

import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.mikepenz.fastadapter.FastAdapter
import iecxiv.videoreel.extension.filterIsInstance
import iecxiv.videoreel.extension.observeOnMain
import iecxiv.videoreel.extension.subscribe
import iecxiv.videoreel.features.gallery.view.model.GalleryListItem
import iecxiv.videoreel.features.gallery.view.model.GalleryListViewModel

class GalleryDragSelectionView(
    private val viewModel: GalleryListViewModel,
    lifecycleOwner: LifecycleOwner,
) : LifecycleOwner by lifecycleOwner {

    fun init(
        globalListAdapter: FastAdapter<*>,
        recyclerView: RecyclerView,
        dragToSelectListener: DragToSelectListener,
    ) {
        val receiver = object : DragSelectTouchListener.Receiver {
            override fun setSelected(indexSelection: Sequence<Pair<Int, Boolean>>) {
                viewModel.onGalleryMediaItemsDragSelectionChanged(
                    itemSelection = indexSelection
                        .mapNotNull { (index, isSelected) ->
                            (globalListAdapter.getItem(index) as? GalleryListItem.Media)
                                ?.let { it to isSelected }
                        }
                )
            }

            override fun isSelected(index: Int): Boolean =
                (globalListAdapter.getItem(index) as? GalleryListItem.Media)
                    ?.isMediaSelected == true
        }

        val listener = DragSelectTouchListener.create(
            context = recyclerView.context,
            receiver = receiver,
        )
        listener.dragToSelectListener = dragToSelectListener

        viewModel.itemListEvents.observeOnMain()
            .filterIsInstance<GalleryListViewModel.Event.ActivateDragSelection>()
            .subscribe(this) { activationEvent ->
                listener.setIsActive(
                    active = true,
                    initialSelection = activationEvent.startGlobalPosition,
                )
            }

        viewModel.itemListState.observeOnMain().subscribe(this) { state ->
            if (state is GalleryListViewModel.State.Viewing) {
                listener.setIsActive(
                    active = false,
                    initialSelection = -1,
                )
            }
        }

        recyclerView.addOnItemTouchListener(listener)
    }
}
