package com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogChangeIncrementBinding


class ChangeIncrementDialogFragment(
    private val onIncrementChanged: (Int) -> Unit
) : DialogFragment() {

    private lateinit var binding: DialogChangeIncrementBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DataBindingUtil.inflate(
            layoutInflater,
            R.layout.dialog_change_increment,
            null,
            false
        )

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(R.string.change_japa_increment)
            .setPositiveButton(R.string.update) { _, _ ->
                updateIncrement()
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    private fun updateIncrement() {
        val incrementText = binding.etIncrement.text.toString().trim()

        if (incrementText.isEmpty()) {
            Toast.makeText(context, getString(R.string.please_enter_increment), Toast.LENGTH_SHORT).show()
            return
        }

        val increment = incrementText.toIntOrNull()
        if (increment == null || increment <= 0) {
            Toast.makeText(context, getString(R.string.invalid_increment), Toast.LENGTH_SHORT).show()
            return
        }

        onIncrementChanged(increment)
    }
}