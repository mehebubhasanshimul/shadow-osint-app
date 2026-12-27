package com.cyberteamhelp.shadowosint
import android.app.Activity
import android.os.Bundle
import android.webkit.*
import android.widget.Toast
class MainActivity : Activity() {
    private lateinit var web: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val u = req.url.toString()
                if (u.startsWith("file://")) return false
                try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, req.url)) } catch (e: Exception) {}
                return true
            }
        }
        web.setDownloadListener { url, _, _, _, _ ->
            try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
            catch (e: Exception) { Toast.makeText(this, "Export uses browser share/copy on this device", Toast.LENGTH_SHORT).show() }
        }
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }
    override fun onBackPressed() { if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed() }
}
