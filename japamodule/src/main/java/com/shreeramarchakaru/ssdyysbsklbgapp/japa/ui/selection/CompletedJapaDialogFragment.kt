package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogCompletedJapaBinding

class CompletedJapaDialogFragment(
    private val japa: JapaItem,
    private val onActionSelected: (Action) -> Unit
) : DialogFragment() {

    private lateinit var binding: DialogCompletedJapaBinding

    enum class Action {
        RESTART, VIEW_HISTORY, START_NEW
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DataBindingUtil.inflate(
            layoutInflater,
            R.layout.dialog_completed_japa,
            null,
            false
        )

        binding.japa = japa

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(getString(R.string.japa_name_completed, japa.name))
            .setPositiveButton(R.string.restart_this_japa) { _, _ ->
                onActionSelected(Action.RESTART)
            }
            .setNegativeButton(R.string.view_history) { _, _ ->
                onActionSelected(Action.VIEW_HISTORY)
            }
            .setNeutralButton(R.string.start_new_japa) { _, _ ->
                onActionSelected(Action.START_NEW)
            }
            .create()
    }
}