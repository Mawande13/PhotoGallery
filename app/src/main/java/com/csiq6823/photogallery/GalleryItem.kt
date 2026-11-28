package com.csiq6823.photogallery

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GalleryItem(
    val id: String,
    val author: String,
    val width: Int,
    val height: Int,
    val url: String,
    // Chapter 20: map the JSON key "download_url" onto a Kotlin-style property name
    @Json(name = "download_url") val downloadUrl: String
)

/**
 * Small, fast-loading version of the photo for the grid.
 * `downloadUrl` points at the full-size original (up to 5000 px wide), far too heavy for thumbnails.
 */
fun GalleryItem.thumbnailUrl(size: Int = 300): String =
    "https://picsum.photos/id/$id/$size/$size"
