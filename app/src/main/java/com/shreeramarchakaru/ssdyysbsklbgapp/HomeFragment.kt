package com.shreeramarchakaru.ssdyysbsklbgapp

import android.content.Intent
import android.net.Uri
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
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.shreeramarchakaru.ssdyysbsklbgapp.BuildConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import androidx.core.os.bundleOf
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.FeedRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.HomeConfigRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.PopupBannerRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentHomeBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.dialog.AppUpdateDialog
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.feeds.FeedDetailsFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa.JapaDashboardFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter.BannerSliderAdapter
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter.FeedsAdapter
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter.HomeMenuAdapter
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.abs

class HomeFragment : BaseFragment(), AppUpdateDialog.IUpdateCallback {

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

    private fun applyJapaDashboardPlacement(showOnHome: Boolean) {
        binding.tvJapaDashboardTitle.visibility = if (showOnHome) View.VISIBLE else View.GONE
        binding.dashboardContainer.visibility = if (showOnHome) View.VISIBLE else View.GONE
        if (!showOnHome) {
            childFragmentManager.findFragmentByTag(TAG_HOME_JAPA_DASHBOARD)?.let { existing ->
                childFragmentManager.beginTransaction().remove(existing).commitNowAllowingStateLoss()
            }
            return
        }
        if (childFragmentManager.findFragmentByTag(TAG_HOME_JAPA_DASHBOARD) != null) {
            requestDashboardRelayout()
            maybeScrollToDashboard()
            return
        }
        childFragmentManager.beginTransaction()
            .replace(
                R.id.dashboardContainer,
                JapaDashboardFragment.newInstance(embeddedInHome = true),
                TAG_HOME_JAPA_DASHBOARD
            )
            .commitNowAllowingStateLoss()
        requestDashboardRelayout()
        maybeScrollToDashboard()
    }

    fun requestDashboardRelayout() {
        if (_binding == null) return
        binding.dashboardContainer.post {
            binding.dashboardContainer.requestLayout()
            binding.homeContent.requestLayout()
        }
    }

    private fun maybeScrollToDashboard() {
        if (arguments?.getBoolean(ARG_SCROLL_TO_DASHBOARD, false) != true) return
        arguments?.putBoolean(ARG_SCROLL_TO_DASHBOARD, false)
        binding.homeContent.post {
            val y = binding.tvJapaDashboardTitle.top
            if (y > 0) binding.homeContent.smoothScrollTo(0, y)
        }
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
            showHomeLoading(true)
            try {
                val auth = AuthRepository.getInstance(requireContext())
                val role = auth.getCurrentAppUser().role
                val config = withContext(Dispatchers.IO) {
                    configRepository.loadHomeConfig(role = role)
                }
                if (config.heroImageUrl.isNotBlank()) {
                    Glide.with(binding.ivHeroBanner).load(config.heroImageUrl).into(binding.ivHeroBanner)
                }
                bannerCount = config.banners.size
                bannerAdapter.submit(config.banners)
                attachBannerDots(config.banners.size)
                startAutoScroll()
                menuAdapter.submit(config.menus)
                applyJapaDashboardPlacement(config.japaDashboard.showOnHome)

                val feeds = FeedRepository(requireContext()).loadFeeds()
                feedsAdapter.submit(feeds.list)
                if (feeds.feedname.isNotBlank()) {
                    binding.tvFeedsTitle.text = feeds.feedname
                }

                maybeShowPopup()
                // Prefer update dialog after content; home banner still ok underneath
                maybeShowAppUpdate()
            } catch (e: Exception) {
                LogUtils.logException(e)
            } finally {
                showHomeLoading(false)
            }
        }
    }

    private fun showHomeLoading(loading: Boolean) {
        if (_binding == null) return
        if (loading) {
            binding.shimmerHome.visibility = View.VISIBLE
            binding.shimmerHome.startShimmer()
            binding.homeContent.visibility = View.INVISIBLE
        } else {
            binding.shimmerHome.stopShimmer()
            binding.shimmerHome.visibility = View.GONE
            binding.homeContent.visibility = View.VISIBLE
        }
    }

    private suspend fun maybeShowPopup() {
        try {
            val popup = PopupBannerRepository(requireContext()).loadPopup()
            val data = popup.data
            if (!data.showhomepopup.equals("T", ignoreCase = true)) return
            if (data.imageurl.isBlank()) return
            val consumeId = com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore
                .consumeKey(data.banner_id, data.imageurl)
            if (consumeId.isNotBlank() &&
                com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore
                    .isConsumed(requireContext(), consumeId)
            ) {
                return
            }
            withContext(Dispatchers.Main) {
                if (!isAdded) return@withContext
                if (childFragmentManager.findFragmentByTag(TAG_HOME_BANNER) != null) return@withContext
                showHomePopup(data)
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    private fun showHomePopup(data: com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.PopupBannerData) {
        if (!isAdded) return
        try {
            val consumeId = com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore
                .consumeKey(data.banner_id, data.imageurl)
            val payload = JSONObject().apply {
                put("deeplinkurl", data.deeplinkurl)
                put("linkurl", data.deeplinkurl)
                put("linktype", data.linktype)
                put("imageurl", data.imageurl)
                put("interval", data.interval)
                put("banner_id", data.banner_id)
                put("from_banner", true)
            }
            val dialog = com.shreeramarchakaru.ssdyysbsklbgapp.dialog.HomeBannerDialog.newInstance()
            dialog.arguments = Bundle().apply {
                putString("imageUrl", data.imageurl)
                putString("data", payload.toString())
                putString("closeBtn", data.closeBtn)
                putString("banner_id", consumeId)
            }
            dialog.show(childFragmentManager, TAG_HOME_BANNER)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    private fun maybeShowAppUpdate() {
        if (AppUpdateDialog.networkPopupDisplayed) return
        if (childFragmentManager.findFragmentByTag(TAG_APP_UPDATE) != null) return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snap = withContext(Dispatchers.IO) {
                    com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb.instance
                        .reference.child("app_config").get().await()
                }
                if (!isAdded || !snap.exists()) {
                    LogUtils.logE("AppUpdate", "app_config missing or fragment detached")
                    return@launch
                }


                val minCode = readConfigLong(snap, "min_version_code") ?: run {
                    LogUtils.logE("AppUpdate", "min_version_code missing")
                    return@launch
                }
                val current = BuildConfig.VERSION_CODE.toLong()
                val force = readConfigForce(snap)
                // Show when installed build is behind required min version
                if (current >= minCode) {
                    LogUtils.logE(
                        "AppUpdate",
                        "skip dialog: current=$current >= min=$minCode (set min_version_code higher in Admin → Force update)"
                    )
                    return@launch
                }

                if (!force) {
                    LogUtils.logE("AppUpdate", "Force update Not reqired")
                    return@launch
                }
                LogUtils.logE("AppUpdate", "showing dialog current=$current min=$minCode force=$force")
                val json = JSONObject().apply {
                    put(
                        "title",
                        snap.child("title").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.new_version_available)
                    )
                    put(
                        "description",
                        snap.child("description").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.acuiafyaycutawtuppwtu)
                    )
                    put(
                        "buttontext",
                        snap.child("buttontext").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.update_now)
                    )
                    put(
                        "skipbuttontext",
                        snap.child("skipbuttontext").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.update_later)
                    )
                }
                val bundle = Bundle().apply {
                    putString("showskip", if (force) "false" else "true")
                    putString("jsonObject", json.toString())
                }
                withContext(Dispatchers.Main) {
                    if (!isAdded) return@withContext
                    val dialog = AppUpdateDialog.newInstance(bundle)
                    dialog.setIUpdateCallback(this@HomeFragment)
                    dialog.show(childFragmentManager, TAG_APP_UPDATE)
                }
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    private fun readConfigLong(
        snap: com.google.firebase.database.DataSnapshot,
        key: String
    ): Long? {
        val value = snap.child(key).value ?: return null
        return when (value) {
            is Number -> value.toLong()
            is String -> value.trim().toLongOrNull()
            else -> null
        }
    }
    private fun readConfigBoolean(
        snap: com.google.firebase.database.DataSnapshot,
        key: String
    ): Boolean? {
        val value = snap.child(key).value ?: return null
        return when (value) {
            is Boolean -> value
            is Number -> value.toInt() == 1
            is String -> when (value.trim().lowercase()) {
                "true", "1", "yes" -> true
                "false", "0", "no" -> false
                else -> null
            }
            else -> null
        }
    }
    private fun readConfigForce(snap: com.google.firebase.database.DataSnapshot): Boolean {
        val value = snap.child("force_update").value ?: return false
        return when (value) {
            is Boolean -> value
            is Number -> value.toInt() != 0
            is String -> {
                val s = value.trim()
                s.equals("T", true) || s.equals("true", true) || s == "1"
            }
            else -> false
        }
    }

    companion object {
        private const val TAG_APP_UPDATE = "AppUpdateDialog"
        private const val TAG_HOME_BANNER = "HomeBannerDialog"
        private const val TAG_HOME_JAPA_DASHBOARD = "HomeJapaDashboard"
        private const val ARG_SCROLL_TO_DASHBOARD = "scroll_to_japa_dashboard"

        fun newInstance(scrollToJapaDashboard: Boolean = false): HomeFragment =
            HomeFragment().apply {
                arguments = bundleOf(ARG_SCROLL_TO_DASHBOARD to scrollToJapaDashboard)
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

    override fun onUserAction(show_skip: String, mId: Int) {
        if (mId == R.id.tvUpdateCancel || mId == R.id.ivClose) {
            if (!show_skip.equals("true", ignoreCase = true)) {
                activity?.finish()
            }
        } else if (mId == R.id.tvUpdateOk) {
            launchExternalBrowser("market://details?id=" + activity?.packageName)
            if (!show_skip.equals("true", ignoreCase = true)) {
                activity?.finish()
            }
        }
    }
    fun launchExternalBrowser(link: String?) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link))

            startActivity(browserIntent)
        } catch (e: java.lang.Exception) {
            LogUtils.logException(e)
        }
    }
}