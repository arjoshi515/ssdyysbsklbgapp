package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentJapaHostBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.base.JapaBaseFragment

class JapaHostFragment : JapaBaseFragment() {

    private var _binding: FragmentJapaHostBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJapaHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHost =
            childFragmentManager.findFragmentById(R.id.japa_nav_host) as? NavHostFragment
        val navController = navHost?.navController ?: return

        if (savedInstanceState == null) {
            val categoryId = arguments?.getString(ARG_CATEGORY_ID).orEmpty()
            val bannerId = arguments?.getString(ARG_BANNER_CAMPAIGN_ID)
            if (categoryId.isNotBlank()) {
                navController.navigate(
                    R.id.japaSelectionFragment,
                    bundleOf(
                        "categoryId" to categoryId,
                        "bannerCampaignId" to bannerId
                    )
                )
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.japaCategoryFragment, R.id.japaSelectionFragment, R.id.japaFragment -> {
                    shellHost?.onJapaHeaderTitleCount(getString(R.string.japa))
                }
                else -> {
                    shellHost?.onJapaHeaderBackTitle(
                        destination.label?.toString() ?: getString(R.string.japa)
                    )
                }
            }
        }
        shellHost?.onJapaHeaderTitleCount(getString(R.string.japa))
    }

    fun consumeAutoStartDefaultJapa(): String? {
        val args = arguments ?: return null
        if (!args.getBoolean(ARG_AUTO_START_DEFAULT_JAPA, false)) return null
        args.putBoolean(ARG_AUTO_START_DEFAULT_JAPA, false)
        val id = args.getString(ARG_START_JAPA_ID).orEmpty().trim()
        return id.ifBlank { java.util.UUID.randomUUID().toString() }
    }

    override fun onResume() {
        super.onResume()
        val navHost =
            childFragmentManager.findFragmentById(R.id.japa_nav_host) as? NavHostFragment
        val dest = navHost?.navController?.currentDestination
        if (dest?.id == R.id.japaCategoryFragment ||
            dest?.id == R.id.japaSelectionFragment ||
            dest?.id == R.id.japaFragment ||
            dest == null
        ) {
            shellHost?.onJapaHeaderTitleCount(getString(R.string.japa))
        }
    }

    fun navigateToHistory() {
        val navHost =
            childFragmentManager.findFragmentById(R.id.japa_nav_host) as? NavHostFragment
        navHost?.navController?.navigate(R.id.historyFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_AUTO_START_DEFAULT_JAPA = "auto_start_default_japa"
        const val ARG_START_JAPA_ID = "start_japa_id"
        const val ARG_CATEGORY_ID = "category_id"
        const val ARG_BANNER_CAMPAIGN_ID = "banner_campaign_id"

        fun newInstance(): JapaHostFragment = JapaHostFragment()

        fun newInstanceForCategory(
            categoryId: String,
            bannerCampaignId: String? = null,
            autoStartDefaultJapa: Boolean = false,
            startJapaId: String = ""
        ): JapaHostFragment {
            return JapaHostFragment().apply {
                arguments = bundleOf(
                    ARG_CATEGORY_ID to categoryId,
                    ARG_BANNER_CAMPAIGN_ID to bannerCampaignId,
                    ARG_AUTO_START_DEFAULT_JAPA to autoStartDefaultJapa,
                    ARG_START_JAPA_ID to startJapaId
                )
            }
        }

        fun newInstanceForStartJapa(
            startJapaId: String,
            categoryId: String = JapaCategoryIds.SHRI_SURYANARAYAN
        ): JapaHostFragment = newInstanceForCategory(
            categoryId = categoryId,
            autoStartDefaultJapa = true,
            startJapaId = startJapaId
        )
    }
}