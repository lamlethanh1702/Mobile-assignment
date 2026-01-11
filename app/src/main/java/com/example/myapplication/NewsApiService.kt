package com.example.myapplication

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    // GET https://newsapi.org/v2/top-headlines?country=us&apiKey=API_KEY
    @GET("top-headlines")
    fun getTopHeadlines(
        @Query("country") country: String = "us",        // ví dụ: vn, us, jp...
        @Query("category") category: String? = null,     // ví dụ: technology, sports...
        @Query("apiKey") apiKey: String = BuildConfig.NEWS_API_KEY
    ): Call<NewsResponse>

    @GET("everything")
    fun searchNews(
        @Query("q") query: String,
        @Query("language") language: String = "en",
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String
    ): Call<NewsResponse>
}
