package com.example.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.app.constants.HeaderTypes
import com.example.app.data.firebase.HomeConfigRepository
import com.example.app.data.models.firebase.FeedItem
import com.example.app.data.models.firebase.HomeBannerItem
import com.example.app.data.models.firebase.HomeMenuItem
import com.example.app.databinding.FragmentHomeBinding
import com.example.app.ui.feeds.FeedDetailsFragment
import com.example.app.ui.home.adapter.BannerSliderAdapter
import com.example.app.ui.home.adapter.FeedsAdapter
import com.example.app.ui.home.adapter.HomeMenuAdapter
import com.example.app.utils.LogUtils
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.abs

class HomeFragment : BaseFragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var menuAdapter: HomeMenuAdapter
    private lateinit var feedsAdapter: FeedsAdapter
    private lateinit var bannerAdapter: BannerSliderAdapter
    private lateinit var configRepository: HomeConfigRepository
    private var bannerMediator: TabLayoutMediator? = null

    // Auto-Scroll Handler Properties
    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private var bannerCount = 0
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            if (_binding != null && bannerCount > 1) {
                val currentItem = binding.vpBanners.currentItem
                val nextItem = (currentItem + 1) % bannerCount
                binding.vpBanners.setCurrentItem(nextItem, true)
                autoScrollHandler.postDelayed(this, 4000)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        applyHomeHeader()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        applyHomeHeader()
        startAutoScroll()
    }

    override fun onPause() {
        super.onPause()
        stopAutoScroll()
    }

    private fun applyHomeHeader() {
        mListener?.onFragmentInteraction(HeaderTypes.ALLIMAGES, getString(R.string.home), "")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configRepository = HomeConfigRepository(requireContext())
        setupAdapters()
        loadContent()
    }

    private fun setupAdapters() {
        menuAdapter = HomeMenuAdapter { item -> onMenuClicked(item) }
        feedsAdapter = FeedsAdapter { item -> onFeedImageClicked(item) }
        bannerAdapter = BannerSliderAdapter { banner -> onBannerClicked(banner) }

        binding.rvQuickLinks.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvQuickLinks.adapter = menuAdapter
        binding.rvFeeds.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFeeds.adapter = feedsAdapter
        binding.vpBanners.adapter = bannerAdapter
        setupBannerCarousel()
    }

    private fun setupBannerCarousel() {
        val peek = (resources.displayMetrics.widthPixels * 0.04f).toInt()
        binding.vpBanners.clipToPadding = false
        binding.vpBanners.clipChildren = false
        binding.vpBanners.offscreenPageLimit = 3
        binding.vpBanners.setPadding(peek, 0, peek, 0)
        (binding.vpBanners.getChildAt(0) as? RecyclerView)?.overScrollMode = View.OVER_SCROLL_NEVER

        val transformer = CompositePageTransformer().apply {
            addTransformer(MarginPageTransformer((peek / 2)))
            addTransformer { page, position ->
                val scale = 0.90f + (1 - abs(position)) * 0.10f
                page.scaleY = scale
            }
        }
        binding.vpBanners.setPageTransformer(transformer)

        // Pause auto scroll when user drags
        binding.vpBanners.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrollStateChanged(state: Int) {
                if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                    stopAutoScroll()
                } else if (state == ViewPager2.SCROLL_STATE_IDLE) {
                    startAutoScroll()
                }
            }
        })
    }

    private fun loadContent() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val config = configRepository.loadHomeConfig()
                if (config.heroImageUrl.isNotBlank()) {
                    Glide.with(binding.ivHeroBanner).load(config.heroImageUrl).into(binding.ivHeroBanner)
                }
                bannerCount = config.banners.size
                bannerAdapter.submit(config.banners)
                attachBannerDots(config.banners.size)
                startAutoScroll()

                menuAdapter.submit(config.menus)
                feedsAdapter.submit(config.feeds)
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    private fun startAutoScroll() {
        stopAutoScroll()
        if (bannerCount > 1) {
            autoScrollHandler.postDelayed(autoScrollRunnable, 4000)
        }
    }

    private fun stopAutoScroll() {
        autoScrollHandler.removeCallbacks(autoScrollRunnable)
    }

    private fun attachBannerDots(count: Int) {
        bannerMediator?.detach()
        binding.tabBannerDots.visibility = if (count > 1) View.VISIBLE else View.GONE
        if (count <= 0) return
        bannerMediator = TabLayoutMediator(binding.tabBannerDots, binding.vpBanners) { _, _ -> }
        bannerMediator?.attach()
    }

    private fun onBannerClicked(banner: HomeBannerItem) {
        // Handle banner click action or deeplink
    }

    private fun onMenuClicked(item: HomeMenuItem) {
        val json = JSONObject(Gson().toJson(item))
        DeeplinkHandler.handle(mActivity, json)
    }

    private fun onFeedImageClicked(item: FeedItem) {
        (mActivity as? HSVJMainActivity)?.switchFragment(FeedDetailsFragment.newInstance(item))
    }

    override fun onDestroyView() {
        stopAutoScroll()
        bannerMediator?.detach()
        bannerMediator = null
        super.onDestroyView()
        _binding = null
    }
}