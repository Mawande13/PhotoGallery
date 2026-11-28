package com.csiq6823.photogallery

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load

class PhotoViewHolder(private val imageView: ImageView) : RecyclerView.ViewHolder(imageView) {
    fun bind(galleryItem: GalleryItem) {
        imageView.contentDescription = "Photo by ${galleryItem.author}"
        imageView.load(galleryItem.thumbnailUrl()) {
            crossfade(true)
            placeholder(ColorDrawable(Color.LTGRAY))
            error(android.R.drawable.stat_notify_error)
        }
    }
}

class PhotoAdapter : ListAdapter<GalleryItem, PhotoViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_gallery, parent, false) as ImageView
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<GalleryItem>() {
            override fun areItemsTheSame(a: GalleryItem, b: GalleryItem) = a.id == b.id
            override fun areContentsTheSame(a: GalleryItem, b: GalleryItem) = a == b
        }
    }
}
