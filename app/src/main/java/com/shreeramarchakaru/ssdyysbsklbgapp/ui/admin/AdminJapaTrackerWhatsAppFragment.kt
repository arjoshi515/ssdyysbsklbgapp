package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.JapaTrackerConfigRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.JapaTrackerWhatsAppConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminJapaTrackerWhatsappBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminJapaTrackerWhatsAppFragment : BaseFragment() {

    private var _binding: FragmentAdminJapaTrackerWhatsappBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy {
        JapaTrackerConfigRepository(requireContext().applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminJapaTrackerWhatsappBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            getString(R.string.manage_japa_tracker_whatsapp),
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.etMessageTemplate.setText(JapaTrackerWhatsAppConfig.DEFAULT_TEMPLATE)
        binding.etListMessageTemplate.setText(JapaTrackerWhatsAppConfig.DEFAULT_LIST_TEMPLATE)
        binding.etAutoRedirect.setText(
            AdminSuggestFields.displayTf(requireContext(), "F")
        )
        binding.btnSave.setOnClickListener { save() }
        loadConfig()
    }

    private fun loadConfig() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val cfg = repo.loadWhatsAppConfig()
                binding.etMessageTemplate.setText(cfg.messageTemplate)
                binding.etListMessageTemplate.setText(cfg.listMessageTemplate)
                binding.etAutoRedirect.setText(
                    AdminSuggestFields.displayTf(
                        requireContext(),
                        if (cfg.autoRedirectAfterSave) "T" else "F"
                    )
                )
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun save() {
        val template = binding.etMessageTemplate.text?.toString().orEmpty().trim()
        val listTemplate = binding.etListMessageTemplate.text?.toString().orEmpty().trim()
        if (template.isEmpty()) {
            Toast.makeText(requireContext(), R.string.japa_tracker_whatsapp_template_after_save, Toast.LENGTH_SHORT).show()
            return
        }
        if (listTemplate.isEmpty()) {
            Toast.makeText(requireContext(), R.string.japa_tracker_whatsapp_template_list, Toast.LENGTH_SHORT).show()
            return
        }
        val auto = AdminSuggestFields.storedTf(binding.etAutoRedirect.text?.toString().orEmpty()) == "T"
        binding.btnSave.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.saveWhatsAppConfig(
                    JapaTrackerWhatsAppConfig(
                        messageTemplate = template,
                        listMessageTemplate = listTemplate,
                        autoRedirectAfterSave = auto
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}