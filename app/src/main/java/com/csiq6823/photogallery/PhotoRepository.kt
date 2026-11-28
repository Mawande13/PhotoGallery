package com.csiq6823.photogallery

import com.csiq6823.photogallery.api.PicsumApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class PhotoRepository {
    private val picsumApi: PicsumApi

    init {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val retrofit: Retrofit = Retrofit.Builder()
            .baseUrl("https://picsum.photos/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        picsumApi = retrofit.create(PicsumApi::class.java)
    }

    suspend fun fetchPhotos(page: Int, limit: Int): List<GalleryItem> =
        picsumApi.fetchPhotos(page, limit)
}
