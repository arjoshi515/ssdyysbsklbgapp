package com.shreeramarchakaru.ssdyysbsklbgapp.ui.web

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes

/** Simple PDF viewer via Google Docs viewer / direct URL in WebView (placeholder). */
class PdfReaderFragment : BaseFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val url = arguments?.getString(ARG_URL).orEmpty()
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, title.ifBlank { getString(R.string.pdf) }, "")
        val webView = WebView(requireContext())
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()
        val viewer = if (url.endsWith(".pdf", true)) {
            "https://docs.google.com/gview?embedded=true&url=$url"
        } else url
        webView.loadUrl(viewer)
        return webView
    }

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_URL = "url"

        fun newInstance(title: String, url: String) = PdfReaderFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_URL, url)
            }
        }
    }
}
