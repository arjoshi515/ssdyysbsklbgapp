package com.shreeramarchakaru.gysrayarmattapp.ui.web

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView

object InstagramReelHelper {

    @SuppressLint("SetJavaScriptEnabled")
    fun loadReel(webView: WebView, urlOrCode: String) {
        val code = extractShortCode(urlOrCode)
        val path = if (urlOrCode.contains("/p/", ignoreCase = true)) "p" else "reel"
        val embedSrc = "https://www.instagram.com/$path/$code/embed"

        webView.setBackgroundColor(Color.BLACK)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }
        webView.webChromeClient = WebChromeClient()

        val htmlData = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    body, html {
                        width: 100%;
                        height: 100%;
                        background-color: #000000;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        overflow: hidden;
                    }
                    .player-container {
                        width: 100%;
                        max-width: 100vw;
                        height: 100%;
                        max-height: 100vh;
                        aspect-ratio: 9 / 16;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                    }
                    iframe {
                        width: 100%;
                        height: 100%;
                        border: none;
                    }
                </style>
            </head>
            <body>
                <div class="player-container">
                    <iframe
                        src="$embedSrc"
                        allow="autoplay; clipboard-write; encrypted-media; picture-in-picture"
                        allowfullscreen>
                    </iframe>
                </div>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(
            "https://www.instagram.com",
            htmlData,
            "text/html",
            "UTF-8",
            null
        )
    }

    fun pauseVideo(webView: WebView) {
        webView.onPause()
    }

    fun isInstagramUrl(urlOrCode: String): Boolean {
        val lower = urlOrCode.trim().lowercase()
        return lower.contains("instagram.com") || lower.contains("instagr.am")
    }

    private fun extractShortCode(urlOrCode: String): String {
        val trimmed = urlOrCode.trim().trimEnd('/')
        return when {
            trimmed.contains("/reel/", ignoreCase = true) ->
                trimmed.substringAfter("/reel/").substringBefore("/").substringBefore("?")
            trimmed.contains("/reels/", ignoreCase = true) ->
                trimmed.substringAfter("/reels/").substringBefore("/").substringBefore("?")
            trimmed.contains("/p/", ignoreCase = true) ->
                trimmed.substringAfter("/p/").substringBefore("/").substringBefore("?")
            trimmed.contains("/tv/", ignoreCase = true) ->
                trimmed.substringAfter("/tv/").substringBefore("/").substringBefore("?")
            else -> trimmed.substringAfterLast('/').substringBefore("?")
        }
    }
}
