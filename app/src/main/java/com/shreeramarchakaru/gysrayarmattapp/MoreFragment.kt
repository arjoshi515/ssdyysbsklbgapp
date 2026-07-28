package com.shreeramarchakaru.gysrayarmattapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AuthRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.UserRole
import kotlinx.coroutines.launch

/** Lightweight profile / login status fragment. */
class MoreFragment : BaseFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val tv = TextView(requireContext()).apply {
            setPadding(48, 48, 48, 48)
            textSize = 16f
            text = getString(R.string.login_or_profile)
        }
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, getString(R.string.profile), "")
        return tv
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            val user = AuthRepository.getInstance(requireContext()).getCurrentAppUser()
            (view as TextView).text = if (user.role == UserRole.GUEST) {
                getString(R.string.login_or_profile)
            } else {
                "${user.displayName}\n${user.email}\n${user.role.claimValue}"
            }
        }
    }
}
