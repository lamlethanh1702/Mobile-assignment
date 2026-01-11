//package com.example.myapplication
//
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.ImageButton
//import android.widget.ImageView
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.cardview.widget.CardView
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.bumptech.glide.Glide
//import com.google.android.material.chip.Chip
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class TopicNewsActivity : AppCompatActivity() {
//
//    private lateinit var tvAbout: TextView
//
//    private var category: String = "general"   // mặc định
//    // 3 bài đang show để click mở detail
//    private var topArticles: List<Article> = emptyList()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_topic_news)
//
//        val mode = intent.getStringExtra("mode")
//        if (mode == "search") {
//            val query = intent.getStringExtra("query") ?: ""
//            // gọi API search theo query
//        } else {
//            val category = intent.getStringExtra("category") ?: "general"
//            // gọi API theo category như cũ
//        }
//
//        tvAbout = findViewById(R.id.tvAbout)
//
//        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
//        tvAbout.setOnClickListener {
//            val intent = Intent(this, AboutUsActivity::class.java)
//            startActivity(intent)
//        }
//
//        // Lấy category được truyền từ NewsReaderActivity
//        category = intent.getStringExtra("category") ?: "general"
//
//        // ====== Xử lý edge-to-edge cho root ======
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//
//        // ====== BOTTOM NAV (nav_bottom.xml) ======
//        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
//        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
//        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)
//
//        // News Reader
//        btnBottomNews.setOnClickListener {
//            startActivity(Intent(this, NewsReaderActivity::class.java))
//        }
//
//        // 3D Viewer (trang hiện tại) -> có thể để trống hoặc reload nếu bạn muốn
//        btnBottom3D.setOnClickListener {
//            startActivity(Intent(this, MainActivity::class.java))
//        }
//
//        // Youtube Stream
//        btnBottomYoutube.setOnClickListener {
//            startActivity(Intent(this, YoutubeStreamActivity::class.java))
//        }
//        // =================================================
//
//        // ====== Nút menu trên thanh search (ở màn topic dùng như nút scroll to top cho đơn giản) ======
//        val btnMenu: ImageButton = findViewById(R.id.btnMenu)
//        btnMenu.setOnClickListener {
//            // nếu bạn có ScrollView với id scrollContent thì có thể cuộn lên đầu
//            // findViewById<ScrollView>(R.id.scrollContent).smoothScrollTo(0, 0)
//        }
//
//        // Title theo category (tuỳ thích)
//        val tvTitle: TextView = findViewById(R.id.tvTitle)
//        tvTitle.text = when (category.lowercase()) {
//            "business" -> "Business News"
//            "technology" -> "Technology News"
//            "sports" -> "Sports News"
//            "entertainment" -> "Entertainment News"
//            "health" -> "Health News"
//            "science" -> "Science News"
//            "general" -> "General News"
//            else -> "News Reader"
//        }
//
//        setupCategoryChipsForTopic()
//        fetchNewsByCategory(category)
//    }
//
//    /** Setup behavior cho các chip trên màn Topic */
//    private fun setupCategoryChipsForTopic() {
//        val chipAll = findViewById<Chip>(R.id.chipAll)
//        val chipGeneral = findViewById<Chip>(R.id.chipGeneral)
//        val chipBusiness = findViewById<Chip>(R.id.chipBusiness)
//        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
//        val chipSports = findViewById<Chip>(R.id.chipSports)
//        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
//        val chipHealth = findViewById<Chip>(R.id.chipHealth)
//        val chipScience = findViewById<Chip>(R.id.chipScience)
//
//        // đánh dấu chip đang được chọn
//        when (category.lowercase()) {
//            "general" -> chipGeneral.isChecked = true
//            "business" -> chipBusiness.isChecked = true
//            "technology" -> chipTechnology.isChecked = true
//            "sports" -> chipSports.isChecked = true
//            "entertainment" -> chipEntertainment.isChecked = true
//            "health" -> chipHealth.isChecked = true
//            "science" -> chipScience.isChecked = true
//            else -> chipAll.isChecked = true
//        }
//
//        // All → quay về NewsReaderActivity
//        chipAll.setOnClickListener {
//            val intent = Intent(this, NewsReaderActivity::class.java)
//            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//            startActivity(intent)
//        }
//
//        fun openTopic(newCategory: String) {
//            if (newCategory.equals(category, ignoreCase = true)) return
//            val intent = Intent(this, TopicNewsActivity::class.java)
//            intent.putExtra("category", newCategory)
//            startActivity(intent)
//            finish()
//        }
//
//        chipGeneral.setOnClickListener { openTopic("general") }
//        chipBusiness.setOnClickListener { openTopic("business") }
//        chipTechnology.setOnClickListener { openTopic("technology") }
//        chipSports.setOnClickListener { openTopic("sports") }
//        chipEntertainment.setOnClickListener { openTopic("entertainment") }
//        chipHealth.setOnClickListener { openTopic("health") }
//        chipScience.setOnClickListener { openTopic("science") }
//    }
//
//    /** Gọi API lấy news theo category */
//    private fun fetchNewsByCategory(category: String) {
//
//        val call = RetrofitClient.newsApi.getTopHeadlines(
//            country = "us",
//            category = category,
//            apiKey = BuildConfig.NEWS_API_KEY
//        )
//
//        call.enqueue(object : Callback<NewsResponse> {
//            override fun onResponse(
//                call: Call<NewsResponse>,
//                response: Response<NewsResponse>
//            ) {
//                if (!response.isSuccessful) {
//                    Toast.makeText(
//                        this@TopicNewsActivity,
//                        "Lỗi API: ${response.code()}",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    return
//                }
//
//                val articles = response.body()?.articles ?: emptyList()
//
//                if (articles.isEmpty()) {
//                    Toast.makeText(
//                        this@TopicNewsActivity,
//                        "Không có bài báo nào.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    return
//                }
//
//                // Lấy tối đa 3 bài báo
//                topArticles = articles.take(3)
//
//                // Danh sách ID 3 card
//                val cardIds = listOf(
//                    Triple(
//                        R.id.imgTopicThumb1,
//                        R.id.tvTopicTitle1,
//                        R.id.tvTopicDesc1
//                    ) to Triple(
//                        R.id.tvTopicCategory1,
//                        R.id.tvTopicSource1,
//                        R.id.tvTopicDate1
//                    ),
//                    Triple(
//                        R.id.imgTopicThumb2,
//                        R.id.tvTopicTitle2,
//                        R.id.tvTopicDesc2
//                    ) to Triple(
//                        R.id.tvTopicCategory2,
//                        R.id.tvTopicSource2,
//                        R.id.tvTopicDate2
//                    ),
//                    Triple(
//                        R.id.imgTopicThumb3,
//                        R.id.tvTopicTitle3,
//                        R.id.tvTopicDesc3
//                    ) to Triple(
//                        R.id.tvTopicCategory3,
//                        R.id.tvTopicSource3,
//                        R.id.tvTopicDate3
//                    )
//                )
//
//                // Bind từng bài vào từng card
//                for (i in topArticles.indices) {
//                    val article = topArticles[i]
//                    val (imgId, titleId, descId) = cardIds[i].first
//                    val (catId, sourceId, dateId) = cardIds[i].second
//
//                    bindTopicCard(
//                        imgId, titleId, descId,
//                        catId, sourceId, dateId,
//                        category, article
//                    )
//                }
//
//                // Set click cho card để mở Detail
//                setupCardClicks()
//
//                Log.d("TopicNews", "Loaded ${articles.size} articles for $category")
//            }
//
//            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
//                Toast.makeText(
//                    this@TopicNewsActivity,
//                    "Gọi API thất bại: ${t.message}",
//                    Toast.LENGTH_SHORT
//                ).show()
//                Log.e("TopicNews", "API error", t)
//            }
//        })
//    }
//
//    private fun bindTopicCard(
//        imgId: Int,
//        titleId: Int,
//        descId: Int,
//        catId: Int,
//        sourceId: Int,
//        dateId: Int,
//        category: String,
//        article: Article
//    ) {
//        val img = findViewById<ImageView>(imgId)
//        val tvTitle = findViewById<TextView>(titleId)
//        val tvDesc = findViewById<TextView>(descId)
//        val tvCategory = findViewById<TextView>(catId)
//        val tvSource = findViewById<TextView>(sourceId)
//        val tvDate = findViewById<TextView>(dateId)
//
//        tvCategory.text = category.replaceFirstChar { it.uppercase() }
//        tvTitle.text = article.title ?: "No title"
//        tvDesc.text = article.description ?: ""
//        tvSource.text = article.source?.name ?: ""
//        tvDate.text = article.publishedAt ?: ""
//
//        Glide.with(this)
//            .load(article.urlToImage)
//            .centerCrop()
//            .into(img)
//    }
//
//    /** Set click cho 3 card để mở DetailNewsActivity */
//    private fun setupCardClicks() {
//        val card1 = findViewById<CardView>(R.id.cardTopic1)
//        val card2 = findViewById<CardView>(R.id.cardTopic2)
//        val card3 = findViewById<CardView>(R.id.cardTopic3)
//
//        fun openDetail(article: Article) {
//            val intent = Intent(this, DetailNewsActivity::class.java)
//            intent.putExtra("title", article.title)
//            intent.putExtra("description", article.description)
//            intent.putExtra("content", article.content)
//            intent.putExtra("imageUrl", article.urlToImage)
//            intent.putExtra("sourceName", article.source?.name)
//            intent.putExtra("category", category)
//            intent.putExtra("publishedAt", article.publishedAt)
//            startActivity(intent)
//        }
//
//        if (topArticles.size > 0) {
//            card1.setOnClickListener { openDetail(topArticles[0]) }
//        }
//        if (topArticles.size > 1) {
//            card2.setOnClickListener { openDetail(topArticles[1]) }
//        }
//        if (topArticles.size > 2) {
//            card3.setOnClickListener { openDetail(topArticles[2]) }
//        }
//    }
//}

package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TopicNewsActivity : AppCompatActivity() {

    private lateinit var tvAbout: TextView
    private lateinit var etSearch: EditText

    private var category: String = "general"   // mặc định
    private var mode: String = "category"      // "category" hoặc "search"
    private var currentQuery: String? = null   // query khi search

    private var topArticles: List<Article> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_topic_news)

        tvAbout = findViewById(R.id.tvAbout)
        etSearch = findViewById(R.id.tvSearch)

        // ====== Lấy mode và dữ liệu từ Intent ======
        mode = intent.getStringExtra("mode") ?: "category"
        if (mode == "search") {
            currentQuery = intent.getStringExtra("query") ?: ""
            // nếu mở từ search thì category không quan trọng, dùng "general" mặc định
            category = intent.getStringExtra("category") ?: "general"
        } else {
            category = intent.getStringExtra("category") ?: "general"
        }

        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        // ====== Xử lý edge-to-edge cho root ======
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ====== BOTTOM NAV (nav_bottom.xml) ======
        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)

        // News Reader
        btnBottomNews.setOnClickListener {
            startActivity(Intent(this, NewsReaderActivity::class.java))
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

        // ====== SEARCH BAR ======
        val btnMenu: ImageButton = findViewById(R.id.btnMenu)

        // nếu mở từ search thì fill sẵn query vào ô search
        if (mode == "search" && !currentQuery.isNullOrEmpty()) {
            etSearch.setText(currentQuery)
            etSearch.setSelection(etSearch.text.length)
        }

        // Search active
        btnMenu.setOnClickListener {
            activateSearch()
        }
        etSearch.setOnClickListener {
            activateSearch()
        }

        etSearch.setOnEditorActionListener { v, actionId, event ->
            val isEnterKey =
                event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN

            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                isEnterKey
            ) {
                val query = etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    mode = "search"
                    currentQuery = query
                    fetchNewsByQuery(query)
                    updateTitle()
                } else {
                    Toast.makeText(this, "Please enter a keyword", Toast.LENGTH_SHORT).show()
                }
                hideKeyboard(v)
                true
            } else {
                false
            }
        }

        // ====== Title theo category hoặc search ======
        val tvTitle: TextView = findViewById(R.id.tvTitle)
        updateTitle(tvTitle)

        // ====== Chips + load dữ liệu ban đầu ======
        setupCategoryChipsForTopic()

        if (mode == "search" && !currentQuery.isNullOrEmpty()) {
            fetchNewsByQuery(currentQuery!!)
        } else {
            fetchNewsByCategory(category)
        }
    }

    // cập nhật title (overload cho tiện)
    private fun updateTitle(tvTitle: TextView? = findViewById(R.id.tvTitle)) {
        tvTitle ?: return
        tvTitle.text = when (category.lowercase()) {
            "business" -> "Business News"
            "technology" -> "Technology News"
            "sports" -> "Sports News"
            "entertainment" -> "Entertainment News"
            "health" -> "Health News"
            "science" -> "Science News"
            "general" -> "General News"
            else -> "News Reader"
        }
    }

    // kích hoạt nhập search: focus + hiện bàn phím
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

    /** Setup behavior cho các chip trên màn Topic */
    private fun setupCategoryChipsForTopic() {
        val chipAll = findViewById<Chip>(R.id.chipAll)
        val chipGeneral = findViewById<Chip>(R.id.chipGeneral)
        val chipBusiness = findViewById<Chip>(R.id.chipBusiness)
        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
        val chipSports = findViewById<Chip>(R.id.chipSports)
        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
        val chipHealth = findViewById<Chip>(R.id.chipHealth)
        val chipScience = findViewById<Chip>(R.id.chipScience)

        // Nếu đang ở mode search → không chọn chip nào, hoặc chọn All
        if (mode == "search") {
            chipAll.isChecked = true
        } else {
            when (category.lowercase()) {
                "general" -> chipGeneral.isChecked = true
                "business" -> chipBusiness.isChecked = true
                "technology" -> chipTechnology.isChecked = true
                "sports" -> chipSports.isChecked = true
                "entertainment" -> chipEntertainment.isChecked = true
                "health" -> chipHealth.isChecked = true
                "science" -> chipScience.isChecked = true
                else -> chipAll.isChecked = true
            }
        }

        // All → quay về NewsReaderActivity
        chipAll.setOnClickListener {
            val intent = Intent(this, NewsReaderActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }

        fun openTopic(newCategory: String) {
            if (newCategory.equals(category, ignoreCase = true) && mode == "category") return
            val intent = Intent(this, TopicNewsActivity::class.java)
            intent.putExtra("mode", "category")
            intent.putExtra("category", newCategory)
            startActivity(intent)
            finish()
        }

        chipGeneral.setOnClickListener { openTopic("general") }
        chipBusiness.setOnClickListener { openTopic("business") }
        chipTechnology.setOnClickListener { openTopic("technology") }
        chipSports.setOnClickListener { openTopic("sports") }
        chipEntertainment.setOnClickListener { openTopic("entertainment") }
        chipHealth.setOnClickListener { openTopic("health") }
        chipScience.setOnClickListener { openTopic("science") }
    }

    /** Gọi API lấy news theo category (mode = category) */
    private fun fetchNewsByCategory(category: String) {

        val call = RetrofitClient.newsApi.getTopHeadlines(
            country = "us",
            category = category,
            apiKey = BuildConfig.NEWS_API_KEY
        )

        call.enqueue(object : Callback<NewsResponse> {
            override fun onResponse(
                call: Call<NewsResponse>,
                response: Response<NewsResponse>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@TopicNewsActivity,
                        "Lỗi API: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val articles = response.body()?.articles ?: emptyList()

                if (articles.isEmpty()) {
                    Toast.makeText(
                        this@TopicNewsActivity,
                        "Không có bài báo nào.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                bindArticlesToCards(articles, category)
                Log.d("TopicNews", "Loaded ${articles.size} articles for $category")
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Toast.makeText(
                    this@TopicNewsActivity,
                    "Gọi API thất bại: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("TopicNews", "API error", t)
            }
        })
    }

    /** Gọi API search theo query (mode = search) */
    private fun fetchNewsByQuery(query: String) {
        // TODO: thay searchNews(...) bằng function search thật trong interface của bạn
        val call = RetrofitClient.newsApi.searchNews(
            query = query,
            apiKey = BuildConfig.NEWS_API_KEY
        )

        call.enqueue(object : Callback<NewsResponse> {
            override fun onResponse(
                call: Call<NewsResponse>,
                response: Response<NewsResponse>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@TopicNewsActivity,
                        "Lỗi API: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val articles = response.body()?.articles ?: emptyList()

                if (articles.isEmpty()) {
                    Toast.makeText(
                        this@TopicNewsActivity,
                        "Không tìm thấy kết quả cho \"$query\"",
                        Toast.LENGTH_SHORT
                    ).show()
                    // clear cards nếu muốn
                    return
                }

                // dùng category = "Search" cho label
                bindArticlesToCards(articles, "Search")
                Log.d("TopicNews", "Loaded ${articles.size} articles for query=$query")
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Toast.makeText(
                    this@TopicNewsActivity,
                    "Gọi API search thất bại: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("TopicNews", "API search error", t)
            }
        })
    }

    /** Bind danh sách bài báo vào 3 card chung cho cả category & search */
    private fun bindArticlesToCards(articles: List<Article>, labelCategory: String) {
        // Lấy tối đa 3 bài báo
        topArticles = articles.take(3)

        // Danh sách ID 3 card
        val cardIds = listOf(
            Triple(
                R.id.imgTopicThumb1,
                R.id.tvTopicTitle1,
                R.id.tvTopicDesc1
            ) to Triple(
                R.id.tvTopicCategory1,
                R.id.tvTopicSource1,
                R.id.tvTopicDate1
            ),
            Triple(
                R.id.imgTopicThumb2,
                R.id.tvTopicTitle2,
                R.id.tvTopicDesc2
            ) to Triple(
                R.id.tvTopicCategory2,
                R.id.tvTopicSource2,
                R.id.tvTopicDate2
            ),
            Triple(
                R.id.imgTopicThumb3,
                R.id.tvTopicTitle3,
                R.id.tvTopicDesc3
            ) to Triple(
                R.id.tvTopicCategory3,
                R.id.tvTopicSource3,
                R.id.tvTopicDate3
            )
        )

        // Bind từng bài vào từng card
        for (i in topArticles.indices) {
            val article = topArticles[i]
            val (imgId, titleId, descId) = cardIds[i].first
            val (catId, sourceId, dateId) = cardIds[i].second

            bindTopicCard(
                imgId, titleId, descId,
                catId, sourceId, dateId,
                labelCategory, article
            )
        }

        // Set click cho card để mở Detail
        setupCardClicks()
    }

    private fun bindTopicCard(
        imgId: Int,
        titleId: Int,
        descId: Int,
        catId: Int,
        sourceId: Int,
        dateId: Int,
        labelCategory: String,
        article: Article
    ) {
        val img = findViewById<ImageView>(imgId)
        val tvTitle = findViewById<TextView>(titleId)
        val tvDesc = findViewById<TextView>(descId)
        val tvCategory = findViewById<TextView>(catId)
        val tvSource = findViewById<TextView>(sourceId)
        val tvDate = findViewById<TextView>(dateId)

        tvCategory.text = labelCategory.replaceFirstChar { it.uppercase() }
        tvTitle.text = article.title ?: "No title"
        tvDesc.text = article.description ?: ""
        tvSource.text = article.source?.name ?: ""
        tvDate.text = article.publishedAt ?: ""

        Glide.with(this)
            .load(article.urlToImage)
            .centerCrop()
            .into(img)
    }

    /** Set click cho 3 card để mở DetailNewsActivity */
    private fun setupCardClicks() {
        val card1 = findViewById<CardView>(R.id.cardTopic1)
        val card2 = findViewById<CardView>(R.id.cardTopic2)
        val card3 = findViewById<CardView>(R.id.cardTopic3)

        fun openDetail(article: Article) {
            val intent = Intent(this, DetailNewsActivity::class.java)
            intent.putExtra("title", article.title)
            intent.putExtra("description", article.description)
            intent.putExtra("content", article.content)
            intent.putExtra("imageUrl", article.urlToImage)
            intent.putExtra("sourceName", article.source?.name)
            intent.putExtra("category", category)
            intent.putExtra("publishedAt", article.publishedAt)
            startActivity(intent)
        }

        if (topArticles.size > 0) {
            card1.setOnClickListener { openDetail(topArticles[0]) }
        }
        if (topArticles.size > 1) {
            card2.setOnClickListener { openDetail(topArticles[1]) }
        }
        if (topArticles.size > 2) {
            card3.setOnClickListener { openDetail(topArticles[2]) }
        }
    }
}

