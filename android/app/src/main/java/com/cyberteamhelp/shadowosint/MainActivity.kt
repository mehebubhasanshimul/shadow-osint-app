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
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val navButtons = mutableListOf<TextView>()
    private val tabs = listOf("scan" to "◎\nScan", "tools" to "🧰\nTools", "history" to "🕘\nHistory", "settings" to "⚙\nSettings")

    inner class Bridge {
        @JavascriptInterface fun isNative(): Boolean = true
        @JavascriptInterface fun version(): String = "2.6.0"
        @JavascriptInterface fun downloadUpdate(url: String) {
            runOnUiThread { startUpdateDownload(url) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { buildUi() } catch (e: Throwable) { fallbackUi(e) }
    }

    private fun fallbackUi(e: Throwable) {
        try {
            val tv = TextView(this)
            tv.text = "SHADOW OSINT\n\nSafe mode: main screen failed to start.\nPlease reopen the app.\n\nDeveloper: MEHEBUB HASAN SHIMUL"
            tv.setTextColor(Color.parseColor("#00cfff"))
            tv.setBackgroundColor(Color.parseColor("#020617"))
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
        window.statusBarColor = Color.parseColor("#020617")
        window.navigationBarColor = Color.parseColor("#020617")
        try {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } catch (_: Throwable) { }

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#020617"))

        val column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL

        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#020617"))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        try { android.webkit.WebView.setWebContentsDebuggingEnabled(false) } catch (_: Throwable) { }
        try { web.settings.safeBrowsingEnabled = true } catch (_: Throwable) { }
        web.settings.setSupportMultipleWindows(true)
        web.settings.javaScriptCanOpenWindowsAutomatically = true
        web.settings.setSupportZoom(false)
        web.settings.builtInZoomControls = false
        web.settings.displayZoomControls = false
        web.settings.textZoom = 100
        web.settings.loadWithOverviewMode = false
        web.settings.useWideViewPort = true
        web.isVerticalScrollBarEnabled = true
        web.isNestedScrollingEnabled = true
        web.scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
        web.isHorizontalScrollBarEnabled = false
        web.overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        web.isHapticFeedbackEnabled = true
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
        nav.setBackgroundColor(Color.parseColor("#020c1e"))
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
        try { splash.background = android.graphics.drawable.BitmapDrawable(resources, android.graphics.BitmapFactory.decodeStream(assets.open("wallpaper.jpg"))) } catch (_: Throwable) { splash.setBackgroundColor(Color.parseColor("#020617")) }
        val eye = android.widget.ImageView(this)
        try { eye.setImageBitmap(android.graphics.BitmapFactory.decodeStream(assets.open("icon.png"))) } catch (_: Throwable) { }
        eye.layoutParams = LinearLayout.LayoutParams(360, 360)
        val title = TextView(this)
        title.text = "SHADOW OSINT"; title.textSize = 26f; title.gravity = Gravity.CENTER
        title.typeface = Typeface.DEFAULT_BOLD; title.setTextColor(Color.parseColor("#00cfff"))
        title.letterSpacing = 0.18f
        val sub = TextView(this)
        sub.text = "INVESTIGATE · ANALYZE · DISCOVER\nDeveloper: MEHEBUB HASAN SHIMUL"
        sub.textSize = 13f; sub.gravity = Gravity.CENTER; sub.setTextColor(Color.WHITE); sub.setShadowLayer(8f,0f,2f,Color.BLACK)
        sub.setPadding(0, 14, 0, 26)
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.isIndeterminate = true
        bar.layoutParams = LinearLayout.LayoutParams(420, -2)
        splash.addView(eye); splash.addView(title); splash.addView(sub); splash.addView(bar)
        root.addView(splash, FrameLayout.LayoutParams(-1, -1))

        setContentView(root)
        web.loadUrl("file:///android_asset/index.html")
        eye.animate().scaleX(1.18f).scaleY(1.18f).setDuration(520)
            .withEndAction { eye.animate().scaleX(1f).scaleY(1f).setDuration(420).start() }.start()
        Handler(Looper.getMainLooper()).postDelayed({
            splash.isClickable = false; splash.isFocusable = false
            splash.animate().alpha(0f).setDuration(450).withEndAction { splash.visibility = View.GONE; root.removeView(splash) }.start()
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
                b.setTextColor(Color.parseColor("#00cfff"))
                val pill = GradientDrawable().apply {
                    cornerRadius = 36f
                    setColor(Color.parseColor("#06263f"))
                    setStroke(2, Color.parseColor("#00cfff"))
                }
                b.background = RippleDrawable(
                    ColorStateList.valueOf(Color.parseColor("#5500cfff")), pill, pill)
            } else {
                b.setTextColor(Color.parseColor("#a8c6e8"))
                b.background = RippleDrawable(
                    ColorStateList.valueOf(Color.parseColor("#3300cfff")), null, null)
            }
        }
    }

    override fun onBackPressed() {
        if (::web.isInitialized) {
            web.evaluateJavascript("window.__back?window.__back():false") { handled ->
                if (handled != "true") {
                    if (web.canGoBack()) web.goBack() else super.onBackPressed()
                } else {
                    // sync native nav highlight to Scan
                    selectNav(0)
                }
            }
        } else super.onBackPressed()
    }

    private var updateDownloadId: Long = -1L
    private var updateReceiver: BroadcastReceiver? = null

    private fun jsProgress(pct: Int, state: String) {
        try { web.evaluateJavascript("window.onUpdateProgress&&window.onUpdateProgress($pct,'$state')", null) }
        catch (_: Throwable) { }
    }

    private fun startUpdateDownload(url: String) {
        if (!url.startsWith("https://github.com/")) { jsProgress(0, "error"); return }
        try {
            if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                Toast.makeText(this, "Install permission দিন, তারপর আবার Download চাপুন", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName")))
                jsProgress(0, "error"); return
            }
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle("SHADOW OSINT update")
                .setDescription("Downloading update APK")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                .setDestinationInExternalPublicDir(
                    android.os.Environment.DIRECTORY_DOWNLOADS, "SHADOW-OSINT-update.apk")
                .setMimeType("application/vnd.android.package-archive")
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            updateDownloadId = dm.enqueue(req)
            jsProgress(1, "downloading")
            // progress polling
            Thread {
                var done = false
                while (!done) {
                    try {
                        val c = dm.query(DownloadManager.Query().setFilterById(updateDownloadId))
                        if (c != null && c.moveToFirst()) {
                            val status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                            val soFar = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                            val total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                            val pct = if (total > 0) (soFar * 100 / total).toInt() else 0
                            runOnUiThread { jsProgress(pct.coerceIn(0, 99), "downloading") }
                            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                                done = true
                                runOnUiThread {
                                    jsProgress(100, "install")
                                    try {
                                        val uri = dm.getUriForDownloadedFile(updateDownloadId)
                                        val i = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, "application/vnd.android.package-archive")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        startActivity(i)
                                    } catch (e: Exception) {
                                        Toast.makeText(this, "Downloads থেকে APK install করুন", Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else if (status == DownloadManager.STATUS_FAILED) {
                                done = true
                                runOnUiThread { jsProgress(0, "error") }
                            }
                            c.close()
                        } else done = true
                    } catch (_: Throwable) { done = true }
                    if (!done) Thread.sleep(400)
                }
            }.start()
        } catch (e: Exception) {
            jsProgress(0, "error")
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
        }
    }
}
