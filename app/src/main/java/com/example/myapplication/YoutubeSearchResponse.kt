package com.example.myapplication

data class YoutubeSearchResponse(
    val items: List<YoutubeVideoItem>?
)

data class YoutubeVideoItem(
    val id: YoutubeVideoId?,
    val snippet: YoutubeSnippet?
)

data class YoutubeVideoId(
    val videoId: String?
)

data class YoutubeSnippet(
    val title: String?,
    val channelTitle: String?,
    val thumbnails: YoutubeThumbnails?
)

data class YoutubeThumbnails(
    val default: YoutubeThumbnail?,   // thêm
    val medium: YoutubeThumbnail?,
    val high: YoutubeThumbnail?
)

data class YoutubeThumbnail(
    val url: String?
)
