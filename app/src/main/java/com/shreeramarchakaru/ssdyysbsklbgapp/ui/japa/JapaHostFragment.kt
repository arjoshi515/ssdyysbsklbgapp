package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.NavHostFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentJapaHostBinding

/**
 * Hosts the existing Japa Navigation graph (selection → sankalp → japa → history)
 * inside the HSVJ single-activity shell. No bottom navigation.
 */
class JapaHostFragment : com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment() {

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
     * One-shot: STARTJAPA auto-start. Returns the unique session id, or null if not this path.
     */
    fun consumeAutoStartGayatri(): String? {
        val args = arguments ?: return null
        if (!args.getBoolean(ARG_AUTO_START_GAYATRI, false)) return null
        args.putBoolean(ARG_AUTO_START_GAYATRI, false)
        val id = args.getString(ARG_START_JAPA_ID).orEmpty().trim()
        return id.ifBlank { java.util.UUID.randomUUID().toString() }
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
        const val ARG_AUTO_START_GAYATRI = "auto_start_gayatri"
        const val ARG_START_JAPA_ID = "start_japa_id"

        fun newInstanceForStartJapa(startJapaId: String): JapaHostFragment {
            return JapaHostFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_AUTO_START_GAYATRI, true)
                    putString(ARG_START_JAPA_ID, startJapaId)
                }
            }
        }
    }
}
