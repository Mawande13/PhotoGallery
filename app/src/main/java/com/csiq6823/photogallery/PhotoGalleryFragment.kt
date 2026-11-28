package com.csiq6823.photogallery

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.csiq6823.photogallery.databinding.FragmentPhotoGalleryBinding
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

private const val TAG = "PhotoGalleryFragment"

class PhotoGalleryFragment : Fragment() {

    private var _binding: FragmentPhotoGalleryBinding? = null
    private val binding
        get() = checkNotNull(_binding) {
            "Cannot access binding because it is null. Is the view visible?"
        }

    private val galleryViewModel: PhotoGalleryViewModel by viewModels()

    // Menu pieces, only valid between onCreateMenu and onDestroyView
    private var searchItem: MenuItem? = null
    private var searchView: SearchView? = null
    private var lastSyncedQuery: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhotoGalleryBinding.inflate(inflater, container, false)
        binding.photoGrid.layoutManager = GridLayoutManager(context, 3)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = PhotoAdapter()
        binding.photoGrid.adapter = adapter
        binding.retryButton.setOnClickListener { galleryViewModel.loadPhotos() }

        // Redraw whenever the ViewModel's state changes (only while the screen is visible)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                galleryViewModel.uiState.collect { state ->
                    adapter.submitList(state.images)
                    showStatus(state)
                    syncSearchView(state.searchQuery)
                }
            }
        }

        setUpMenu()
    }

    private fun showStatus(state: PhotoGalleryUiState) {
        binding.progressBar.isVisible = state.isLoading

        val message = when {
            state.errorMessage != null -> state.errorMessage
            !state.isLoading && state.images.isEmpty() && state.searchQuery.isNotEmpty() ->
                "No photos found for \"${state.searchQuery}\"."
            else -> null
        }
        binding.statusContainer.isVisible = message != null
        binding.statusText.text = message
        binding.retryButton.isVisible = state.errorMessage != null
    }

    private fun setUpMenu() {
        val toolbar = requireActivity().findViewById<MaterialToolbar>(R.id.material_toolbar)
        if (toolbar == null) {
            Log.w(TAG, "material_toolbar not found, so the search menu is disabled")
            return
        }

        // Lifecycle-aware menu: added when RESUMED, removed automatically when the view dies.
        toolbar.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.fragment_photo_gallery, menu)

                searchItem = menu.findItem(R.id.menu_item_search)
                searchView = searchItem?.actionView as? SearchView
                searchView?.queryHint = "Search by author"

                searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        galleryViewModel.setQuery(query?.trim().orEmpty())
                        searchView?.clearFocus() // hides the on-screen keyboard
                        return true
                    }

                    override fun onQueryTextChange(newText: String?): Boolean = false
                })

                // The menu now exists: show the saved query in the search box.
                _binding?.root?.post {
                    if (_binding != null) {
                        syncSearchView(galleryViewModel.uiState.value.searchQuery, force = true)
                    }
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menu_item_clear -> {
                        searchItem?.collapseActionView()
                        galleryViewModel.setQuery("") // removes the saved key from DataStore
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    /**
     * Keeps the search box in step with the saved query (for example after the app is
     * restarted). Only acts when the saved query changes, so text the student is still
     * typing is never overwritten.
     */
    private fun syncSearchView(query: String, force: Boolean = false) {
        if (!force && query == lastSyncedQuery) return
        val view = searchView ?: return // menu not created yet; onCreateMenu will call us

        lastSyncedQuery = query
        if (query.isNotEmpty()) searchItem?.expandActionView() else searchItem?.collapseActionView()
        view.setQuery(query, false)
        view.clearFocus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchItem = null
        searchView = null
        lastSyncedQuery = null
        _binding = null
    }
}
