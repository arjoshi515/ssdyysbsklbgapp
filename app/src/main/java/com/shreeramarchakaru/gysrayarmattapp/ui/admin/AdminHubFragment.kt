package com.shreeramarchakaru.gysrayarmattapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.HSVJMainActivity
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AuthRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.UserRole
import com.shreeramarchakaru.gysrayarmattapp.databinding.FragmentAdminHubBinding
import kotlinx.coroutines.launch

class AdminHubFragment : BaseFragment() {

    private var _binding: FragmentAdminHubBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminHubBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.admin_hub), "")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            val user = AuthRepository.getInstance(requireContext()).getCurrentAppUser()
            val role = user.role
            if (!role.canManageFeeds() && !role.canManageHomeConfig()) {
                Toast.makeText(requireContext(), R.string.admin_only, Toast.LENGTH_LONG).show()
                parentFragmentManager.popBackStack()
                return@launch
            }
            buildActions(role)
        }
    }

    private fun buildActions(role: UserRole) {
        val host = activity as? HSVJMainActivity ?: return
        binding.llAdminActions.removeAllViews()

        fun add(label: Int, open: () -> Unit) {
            val btn = MaterialButton(requireContext()).apply {
                text = getString(label)
                setOnClickListener { open() }
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (8 * resources.displayMetrics.density).toInt()
                }
            }
            binding.llAdminActions.addView(btn)
        }

        // Super Admin tools (including Force update)
        if (role.canManageHomeConfig()) {
            add(R.string.manage_users) {
                host.switchFragment(AdminUsersFragment())
            }
            add(R.string.manage_hero) {
                host.switchFragment(AdminHeroFragment())
            }
            add(R.string.manage_banners) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_BANNERS))
            }
            add(R.string.manage_quick_menu) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_QUICK))
            }
            add(R.string.manage_side_menu) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_SIDE))
            }
            add(R.string.manage_popup) {
                host.switchFragment(AdminPopupFragment())
            }
            add(R.string.manage_force_update) {
                host.switchFragment(AdminForceUpdateFragment())
            }
        }
        if (role.canEnqueuePush()) {
            add(R.string.manage_push) {
                host.switchFragment(AdminPushFragment())
            }
            add(R.string.manage_inbox) {
                host.switchFragment(AdminInboxFragment())
            }
        }
        if (role.canManageFeeds()) {
            add(R.string.manage_feeds) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_FEEDS))
            }
        }
        if (role.canManageEvents()) {
            add(R.string.manage_events) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_EVENTS))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.admin_hub), "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
