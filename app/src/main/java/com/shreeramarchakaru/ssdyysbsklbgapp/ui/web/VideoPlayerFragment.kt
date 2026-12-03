package com.shreeramarchakaru.ssdyysbsklbgapp.ui.web

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentVideoPlayerBinding

/**
 * Full-screen black player for [DeeplinkHandler.TYPE_VIDEO] (linktype 5).
 * YouTube (16:9 or Shorts 9:16) and Instagram Reels (9:16).
 */
class VideoPlayerFragment : BaseFragment() {

    private var _binding: FragmentVideoPlayerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoPlayerBinding.inflate(inflater, container, false)
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            title.ifBlank { getString(R.string.video_player) },
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val url = arguments?.getString(ARG_URL).orEmpty()
        if (InstagramReelHelper.isInstagramUrl(url)) {
            InstagramReelHelper.loadReel(binding.webView, url)
        } else {
            YouTubePlayerHelper.loadVideo(binding.webView, url)
        }
    }

    override fun onResume() {
        super.onResume()
        _binding?.webView?.onResume()
    }

    override fun onPause() {
        _binding?.webView?.let { YouTubePlayerHelper.pauseVideo(it) }
        super.onPause()
    }

    override fun onDestroyView() {
        binding.webView.destroy()
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_URL = "url"

        fun newInstance(title: String, url: String) = VideoPlayerFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_URL, url)
            }
        }
    }
}
