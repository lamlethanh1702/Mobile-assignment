package com.example.myapplication

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface YoutubeApi {

    @GET("search")
    fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 25,

        // ✅ Chỉ lấy những video cho phép embed
        @Query("videoEmbeddable") videoEmbeddable: String = "true",

        @Query("key") apiKey: String
    ): Call<YoutubeSearchResponse>
}
