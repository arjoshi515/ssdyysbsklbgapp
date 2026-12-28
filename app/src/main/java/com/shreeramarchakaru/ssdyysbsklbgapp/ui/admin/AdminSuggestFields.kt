package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import com.shreeramarchakaru.ssdyysbsklbgapp.R

/**
 * Shared Admin autosuggest for DeeplinkHandler linktype (1–5), in-app
 * `ALL##REDIRECT##…` URLs, and T/F flags. Stores the protocol value
 * (`1`, `T`, `ALL##REDIRECT##JAPA`), not the display label.
 */
object AdminSuggestFields {

    val CATEGORY_DEEP_LINK_KEYS = arrayOf(
        "SHRISURYANRAYAN",
        "KRISHNA"
    )

    val REDIRECT_URLS = arrayOf(
        "ALL##REDIRECT##JAPA",
        "ALL##REDIRECT##STARTJAPA",
        "ALL##REDIRECT##SHRISURYANRAYAN##STARTJAPA",
        "ALL##REDIRECT##KRISHNA##STARTJAPA",
        "ALL##REDIRECT##HOME",
        "ALL##REDIRECT##INBOX",
        "ALL##REDIRECT##ADMIN",
        "ALL##REDIRECT##JAPATRACKER",
        "ALL##REDIRECT##JAPADASHBOARD",
        "ALL##REDIRECT##JAPADASHBOARD##HOME",
        "ALL##REDIRECT##Details##about_us",
        "ALL##REDIRECT##Details##privacy_policy",
        "ALL##REDIRECT##EvENTS##upcomming_events",
        "ALL##REDIRECT##FEEDDETAILS",
        "ALL##REDIRECT##LOGOUT",
        "https://www.youtube.com/watch?v=",
        "https://www.youtube.com/shorts/",
        "https://www.instagram.com/reel/"
    )

    fun linkTypeLabels(context: Context): Array<String> = arrayOf(
        context.getString(R.string.link_type_in_app),
        context.getString(R.string.link_type_webview),
        context.getString(R.string.link_type_external),
        context.getString(R.string.link_type_pdf),
        context.getString(R.string.link_type_video)
    )

    fun tfLabels(context: Context): Array<String> = arrayOf(
        context.getString(R.string.tf_true),
        context.getString(R.string.tf_false)
    )

    fun storedLinkType(raw: String): String {
        val t = raw.trim()
        if (t.isEmpty()) return "1"
        val digit = t.takeWhile { it.isDigit() }
        return if (digit in setOf("1", "2", "3", "4", "5")) digit else "1"
    }

    fun storedTf(raw: String): String {
        val t = raw.trim()
        return when {
            t.equals("T", true) ||
                t.equals("true", true) ||
                t.equals("1", true) ||
                t.startsWith("T", ignoreCase = true) -> "T"
            else -> "F"
        }
    }

    fun displayLinkType(context: Context, stored: String): String {
        val v = storedLinkType(stored)
        return linkTypeLabels(context).firstOrNull { it.startsWith("$v") } ?: v
    }

    fun displayTf(context: Context, stored: String): String {
        val v = storedTf(stored)
        return if (v == "T") {
            context.getString(R.string.tf_true)
        } else {
            context.getString(R.string.tf_false)
        }
    }

    fun autoComplete(
        context: Context,
        parent: LinearLayout?,
        hint: String,
        value: String,
        suggestions: Array<String>
    ): AutoCompleteTextView {
        val view = AutoCompleteTextView(context).apply {
            this.hint = hint
            setText(value)
            setAdapter(
                ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, suggestions)
            )
            threshold = 0
            setOnClickListener { showDropDown() }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showDropDown() }
        }
        parent?.addView(view)
        return view
    }
}
