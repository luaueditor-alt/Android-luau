package com.tu.luaueditor3d

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.graphics.Color
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var status: TextView
    private lateinit var progress: ProgressBar
    private lateinit var root: LinearLayout
    private val baseHost = "luau-server.onrender.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 20, 26)
        window.navigationBarColor = Color.rgb(18, 20, 26)
        window.decorView.systemUiVisibility = 0
        clearWebDataBeforeStart()
        buildNativeShell()
        if (savedInstanceState == null) {
            webView.loadUrl(BuildConfig.RENDER_URL)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun clearWebDataBeforeStart() {
        // Remove restos de sessões/caches de uma execução anterior.
        try {
            WebView(this).apply {
                clearCache(true)
                clearHistory()
                clearFormData()
                destroy()
            }
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        } catch (_: Exception) {}
    }

    private fun buildNativeShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(18, 20, 26))
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(10), dp(8))
            setBackgroundColor(Color.rgb(24, 29, 40))
        }

        val title = TextView(this).apply {
            text = "Luau Editor 3D"
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        toolbar.addView(title, LinearLayout.LayoutParams(0, dp(42), 1f))

        val home = Button(this).apply {
            text = "Início"
            isAllCaps = false
            setOnClickListener { webView.loadUrl(BuildConfig.RENDER_URL) }
        }
        toolbar.addView(home)

        val reload = Button(this).apply {
            text = "Atualizar"
            isAllCaps = false
            setOnClickListener { webView.reload() }
        }
        toolbar.addView(reload)

        status = TextView(this).apply {
            text = "Conectando ao Render…"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(dp(12), dp(3), dp(12), dp(3))
            setBackgroundColor(Color.rgb(18, 20, 26))
        }

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(18, 20, 26))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true // necessário para preferências temporárias durante a sessão
            settings.databaseEnabled = false
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.safeBrowsingEnabled = true
            settings.userAgentString = settings.userAgentString + " LuauEditorAndroid/1.0"
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    progress.setVisibility(View.VISIBLE)
                    status.text = "Conectando…"
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    progress.setVisibility(View.GONE)
                    status.text = "Conectado ao Render"
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    val host = uri.host ?: return true
                    if (host == baseHost || host.endsWith("onrender.com")) return false
                    if (uri.scheme == "https" || uri.scheme == "http") {
                        try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) {}
                    }
                    return true
                }

                override fun onReceivedError(
                    view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        status.text = "Sem conexão. Toque em Atualizar."
                    }
                }
            }
        }

        root.addView(toolbar)
        root.addView(status)
        root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3)))
        root.addView(webView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        // Não salvar estado/páginas do editor no Bundle.
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            try {
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.clearHistory()
                webView.clearCache(true)
                webView.clearFormData()
                webView.removeAllViews()
                webView.destroy()
            } catch (_: Exception) {}
        }
        try {
            android.webkit.WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        } catch (_: Exception) {}
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
