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
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip

class DetailNewsActivity : AppCompatActivity() {

    // category của bài báo – dùng để highlight chip tương ứng
    private var category: String = "general"

    private lateinit var tvAbout: TextView
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_news)

        tvAbout = findViewById(R.id.tvAbout)
        etSearch = findViewById(R.id.tvSearch)

        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        // === Lấy dữ liệu bài báo từ Intent ===
        val title = intent.getStringExtra("title") ?: "No title"
        val description = intent.getStringExtra("description") ?: ""
        val content = intent.getStringExtra("content") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl")
        val sourceName = intent.getStringExtra("sourceName") ?: ""
        category = intent.getStringExtra("category") ?: "general"
        val publishedAt = intent.getStringExtra("publishedAt") ?: ""

        // === View inset cho status/navigation bar ===
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // === Button trên thanh search ===
        val btnMenu: ImageButton = findViewById(R.id.btnMenu)
        val btnLink: ImageButton = findViewById(R.id.btnLink)
        val btnSearch: ImageButton = findViewById(R.id.btnSearch)

        // Dùng như nút back
        btnMenu.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        btnLink.setOnClickListener {
            Toast.makeText(this, "Link button clicked", Toast.LENGTH_SHORT).show()
        }

        // Search active
        btnSearch.setOnClickListener {
            activateSearch()
        }
        etSearch.setOnClickListener {
            activateSearch()
        }

        // Nhấn Enter → mở TopicNewsActivity với query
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

        // Bottom Navigation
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

        // Setup topic
        setupCategoryChips()

        // Ràng buôộc dữ liệu bài báo vào layout detail
        bindDetailViews(
            title = title,
            description = description,
            content = content,
            imageUrl = imageUrl,
            sourceName = sourceName,
            category = category,
            publishedAt = publishedAt
        )
    }

    // Active search function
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

    // Mở TopicNewsActivity khi search
    private fun openSearchResult(query: String) {
        val intent = Intent(this, TopicNewsActivity::class.java)
        intent.putExtra("mode", "search")
        intent.putExtra("query", query)
        // có thể kèm category hiện tại nếu bạn muốn:
//        intent.putExtra("category", category)
        startActivity(intent)
    }

    /** Bind article data vào view detail */
    private fun bindDetailViews(
        title: String,
        description: String,
        content: String,
        imageUrl: String?,
        sourceName: String,
        category: String,
        publishedAt: String
    ) {
        val imgThumb = findViewById<ImageView>(R.id.imgDetailThumb)
        val tvCategory = findViewById<TextView>(R.id.tvDetailCategory)
        val tvSource = findViewById<TextView>(R.id.tvDetailSource)
        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDate = findViewById<TextView>(R.id.tvDetailDate)
        val tvContent = findViewById<TextView>(R.id.tvDetailContent)

        tvCategory.text = category.replaceFirstChar { it.uppercase() }
        tvSource.text = sourceName
        tvTitle.text = title
        tvDate.text = publishedAt

        // Ưu tiên content; nếu rỗng thì dùng description
        tvContent.text = if (content.isNotEmpty()) content else description

        Glide.with(this)
            .load(imageUrl)
            .centerCrop()
            .into(imgThumb)
    }

    /** Setup behavior cho các chip topic ở màn detail */
    private fun setupCategoryChips() {
        val chipAll = findViewById<Chip>(R.id.chipAll)
        val chipGeneral = findViewById<Chip>(R.id.chipGeneral)
        val chipBusiness = findViewById<Chip>(R.id.chipBusiness)
        val chipTechnology = findViewById<Chip>(R.id.chipTechnology)
        val chipSports = findViewById<Chip>(R.id.chipSports)
        val chipEntertainment = findViewById<Chip>(R.id.chipEntertainment)
        val chipHealth = findViewById<Chip>(R.id.chipHealth)
        val chipScience = findViewById<Chip>(R.id.chipScience)

        // Đánh dấu topic đang được chọn theo category hiện tại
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

        // All → quay về màn NewsReaderActivity
        chipAll.setOnClickListener {
            val intent = Intent(this, NewsReaderActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
            finish()
        }

        fun openTopic(newCategory: String) {
            // Nếu đã đúng category rồi thì không cần mở lại
            if (newCategory.equals(category, ignoreCase = true)) return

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
}
