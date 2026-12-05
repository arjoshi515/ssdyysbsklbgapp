package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japa

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import androidx.navigation.fragment.findNavController
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.DefaultJapa
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentJapaBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.common.BaseFragment

class JapaFragment :  BaseFragment() {

    private lateinit var binding: FragmentJapaBinding
    private lateinit var viewModel: JapaViewModel
    private val args: JapaFragmentArgs by navArgs()

    private var screenTimeoutHandler: Handler? = null
    private var screenTimeoutRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_japa,
            container,
            false
        )

        viewModel = ViewModelProvider(this)[JapaViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        val japaId = if (args.japaId != 0L) args.japaId else DefaultJapa.TEMPLATE_ID
        viewModel.loadJapa(japaId)

        observeViewModel()
        setupClickListeners()
        setupScreenTimeout()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // Keep screen on during japa
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        resetScreenTimeout()
    }

    override fun onPause() {
        super.onPause()
        // Remove keep screen on flag
        activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        cancelScreenTimeout()
        viewModel.saveCurrentState()
    }

    private fun observeViewModel() {
        viewModel.showCompletionDialog.observe(viewLifecycleOwner) { show ->
            if (show) {
                showCompletionDialog()
            }
        }

        viewModel.showQuickCountDialog.observe(viewLifecycleOwner) { show ->
            if (show) {
                showQuickCountDialog()
            }
        }

        viewModel.navigateToHistory.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                viewModel.onNavigatedToHistory()
                maybeShowForceStartSubmitThenHistory()
            }
        }

        viewModel.isJapaCompleted.observe(viewLifecycleOwner) { isCompleted ->
            // Update UI based on completion status
            binding.btnComplete.text = if (isCompleted) {
                getString(R.string.view_history)
            } else {
                getString(R.string.complete_japa)
            }
        }
    }

    private fun setupClickListeners() {
        binding.ivJapaImage.setOnClickListener {
            if (!(viewModel.isJapaCompleted.value ?: false)) {
                viewModel.onJapaImageClicked()
                resetScreenTimeout()
            }
        }

        binding.btnIncrease.setOnClickListener {
            viewModel.increaseCount()
            resetScreenTimeout()
        }

        binding.btnDecrease.setOnClickListener {
            viewModel.decreaseCount()
            resetScreenTimeout()
        }

        binding.btn108.setOnClickListener {
            viewModel.setQuickCount(108)
            resetScreenTimeout()
        }

        binding.btn1008.setOnClickListener {
            viewModel.setQuickCount(1008)
            resetScreenTimeout()
        }

        binding.btnComplete.setOnClickListener {
            val isCompleted = viewModel.isJapaCompleted.value ?: false
            if (isCompleted) {
                findNavController().navigate(R.id.historyFragment)
            } else {
                showCompleteJapaConfirmationDialog()
            }
        }

        binding.ivIncrementSettings.setOnClickListener {
            showIncrementDialog()
        }
    }

    private fun showIncrementDialog() {
        val dialog = com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings.ChangeIncrementDialogFragment { increment ->
            viewModel.updateIncrement(increment)
        }
        dialog.show(parentFragmentManager, "ChangeIncrement")
    }
    private fun showCompleteJapaConfirmationDialog() {
        val dialog = CompleteJapaConfirmationDialogFragment { confirmed ->
            if (confirmed) {
                viewModel.completeJapa()
            }
        }
        dialog.show(parentFragmentManager, "CompleteConfirmationDialog")
    }
    private fun setupScreenTimeout() {
        screenTimeoutHandler = Handler(Looper.getMainLooper())
        screenTimeoutRunnable = Runnable {
            viewModel.onScreenTimeout()
        }
    }

    private fun resetScreenTimeout() {
        try {
            screenTimeoutHandler?.removeCallbacks(screenTimeoutRunnable!!)
            // Keep japa interactive for 5 minutes while idle
            screenTimeoutHandler?.postDelayed(screenTimeoutRunnable!!, 5 * 60 * 1000L)
        } catch (e: Exception) {
            com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils.logException(e)
        }
    }

    private fun cancelScreenTimeout() {
        try {
            screenTimeoutHandler?.removeCallbacks(screenTimeoutRunnable!!)
        } catch (e: Exception) {
            com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils.logException(e)
        }
    }

    private fun showCompletionDialog() {
        val dialog = JapaCompletionDialogFragment(
            onComplete = { remarks ->
                viewModel.saveCompletionRemarks(remarks)
                viewModel.completeJapa()
            },
            onSkip = {
                viewModel.onSkipCompletion()
            }
        )
        dialog.show(parentFragmentManager, "CompletionDialog")
        viewModel.onCompletionDialogShown()
    }

    private fun maybeShowForceStartSubmitThenHistory() {
        val ctx = requireContext()
        val fromStartJapa = viewModel.japa.value?.isJapaTracked == true
        if (fromStartJapa &&
            com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa.ForceStartJapaStore.isActive(ctx)
        ) {
            val count = viewModel.currentCount.value ?: 0
            com.shreeramarchakaru.ssdyysbsklbgapp.dialog.ForceStartJapaSubmitDialog
                .newInstance(count)
                .setOnDone {
                    try {
                        findNavController().navigate(R.id.historyFragment)
                    } catch (e: Exception) {
                        com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils.logException(e)
                    }
                }
                .show(parentFragmentManager, com.shreeramarchakaru.ssdyysbsklbgapp.dialog.ForceStartJapaSubmitDialog.TAG)
        } else {
            findNavController().navigate(R.id.historyFragment)
        }
    }

    private fun showQuickCountDialog() {
        val dialog = QuickCountDialogFragment { count ->
            viewModel.addQuickCount(count)
        }
        dialog.show(parentFragmentManager, "QuickCountDialog")
        viewModel.onQuickCountDialogShown()
    }
}