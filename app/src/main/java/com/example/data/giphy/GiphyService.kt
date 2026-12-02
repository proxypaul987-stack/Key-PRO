package com.example.data.giphy

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GiphyResponse(
    @Json(name = "data") val data: List<GiphyGifItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GiphyGifItem(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String = "",
    @Json(name = "images") val images: GiphyImages
)

@JsonClass(generateAdapter = true)
data class GiphyImages(
    @Json(name = "fixed_width_small") val fixedWidthSmall: GiphyRendition? = null,
    @Json(name = "fixed_width") val fixedWidth: GiphyRendition? = null,
    @Json(name = "downsized") val downsized: GiphyRendition? = null
)

@JsonClass(generateAdapter = true)
data class GiphyRendition(
    @Json(name = "url") val url: String? = null,
    @Json(name = "webp") val webp: String? = null
)

data class GiphyMediaItem(
    val id: String,
    val title: String,
    val previewUrl: String,
    val sendGifUrl: String
)

sealed interface GiphyLoadState {
    data object Idle : GiphyLoadState
    data object Loading : GiphyLoadState
    data object MissingApiKey : GiphyLoadState
    data class Success(val items: List<GiphyMediaItem>) : GiphyLoadState
    data class Error(val message: String) : GiphyLoadState
}

interface GiphyApi {
    @GET("v1/gifs/trending")
    suspend fun trendingGifs(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int = 24,
        @Query("rating") rating: String = "g"
    ): GiphyResponse

    @GET("v1/gifs/search")
    suspend fun searchGifs(
        @Query("api_key") apiKey: String,
        @Query("q") query: String,
        @Query("limit") limit: Int = 24,
        @Query("rating") rating: String = "g"
    ): GiphyResponse
}

object GiphyRepository {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val api: GiphyApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.giphy.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GiphyApi::class.java)
    }

    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.GIPHY_API_KEY
        return key.isNotBlank() && key != "YOUR_GIPHY_API_KEY"
    }

    suspend fun fetchGifs(query: String): GiphyLoadState {
        if (!hasValidApiKey()) {
            return GiphyLoadState.MissingApiKey
        }
        return try {
            val apiKey = BuildConfig.GIPHY_API_KEY
            val response = if (query.isBlank()) {
                api.trendingGifs(apiKey = apiKey)
            } else {
                api.searchGifs(apiKey = apiKey, query = query.trim())
            }
            val mapped = response.data.mapNotNull { item ->
                val preview = item.images.fixedWidthSmall?.url
                    ?: item.images.fixedWidth?.url
                    ?: return@mapNotNull null
                val sendUrl = item.images.fixedWidth?.url
                    ?: item.images.downsized?.url
                    ?: preview
                GiphyMediaItem(
                    id = item.id,
                    title = item.title.ifBlank { "GIPHY GIF" },
                    previewUrl = preview,
                    sendGifUrl = sendUrl
                )
            }
            GiphyLoadState.Success(mapped)
        } catch (e: Exception) {
            GiphyLoadState.Error(e.localizedMessage ?: "Failed to load GIPHY GIFs")
        }
    }
}
