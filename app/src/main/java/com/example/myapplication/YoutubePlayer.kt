package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

// ⭐ YouTube player imports
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

class YoutubePlayer : AppCompatActivity() {

    private lateinit var tvAbout: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnMenu: ImageButton
    private lateinit var btnLink: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_youtube_player)

        tvAbout = findViewById(R.id.tvAbout)
        etSearch = findViewById(R.id.tvSearch)
        btnMenu = findViewById(R.id.btnMenu)
        btnLink = findViewById(R.id.btnLink)

        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        // Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ================== BOTTOM NAV ==================
        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)

        btnBottomNews.setOnClickListener {
            startActivity(Intent(this, NewsReaderActivity::class.java))
        }
        btnBottom3D.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        btnBottomYoutube.setOnClickListener {
            // quay về list video
            startActivity(Intent(this, YoutubeStreamActivity::class.java))
        }
        // =================================================

        // ===== Nhận data từ YoutubeStream =====
        val videoIdFromIntent = intent.getStringExtra("videoId")
        val title = intent.getStringExtra("title") ?: ""
        val channel = intent.getStringExtra("channel") ?: ""
        val thumbnail = intent.getStringExtra("thumbnail")

        val imgChannelAvatar: ImageView = findViewById(R.id.imgChannelAvatar)
        val tvVideoTitle: TextView = findViewById(R.id.tvVideoTitle)
        val tvChannelName: TextView = findViewById(R.id.tvChannelName)

        tvVideoTitle.text = title
        tvChannelName.text = channel

        thumbnail?.let {
            Glide.with(this).load(it).circleCrop().into(imgChannelAvatar)
        }

        // ===== YouTubePlayerView phát trực tiếp =====
        val youtubePlayerView: YouTubePlayerView = findViewById(R.id.youtubePlayerView)
        lifecycle.addObserver(youtubePlayerView)

        // 👉 Nếu intent có videoId thì dùng, không thì fallback về video demo
        val videoIdToPlay = if (!videoIdFromIntent.isNullOrBlank()) {
            videoIdFromIntent
        } else {
            "M7lc1UVf-VE" // fallback khi không có gì
        }

        youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                youTubePlayer.loadVideo(videoIdToPlay, 0f)
            }
        })

        // ===== Nút "Back to Videos" =====
        val btnBackToVideos: MaterialButton = findViewById(R.id.btnBackToVideos)
        btnBackToVideos.setOnClickListener {
            // quay lại list video
            startActivity(Intent(this, YoutubeStreamActivity::class.java))
            finish()
        }

        // ========== SEARCH BAR ==========

        // bấm icon search bên trái → focus + hiện bàn phím
        btnMenu.setOnClickListener {
            activateSearch()
        }

        // chạm vào ô search cũng focus
        etSearch.setOnClickListener {
            activateSearch()
        }

        // Search mở YoutubeStreamActivity với query
        etSearch.setOnEditorActionListener { v, actionId, event ->
            val isEnterKey =
                event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN

            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                isEnterKey
            ) {
                val query = etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    openSearchResult(query)
                }
                hideKeyboard(v)
                true
            } else {
                false
            }
        }

        // btnLink bên phải (nếu muốn dùng như nút "Go")
        btnLink.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                openSearchResult(query)
                hideKeyboard(etSearch)
            }
        }

        // ===== Query theo topic =====
        fun openTopic(query: String) {
            val intent = Intent(this, YoutubeStreamActivity::class.java).apply {
                putExtra("topicQuery", query)
            }
            startActivity(intent)
            finish()
        }

        findViewById<Chip?>(R.id.chipAll)?.setOnClickListener {
            openTopic("android gaming")
        }
        findViewById<Chip?>(R.id.chipGeneral)?.setOnClickListener {
            openTopic("android tutorial")
        }
        findViewById<Chip?>(R.id.chipBusiness)?.setOnClickListener {
            openTopic("business news")
        }
        findViewById<Chip?>(R.id.chipTechnology)?.setOnClickListener {
            openTopic("technology review")
        }
        findViewById<Chip?>(R.id.chipSports)?.setOnClickListener {
            openTopic("sports highlight")
        }
        findViewById<Chip?>(R.id.chipEntertainment)?.setOnClickListener {
            openTopic("entertainment")
        }
        findViewById<Chip?>(R.id.chipHealth)?.setOnClickListener {
            openTopic("health tips")
        }
        findViewById<Chip?>(R.id.chipScience)?.setOnClickListener {
            openTopic("science documentary")
        }
    }

    // ====== HÀM PHỤ TRỢ SEARCH ======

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

    private fun openSearchResult(query: String) {
        val intent = Intent(this, YoutubeStreamActivity::class.java).apply {
            putExtra("topicQuery", query)
        }
        startActivity(intent)
        finish()
    }
}

