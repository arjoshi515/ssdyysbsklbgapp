package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.HSVJMainActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminHubBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa.ParticipantJapaListFragment
import kotlinx.coroutines.launch

class AdminHubFragment : BaseFragment() {

    private var _binding: FragmentAdminHubBinding? = null
    private val binding get() = _binding!!
    private val exportViewModel: AdminKotiParticipantsExportViewModel by viewModels()
    private var downloadXlsxButton: MaterialButton? = null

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
        exportViewModel.isExporting.observe(viewLifecycleOwner) { exporting ->
            val busy = exporting == true
            binding.progressExport.visibility = if (busy) View.VISIBLE else View.GONE
            downloadXlsxButton?.isEnabled = !busy
        }
        exportViewModel.exportReady.observe(viewLifecycleOwner) { event ->
            event ?: return@observe
            Toast.makeText(
                requireContext(),
                getString(R.string.koti_participants_export_success, event.displayPath),
                Toast.LENGTH_LONG
            ).show()
            shareXlsx(event)
            exportViewModel.clearEvents()
        }
        exportViewModel.errorRes.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_LONG).show()
                exportViewModel.clearEvents()
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val user = AuthRepository.getInstance(requireContext()).getCurrentAppUser()
            val role = user.role
            if (!role.hasAdminHubAccess()) {
                Toast.makeText(requireContext(), R.string.admin_only, Toast.LENGTH_LONG).show()
                parentFragmentManager.popBackStack()
                return@launch
            }
            buildActions(role)
        }
    }

    private fun shareXlsx(event: AdminKotiParticipantsExportViewModel.ExportReadyEvent) {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, event.shareUri)
            putExtra(Intent.EXTRA_SUBJECT, event.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(share, getString(R.string.koti_participants_share_xlsx)))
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
            add(R.string.manage_koti_japa) {
                host.switchFragment(ParticipantJapaListFragment())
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
        if (role.canManageJapaTracker()) {
            add(R.string.manage_japa_tracker_whatsapp) {
                host.switchFragment(AdminJapaTrackerWhatsAppFragment())
            }
            add(R.string.manage_japa_dashboard) {
                host.switchFragment(AdminJapaDashboardFragment())
            }
            downloadXlsxButton = MaterialButton(requireContext()).apply {
                text = getString(R.string.koti_participants_download_xlsx)
                isEnabled = exportViewModel.isExporting.value != true
                setOnClickListener { exportViewModel.exportParticipantsXlsx() }
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (8 * resources.displayMetrics.density).toInt()
                }
            }
            binding.llAdminActions.addView(downloadXlsxButton)
        }
        if (role.canManageJapaCategories()) {
            add(R.string.manage_japa_categories) {
                host.switchFragment(AdminJapaCategoriesFragment())
            }
        }
        if (role.canManageFeeds()) {
            add(R.string.manage_feeds) {
                host.switchFragment(AdminListFragment.newInstance(AdminListFragment.TYPE_FEEDS))
            }
            add(R.string.manage_feed_image_upload) {
                host.switchFragment(AdminFeedImageUploadFragment())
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
        downloadXlsxButton = null
        _binding = null
    }
}
