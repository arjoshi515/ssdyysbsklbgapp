package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaDashboardPlacement
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminJapaDashboardBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminJapaDashboardFragment : BaseFragment() {

    private var _binding: FragmentAdminJapaDashboardBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminJapaDashboardBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            getString(R.string.manage_japa_dashboard),
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tfLabels = AdminSuggestFields.tfLabels(requireContext())
        binding.etShowOnHome.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, tfLabels)
        )
        binding.etShowOnHome.threshold = 0
        binding.etShowOnHome.setOnClickListener { binding.etShowOnHome.showDropDown() }
        binding.btnSave.setOnClickListener { save() }
        loadPlacement()
    }

    private fun loadPlacement() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val placement = repo.loadJapaDashboardPlacement()
                binding.etShowOnHome.setText(
                    AdminSuggestFields.displayTf(
                        requireContext(),
                        if (placement.showOnHome) "T" else "F"
                    ),
                    false
                )
                binding.etRoles.setText(placement.roles)
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun save() {
        val showOnHome = AdminSuggestFields.storedTf(binding.etShowOnHome.text?.toString().orEmpty()) == "T"
        val placement = JapaDashboardPlacement(
            showOnHome = showOnHome,
            roles = binding.etRoles.text?.toString().orEmpty().trim()
        )
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.saveJapaDashboardPlacement(placement)
                Toast.makeText(requireContext(), R.string.save_changes, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message ?: getString(R.string.save_failed), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}