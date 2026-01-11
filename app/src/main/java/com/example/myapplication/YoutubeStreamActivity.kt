//package com.example.myapplication
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.ImageButton
//import android.widget.TextView
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import androidx.recyclerview.widget.GridLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.google.android.material.chip.Chip
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class YoutubeStreamActivity : AppCompatActivity() {
//
//    private lateinit var rvVideos: RecyclerView
//    private lateinit var videoAdapter: VideoAdapter
//
//    private lateinit var tvAbout: TextView
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_youtube_stream)
//
//        tvAbout = findViewById(R.id.tvAbout)
//
//        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
//        tvAbout.setOnClickListener {
//            val intent = Intent(this, AboutUsActivity::class.java)
//            startActivity(intent)
//        }
//
//        rvVideos = findViewById(R.id.rvVideos)
//
//        val initialQuery = intent.getStringExtra("topicQuery") ?: "android gaming"
//        fetchYoutubeVideos(initialQuery)
//
//        // ================== Bottom buttons ==================
//        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
//        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
//        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)
//
//        btnBottomNews.setOnClickListener {
//            startActivity(Intent(this, NewsReaderActivity::class.java))
//        }
//
//        btnBottom3D.setOnClickListener {
//            startActivity(Intent(this, MainActivity::class.java))
//        }
//
//        // Trang hiện tại – nếu muốn có thể bỏ listener, hoặc giữ để reload
//        btnBottomYoutube.setOnClickListener {
//            // reload list nếu muốn
//            fetchYoutubeVideos("android gaming")
//        }
//        // ====================================================
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//
//        // Adapter: click video → mở YoutubePlayer
//        videoAdapter = VideoAdapter(mutableListOf()) { video ->
//            val intent = Intent(this, YoutubePlayer::class.java).apply {
//                putExtra("videoId", video.videoId)
//                putExtra("title", video.title)
//                putExtra("channel", video.channel)
//                putExtra("thumbnail", video.thumbnailUrl)
//            }
//            startActivity(intent)
//        }
//
//        rvVideos.layoutManager = GridLayoutManager(this, 2)
//        rvVideos.adapter = videoAdapter
//
//        // =============== CHIP FILTERS ==================
//        // (giả sử id chip giống các màn khác: chipAll, chipGeneral, v.v.)
//        val chipAll        = findViewById<Chip>(R.id.chipAll)
//        val chipGeneral    = findViewById<Chip>(R.id.chipGeneral)
//        val chipBusiness   = findViewById<Chip>(R.id.chipBusiness)
//        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
//        val chipSports     = findViewById<Chip>(R.id.chipSports)
//        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
//        val chipHealth     = findViewById<Chip>(R.id.chipHealth)
//        val chipScience    = findViewById<Chip>(R.id.chipScience)
//
//        // Hàm tiện dùng: gọi API với query theo chủ đề
//        fun loadTopic(query: String) {
//            // có thể show loading ở đây nếu muốn
//            fetchYoutubeVideos(query)
//        }
//
//        // All = query mặc định
//        chipAll.setOnClickListener        { loadTopic("android gaming") }
//        chipGeneral.setOnClickListener    { loadTopic("android tutorial") }
//        chipBusiness.setOnClickListener   { loadTopic("business news") }
//        chipTechnology.setOnClickListener { loadTopic("technology review") }
//        chipSports.setOnClickListener     { loadTopic("sports highlight") }
//        chipEntertainment.setOnClickListener { loadTopic("entertainment") }
//        chipHealth.setOnClickListener     { loadTopic("health tips") }
//        chipScience.setOnClickListener    { loadTopic("science documentary") }
//        // ==============================================
//
//        // Gọi API lần đầu (All)
//        fetchYoutubeVideos("android gaming")
//    }
//
//    /** Gọi YouTube API với query theo chip đã chọn */
//    private fun fetchYoutubeVideos(query: String) {
//        val call = RetrofitYoutubeClient.youtubeApi.searchVideos(
//            query = query,
//            apiKey = BuildConfig.YT_API_KEY
//        )
//
//        call.enqueue(object : Callback<YoutubeSearchResponse> {
//            override fun onResponse(
//                call: Call<YoutubeSearchResponse>,
//                response: Response<YoutubeSearchResponse>
//            ) {
//                if (!response.isSuccessful) return
//
//                val items = response.body()?.items ?: emptyList()
//
//                val videos = items.mapNotNull { item ->
//                    val snippet = item.snippet ?: return@mapNotNull null
//                    val thumbs = snippet.thumbnails
//                    val id = item.id?.videoId ?: return@mapNotNull null
//
//                    val thumbUrl =
//                        thumbs?.high?.url
//                            ?: thumbs?.medium?.url
//                            ?: thumbs?.default?.url
//                            ?: return@mapNotNull null
//
//                    val avatarUrl =
//                        thumbs?.default?.url
//                            ?: thumbs?.medium?.url
//                            ?: thumbUrl
//
//                    VideoItem(
//                        videoId = id,
//                        title = snippet.title ?: "",
//                        channel = snippet.channelTitle ?: "",
//                        thumbnailUrl = thumbUrl,
//                        avatarUrl = avatarUrl
//                    )
//                }
//
//                videoAdapter.setData(videos)
//            }
//
//            override fun onFailure(call: Call<YoutubeSearchResponse>, t: Throwable) {
//                // TODO: có thể Toast lỗi nếu cần
//            }
//        })
//    }
//}
//

package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class YoutubeStreamActivity : AppCompatActivity() {

    private lateinit var rvVideos: RecyclerView
    private lateinit var videoAdapter: VideoAdapter

    private lateinit var tvAbout: TextView
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_youtube_stream)

        tvAbout = findViewById(R.id.tvAbout)
        etSearch = findViewById(R.id.tvSearch)

        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        rvVideos = findViewById(R.id.rvVideos)

        val initialQuery = intent.getStringExtra("topicQuery") ?: "android gaming"
        etSearch.setText(initialQuery)           // hiển thị query hiện tại trên thanh search
        etSearch.setSelection(etSearch.text.length)

        // ================== Bottom buttons ==================
        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)

        btnBottomNews.setOnClickListener {
            startActivity(Intent(this, NewsReaderActivity::class.java))
        }

        btnBottom3D.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Reload trang hien tai
        btnBottomYoutube.setOnClickListener {
            fetchYoutubeVideos("android gaming")
        }
        // ====================================================

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Adapter: click video → mở YoutubePlayer
        videoAdapter = VideoAdapter(mutableListOf()) { video ->
            val intent = Intent(this, YoutubePlayer::class.java).apply {
                putExtra("videoId", video.videoId)
                putExtra("title", video.title)
                putExtra("channel", video.channel)
                putExtra("thumbnail", video.thumbnailUrl)
            }
            startActivity(intent)
        }

        rvVideos.layoutManager = GridLayoutManager(this, 2)
        rvVideos.adapter = videoAdapter

        // =============== SEARCH BAR ==================
        val btnMenu: ImageButton = findViewById(R.id.btnMenu)
        val btnLink: ImageButton = findViewById(R.id.btnLink)

        // Search active
        btnMenu.setOnClickListener {
            activateSearch()
        }
        etSearch.setOnClickListener {
            activateSearch()
        }

        // Goi API search
        etSearch.setOnEditorActionListener { v, actionId, event ->
            val isEnterKey =
                event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN

            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                isEnterKey
            ) {
                val query = etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    fetchYoutubeVideos(query)
                }
                hideKeyboard(v)
                true
            } else {
                false
            }
        }


        btnLink.setOnClickListener {
        }


        // =============== Topic FILTERS ==================
        val chipAll        = findViewById<Chip>(R.id.chipAll)
        val chipGeneral    = findViewById<Chip>(R.id.chipGeneral)
        val chipBusiness   = findViewById<Chip>(R.id.chipBusiness)
        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
        val chipSports     = findViewById<Chip>(R.id.chipSports)
        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
        val chipHealth     = findViewById<Chip>(R.id.chipHealth)
        val chipScience    = findViewById<Chip>(R.id.chipScience)

        fun loadTopic(query: String) {
            etSearch.setText(query)
            etSearch.setSelection(etSearch.text.length)
            fetchYoutubeVideos(query)
        }

        chipAll.setOnClickListener           { loadTopic("android gaming") }
        chipGeneral.setOnClickListener       { loadTopic("android tutorial") }
        chipBusiness.setOnClickListener      { loadTopic("business news") }
        chipTechnology.setOnClickListener    { loadTopic("technology review") }
        chipSports.setOnClickListener        { loadTopic("sports highlight") }
        chipEntertainment.setOnClickListener { loadTopic("entertainment") }
        chipHealth.setOnClickListener        { loadTopic("health tips") }
        chipScience.setOnClickListener       { loadTopic("science documentary") }
        // ==============================================

        // Gọi API theo initialQuery
        fetchYoutubeVideos(initialQuery)
    }

    // Search active function
    private fun activateSearch() {
        etSearch.requestFocus()
        etSearch.setSelection(etSearch.text.length)
        val imm = getSystemService<InputMethodManager>()
        imm?.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard(view: TextView) {
        val imm = getSystemService<InputMethodManager>()
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    /** Gọi YouTube API với query theo topic */
    private fun fetchYoutubeVideos(query: String) {
        val call = RetrofitYoutubeClient.youtubeApi.searchVideos(
            query = query,
            apiKey = BuildConfig.YT_API_KEY
        )

        call.enqueue(object : Callback<YoutubeSearchResponse> {
            override fun onResponse(
                call: Call<YoutubeSearchResponse>,
                response: Response<YoutubeSearchResponse>
            ) {
                if (!response.isSuccessful) return

                val items = response.body()?.items ?: emptyList()

                val videos = items.mapNotNull { item ->
                    val snippet = item.snippet ?: return@mapNotNull null
                    val thumbs = snippet.thumbnails
                    val id = item.id?.videoId ?: return@mapNotNull null

                    val thumbUrl =
                        thumbs?.high?.url
                            ?: thumbs?.medium?.url
                            ?: thumbs?.default?.url
                            ?: return@mapNotNull null

                    val avatarUrl =
                        thumbs?.default?.url
                            ?: thumbs?.medium?.url
                            ?: thumbUrl

                    VideoItem(
                        videoId = id,
                        title = snippet.title ?: "",
                        channel = snippet.channelTitle ?: "",
                        thumbnailUrl = thumbUrl,
                        avatarUrl = avatarUrl
                    )
                }

                videoAdapter.setData(videos)
            }

            override fun onFailure(call: Call<YoutubeSearchResponse>, t: Throwable) {

            }
        })
    }
}

