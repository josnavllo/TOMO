package com.example.proyecto_inter

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class TomoApp : Application(), ImageLoaderFactory {

    /**
     * Coil llama a este método para obtener el ImageLoader global.
     * Usamos un OkHttpClient personalizado con el User-Agent que exige Wikimedia,
     * sin el cual su CDN (upload.wikimedia.org) rechaza la petición.
     */
    override fun newImageLoader(): ImageLoader {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "TomoApp/1.0 (android; educational-project)")
                    .header("Referer", "https://es.wikipedia.org/")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(client)
            .crossfade(true)
            .build()
    }
}
