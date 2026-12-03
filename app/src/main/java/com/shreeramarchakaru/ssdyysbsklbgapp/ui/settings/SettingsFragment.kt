package com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.HSVJMainActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentSettingsBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.auth.LoginActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.common.LanguageSelectionDialogFragment

class SettingsFragment : Fragment() {

    private lateinit var binding: FragmentSettingsBinding
    private lateinit var viewModel: SettingsViewModel

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) viewModel.saveLocalProfilePhoto(uri)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_settings,
            container,
            false
        )
        viewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = this
        observeViewModel()
        setupClickListeners()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfile()
        try {
            com.shreeramarchakaru.ssdyysbsklbgapp.utils.AnalyticsHelper.logScreen(
                requireContext(),
                "Profile",
                this::class.java.name
            )
        } catch (_: Exception) {
        }
    }

    private fun observeViewModel() {
        viewModel.logoutSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                SharedPref.getInstance(requireContext()).apply {
                    removeValue(Constants.PROFILE_NAME)
                    removeValue(Constants.PROFILE_MOBILE)
                }
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finish()
            }
        }
        viewModel.showIncrementDialog.observe(viewLifecycleOwner) { show ->
            if (show) showIncrementDialog()
        }
        viewModel.showLanguageDialog.observe(viewLifecycleOwner) { show ->
            if (show) showLanguageDialog()
        }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.photoPath.observe(viewLifecycleOwner) { path ->
            if (path.isNullOrBlank()) {
                binding.ivProfile.setImageResource(R.drawable.ic_person)
            } else {
                Glide.with(binding.ivProfile)
                    .load(java.io.File(path))
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .into(binding.ivProfile)
            }
        }
        viewModel.canAccessAdmin.observe(viewLifecycleOwner) { canAccess ->
            binding.cardAdmin.visibility = if (canAccess) View.VISIBLE else View.GONE
        }
        viewModel.uploading.observe(viewLifecycleOwner) { uploading ->
            binding.flProfilePhoto.isEnabled = uploading != true
        }
    }

    private fun setupClickListeners() {
        binding.btnChangeIncrement.setOnClickListener {
            viewModel.onChangeIncrementClicked()
        }
        binding.btnChangeLanguage.setOnClickListener {
            viewModel.onChangeLanguageClicked()
        }
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }
        binding.flProfilePhoto.setOnClickListener {
            pickImage.launch("image/*")
        }
        binding.btnAdmin.setOnClickListener {
            (activity as? HSVJMainActivity)?.openAdmin()
        }
    }

    private fun showIncrementDialog() {
        ChangeIncrementDialogFragment { increment ->
            viewModel.updateJapaIncrement(increment)
        }.show(parentFragmentManager, "IncrementDialog")
        viewModel.onIncrementDialogShown()
    }

    private fun showLanguageDialog() {
        LanguageSelectionDialogFragment { languageCode ->
            viewModel.updateLanguage(languageCode)
            Toast.makeText(context, getString(R.string.language_changed), Toast.LENGTH_SHORT).show()
        }.show(parentFragmentManager, "LanguageDialog")
        viewModel.onLanguageDialogShown()
    }
}
