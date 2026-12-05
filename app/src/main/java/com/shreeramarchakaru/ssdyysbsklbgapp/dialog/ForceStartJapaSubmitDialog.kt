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
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa.ForceStartJapaStore
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaCloudWriteAccess
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaFirebaseRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaWeeks
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogForceJapaSubmitBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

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

        lifecycleScope.launch {
            try {
                val blockRes = KotiJapaCloudWriteAccess.blockReasonRes(requireContext())
                if (blockRes != null) {
                    if (isAdded) {
                        binding.progress.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        Toast.makeText(requireContext(), blockRes, Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }
                val repo = KotiJapaFirebaseRepository.getInstance(requireContext())
                val weekIdx = KotiJapaWeeks.currentWeekIndex()
                val base = existing?.toEntity()
                    ?: Record(
                        regNo = repo.suggestNextRegNo(),
                        name = name,
                        nameEn = name,
                        phoneNuEmber = phone
                    ).toEntity()
                val counts = base.weeklyCounts().toMutableList()
                counts[weekIdx] = japaCount
                val updated = base.withWeeklyCounts(counts).copy(
                    name = name,
                    nameEn = if (base.nameEn.isBlank()) name else base.nameEn,
                    phoneNuEmber = phone
                )
                repo.saveParticipant(updated)

                if (!isAdded) return@launch
                binding.progress.visibility = View.GONE
                binding.btnSubmit.isEnabled = true
                ForceStartJapaStore.clear(requireContext())
                dismissAllowingStateLoss()
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.congratulations_banner)
                    .setMessage(R.string.force_japa_success_message)
                    .setPositiveButton(R.string.ok) { _, _ -> onDone?.invoke() }
                    .setCancelable(false)
                    .show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                if (isAdded) {
                    binding.progress.visibility = View.GONE
                    binding.btnSubmit.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        getString(KotiJapaCloudWriteAccess.messageResForThrowable(e)),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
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