package com.shreeramarchakaru.ssdyysbsklbgapp.ui.web

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView

object YouTubePlayerHelper {

    /**
     * Loads either a regular YouTube video or a YouTube Short centered in the WebView.
     *
     * @param webView Target WebView
     * @param urlOrId Full YouTube URL (e.g., https://youtu.be/..., https://youtube.com/shorts/...) or raw Video ID
     * @param forceShort Optional flag to manually force 9:16 ratio (Short) if passing a raw ID
     */
    @SuppressLint("SetJavaScriptEnabled")
    fun loadVideo(webView: WebView, urlOrId: String, forceShort: Boolean? = null) {
        val videoId = extractVideoId(urlOrId)
        val isShort = forceShort ?: isShortUrl(urlOrId)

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

        val aspectRatio = if (isShort) "9 / 16" else "16 / 9"
        val loopParam = if (isShort) "&loop=1&playlist=$videoId" else ""

        val htmlData = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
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
                        aspect-ratio: $aspectRatio;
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
                        src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1$loopParam&rel=0&modestbranding=1&playsinline=1" 
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" 
                        allowfullscreen>
                    </iframe>
                </div>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(
            "https://www.youtube-nocookie.com",
            htmlData,
            "text/html",
            "UTF-8",
            null
        )
    }

    fun pauseVideo(webView: WebView) {
        webView.onPause()
    }

    fun isYouTubeUrl(urlOrId: String): Boolean {
        val t = urlOrId.trim()
        if (t.isEmpty()) return false
        val lower = t.lowercase()
        return lower.contains("youtube.com") ||
            lower.contains("youtu.be") ||
            lower.contains("youtube-nocookie.com")
    }

    private fun isShortUrl(url: String): Boolean {
        return url.contains("/shorts/", ignoreCase = true)
    }

    private fun extractVideoId(urlOrId: String): String {
        val trimmed = urlOrId.trim()
        return when {
            trimmed.contains("/shorts/", ignoreCase = true) ->
                trimmed.substringAfter("/shorts/").substringBefore("?").substringBefore("&").substringBefore("/")
            trimmed.contains("/embed/", ignoreCase = true) ->
                trimmed.substringAfter("/embed/").substringBefore("?").substringBefore("&").substringBefore("/")
            trimmed.contains("v=") ->
                trimmed.substringAfter("v=").substringBefore("&")
            trimmed.contains("youtu.be/", ignoreCase = true) ->
                trimmed.substringAfter("youtu.be/").substringBefore("?").substringBefore("&")
            else -> trimmed
        }
    }
}
