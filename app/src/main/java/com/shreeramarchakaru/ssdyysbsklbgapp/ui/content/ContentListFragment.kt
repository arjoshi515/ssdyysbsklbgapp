package com.shreeramarchakaru.ssdyysbsklbgapp.ui.content

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.HSVJMainActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.StaticPageRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentContentListBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.feeds.FeedDetailsFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter.FeedsAdapter
import kotlinx.coroutines.launch

/**
 * List-shaped content page for deep links `ALL##REDIRECT##EvENTS##{pageKey}`
 * (e.g. `upcomming_events`). Reuses [FeedsAdapter].
 */
class ContentListFragment : BaseFragment() {

    private var _binding: FragmentContentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: StaticPageRepository
    private lateinit var adapter: FeedsAdapter
    private var toolbarTitle: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = StaticPageRepository()
        adapter = FeedsAdapter { item -> onItemImageClicked(item) }
        binding.rvContentList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvContentList.adapter = adapter
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.content_details), "")
        loadList(arguments?.getString(ARG_PAGE_KEY).orEmpty())
    }

    override fun onResume() {
        super.onResume()
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            toolbarTitle.ifBlank { getString(R.string.content_details) },
            ""
        )
    }

    private fun loadList(pageKey: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val response = repository.loadListPage(pageKey)
            if (!isAdded) return@launch
            toolbarTitle = response.feedname.ifBlank {
                response.list.firstOrNull()?.title.orEmpty()
            }
            mListener?.onFragmentInteraction(
                HeaderTypes.ARROWTITLE,
                toolbarTitle.ifBlank { getString(R.string.content_details) },
                ""
            )
            adapter.submit(response.list)
        }
    }

    private fun onItemImageClicked(item: FeedItem) {
        (mActivity as? HSVJMainActivity)?.switchFragment(FeedDetailsFragment.newInstance(item))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PAGE_KEY = "page_key"

        fun newInstance(pageKey: String): ContentListFragment {
            return ContentListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PAGE_KEY, pageKey)
                }
            }
        }
    }
}
