package com.cyberteamhelp.shadowosint

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val navButtons = mutableListOf<TextView>()
    private val tabs = listOf("scan" to "◎\nScan", "tools" to "🧰\nTools", "history" to "🕘\nHistory", "settings" to "⚙\nSettings")

    inner class Bridge {
        @JavascriptInterface fun isNative(): Boolean = true
        @JavascriptInterface fun version(): String = "2.4.2"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { buildUi() } catch (e: Throwable) { fallbackUi(e) }
    }

    private fun fallbackUi(e: Throwable) {
        try {
            val tv = TextView(this)
            tv.text = "SHADOW OSINT\n\nSafe mode: main screen failed to start.\nPlease reopen the app.\n\nDeveloper: MEHEBUB HASAN SHIMUL"
            tv.setTextColor(Color.parseColor("#00ff88"))
            tv.setBackgroundColor(Color.parseColor("#0d1117"))
            tv.gravity = Gravity.CENTER
            tv.textSize = 18f
            tv.setPadding(48, 48, 48, 48)
            setContentView(tv)
            try {
                val w = WebView(this)
                w.settings.javaScriptEnabled = true
                w.settings.domStorageEnabled = true
                web = w
                setContentView(w)
                w.loadUrl("file:///android_asset/index.html")
            } catch (_: Throwable) { }
        } catch (_: Throwable) { }
    }

    private fun buildUi() {
        window.statusBarColor = Color.parseColor("#0d1117")
        window.navigationBarColor = Color.parseColor("#0d1117")

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#0d1117"))

        val column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL

        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#0d1117"))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.setSupportMultipleWindows(true)
        web.settings.javaScriptCanOpenWindowsAutomatically = true
        web.addJavascriptInterface(Bridge(), "AndroidApp")
        web.webChromeClient = object : WebChromeClient() {
            // target="_blank" links: capture the new-window URL and open it
            // in the browser / target app instead of silently doing nothing.
            override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message): Boolean {
                val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false
                val popup = WebView(this@MainActivity)
                popup.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView, req: WebResourceRequest): Boolean {
                        openExternal(req.url); return true
                    }
                }
                transport.webView = popup
                resultMsg.sendToTarget()
                return true
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val u = req.url.toString()
                if (u.startsWith("file://") || u.startsWith("about:")) return false
                openExternal(req.url)
                return true
            }
        }
        web.setDownloadListener { url, _, _, _, _ ->
            try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
            catch (e: Exception) { Toast.makeText(this, "Export uses share/copy on this device", Toast.LENGTH_SHORT).show() }
        }
        column.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))

        // Native bottom navigation (direct-app shell, offline)
        val nav = LinearLayout(this)
        nav.orientation = LinearLayout.HORIZONTAL
        nav.setBackgroundColor(Color.parseColor("#0a0f16"))
        nav.setPadding(12, 10, 12, 18)
        tabs.forEachIndexed { i, (tab, label) ->
            val b = TextView(this)
            b.text = label
            b.gravity = Gravity.CENTER
            b.textSize = 12f
            b.setPadding(8, 12, 8, 12)
            b.setOnClickListener {
                selectNav(i)
                web.evaluateJavascript("if(window.showTab)showTab('$tab')", null)
            }
            navButtons.add(b)
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        selectNav(0)
        column.addView(nav, LinearLayout.LayoutParams(-1, -2))
        root.addView(column, FrameLayout.LayoutParams(-1, -1))

        // Native splash overlay
        val splash = LinearLayout(this)
        splash.orientation = LinearLayout.VERTICAL
        splash.gravity = Gravity.CENTER
        splash.setBackgroundColor(Color.parseColor("#0d1117"))
        val eye = TextView(this)
        eye.text = "◉"; eye.textSize = 72f; eye.gravity = Gravity.CENTER
        eye.setTextColor(Color.parseColor("#00ff88"))
        val title = TextView(this)
        title.text = "SHADOW OSINT"; title.textSize = 26f; title.gravity = Gravity.CENTER
        title.typeface = Typeface.DEFAULT_BOLD; title.setTextColor(Color.parseColor("#00ff88"))
        title.letterSpacing = 0.18f
        val sub = TextView(this)
        sub.text = "Backend + direct fallback · No login · No API key\nDeveloper: MEHEBUB HASAN SHIMUL"
        sub.textSize = 13f; sub.gravity = Gravity.CENTER; sub.setTextColor(Color.parseColor("#9fb3c8"))
        sub.setPadding(0, 14, 0, 26)
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.isIndeterminate = true
        bar.layoutParams = LinearLayout.LayoutParams(420, -2)
        splash.addView(eye); splash.addView(title); splash.addView(sub); splash.addView(bar)
        root.addView(splash, FrameLayout.LayoutParams(-1, -1))

        setContentView(root)
        web.loadUrl("file:///android_asset/index.html")
        Handler(Looper.getMainLooper()).postDelayed({
            splash.animate().alpha(0f).setDuration(450).withEndAction { splash.visibility = View.GONE }.start()
        }, 1100)
    }

    private fun openExternal(uri: android.net.Uri) {
        try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri)) } catch (e: Exception) {
            Toast.makeText(this, "No app found to open this link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun selectNav(index: Int) {
        navButtons.forEachIndexed { i, b ->
            if (i == index) {
                b.setTextColor(Color.parseColor("#00ff88"))
                b.background = GradientDrawable().apply {
                    cornerRadius = 36f
                    setColor(Color.parseColor("#14261d"))
                    setStroke(2, Color.parseColor("#00ff88"))
                }
            } else {
                b.setTextColor(Color.parseColor("#9fb3c8"))
                b.background = null
            }
        }
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
