package com.shreeramarchakaru.ssdyysbsklbgapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shreeramarchakaru.ssdyysbsklbgapp.callbacks.IDialogCallbacks
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.BroadcastNotificationWatcher
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.FcmTokenStore
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.HomeConfigRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ActivityHsvjMainBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.dialog.MessageDialog
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.auth.LoginActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter.SideMenuAdapter
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.inbox.PushInboxFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaShellHost
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.navigation.JapaDeeplinkRouter
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa.JapaHostFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.MainJapaTrackerActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings.SettingsFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.web.PdfReaderFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.web.VideoPlayerFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.web.WebViewFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.PermissionHelper
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.common.LanguageSelectionDialogFragment
import com.google.gson.Gson
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Single-activity shell: drawer + overlay top bar + FragmentTransaction child switching.
 * Japa feature is hosted via [JapaHostFragment] (NavHost inside). No bottom navigation.
 */
class HSVJMainActivity : BaseActivity(), BaseFragment.OnFragmentInteractionListener,
    View.OnClickListener, IDialogCallbacks, JapaShellHost {

    private lateinit var binding: ActivityHsvjMainBinding
    private lateinit var sideMenuAdapter: SideMenuAdapter
    private lateinit var authRepository: AuthRepository
    private lateinit var configRepository: HomeConfigRepository
    private lateinit var sharedPref: SharedPref
    private var navBarInset = 0
    private var statusBarInset = 0
    private val drawerHeaderBaseMargin by lazy {
        resources.getDimensionPixelSize(R.dimen.margin_extra_large)
    }

    private val notificationPermissionLauncher =
        PermissionHelper.registerPostNotificationsLauncher(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHsvjMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        applySystemBarInsets()

        authRepository = AuthRepository.getInstance(this)
        configRepository = HomeConfigRepository(this)
        sharedPref = SharedPref.getInstance(this)

        PermissionHelper.requestPostNotificationsIfNeeded(this, notificationPermissionLauncher)

        binding.topbar.ivMenu.setOnClickListener { binding.drawerLayout.open() }
        binding.topbar.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.topbar.ivNotification.setOnClickListener(this)
        binding.topbar.ivProfile.setOnClickListener(this)
        binding.topbar.ivHistory.setOnClickListener(this)
        binding.llDrawerProfile.setOnClickListener(this)
        binding.btnLanguageSettings.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            LanguageSelectionDialogFragment { _ ->
                Toast.makeText(this, getString(R.string.language_changed), Toast.LENGTH_SHORT).show()
            }.show(supportFragmentManager, "LanguageDialog")
        }
        binding.tvAppVersion.text =
            getString(R.string.app_version_format, BuildConfig.VERSION_NAME)

        sideMenuAdapter = SideMenuAdapter { item ->
            binding.drawerLayout.closeDrawers()
            DeeplinkHandler.handle(this, JSONObject(Gson().toJson(item)))
        }
        binding.rvSideMenu.layoutManager = LinearLayoutManager(this)
        binding.rvSideMenu.adapter = sideMenuAdapter

        if (savedInstanceState == null) {
            switchFragment(HomeFragment(), addToBackStack = false)
        }

        refreshProfileLabel()
        loadSideMenu()
        lifecycleScope.launch {
            FcmTokenStore.syncToRealtimeDb(this@HSVJMainActivity)
        }
        BroadcastNotificationWatcher.start(this)

        if (intent.hasExtra("pushdata") || intent.hasExtra(Constants.PROMOTECONTENT)) {
            // Post so the initial Home fragment transaction is scheduled first.
            binding.root.post { DeeplinkHandler.handle(this, intent) }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshProfileLabel()
        loadSideMenu()
    }

    private fun hasLocalProfile(): Boolean =
        sharedPref.getFromStore(Constants.PROFILE_NAME).isNotBlank() ||
            sharedPref.getFromStore(Constants.PROFILE_MOBILE).isNotBlank()

    private fun isProfileAvailable(): Boolean =
        authRepository.isLoggedIn() || hasLocalProfile()

    private fun refreshProfileLabel() {
        lifecycleScope.launch {
            val user = authRepository.getCurrentAppUser()
            val prefName = sharedPref.getFromStore(Constants.PROFILE_NAME)
            val prefMobile = sharedPref.getFromStore(Constants.PROFILE_MOBILE)

            val displayName = when {
                user.displayName.isNotBlank() -> user.displayName
                prefName.isNotBlank() -> prefName
                user.email.isNotBlank() -> user.email
                else -> ""
            }
            val mobile = when {
                user.phone.isNotBlank() -> user.phone
                prefMobile.isNotBlank() -> prefMobile
                else -> ""
            }

            if (authRepository.isLoggedIn()) {
                if (displayName.isNotBlank()) {
                    sharedPref.addToStore(Constants.PROFILE_NAME, displayName)
                }
                if (mobile.isNotBlank()) {
                    sharedPref.addToStore(Constants.PROFILE_MOBILE, mobile)
                }
            }

            if (!isProfileAvailable() || (user.role == UserRole.GUEST && !hasLocalProfile())) {
                binding.tvDrawerProfile.text = getString(R.string.login_or_profile)
                binding.tvDrawerMobile.visibility = View.GONE
                binding.tvDrawerMobile.text = ""
            } else {
                binding.tvDrawerProfile.text =
                    displayName.ifBlank { getString(R.string.profile) }
                if (mobile.isNotBlank()) {
                    binding.tvDrawerMobile.visibility = View.VISIBLE
                    binding.tvDrawerMobile.text = mobile
                } else {
                    binding.tvDrawerMobile.visibility = View.GONE
                    binding.tvDrawerMobile.text = ""
                }
            }
        }
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            statusBarInset = statusBars.top
            navBarInset = navBars.bottom

            binding.topbar.statusBarInset.updateLayoutParams {
                height = statusBarInset
            }
            binding.fragmentContainer.setPadding(0, 0, 0, navBarInset)
            binding.drawerHeaderCard.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = drawerHeaderBaseMargin + statusBarInset
            }
            insets
        }
    }

    private fun defaultAboutUsSideItem(): SideMenuItem = SideMenuItem(
        name = "About Us",
        code = "SM0005",
        linkurl = "ALL##REDIRECT##Details##about_us",
        order = "4",
        linktype = "1"
    )

    private fun ensureAboutUsSideItem(items: MutableList<SideMenuItem>) {
        val hasAboutUs = items.any {
            it.linkurl.contains("about_us", ignoreCase = true) ||
                it.name.contains("About", ignoreCase = true)
        }
        if (!hasAboutUs) {
            items.add(defaultAboutUsSideItem())
        }
    }

    private fun ensureJapaDashboardSideItem(items: MutableList<SideMenuItem>) {
        val hasDashboard = items.any { it.linkurl.uppercase().contains("JAPADASHBOARD") }
        if (!hasDashboard) {
            items.add(configRepository.defaultJapaDashboardSideItem())
        }
    }

    private fun loadSideMenu() {
        lifecycleScope.launch {
            val user = authRepository.getCurrentAppUser()
            // loadHomeConfig already applies RoleGate (empty roles = all;
            // "superadmin" only = hidden from Admin).
            val config = configRepository.loadHomeConfig(role = user.role)
            val items = config.sideMenu.toMutableList()
            if (items.isEmpty()) {
                items.add(
                    SideMenuItem(
                        name = "JAPA",
                        code = "SM0001",
                        linkurl = "ALL##REDIRECT##JAPA",
                        order = "1",
                        linktype = "1"
                    )
                )
                items.add(defaultAboutUsSideItem())
                items.add(configRepository.defaultJapaDashboardSideItem())
            } else {
                ensureAboutUsSideItem(items)
                ensureJapaDashboardSideItem(items)
            }
            if (user.role.canManageFeeds() || user.role.canManageHomeConfig()) {
                val hasAdmin = items.any {
                    it.linkurl.contains("ADMIN", ignoreCase = true) ||
                        it.code.equals("ADMIN", true)
                }
                if (!hasAdmin) {
                    items.add(
                        SideMenuItem(
                            name = getString(R.string.admin_hub),
                            code = "ADMIN",
                            linkurl = "ALL##REDIRECT##ADMIN",
                            order = "99",
                            linktype = "1",
                            roles = "admin,superadmin"
                        )
                    )
                }
            }
            if (user.role.canManageJapaTracker() &&
                items.none { it.linkurl.uppercase().contains("JAPATRACKER") }
            ) {
                items.add(
                    SideMenuItem(
                        name = "JAPA TRACKER",
                        code = "SM0002",
                        linkurl = "ALL##REDIRECT##JAPATRACKER",
                        order = "2",
                        linktype = "1",
                        roles = "admin,superadmin"
                    )
                )
            }
            sideMenuAdapter.submit(items)
        }
    }

    fun openAdmin() {
        switchFragment(com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin.AdminHubFragment())
    }

    fun openStartJapaFlow(
        fromBanner: Boolean = false,
        bannerId: String = "",
        consumeId: String = bannerId
    ) {
        if (supportFragmentManager.findFragmentByTag(com.shreeramarchakaru.ssdyysbsklbgapp.dialog.StartJapaPhoneDialog.TAG) != null) {
            return
        }
        val startJapaId = when {
            fromBanner && bannerId.trim().isNotBlank() -> bannerId.trim()
            else -> java.util.UUID.randomUUID().toString()
        }
        com.shreeramarchakaru.ssdyysbsklbgapp.dialog.StartJapaPhoneDialog.newInstance(fromBanner = fromBanner)
            .setOnContinue {
                if (fromBanner) {
                    val id = consumeId.trim().ifBlank { bannerId.trim() }
                    if (id.isNotBlank()) {
                        com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore
                            .markConsumed(this, id)
                    }
                }
                openJapaHomeForStartJapa(startJapaId)
            }
            .show(supportFragmentManager, com.shreeramarchakaru.ssdyysbsklbgapp.dialog.StartJapaPhoneDialog.TAG)
    }

    fun switchFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) tx.addToBackStack(fragment::class.java.simpleName)
        tx.commit()
        try {
            com.shreeramarchakaru.ssdyysbsklbgapp.utils.AnalyticsHelper.logScreen(
                this,
                fragment::class.java.simpleName,
                fragment::class.java.name
            )
        } catch (_: Exception) {
        }
    }

    fun openJapaHome() {
        switchFragment(JapaHostFragment.newInstance())
    }

    fun openJapaSelectionForCategory(
        categoryId: String,
        bannerCampaignId: String? = null,
        autoStartDefaultJapa: Boolean = false,
        startJapaId: String = ""
    ) {
        switchFragment(
            JapaHostFragment.newInstanceForCategory(
                categoryId = categoryId,
                bannerCampaignId = bannerCampaignId,
                autoStartDefaultJapa = autoStartDefaultJapa,
                startJapaId = startJapaId
            )
        )
    }

  /**
     * Legacy STARTJAPA: Suryanarayan selection → new default japa → Sankalp.
     */
    fun openJapaHomeForStartJapa(startJapaId: String) {
        openJapaSelectionForCategory(
            categoryId = JapaCategoryIds.SHRI_SURYANARAYAN,
            autoStartDefaultJapa = true,
            startJapaId = startJapaId
        )
    }

    fun openJapaFromDeepLink(linkUrl: String) {
        val route = JapaDeeplinkRouter.parseRedirect(linkUrl) ?: return
        openJapaSelectionForCategory(
            categoryId = route.categoryId,
            bannerCampaignId = route.bannerCampaignId
        )
    }

    override fun onJapaHeaderTitleCount(title: String) {
        onFragmentInteraction(HeaderTypes.TITLECNT, title, "")
    }

    override fun onJapaHeaderBackTitle(title: String) {
        onFragmentInteraction(HeaderTypes.ARROWTITLE, title, "")
    }

    override fun showJapaIncrementPicker(onSelected: (Int) -> Unit) {
        com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings.ChangeIncrementDialogFragment(onSelected)
            .show(supportFragmentManager, "ChangeIncrement")
    }

    override fun maybeShowForceStartSubmitAfterJapa(
        japaCount: Int,
        isTrackedJapa: Boolean,
        onContinue: () -> Unit
    ) {
        val active = isTrackedJapa &&
            com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa.ForceStartJapaStore.isActive(this)
        if (!active) {
            onContinue()
            return
        }
        com.shreeramarchakaru.ssdyysbsklbgapp.dialog.ForceStartJapaSubmitDialog
            .newInstance(japaCount)
            .setOnDone { onContinue() }
            .show(supportFragmentManager, com.shreeramarchakaru.ssdyysbsklbgapp.dialog.ForceStartJapaSubmitDialog.TAG)
    }

    fun openJapaTracker() {
        startActivity(Intent(this, MainJapaTrackerActivity::class.java))
    }

    fun openJapaDashboard() {
        switchFragment(com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa.JapaDashboardFragment.newInstance())
    }

    fun openPushInbox() {
        switchFragment(PushInboxFragment())
    }

    fun openProfile() {
        onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.profile), "")
        switchFragment(SettingsFragment())
    }

    fun openWebView(title: String, url: String) {
        switchFragment(WebViewFragment.newInstance(title, url))
    }

    fun openPdf(title: String, url: String) {
        switchFragment(PdfReaderFragment.newInstance(title, url))
    }

    fun openVideoPlayer(title: String, url: String) {
        switchFragment(VideoPlayerFragment.newInstance(title, url))
    }

    override fun onFragmentInteraction(aType: Int) {}

    override fun onFragmentInteraction(aType: HeaderTypes, aTitle: String?, aCount: String) {
        applyHeader(aType, aTitle)
    }

    private fun applyHeader(aType: HeaderTypes, aTitle: String?) {
        val topbar = binding.topbar
        val primary = ContextCompat.getColor(this, R.color.primary_color)
        val statusYellow = ContextCompat.getColor(this, R.color.sunflower_yellow)
        when (aType) {
            HeaderTypes.ALLIMAGES, HeaderTypes.ONLYIMAGE -> {
                setHomeOverlayMode(true)
                topbar.statusBarInset.setBackgroundColor(statusYellow)
                topbar.toolbar.setBackgroundColor(Color.TRANSPARENT)
                topbar.ivBack.visibility = View.GONE
                topbar.ivMenu.visibility = View.VISIBLE
                topbar.ivNotification.visibility = View.VISIBLE
                topbar.ivProfile.visibility = View.VISIBLE
                topbar.ivHistory.visibility = View.GONE
                topbar.tvTitle.visibility = View.GONE
                topbar.tvTitle.text = aTitle ?: getString(R.string.app_name)
            }
            HeaderTypes.TITLECNT -> {
                setHomeOverlayMode(false)
                topbar.statusBarInset.setBackgroundColor(primary)
                topbar.toolbar.setBackgroundColor(primary)
                topbar.ivBack.visibility = View.VISIBLE
                topbar.ivMenu.visibility = View.GONE
                topbar.ivNotification.visibility = View.GONE
                topbar.ivProfile.visibility = View.GONE
                topbar.ivHistory.visibility = View.VISIBLE
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle
            }
            HeaderTypes.ARROWTITLE, HeaderTypes.ONLYTITLE, HeaderTypes.REDARROW -> {
                setHomeOverlayMode(false)
                topbar.statusBarInset.setBackgroundColor(primary)
                topbar.toolbar.setBackgroundColor(primary)
                topbar.ivBack.visibility = View.VISIBLE
                topbar.ivMenu.visibility = View.GONE
                topbar.ivNotification.visibility = View.GONE
                topbar.ivProfile.visibility = View.GONE
                topbar.ivHistory.visibility = View.INVISIBLE
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle
            }
            else -> {
                setHomeOverlayMode(false)
                topbar.statusBarInset.setBackgroundColor(primary)
                topbar.toolbar.setBackgroundColor(primary)
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle ?: getString(R.string.app_name)
            }
        }
    }

    /**
     * Home: fragment under transparent toolbar (full bleed under status+toolbar chrome).
     * Other pages: fragment directly below topbar (status inset + 56dp content).
     */
    private fun setHomeOverlayMode(overlay: Boolean) {
        val params = binding.fragmentContainer.layoutParams as ConstraintLayout.LayoutParams
        if (overlay) {
            params.topToBottom = ConstraintLayout.LayoutParams.UNSET
            params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
        } else {
            params.topToTop = ConstraintLayout.LayoutParams.UNSET
            params.topToBottom = R.id.topbar
        }
        binding.fragmentContainer.layoutParams = params
        binding.fragmentContainer.setPadding(0, 0, 0, navBarInset)
        binding.topbar.root.bringToFront()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.ivProfile, R.id.llDrawerProfile -> {
                binding.drawerLayout.closeDrawers()
                if (isProfileAvailable()) {
                    openProfile()
                } else {
                    startActivity(Intent(this, LoginActivity::class.java))
                }
            }
            R.id.ivNotification -> openPushInbox()
            R.id.ivHistory -> {
                val host = supportFragmentManager.findFragmentById(R.id.fragment_container)
                (host as? JapaHostFragment)?.navigateToHistory()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeeplinkHandler.handle(this, intent)
    }

    override fun showLogoutPopUp() {
        showMessageDialog(
            android.R.drawable.ic_lock_power_off,
            getString(R.string.confirmation),
            getString(R.string.ayswtlya),
            -1,
            getString(R.string.yes),
            getString(R.string.no),
            object : IDialogCallbacks {
                override fun onOK(aRequestId: Int, `object`: Any?) {
                    lifecycleScope.launch {
                        authRepository.signOut()
                        sharedPref.removeValue(Constants.PROFILE_NAME)
                        sharedPref.removeValue(Constants.PROFILE_MOBILE)
                        refreshProfileLabel()
                        launchLoginActivity()
                    }
                }

                override fun onCancel(aRequestId: Int, `object`: Any?) {}
            },
            null,
            false
        )
    }

    fun showMessageDialog(
        aDrawableId: Int,
        aTitle: String?,
        aMessage: String?,
        aRequestId: Int,
        aPositiveBut: String?,
        aNegativeBut: String?,
        aCallbacks: IDialogCallbacks?,
        `object`: Any?,
        isSpannable: Boolean
    ) {
        try {
            MessageDialog.newInstance(Bundle().apply {
                putInt("drawableId", aDrawableId)
                putString("title", aTitle)
                putString("message", aMessage)
                putInt("requestId", aRequestId)
                putString("positiveBut", aPositiveBut)
                putString("negativeBut", aNegativeBut)
                putBoolean("isSpannable", isSpannable)
            }).apply {
                setIDialogListener(aCallbacks)
                `object`?.let { setObject(it) }
                show(supportFragmentManager, this::class.java.name)
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    override fun onOK(aRequestId: Int, `object`: Any?) {}
    override fun onCancel(aRequestId: Int, `object`: Any?) {}

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.drawerLayout.isOpen) {
            binding.drawerLayout.closeDrawers()
            return
        }
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    companion object {
        /** Seeded default japa template id for STARTJAPA → new japa path. */
        const val BANNER_FLOW_JAPA_ID = 1L
    }
}
