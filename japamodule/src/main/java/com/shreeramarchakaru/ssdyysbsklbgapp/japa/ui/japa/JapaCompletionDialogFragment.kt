package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogJapaCompletionBinding

class JapaCompletionDialogFragment(
    private val onComplete: (String) -> Unit,
    private val onSkip: () -> Unit
) : DialogFragment() {

    private lateinit var binding: DialogJapaCompletionBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DataBindingUtil.inflate(
            layoutInflater,
            R.layout.dialog_japa_completion,
            null,
            false
        )

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(R.string.target_reached)
            .setMessage(R.string.target_reached_message)
            .setPositiveButton(R.string.complete_japa_button) { _, _ ->
                val remarks = binding.etRemarks.text.toString().trim()
                onComplete(remarks)
            }
            .setNegativeButton(R.string.continue_japa_button) { _, _ ->
                onSkip()
            }
            .setCancelable(false)
            .create()
    }
}