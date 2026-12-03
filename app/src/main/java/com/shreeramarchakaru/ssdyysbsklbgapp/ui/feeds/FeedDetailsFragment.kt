package com.shreeramarchakaru.ssdyysbsklbgapp.ui.feeds

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import org.json.JSONObject

/** Full-page feed details (image ~top 30%, title / description / summary below). */
class FeedDetailsFragment : BaseFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.bottom_sheet_feed_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val desc = arguments?.getString(ARG_DESC).orEmpty()
        val summary = arguments?.getString(ARG_SUMMARY).orEmpty()
        val image = arguments?.getString(ARG_IMAGE).orEmpty()

        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            title.ifBlank { getString(R.string.feeds) },
            ""
        )

        val iv = view.findViewById<ImageView>(R.id.ivImage)
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        requireActivity().windowManager.defaultDisplay.getMetrics(metrics)
        iv.layoutParams = iv.layoutParams.apply {
            height = (metrics.heightPixels * 0.3f).toInt()
        }

        view.findViewById<TextView>(R.id.tvTitle).text = title
        view.findViewById<TextView>(R.id.tvDesc).text = desc
        view.findViewById<WebView>(R.id.webSummary)
            .loadDataWithBaseURL(null, summary, "text/html", "UTF-8", null)
        if (image.isNotBlank()) Glide.with(iv).load(image).into(iv)
    }

    override fun onResume() {
        super.onResume()
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            title.ifBlank { getString(R.string.feeds) },
            ""
        )
    }

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_DESC = "desc"
        private const val ARG_SUMMARY = "summary"
        private const val ARG_IMAGE = "image"

        fun newInstance(item: FeedItem): FeedDetailsFragment {
            return FeedDetailsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, item.title)
                    putString(ARG_DESC, item.dsec)
                    putString(ARG_SUMMARY, item.summery)
                    putString(ARG_IMAGE, item.imgurl)
                }
            }
        }

        // Overload that accepts JSONObject directly
        fun newInstance(json: JSONObject): FeedDetailsFragment {
            val feedItem = json.toFeedItem()
            return newInstance(feedItem)
        }

        fun JSONObject.toFeedItem(): FeedItem {
            return FeedItem(
                id = optString("notifyid", "0").toLongOrNull() ?: 0L,
                title = optString("title", ""),
                dsec = optString("message", ""),      // Maps "message" to "dsec"
                summery = optString("message", ""),   // Uses "message" as default summary
                imgurl = optString("imagepath", ""),  // Maps "imagepath" to "imgurl"
                linkurl = optString("linkurl", ""),
                linktype = optString("linktype", "1")
            )
        }
    }


}
