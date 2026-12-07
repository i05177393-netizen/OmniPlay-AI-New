package com.omniplay.ai.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream
import java.net.URI

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafeWebView(
    url: String,
    modifier: Modifier = Modifier,
    blockedHosts: Set<String> = DefaultAdHosts.hosts
) {
    val context = LocalContext.current

    // WebView को याद रखने के लिए (ताकि बार-बार न बने)
    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            // सेटिंग्स ताकि YouTube ठीक से चले
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true

            // विज्ञापन (Ads) ब्लॉक करने के लिए
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val host = runCatching { URI(request?.url.toString()).host }.getOrNull()
                        ?: return null
                    return if (host in blockedHosts) {
                        WebResourceResponse(
                            "text/plain", "utf-8",
                            ByteArrayInputStream(ByteArray(0))
                        )
                    } else null
                }
            }
            webChromeClient = WebChromeClient()
            loadUrl(url)
        }
    }

    // स्क्रीन पर दिखाने के लिए
    AndroidView(
        modifier = modifier,
        factory = { webView },
        update = { wv -> if (wv.url != url) wv.loadUrl(url) },
        onRelease = { wv ->
            // 🔑 स्क्रीन बंद होने पर मेमोरी साफ करना (Memory Leak Fix)
            wv.stopLoading()
            wv.loadUrl("about:blank")
            wv.clearHistory()
            wv.clearCache(true)
            wv.removeAllViews()
            wv.destroy()
        }
    )

    // एक और सुरक्षा कवच
    DisposableEffect(Unit) {
        onDispose { runCatching { webView.destroy() } }
    }
}

// ऐसे वेबसाइट्स जिनके विज्ञापन हम ब्लॉक करेंगे
object DefaultAdHosts {
    val hosts = setOf(
        "googleads.g.doubleclick.net",
        "www.googletagmanager.com",
        "pagead2.googlesyndication.com",
        "static.doubleclick.net",
        "adservice.google.com"
    )
}
