package jp.example.holoeventnavi

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var statusText: TextView

    private val eventsUrl = "https://hololive.hololivepro.com/events/"
    private val newsUrl = "https://hololive.hololivepro.com/news/"
    private val homeUrl = "https://hololive.hololivepro.com/"

    private val navy = Color.rgb(30, 52, 91)
    private val pale = Color.rgb(243, 246, 251)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = Color.BLACK
        buildScreen()
        webView.loadUrl(eventsUrl) // アプリ起動時に公式イベントページを再取得
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(10))
            setBackgroundColor(navy)
        }
        val title = TextView(this).apply {
            text = "ホロライブイベントナビ"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "EVENTS  •  OFFICIAL INFORMATION"
            textSize = 10f
            setTextColor(Color.rgb(220, 229, 245))
            setPadding(0, dp(3), 0, 0)
        }
        header.addView(title)
        header.addView(subtitle)
        root.addView(header)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setBackgroundColor(pale)
        }
        nav.addView(navButton("イベント") { webView.loadUrl(eventsUrl) }, weighted())
        nav.addView(navButton("ニュース") { webView.loadUrl(newsUrl) }, weighted())
        nav.addView(navButton("公式サイト") { webView.loadUrl(homeUrl) }, weighted())
        nav.addView(navButton("更新 ↻") { webView.reload() }, weighted())
        root.addView(nav)

        statusText = TextView(this).apply {
            text = "公式情報を読み込み中…"
            textSize = 12f
            setTextColor(navy)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setBackgroundColor(Color.rgb(249, 250, 253))
        }
        root.addView(statusText)

        webView = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val host = uri.host ?: return false
                    if (host == "hololive.hololivepro.com" || host.endsWith(".hololive.hololivepro.com")) {
                        return false
                    }
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "リンクを開けませんでした", Toast.LENGTH_SHORT).show()
                        true
                    }
                }

                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    statusText.text = "公式情報を読み込み中…"
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    statusText.text = "公式ページを表示中 • 更新するには「更新 ↻」をタップ"
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: android.webkit.WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        statusText.text = "ページを読み込めません。通信を確認して「更新 ↻」を押してください。"
                    }
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun navButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(navy)
            setOnClickListener { action() }
            minHeight = dp(42)
            minimumHeight = dp(42)
            setPadding(dp(2), 0, dp(2), 0)
        }
    }

    private fun weighted() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
