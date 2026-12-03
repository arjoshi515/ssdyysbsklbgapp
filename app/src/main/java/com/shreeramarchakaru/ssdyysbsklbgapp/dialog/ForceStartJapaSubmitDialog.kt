package com.shreeramarchakaru.ssdyysbsklbgapp.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa.ForceStartJapaStore
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogForceJapaSubmitBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.ApiClient
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import org.json.JSONObject

class ForceStartJapaSubmitDialog : DialogFragment() {

    private var _binding: DialogForceJapaSubmitBinding? = null
    private val binding get() = _binding!!
    private var japaCount: Int = 0
    private var onDone: (() -> Unit)? = null

    fun setOnDone(block: () -> Unit): ForceStartJapaSubmitDialog {
        onDone = block
        return this
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        japaCount = arguments?.getInt(ARG_COUNT, 0) ?: 0
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogForceJapaSubmitBinding.inflate(inflater, container, false)
        val phone = ForceStartJapaStore.getPhone(requireContext())
        val record = ForceStartJapaStore.getRecord(requireContext())
        val name = record?.name?.ifBlank { ForceStartJapaStore.getName(requireContext()) }
            ?: ForceStartJapaStore.getName(requireContext())
        binding.etPhone.setText(phone)
        binding.etName.setText(name)
        binding.etName.isEnabled = name.isBlank() || record == null
        binding.tvJapaCount.text = getString(R.string.japa_count_label, japaCount)
        binding.btnSubmit.setOnClickListener { submit(record) }
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun submit(existing: Record?) {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        if (name.length < 2) {
            Toast.makeText(requireContext(), R.string.please_enter_name, Toast.LENGTH_SHORT).show()
            return
        }
        binding.progress.visibility = View.VISIBLE
        binding.btnSubmit.isEnabled = false

        val json = JSONObject().apply {
            put("action", "update")
            put("rowNumber", existing?.rowNumber ?: 0)
            put("Slot Number", existing?.slotNumber.orEmpty())
            put("Name", name)
            put("Phone number", phone)
            put("Age", existing?.age.orEmpty())
            put("Slot Time", existing?.slotTime.orEmpty())
            put("JapaCount", japaCount)
        }

        val callback = object : ApiClient.Callback {
            override fun onResult(success: Boolean, data: JSONObject?, error: String?) {
                if (!isAdded) return
                requireActivity().runOnUiThread {
                    binding.progress.visibility = View.GONE
                    binding.btnSubmit.isEnabled = true
                    if (success) {
                        ForceStartJapaStore.clear(requireContext())
                        dismissAllowingStateLoss()
                        AlertDialog.Builder(requireContext())
                            .setTitle(R.string.congratulations_banner)
                            .setMessage(R.string.force_japa_success_message)
                            .setPositiveButton(R.string.ok) { _, _ -> onDone?.invoke() }
                            .setCancelable(false)
                            .show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            error ?: getString(R.string.photo_upload_failed),
                            Toast.LENGTH_LONG
                        ).show()
                        LogUtils.logE("ForceStart", "update failed: $error")
                    }
                }
            }
        }

        if (existing != null && existing.rowNumber > 0) {
            ApiClient.update(json, callback)
        } else {
            json.put("action", "insert")
            json.put("Date", "")
            ApiClient.insert(json, callback)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ForceStartJapaSubmitDialog"
        private const val ARG_COUNT = "japa_count"

        fun newInstance(japaCount: Int) = ForceStartJapaSubmitDialog().apply {
            arguments = Bundle().apply { putInt(ARG_COUNT, japaCount) }
        }
    }
}
