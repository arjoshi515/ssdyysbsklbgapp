package com.shreeramarchakaru.gysrayarmattapp.ui.content

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.StaticPageRepository
import com.shreeramarchakaru.gysrayarmattapp.databinding.FragmentContentDetailsBinding
import kotlinx.coroutines.launch

/**
 * Dynamic content page for deep links `ALL##REDIRECT##Details##{pageKey}`.
 * Loads top-level RTDB node `{pageKey}` with `imgurl` / `desc` / `title`.
 */
class ContentDetailsFragment : BaseFragment() {

    private var _binding: FragmentContentDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: StaticPageRepository
    private var toolbarTitle: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContentDetailsBinding.inflate(inflater, container, false)
        binding.root.visibility = View.INVISIBLE
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = StaticPageRepository()
        val pageKey = arguments?.getString(ARG_PAGE_KEY).orEmpty()
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.content_details), "")
        loadContent(pageKey)
    }

    override fun onResume() {
        super.onResume()
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            toolbarTitle.ifBlank { getString(R.string.content_details) },
            ""
        )
    }

    private fun loadContent(pageKey: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val content = repository.loadPage(pageKey)
            if (!isAdded) return@launch
            if (content == null) {
                Toast.makeText(requireContext(), R.string.content_load_failed, Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
                return@launch
            }
            bindContent(content.title, content.imgurl, content.desc)
        }
    }

    private fun bindContent(title: String, imageUrl: String, htmlDesc: String) {
        toolbarTitle = title
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            toolbarTitle.ifBlank { getString(R.string.content_details) },
            ""
        )

        if (imageUrl.isNotBlank()) {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            requireActivity().windowManager.defaultDisplay.getMetrics(metrics)
            binding.ivImage.layoutParams = binding.ivImage.layoutParams.apply {
                height = (metrics.heightPixels * 0.3f).toInt()
            }
            binding.ivImage.visibility = View.VISIBLE
            binding.webDesc.minimumHeight = (metrics.heightPixels * 0.5f).toInt()
            Glide.with(binding.ivImage).load(imageUrl).into(binding.ivImage)
        } else {
            binding.ivImage.visibility = View.GONE
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            requireActivity().windowManager.defaultDisplay.getMetrics(metrics)
            binding.webDesc.minimumHeight = metrics.heightPixels
        }

        binding.webDesc.loadDataWithBaseURL(null, htmlDesc, "text/html", "UTF-8", null)
        binding.root.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PAGE_KEY = "page_key"

        fun newInstance(pageKey: String): ContentDetailsFragment {
            return ContentDetailsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PAGE_KEY, pageKey)
                }
            }
        }
    }
}
