package com.shreeramarchakaru.ssdyysbsklbgapp.utils

import android.os.Build
import android.text.Html
import android.text.Spanned


object Utils {

    fun fromHtml(text: String?): Spanned? {
        var text = text
        if (text == null) {
            text = ""
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT)
        } else {
            @Suppress("deprecation") val spanned = Html.fromHtml(text)
            return spanned
        }
    }

}