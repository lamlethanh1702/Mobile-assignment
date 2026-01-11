package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NewsReaderActivity : AppCompatActivity() {

    private lateinit var tvAbout: TextView
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_news_reader)

        tvAbout = findViewById(R.id.tvAbout)
        etSearch = findViewById(R.id.tvSearch)

        // mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        // ====== Xử lý status bar / navigation bar ======
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ====== SEARCH BAR ======
        val btnMenu: ImageButton = findViewById(R.id.btnMenu)   // icon search bên trái

        // Search active
        btnMenu.setOnClickListener {
            activateSearch()
        }
        etSearch.setOnClickListener {
            activateSearch()
        }

        // Query theo topic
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
                } else {
                    Toast.makeText(this, "Please enter a keyword", Toast.LENGTH_SHORT).show()
                }
                hideKeyboard(v)
                true
            } else {
                false
            }
        }

        // ====== BOTTOM NAV ======
        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)

        // News Reader (trang hiện tại) → scroll lên đầu
        btnBottomNews.setOnClickListener {
            findViewById<ScrollView>(R.id.scrollContent).smoothScrollTo(0, 0)
        }

        // 3D Viewer
        btnBottom3D.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Youtube Stream
        btnBottomYoutube.setOnClickListener {
            startActivity(Intent(this, YoutubeStreamActivity::class.java))
        }
        // =================================================

        // ====== Gọi API + setup chips ======
        fetchTopHeadlines()
        setupCategoryChips()
    }

    // Active search function
    private fun activateSearch() {
        // placeholder bien mat
        etSearch.requestFocus()
        etSearch.setSelection(etSearch.text.length)

        val imm = getSystemService<InputMethodManager>()
        imm?.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard(view: TextView) {
        val imm = getSystemService<InputMethodManager>()
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    // Mở TopicNewsActivity ở chế độ search
    private fun openSearchResult(query: String) {
        val intent = Intent(this, TopicNewsActivity::class.java)
        intent.putExtra("mode", "search")
        intent.putExtra("query", query)
        startActivity(intent)
    }

    // -------------------------------------------------------------
    //  CHIPS → chuyển sang TopicNewsActivity (theo category)
    // -------------------------------------------------------------
    private fun setupCategoryChips() {
        val chipAll = findViewById<Chip>(R.id.chipAll)
        val chipGeneral = findViewById<Chip>(R.id.chipGeneral)
        val chipBusiness = findViewById<Chip>(R.id.chipBusiness)
        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
        val chipSports = findViewById<Chip>(R.id.chipSports)
        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
        val chipHealth = findViewById<Chip>(R.id.chipHealth)
        val chipScience = findViewById<Chip>(R.id.chipScience)

        // All → giữ nguyên trang hiện tại, scroll lên đầu
        chipAll.setOnClickListener {
            findViewById<ScrollView>(R.id.scrollContent).smoothScrollTo(0, 0)
        }

        fun openTopic(category: String) {
            val intent = Intent(this, TopicNewsActivity::class.java)
            intent.putExtra("mode", "category")
            intent.putExtra("category", category)
            startActivity(intent)
        }

        chipGeneral.setOnClickListener { openTopic("general") }
        chipBusiness.setOnClickListener { openTopic("business") }
        chipTechnology.setOnClickListener { openTopic("technology") }
        chipSports.setOnClickListener { openTopic("sports") }
        chipEntertainment.setOnClickListener { openTopic("entertainment") }
        chipHealth.setOnClickListener { openTopic("health") }
        chipScience.setOnClickListener { openTopic("science") }
    }

    // -------------------------------------------------------------
    // Hàm mở trang chi tiết
    // -------------------------------------------------------------
    private fun openDetail(article: Article) {
        val intent = Intent(this, DetailNewsActivity::class.java)
        intent.putExtra("title", article.title ?: "")
        intent.putExtra("description", article.description ?: "")
        intent.putExtra("content", article.content ?: "")
        intent.putExtra("imageUrl", article.urlToImage ?: "")
        intent.putExtra("sourceName", article.source?.name ?: "")
        intent.putExtra("publishedAt", article.publishedAt ?: "")
        startActivity(intent)
    }

    // -------------------------------------------------------------
    // API Fetch Latest + Other News
    // -------------------------------------------------------------
    private fun fetchTopHeadlines() {
        val call = RetrofitClient.newsApi.getTopHeadlines(
            country = "us",
            category = null,
            apiKey = BuildConfig.NEWS_API_KEY
        )

        call.enqueue(object : Callback<NewsResponse> {
            override fun onResponse(
                call: Call<NewsResponse>,
                response: Response<NewsResponse>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@NewsReaderActivity,
                        "Lỗi API: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val articles = response.body()?.articles ?: emptyList()
                if (articles.isEmpty()) {
                    Toast.makeText(
                        this@NewsReaderActivity,
                        "Không có bài báo nào.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                // -------- Latest News --------
                val latest = articles[0]
                val tvLatestHeadline = findViewById<TextView>(R.id.tvLatestHeadline)
                val tvLatestTime = findViewById<TextView>(R.id.tvLatestTime)
                val imgLatest = findViewById<ImageView>(R.id.imgLatest)

                tvLatestHeadline.text = latest.title ?: "No title"
                tvLatestTime.text = latest.publishedAt ?: ""

                Glide.with(this@NewsReaderActivity)
                    .load(latest.urlToImage)
                    .centerCrop()
                    .into(imgLatest)

                imgLatest.setOnClickListener { openDetail(latest) }
                tvLatestHeadline.setOnClickListener { openDetail(latest) }

                // -------- Other News (tối đa 5 bài) --------
                val others = articles.drop(1)

                val otherCardIds = listOf(
                    Triple(R.id.imgOther1, R.id.tvOther1Title, R.id.tvOther1Tag),
                    Triple(R.id.imgOther2, R.id.tvOther2Title, R.id.tvOther2Tag),
                    Triple(R.id.imgOther3, R.id.tvOther3Title, R.id.tvOther3Tag),
                    Triple(R.id.imgOther4, R.id.tvOther4Title, R.id.tvOther4Tag),
                    Triple(R.id.imgOther5, R.id.tvOther5Title, R.id.tvOther5Tag)
                )

                val count = minOf(others.size, otherCardIds.size)
                for (i in 0 until count) {
                    val article = others[i]
                    val (imgId, titleId, tagId) = otherCardIds[i]
                    bindOtherArticle(i, article, imgId, titleId, tagId)
                }

                Log.d("NewsReader", "Loaded ${articles.size} articles")
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Toast.makeText(
                    this@NewsReaderActivity,
                    "Gọi API thất bại: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("NewsReader", "API error", t)
            }
        })
    }

    // -------------------------------------------------------------
    //  Bind từng bài trong danh sách Other News
    // -------------------------------------------------------------
    private fun bindOtherArticle(
        index: Int,
        article: Article,
        imgId: Int,
        titleId: Int,
        tagId: Int
    ) {
        try {
            val img = findViewById<ImageView>(imgId)
            val tvTitle = findViewById<TextView>(titleId)
            val tvTag = findViewById<TextView>(tagId)

            tvTitle.text = article.title ?: "No title"
            tvTag.text = article.source?.name ?: "news"

            Glide.with(this)
                .load(article.urlToImage)
                .centerCrop()
                .into(img)

            img.setOnClickListener { openDetail(article) }
            tvTitle.setOnClickListener { openDetail(article) }
        } catch (e: Exception) {
            Log.w("NewsReader", "Không bind được other card $index: ${e.message}")
        }
    }
}

