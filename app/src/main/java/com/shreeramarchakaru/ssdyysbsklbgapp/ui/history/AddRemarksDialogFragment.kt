package com.shreeramarchakaru.ssdyysbsklbgapp.ui.history


import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.Japa
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogAddRemarksBinding


class AddRemarksDialogFragment(
    private val japa: Japa,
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

