package dev.nct87.dshmobile

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val uiBackgroundColor = Color.rgb(16, 16, 18)
    private val uiSurfaceColor = Color.rgb(34, 34, 37)
    private val uiForegroundColor = Color.rgb(244, 244, 247)
    private val uiMutedColor = Color.rgb(164, 164, 174)
    private val uiAccentColor = Color.rgb(112, 151, 255)
    private var webView: WebView? = null
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedUrl = getPreferences(MODE_PRIVATE).getString(KEY_SERVER_URL, null)
        if (savedUrl == null) {
            showConnectionForm("")
        } else {
            showWebView(savedUrl)
        }
    }

    private fun showConnectionForm(prefill: String) {
        webView?.destroy()
        webView = null

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(uiBackgroundColor)
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            contentDescription = "DeepSeek Harness"
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(88), dp(88)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(18)
        })
        root.addView(TextView(this).apply {
            text = "DSH Mobile"
            textSize = 26f
            setTextColor(uiForegroundColor)
            gravity = Gravity.CENTER
        }, matchWidth().apply { bottomMargin = dp(8) })
        root.addView(TextView(this).apply {
            text = "Kết nối tới Web UI của DeepSeek Harness"
            textSize = 15f
            setTextColor(uiMutedColor)
            gravity = Gravity.CENTER
        }, matchWidth().apply { bottomMargin = dp(28) })

        val address = EditText(this).apply {
            setSingleLine(true)
            textSize = 16f
            setTextColor(uiForegroundColor)
            setHintTextColor(uiMutedColor)
            hint = "http://192.168.1.10:3080"
            setText(prefill)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(16), 0, dp(16), 0)
            setBackgroundColor(uiSurfaceColor)
        }
        root.addView(address, matchWidth(dp(54)).apply { bottomMargin = dp(12) })

        val connect = Button(this).apply {
            text = "Kết nối"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(59, 91, 174))
            setOnClickListener { connectTo(address.text.toString()) }
        }
        root.addView(connect, matchWidth(dp(52)))
        root.addView(TextView(this).apply {
            text = "Nhập địa chỉ máy chủ DSH. Nếu DSH chạy trên máy tính, hãy dùng địa chỉ IP trong mạng Wi-Fi thay vì localhost."
            textSize = 13f
            setTextColor(uiMutedColor)
            gravity = Gravity.CENTER
        }, matchWidth().apply { topMargin = dp(20) })

        address.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                connectTo(address.text.toString())
                true
            } else {
                false
            }
        }
        setContentView(root)
    }

    private fun connectTo(input: String) {
        val uri = Uri.parse(input.trim())
        if (uri.scheme !in setOf("http", "https") || uri.host.isNullOrBlank()) {
            Toast.makeText(this, "Địa chỉ cần bắt đầu bằng http:// hoặc https://", Toast.LENGTH_LONG).show()
            return
        }
        val url = uri.toString().trimEnd('/')
        getPreferences(MODE_PRIVATE).edit().putString(KEY_SERVER_URL, url).apply()
        showWebView(url)
    }

    private fun showWebView(url: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(uiBackgroundColor)
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(4), dp(12), dp(4))
            setBackgroundColor(uiBackgroundColor)
        }
        toolbar.addView(ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            contentDescription = "DeepSeek Harness"
        }, LinearLayout.LayoutParams(dp(32), dp(32)))
        toolbar.addView(TextView(this).apply {
            text = "DSH"
            textSize = 17f
            setTextColor(uiForegroundColor)
            setPadding(dp(10), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        toolbar.addView(Button(this).apply {
            text = "Máy chủ"
            textSize = 13f
            setTextColor(uiAccentColor)
            setBackgroundColor(uiBackgroundColor)
            setOnClickListener { showConnectionForm(url) }
        })
        root.addView(toolbar, matchWidth(dp(52)))

        val browser = WebView(this).apply {
            setBackgroundColor(uiBackgroundColor)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.setSupportZoom(false)
            CookieManager.getInstance().setAcceptCookie(true)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val target = request.url
                    if (target.scheme == "http" || target.scheme == "https") return false
                    openExternal(target)
                    return true
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView,
                    callback: ValueCallback<Array<Uri>>,
                    params: FileChooserParams
                ): Boolean {
                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = callback
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    }
                    try {
                        startActivityForResult(intent, FILE_CHOOSER_REQUEST)
                    } catch (_: ActivityNotFoundException) {
                        fileChooserCallback = null
                        Toast.makeText(this@MainActivity, "Không tìm thấy trình chọn tệp.", Toast.LENGTH_LONG).show()
                        return false
                    }
                    return true
                }
            }
            setDownloadListener { downloadUrl, _, _, _, _ ->
                openExternal(Uri.parse(downloadUrl))
            }
        }
        webView = browser
        root.addView(browser, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        setContentView(root)
        browser.loadUrl(url)
    }

    @Deprecated("Deprecated in Android, but required for compatibility with the Activity file picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != FILE_CHOOSER_REQUEST) return

        val selected = if (resultCode == RESULT_OK && data != null) {
            val clipData = data.clipData
            if (clipData != null) {
                Array(clipData.itemCount) { index -> clipData.getItemAt(index).uri }
            } else {
                data.data?.let { arrayOf(it) }
            }
        } else {
            null
        }
        fileChooserCallback?.onReceiveValue(selected)
        fileChooserCallback = null
    }

    private fun openExternal(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Không tìm thấy ứng dụng để mở liên kết này.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onBackPressed() {
        val browser = webView
        if (browser?.canGoBack() == true) {
            browser.goBack()
        } else if (browser != null) {
            showConnectionForm(getPreferences(MODE_PRIVATE).getString(KEY_SERVER_URL, "").orEmpty())
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView?.apply {
            stopLoading()
            destroy()
        }
        webView = null
        super.onDestroy()
    }

    private fun matchWidth(height: Int = ViewGroup.LayoutParams.WRAP_CONTENT) =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val KEY_SERVER_URL = "server_url"
        private const val FILE_CHOOSER_REQUEST = 1001
    }
}
