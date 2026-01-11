package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.widget.EditText
import android.text.InputType
import android.widget.LinearLayout
import androidx.core.view.setPadding
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var tvModelName: TextView
    private lateinit var tvAbout: TextView

    // false = đang pause; true = đang quay
    private var isPlaying = false

    // true = đang hiện "Astronaut.glb"
    private var isTitleVisible = true

    // URL hiện tại của model
    private var currentModelUrl: String =
        "https://modelviewer.dev/shared-assets/models/Astronaut.glb"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAbout = findViewById(R.id.tvAbout)
        webView = findViewById(R.id.webView)
        tvModelName = findViewById(R.id.tvModelName)

        // 👉 Khi ấn chữ About us -> mở AboutUsActivity
        tvAbout.setOnClickListener {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        // ================== BOTTOM NAV ==================
        val btnBottomNews: ImageButton = findViewById(R.id.btnBottomNews)
        val btnBottom3D: ImageButton = findViewById(R.id.btnBottom3D)
        val btnBottomYoutube: ImageButton = findViewById(R.id.btnBottomYoutube)

        // News Reader
        btnBottomNews.setOnClickListener {
            startActivity(Intent(this, NewsReaderActivity::class.java))
        }

        // 3D Viewer (trang hiện tại)
        btnBottom3D.setOnClickListener {
        }

        // Youtube Stream
        btnBottomYoutube.setOnClickListener {
            startActivity(Intent(this, YoutubeStreamActivity::class.java))
        }
        // =================================================

        // ===  WebView for model-viewer ===
        webView.settings.apply {
            javaScriptEnabled = true          // bắt buộc cho <model-viewer>
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
        }

        // Chặn WebView yêu cầu / sử dụng camera → tránh lỗi getCameraCharacteristics
        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                val filtered = request?.resources
                    ?.filter { it != PermissionRequest.RESOURCE_VIDEO_CAPTURE }
                    ?.toTypedArray()

                if (filtered != null && filtered.isNotEmpty()) {
                    request.grant(filtered)
                } else {
                    request?.deny()
                }
            }
        }

        // Đảm bảo link, JS trong file HTML chạy trong WebView
        webView.webViewClient = WebViewClient()

        // Load file HTML trong thư mục assets
        webView.loadUrl("file:///android_asset/viewer.html")

        // === FABs điều khiển ===
        val fabView: FloatingActionButton = findViewById(R.id.fabView)
        val fabCenter: FloatingActionButton = findViewById(R.id.fabCenter)
        val fabPlay: FloatingActionButton = findViewById(R.id.fabPlay)

        // Icon mặc định
        fabPlay.setImageResource(R.drawable.ic_play)
        fabView.setImageResource(R.drawable.ic_visibility)

        // Nút eye: ẩn/hiện chữ Astronaut.glb với animation
        fabView.setOnClickListener {
            if (isTitleVisible) {
                // Đang hiện -> fade out rồi ẩn
                tvModelName.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction {
                        tvModelName.visibility = View.INVISIBLE
                    }
                    .start()

                fabView.setImageResource(R.drawable.ic_visibility_off)
                isTitleVisible = false
            } else {
                // Đang ẩn -> hiện lại với fade in
                tvModelName.visibility = View.VISIBLE
                tvModelName.alpha = 0f
                tvModelName.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start()

                fabView.setImageResource(R.drawable.ic_visibility)
                isTitleVisible = true
            }
        }

        // Nút Center (tùy bạn thêm logic sau)
        fabCenter.setOnClickListener {
            // TODO: thêm logic center camera nếu cần
        }

        // Nút Play/Pause quay model
        fabPlay.setOnClickListener {
            if (!isPlaying) {
                webView.evaluateJavascript("javascript:playModel();", null)
                fabPlay.setImageResource(R.drawable.ic_pause)
                isPlaying = true
            } else {
                webView.evaluateJavascript("javascript:pauseModel();", null)
                fabPlay.setImageResource(R.drawable.ic_play)
                isPlaying = false
            }
        }

        // ====== NÚT LINK BÊN PHẢI THANH SEARCH ======
        val btnLink: ImageButton = findViewById(R.id.btnLink)
        btnLink.setOnClickListener {
            showInsertModelDialog()
        }
    }

    // Hiển thị dialog giống hình "Insert model link"
    private fun showInsertModelDialog() {
        // Tạo EditText nhập link
        val editText = EditText(this).apply {
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            setText(currentModelUrl)
            setSingleLine(true)
        }

        // Bọc EditText trong layout để có margin
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32)
            addView(editText)
        }

        AlertDialog.Builder(this)
            .setTitle("Insert model link")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Insert") { _, _ ->
                val newUrl = editText.text.toString().trim()
                if (newUrl.isNotEmpty()) {
                    updateModel(newUrl)
                }
            }
            .show()
    }

    // Cập nhật model trong WebView + text "Astronaut.glb"
    private fun updateModel(url: String) {
        currentModelUrl = url

        // Đổi tên hiển thị theo phần cuối của URL
        val name = url.substringAfterLast('/')
        tvModelName.text = name

        // Escape dấu ' trong URL nếu có
        val safeUrl = url.replace("'", "\\'")

        // Gọi hàm JavaScript trong viewer.html để đổi model
        webView.evaluateJavascript("javascript:setModel('$safeUrl');", null)
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}

