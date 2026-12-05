package com.shreeramarchakaru.ssdyysbsklbgapp.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa.ForceStartJapaStore
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaFirebaseRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogStartJapaPhoneBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.Utils
import kotlinx.coroutines.launch

/**
 * Non-dismissible until phone is submitted. Looks up participant in RTDB.
 */
class StartJapaPhoneDialog : DialogFragment() {

    private var _binding: DialogStartJapaPhoneBinding? = null
    private val binding get() = _binding!!
    private var onContinue: (() -> Unit)? = null

    fun setOnContinue(block: () -> Unit): StartJapaPhoneDialog {
        onContinue = block
        return this
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setCanceledOnTouchOutside(false)
            setCancelable(false)
            setOnKeyListener { _, keyCode, _ -> keyCode == android.view.KeyEvent.KEYCODE_BACK }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogStartJapaPhoneBinding.inflate(inflater, container, false)
        val prefPhone = SharedPref.getInstance(requireContext())
            .getFromStore(Constants.PROFILE_MOBILE)
        if (prefPhone.isNotBlank()) {
            binding.etPhone.setText(prefPhone)
        }
        binding.tvNote.setText(Utils.fromHtml(getString(R.string.start_japa_phone_hint)))
        binding.btnContinue.setOnClickListener { submit() }
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun submit() {
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 10) {
            Toast.makeText(requireContext(), R.string.invalid_mobile, Toast.LENGTH_SHORT).show()
            return
        }
        binding.progress.visibility = View.VISIBLE
        binding.btnContinue.isEnabled = false

        lifecycleScope.launch {
            try {
                val repo = KotiJapaFirebaseRepository.getInstance(requireContext())
                val entity = repo.findByPhone(phone)
                val match = entity?.let { Record.fromEntity(it) }

                if (!isAdded) return@launch
                ForceStartJapaStore.save(
                    requireContext(),
                    phone = phone,
                    record = match,
                    rawSearchJson = entity?.regNo.orEmpty()
                )
                SharedPref.getInstance(requireContext())
                    .addToStore(Constants.PROFILE_MOBILE, phone)
                dismissAllowingStateLoss()
                onContinue?.invoke()
            } catch (e: Exception) {
                LogUtils.logException(e)
                if (isAdded) {
                    binding.progress.visibility = View.GONE
                    binding.btnContinue.isEnabled = true
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "StartJapaPhoneDialog"

        fun newInstance(fromBanner: Boolean = false) = StartJapaPhoneDialog().apply {
            arguments = Bundle().apply {
                putBoolean("from_banner", fromBanner)
            }
        }
    }
}