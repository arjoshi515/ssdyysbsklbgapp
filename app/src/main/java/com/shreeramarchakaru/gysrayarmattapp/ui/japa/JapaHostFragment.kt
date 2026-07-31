package com.shreeramarchakaru.gysrayarmattapp.ui.japa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.NavHostFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.databinding.FragmentJapaHostBinding

/**
 * Hosts the existing Japa Navigation graph (selection → sankalp → japa → history)
 * inside the HSVJ single-activity shell. No bottom navigation.
 */
class JapaHostFragment : com.shreeramarchakaru.gysrayarmattapp.BaseFragment() {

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
        navHost?.navController?.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.japaSelectionFragment -> {
                    mListener?.onFragmentInteraction(
                        HeaderTypes.TITLECNT,
                        getString(R.string.japa),
                        ""
                    )
                }
                else -> {
                    mListener?.onFragmentInteraction(
                        HeaderTypes.ARROWTITLE,
                        destination.label?.toString() ?: getString(R.string.japa),
                        ""
                    )
                }
            }
        }
        mListener?.onFragmentInteraction(HeaderTypes.TITLECNT, getString(R.string.japa), "")
    }

    /**
     * One-shot: true once for banner flow so selection can auto-start a new Gayatri → Sankalp.
     */
    fun consumeAutoStartBannerGayatri(): Boolean {
        val args = arguments ?: return false
        if (!args.getBoolean(ARG_AUTO_START_BANNER_GAYATRI, false)) return false
        args.putBoolean(ARG_AUTO_START_BANNER_GAYATRI, false)
        return true
    }

    override fun onResume() {
        super.onResume()
        val navHost =
            childFragmentManager.findFragmentById(R.id.japa_nav_host) as? NavHostFragment
        val dest = navHost?.navController?.currentDestination
        if (dest?.id == R.id.japaSelectionFragment || dest == null) {
            mListener?.onFragmentInteraction(HeaderTypes.TITLECNT, getString(R.string.japa), "")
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
        const val ARG_AUTO_START_BANNER_GAYATRI = "auto_start_banner_gayatri"

        fun newInstanceForBannerGayatri(): JapaHostFragment {
            return JapaHostFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_AUTO_START_BANNER_GAYATRI, true)
                }
            }
        }
    }
}
