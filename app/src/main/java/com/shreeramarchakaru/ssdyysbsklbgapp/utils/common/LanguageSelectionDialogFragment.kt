package com.shreeramarchakaru.ssdyysbsklbgapp.utils.common

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LanguageManager

class LanguageSelectionDialogFragment(
    private val onLanguageSelected: ((String) -> Unit)? = null
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val recyclerView = RecyclerView(requireContext())
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val languages = LanguageManager.getInstance().getAllLanguages()
        val currentLanguage = LanguageManager.getInstance().getLanguage(requireContext())

        val adapter = LanguageAdapter(languages, currentLanguage) { selectedLanguage ->
            LanguageManager.getInstance().setLanguage(requireContext(), selectedLanguage)

            onLanguageSelected?.invoke(selectedLanguage)

            // Restart current host activity to apply language (never legacy MainActivity)
            val intent = Intent(requireContext(), requireActivity().javaClass)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            requireActivity().finish()

            dismiss()
        }

        recyclerView.adapter = adapter

        return AlertDialog.Builder(requireContext())
            .setTitle(R.string.select_language)
            .setView(recyclerView)
            .setNegativeButton(R.string.cancel, null)
            .create()
    }
}