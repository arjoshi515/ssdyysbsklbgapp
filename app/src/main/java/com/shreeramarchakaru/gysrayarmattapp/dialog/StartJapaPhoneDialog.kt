package com.shreeramarchakaru.gysrayarmattapp.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.common.SharedPref
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.data.forcejapa.ForceStartJapaStore
import com.shreeramarchakaru.gysrayarmattapp.databinding.DialogStartJapaPhoneBinding
import com.shreeramarchakaru.gysrayarmattapp.ui.japatracker.ApiClient
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import com.shreeramarchakaru.gysrayarmattapp.utils.Utils
import org.json.JSONObject

/**
 * Non-dismissible until phone is submitted. Searches ApiClient then continues.
 * [ForceStartJapaStore] is set only when opened from the home popup banner flow.
 */
class StartJapaPhoneDialog : DialogFragment() {

    private var _binding: DialogStartJapaPhoneBinding? = null
    private val binding get() = _binding!!
    private var onContinue: (() -> Unit)? = null
    private var fromBanner: Boolean = false

    fun setOnContinue(block: () -> Unit): StartJapaPhoneDialog {
        onContinue = block
        return this
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fromBanner = arguments?.getBoolean(ARG_FROM_BANNER, false) == true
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

        ApiClient.searchByPhone(phone, object : ApiClient.Callback {

            override fun onResult(success: Boolean, data: JSONObject?, error: String?) {

                if (!isAdded) return

                requireActivity().runOnUiThread {

                    try {

                        binding.progress.visibility = View.GONE
                        binding.btnContinue.isEnabled = true

                        val match = if (success && data != null) {
                            ApiClient.parseRecord(data)
                        } else {
                            null
                        }

                        if (fromBanner) {
                            ForceStartJapaStore.save(
                                requireContext(),
                                phone = phone,
                                record = match,
                                rawSearchJson = data?.toString().orEmpty()
                            )
                        }

                        SharedPref.getInstance(requireContext())
                            .addToStore(Constants.PROFILE_MOBILE, phone)

                        dismissAllowingStateLoss()

                        onContinue?.invoke()

                    } catch (e: Exception) {

                        LogUtils.logException(e)

                        binding.progress.visibility = View.GONE
                        binding.btnContinue.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            e.message,
                            Toast.LENGTH_LONG
                        ).show()

                    }

                }

            }

        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "StartJapaPhoneDialog"
        private const val ARG_FROM_BANNER = "from_banner"

        fun newInstance(fromBanner: Boolean = false) = StartJapaPhoneDialog().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_FROM_BANNER, fromBanner)
            }
        }
    }
}
