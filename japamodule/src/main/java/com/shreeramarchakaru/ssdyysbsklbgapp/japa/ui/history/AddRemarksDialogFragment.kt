package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogAddRemarksBinding

class AddRemarksDialogFragment(
    private val japa: JapaItem,
    private val onRemarksAdded: (Long, String) -> Unit
) : DialogFragment() {
    private lateinit var binding: DialogAddRemarksBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DataBindingUtil.inflate(
            layoutInflater,
            R.layout.dialog_add_remarks,
            null,
            false
        )

        binding.japa = japa

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(getString(R.string.add_remarks_for, japa.name))
            .setPositiveButton(R.string.save) { _, _ ->
                val remarks = binding.etRemarks.text.toString().trim()
                onRemarksAdded(japa.id, remarks)
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }
}