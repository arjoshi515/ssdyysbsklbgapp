package com.example.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app.callbacks.IDialogCallbacks
import com.example.app.common.SharedPref
import com.example.app.constants.Constants
import com.example.app.constants.HeaderTypes
import com.example.app.data.firebase.AuthRepository
import com.example.app.data.firebase.HomeConfigRepository
import com.example.app.data.models.firebase.SideMenuItem
import com.example.app.data.models.firebase.UserRole
import com.example.app.databinding.ActivityHsvjMainBinding
import com.example.app.dialog.MessageDialog
import com.example.app.ui.auth.LoginActivity
import com.example.app.ui.home.adapter.SideMenuAdapter
import com.example.app.ui.inbox.PushInboxFragment
import com.example.app.ui.japa.JapaHostFragment
import com.example.app.ui.japatracker.MainJapaTrackerActivity
import com.example.app.ui.settings.SettingsFragment
import com.example.app.ui.web.PdfReaderFragment
import com.example.app.ui.web.WebViewFragment
import com.example.app.utils.LogUtils
import com.google.gson.Gson
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Single-activity shell: drawer + overlay top bar + FragmentTransaction child switching.
 * Japa feature is hosted via [JapaHostFragment] (NavHost inside). No bottom navigation.
 */
class HSVJMainActivity : BaseActivity(), BaseFragment.OnFragmentInteractionListener,
    View.OnClickListener, IDialogCallbacks {

    private lateinit var binding: ActivityHsvjMainBinding
    private lateinit var sideMenuAdapter: SideMenuAdapter
    private lateinit var authRepository: AuthRepository
    private lateinit var configRepository: HomeConfigRepository
    private lateinit var sharedPref: SharedPref

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHsvjMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authRepository = AuthRepository.getInstance(this)
        configRepository = HomeConfigRepository(this)
        sharedPref = SharedPref.getInstance(this)

        binding.topbar.ivMenu.setOnClickListener { binding.drawerLayout.open() }
        binding.topbar.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.topbar.ivNotification.setOnClickListener(this)
        binding.topbar.ivProfile.setOnClickListener(this)
        binding.topbar.ivHistory.setOnClickListener(this)
        binding.llDrawerProfile.setOnClickListener(this)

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

        if (intent.hasExtra("pushdata") || intent.hasExtra(Constants.PROMOTECONTENT)) {
            onNewIntent(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshProfileLabel()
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

    private fun loadSideMenu() {
        lifecycleScope.launch {
            val config = configRepository.loadHomeConfig()
            val items = config.sideMenu.ifEmpty {
                listOf(
                    SideMenuItem(
                        name = "JAPA",
                        code = "SM0001",
                        linkurl = "ALL##REDIRECT##JAPA",
                        order = "1",
                        linktype = "1"
                    )
                )
            }
            sideMenuAdapter.submit(items)
        }
    }

    fun switchFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) tx.addToBackStack(fragment::class.java.simpleName)
        tx.commit()
    }

    fun openJapaHome() {
        switchFragment(JapaHostFragment())
    }

    fun openJapaTracker() {
        startActivity(Intent(this, MainJapaTrackerActivity::class.java))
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

    override fun onFragmentInteraction(aType: Int) {}

    override fun onFragmentInteraction(aType: HeaderTypes, aTitle: String?, aCount: String) {
        applyHeader(aType, aTitle)
    }

    private fun toolbarHeight(): Int {
        val tv = TypedValue()
        return if (theme.resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            TypedValue.complexToDimensionPixelSize(tv.data, resources.displayMetrics)
        } else {
            resources.getDimensionPixelSize(R.dimen.spacing_large) * 3
        }
    }

    private fun applyHeader(aType: HeaderTypes, aTitle: String?) {
        val topbar = binding.topbar
        when (aType) {
            HeaderTypes.ALLIMAGES, HeaderTypes.ONLYIMAGE -> {
                topbar.toolbar.setBackgroundColor(Color.TRANSPARENT)
                binding.fragmentContainer.setPadding(0, 0, 0, 0)
                topbar.ivBack.visibility = View.GONE
                topbar.ivMenu.visibility = View.VISIBLE
                topbar.ivNotification.visibility = View.VISIBLE
                topbar.ivProfile.visibility = View.VISIBLE
                topbar.ivHistory.visibility = View.GONE
                topbar.tvTitle.visibility = View.GONE
                topbar.tvTitle.text = aTitle ?: getString(R.string.app_name)
            }
            HeaderTypes.TITLECNT -> {
                topbar.toolbar.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.primary_color)
                )
                binding.fragmentContainer.setPadding(0, toolbarHeight(), 0, 0)
                topbar.ivBack.visibility = View.VISIBLE
                topbar.ivMenu.visibility = View.GONE
                topbar.ivNotification.visibility = View.GONE
                topbar.ivProfile.visibility = View.GONE
                topbar.ivHistory.visibility = View.VISIBLE
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle
            }
            HeaderTypes.ARROWTITLE, HeaderTypes.ONLYTITLE, HeaderTypes.REDARROW -> {
                topbar.toolbar.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.primary_color)
                )
                binding.fragmentContainer.setPadding(0, toolbarHeight(), 0, 0)
                topbar.ivBack.visibility = View.VISIBLE
                topbar.ivMenu.visibility = View.GONE
                topbar.ivNotification.visibility = View.GONE
                topbar.ivProfile.visibility = View.GONE
                topbar.ivHistory.visibility = View.GONE
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle
            }
            else -> {
                topbar.toolbar.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.primary_color)
                )
                binding.fragmentContainer.setPadding(0, toolbarHeight(), 0, 0)
                topbar.tvTitle.visibility = View.VISIBLE
                topbar.tvTitle.text = aTitle ?: getString(R.string.app_name)
            }
        }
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
            R.drawable.ic_gayatri_mantra,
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
}
