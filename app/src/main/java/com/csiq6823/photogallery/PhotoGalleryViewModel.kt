package com.csiq6823.photogallery

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "PhotoGalleryViewModel"

// Everything the screen needs to draw itself, in one immutable object.
data class PhotoGalleryUiState(
    val images: List<GalleryItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PhotoGalleryViewModel : ViewModel() {

    private val photoRepository = PhotoRepository()
    private val preferencesRepository = PreferencesRepository.get()

    // The full list from the server (downloaded once, filtered locally).
    private val allPhotos = MutableStateFlow<List<GalleryItem>>(emptyList())
    private val isLoading = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    // Photos + saved query + loading + error  ->  one UI state.
    // Changing the saved query re-filters instantly, with no new network call.
    val uiState: StateFlow<PhotoGalleryUiState> = combine(
        allPhotos,
        preferencesRepository.storedQuery,
        isLoading,
        errorMessage
    ) { photos, query, loading, error ->
        PhotoGalleryUiState(
            images = if (query.isBlank()) {
                photos
            } else {
                photos.filter { it.author.contains(query, ignoreCase = true) }
            },
            searchQuery = query,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PhotoGalleryUiState())

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val photos = photoRepository.fetchPhotos(page = 1, limit = 100)
                Log.d(TAG, "Loaded ${photos.size} photos")
                allPhotos.value = photos
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load photos", e)
                errorMessage.value =
                    "Couldn't load photos. Check your internet connection and try again."
            } finally {
                isLoading.value = false
            }
        }
    }

    fun setQuery(query: String) {
        viewModelScope.launch {
            preferencesRepository.setStoredQuery(query)
        }
    }
}
