package com.csiq6823.photogallery

import android.app.Application

class PhotoGalleryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Create the preferences singleton once, before any screen needs it.
        PreferencesRepository.initialize(this)
    }
}
