package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentJapaSelectionBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.base.JapaBaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa.JapaHostFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection.adapter.JapaAdapter

class JapaSelectionFragment : JapaBaseFragment() {

    private lateinit var binding: FragmentJapaSelectionBinding
    private lateinit var viewModel: JapaSelectionViewModel
    private lateinit var japaAdapter: JapaAdapter
    private val args: JapaSelectionFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_japa_selection,
            container,
            false
        )

        viewModel = ViewModelProvider(this)[JapaSelectionViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val categoryId = args.categoryId.ifBlank { JapaCategoryIds.SHRI_SURYANARAYAN }
        viewModel.setCategoryId(categoryId)

        setupRecyclerView()
        observeViewModel()
        setupClickListeners()
        setupCampaignBanner(categoryId)

        if (savedInstanceState == null) {
            val startJapaId = findJapaHost()?.consumeAutoStartDefaultJapa()
            if (!startJapaId.isNullOrBlank()) {
                viewModel.startNewDefaultJapaForStartJapa(startJapaId)
            }
        }

        return binding.root
    }

    private fun setupCampaignBanner(categoryId: String) {
        val campaignId = args.bannerCampaignId?.trim().orEmpty()
        if (campaignId.isBlank()) {
            binding.cardCampaignBanner.visibility = View.GONE
            return
        }
        val consumed = JapaModuleRegistry.requireDataSource().isBannerConsumed(campaignId)
        binding.cardCampaignBanner.visibility =
            if (consumed) View.GONE else View.VISIBLE
    }

    private fun findJapaHost(): JapaHostFragment? {
        var parent = parentFragment
        while (parent != null) {
            if (parent is JapaHostFragment) return parent
            parent = parent.parentFragment
        }
        return null
    }

    private fun setupRecyclerView() {
        japaAdapter = JapaAdapter { japa ->
            when {
                japa.isStarted && !japa.isCompleted -> {
                    val action = JapaSelectionFragmentDirections.actionSelectionToJapa(japa.id)
                    findNavController().navigate(action)
                }
                japa.isCompleted -> showCompletedJapaDialog(japa)
                else -> {
                    val action = JapaSelectionFragmentDirections.actionSelectionToSankalp(japa.id)
                    findNavController().navigate(action)
                }
            }
        }
        binding.rvJapas.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = japaAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.japas.observe(viewLifecycleOwner) { japaAdapter.submitList(it) }
        viewModel.showAddJapaDialog.observe(viewLifecycleOwner) { show ->
            if (show) showAddJapaDialog()
        }
        viewModel.navigateToSankalpJapaId.observe(viewLifecycleOwner) { japaId ->
            if (japaId != null && japaId > 0L) {
                viewModel.onNavigatedToSankalp()
                val action = JapaSelectionFragmentDirections.actionSelectionToSankalp(japaId)
                findNavController().navigate(action)
            }
        }
    }

    private fun setupClickListeners() {
        binding.ivHistory.setOnClickListener {
            findNavController().navigate(R.id.historyFragment)
        }
        binding.fabAddJapa.setOnClickListener {
            if (args.categoryId == JapaCategoryIds.CUSTOM ||
                args.categoryId.isBlank()
            ) {
                viewModel.onAddCustomJapaClicked()
            } else {
                viewModel.onAddCustomJapaClicked()
            }
        }
    }

    private fun showCompletedJapaDialog(japa: JapaItem) {
        val dialog = CompletedJapaDialogFragment(japa) { action ->
            when (action) {
                CompletedJapaDialogFragment.Action.RESTART -> {
                    viewModel.restartJapa(japa.id)
                    val navAction = JapaSelectionFragmentDirections.actionSelectionToSankalp(japa.id)
                    findNavController().navigate(navAction)
                }
                CompletedJapaDialogFragment.Action.VIEW_HISTORY -> {
                    findNavController().navigate(R.id.historyFragment)
                }
                CompletedJapaDialogFragment.Action.START_NEW -> {
                    viewModel.createNewJapaFromTemplate(japa)
                }
            }
        }
        dialog.show(parentFragmentManager, "CompletedJapaDialog")
    }

    private fun showAddJapaDialog() {
        val dialog = AddJapaDialogFragment { name, mantra, targetCount ->
            viewModel.addCustomJapa(name, mantra, targetCount)
        }
        dialog.show(parentFragmentManager, "AddJapaDialog")
        viewModel.onAddJapaDialogShown()
    }
}