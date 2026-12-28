package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentHistoryBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.base.JapaBaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history.adapter.HistoryAdapter

class HistoryFragment : JapaBaseFragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HistoryViewModel
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_history,
            container,
            false
        )

        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        setupRecyclerView()
        setupSwipeRefresh()
        observeViewModel()
        setupClickListeners()

        return binding.root
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter { japa ->
            showRemarksDialog(japa)
        }

        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = historyAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshHistory()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun observeViewModel() {
        viewModel.japas.observe(viewLifecycleOwner) { japas ->
            historyAdapter.submitList(japas)
        }
    }

    private fun setupClickListeners() {
        binding.fabFilter.setOnClickListener {
            toggleFilterVisibility()
        }

        binding.btnFilterAll.setOnClickListener {
            viewModel.setFilter(HistoryViewModel.FilterType.ALL)
        }

        binding.btnFilterCompleted.setOnClickListener {
            viewModel.setFilter(HistoryViewModel.FilterType.COMPLETED)
        }

        binding.btnFilterInProgress.setOnClickListener {
            viewModel.setFilter(HistoryViewModel.FilterType.IN_PROGRESS)
        }

        binding.btnStartJapa.setOnClickListener {
            findNavController().navigate(R.id.japaCategoryFragment)
        }
    }

    private fun toggleFilterVisibility() {
        val isVisible = binding.svFilterSection.visibility == View.VISIBLE
        binding.svFilterSection.visibility = if (isVisible) View.GONE else View.VISIBLE
    }

    private fun showRemarksDialog(japa: JapaItem) {
        val dialog = AddRemarksDialogFragment(japa) { japaId, remarks ->
            viewModel.addRemarks(japaId, remarks)
        }
        dialog.show(parentFragmentManager, "RemarksDialog")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}