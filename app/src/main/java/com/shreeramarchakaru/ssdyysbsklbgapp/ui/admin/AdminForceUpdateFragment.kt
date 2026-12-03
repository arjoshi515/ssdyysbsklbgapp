package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.BuildConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUpdateConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminForceUpdateBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminForceUpdateFragment : BaseFragment() {

    private var _binding: FragmentAdminForceUpdateBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminForceUpdateBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_force_update), "")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvVersionHint.text = getString(
            R.string.force_update_current_version,
            BuildConfig.VERSION_CODE,
            BuildConfig.VERSION_NAME
        )
        binding.etTitle.setText(getString(R.string.new_version_available))
        binding.etButtonText.setText(getString(R.string.update_now))
        binding.etSkipText.setText(getString(R.string.update_later))
        binding.btnSave.setOnClickListener { save() }
        loadConfig()
    }

    private fun loadConfig() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val cfg = repo.loadAppUpdateConfig()
                val current = BuildConfig.VERSION_CODE.toLong()
                // Default new configs so dialog can actually appear on this build
                val displayMin = if (cfg.minVersionCode <= current) current + 1 else cfg.minVersionCode
                binding.etMinVersionCode.setText(displayMin.toString())
                binding.etForceUpdate.setText(if (cfg.forceUpdate) "T" else "F")
                if (cfg.title.isNotBlank()) binding.etTitle.setText(cfg.title)
                if (cfg.description.isNotBlank()) binding.etDescription.setText(cfg.description)
                if (cfg.buttonText.isNotBlank()) binding.etButtonText.setText(cfg.buttonText)
                if (cfg.skipButtonText.isNotBlank()) binding.etSkipText.setText(cfg.skipButtonText)
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(
                    requireContext(),
                    e.message ?: getString(R.string.admin_only),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun save() {
        var minCode = binding.etMinVersionCode.text?.toString()?.trim()?.toLongOrNull()
        if (minCode == null || minCode < 1) {
            Toast.makeText(requireContext(), R.string.invalid_min_version, Toast.LENGTH_SHORT).show()
            return
        }
        val forceRaw = binding.etForceUpdate.text?.toString()?.trim().orEmpty()
        val force = forceRaw.equals("T", true) || forceRaw.equals("true", true) || forceRaw == "1"
        val current = BuildConfig.VERSION_CODE.toLong()
        if (minCode <= current) {
            minCode = current + 1
            binding.etMinVersionCode.setText(minCode.toString())
            Toast.makeText(
                requireContext(),
                getString(R.string.force_update_min_bumped, minCode),
                Toast.LENGTH_LONG
            ).show()
        }
        binding.btnSave.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.saveAppUpdateConfig(
                    AppUpdateConfig(
                        minVersionCode = minCode,
                        forceUpdate = force,
                        title = binding.etTitle.text?.toString()?.trim().orEmpty(),
                        description = binding.etDescription.text?.toString()?.trim().orEmpty(),
                        buttonText = binding.etButtonText.text?.toString()?.trim().orEmpty(),
                        skipButtonText = binding.etSkipText.text?.toString()?.trim().orEmpty()
                    )
                )
                Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSave.isEnabled = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_force_update), "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
