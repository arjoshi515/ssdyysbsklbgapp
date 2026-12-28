package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R

class CompleteJapaConfirmationDialogFragment(
    private val onConfirm: (Boolean) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireContext())
            .setTitle(R.string.complete_japa)
            .setMessage(R.string.complete_japa_confirm_message)
            .setPositiveButton(R.string.yes_complete) { _, _ ->
                onConfirm(true)
            }
            .setNegativeButton(R.string.cancel) { _, _ ->
                onConfirm(false)
            }
            .setCancelable(true)
            .create()
    }
}
