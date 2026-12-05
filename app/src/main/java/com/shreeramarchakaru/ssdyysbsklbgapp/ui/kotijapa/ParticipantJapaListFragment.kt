package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentParticipantJapaListBinding
import kotlinx.coroutines.launch

class ParticipantJapaListFragment : BaseFragment() {

    private var _binding: FragmentParticipantJapaListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JapaViewModel by viewModels()

    private val adapter = ParticipantJapaAdapter { participant ->
        showWeeklyEditDialog(participant)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentParticipantJapaListBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            getString(R.string.koti_japa_yagna_2026),
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvParticipants.layoutManager = LinearLayoutManager(requireContext())
        binding.rvParticipants.adapter = adapter

        binding.etSearch.addTextChangedListener { text ->
            viewModel.setSearchQuery(text?.toString().orEmpty())
        }

        binding.btnSync.setOnClickListener { viewModel.refreshFromFirebase() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.participants.collect { adapter.submitList(it) }
                }
                launch {
                    viewModel.grandTotal.collect { binding.tvGrandTotal.text = it.toString() }
                }
                launch {
                    viewModel.isSyncing.collect { binding.btnSync.isEnabled = !it }
                }
                launch {
                    viewModel.errorMessage.collect { msg ->
                        msg?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                            viewModel.clearError()
                        }
                    }
                }
                launch {
                    viewModel.statusMessage.collect { msg ->
                        msg?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                            viewModel.clearStatus()
                        }
                    }
                }
            }
        }
    }

    private fun showWeeklyEditDialog(participant: ParticipantJapaEntity) {
        val scroll = android.widget.ScrollView(requireContext())
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        val editors = mutableListOf<TextInputEditText>()
        ParticipantJapaEntity.WEEK_LABELS.zip(participant.weeklyCounts()).forEach { (label, count) ->
            val til = TextInputLayout(requireContext()).apply {
                hint = label
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (8 * resources.displayMetrics.density).toInt() }
            }
            val et = TextInputEditText(requireContext()).apply {
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
                setText(count.toString())
            }
            til.addView(et)
            container.addView(til)
            editors.add(et)
        }
        scroll.addView(container)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.edit_weekly_japa, participant.regNo))
            .setView(scroll)
            .setPositiveButton(R.string.save) { _, _ ->
                val counts = editors.map { it.text?.toString()?.toIntOrNull() ?: 0 }
                viewModel.saveWeeklyCounts(participant, counts)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}