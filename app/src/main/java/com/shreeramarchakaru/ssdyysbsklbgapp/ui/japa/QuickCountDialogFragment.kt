package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japa

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.DialogQuickCountBinding

class QuickCountDialogFragment(
    private val onCountAdded: (Int) -> Unit
) : DialogFragment() {

    private lateinit var binding: DialogQuickCountBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DataBindingUtil.inflate(
            layoutInflater,
            R.layout.dialog_quick_count,
            null,
            false
        )

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(R.string.add_quick_count)
            .setPositiveButton(R.string.add) { _, _ ->
                addCount()
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    private fun addCount() {
        val countText = binding.etCount.text.toString().trim()

        if (countText.isEmpty()) {
            Toast.makeText(context, getString(R.string.please_enter_count), Toast.LENGTH_SHORT).show()
            return
        }

        val count = countText.toIntOrNull()
        if (count == null || count <= 0) {
            Toast.makeText(context, getString(R.string.invalid_count), Toast.LENGTH_SHORT).show()
            return
        }

        onCountAdded(count)
    }
}