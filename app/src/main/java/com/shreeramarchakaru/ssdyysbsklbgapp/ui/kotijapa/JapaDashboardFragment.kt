package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardMetrics
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardUiState
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.PieSlice
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentJapaDashboardBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.IncludeJapaKpiCardBinding
import androidx.core.os.bundleOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class JapaDashboardFragment : BaseFragment() {

    private var _binding: FragmentJapaDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JapaDashboardViewModel by viewModels()

    private val top10Adapter = JapaDashboardLeaderboardAdapter()
    private val weeklyTopAdapter = JapaDashboardLeaderboardAdapter()

    private var weekSpinnerReady = false
    private val embeddedInHome: Boolean
        get() = arguments?.getBoolean(ARG_EMBEDDED_IN_HOME, false) == true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJapaDashboardBinding.inflate(inflater, container, false)
        if (!embeddedInHome) {
            mListener?.onFragmentInteraction(
                HeaderTypes.ARROWTITLE,
                getString(R.string.japa_dashboard_title),
                ""
            )
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyEmbeddedHomeLayout()
        setupCharts()
        setupRecyclerViews()
        setupWeekSpinner()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun setupRecyclerViews() {
        binding.rvTop10.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTop10.adapter = top10Adapter
        binding.rvWeeklyTop5.layoutManager = LinearLayoutManager(requireContext())
        binding.rvWeeklyTop5.adapter = weeklyTopAdapter
    }

    private fun setupWeekSpinner() {
        val labels = ParticipantJapaEntity.WEEK_COLUMN_NAMES.map { key ->
            val idx = ParticipantJapaEntity.WEEK_COLUMN_NAMES.indexOf(key)
            "${JapaDashboardMetrics.weekChipLabel(idx)} · ${JapaDashboardMetrics.shortWeekLabel(key)}"
        }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels)
        binding.spinnerWeek.adapter = adapter
        binding.spinnerWeek.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                if (!weekSpinnerReady) return
                viewModel.selectWeek(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun render(state: JapaDashboardUiState) {
        binding.progressLoading.isVisible = state.isLoading
        binding.layoutEmpty.isVisible = !state.isLoading && state.isEmpty
        binding.scrollContent.isVisible = !state.isLoading && !state.isEmpty && state.error == null

        state.error?.let { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            return
        }
        if (state.isLoading || state.isEmpty) return

        bindKpiCard(
            IncludeJapaKpiCardBinding.bind(binding.cardGrandTotal.root),
            title = getString(R.string.japa_dashboard_kpi_grand_total),
            value = state.grandTotalFormatted,
            subtitle = getString(R.string.japa_dashboard_koti_target),
            progress = (state.kotiProgress * 100f).roundToInt()
        )
        bindKpiCard(
            IncludeJapaKpiCardBinding.bind(binding.cardParticipants.root),
            title = getString(R.string.japa_dashboard_kpi_participants),
            value = JapaDashboardMetrics.formatIndianNumber(state.participantCount.toLong())
        )
        bindKpiCard(
            IncludeJapaKpiCardBinding.bind(binding.cardBestWeek.root),
            title = getString(R.string.japa_dashboard_kpi_best_week),
            value = JapaDashboardMetrics.formatIndianNumber(state.bestWeekTotal.toLong()),
            subtitle = getString(
                R.string.japa_dashboard_best_week_detail,
                state.bestWeekLabel,
                state.bestWeekActiveCount
            )
        )
        bindKpiCard(
            IncludeJapaKpiCardBinding.bind(binding.cardTopContributor.root),
            title = getString(R.string.japa_dashboard_kpi_top_contributor),
            value = JapaDashboardMetrics.formatIndianNumber(state.topContributorTotal.toLong()),
            subtitle = state.topContributorName
        )

        bindWeeklyBarChart(state)
        bindPieChart(
            binding.chartGender,
            state.genderPieSlices,
            centerText = state.genderCenterTotal,
            colors = intArrayOf(
                color(R.color.japa_dash_indigo),
                color(R.color.japa_dash_saffron)
            )
        )
        bindPieChart(
            binding.chartAreas,
            state.areaPieSlices,
            colors = piePalette()
        )
        bindPieChart(
            binding.chartAge,
            state.agePieSlices,
            colors = piePalette()
        )

        top10Adapter.submitList(state.top10Overall)
        weeklyTopAdapter.submitList(state.weeklyTop5)

        if (binding.spinnerWeek.selectedItemPosition != state.selectedWeekIndex) {
            weekSpinnerReady = false
            binding.spinnerWeek.setSelection(state.selectedWeekIndex, false)
        }
        weekSpinnerReady = true
        binding.tvWeekHighScore.text = getString(
            R.string.japa_dashboard_week_high,
            state.selectedWeekLabel,
            JapaDashboardMetrics.formatIndianNumber(state.weeklyHighScore.toLong())
        )
        if (embeddedInHome) {
            binding.root.post {
                (parentFragment as? com.shreeramarchakaru.ssdyysbsklbgapp.HomeFragment)
                    ?.requestDashboardRelayout()
            }
        }
    }

    /**
     * [FragmentContainerView] inside Home's [androidx.core.widget.NestedScrollView] needs
     * wrap_content children; match_parent dashboards measure to zero height.
     */
    private fun applyEmbeddedHomeLayout() {
        if (!embeddedInHome) return
        binding.root.layoutParams = binding.root.layoutParams?.apply {
            height = ViewGroup.LayoutParams.WRAP_CONTENT
        } ?: ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        binding.scrollContent.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        binding.scrollContent.isNestedScrollingEnabled = false
        binding.progressLoading.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { gravity = Gravity.CENTER }
        binding.layoutEmpty.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { gravity = Gravity.CENTER }
    }

    private fun bindKpiCard(
        card: IncludeJapaKpiCardBinding,
        title: String,
        value: String,
        subtitle: String? = null,
        progress: Int? = null
    ) {
        card.tvKpiTitle.text = title
        card.tvKpiValue.text = value
        if (!subtitle.isNullOrBlank()) {
            card.tvKpiSubtitle.isVisible = true
            card.tvKpiSubtitle.text = subtitle
        } else {
            card.tvKpiSubtitle.isVisible = false
        }
        if (progress != null) {
            card.kpiProgress.isVisible = true
            card.kpiProgress.max = 100
            card.kpiProgress.progress = progress.coerceIn(0, 100)
        } else {
            card.kpiProgress.isVisible = false
        }
    }

    private fun setupCharts() {
        binding.chartWeekly.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            axisRight.isEnabled = false
            axisLeft.setDrawGridLines(true)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setCenterAxisLabels(false)
            xAxis.labelRotationAngle = -45f
            legend.isEnabled = false
            setFitBars(true)
            setPinchZoom(false)
            setScaleEnabled(false)
            isHighlightPerTapEnabled = true
        }
        listOf(binding.chartGender, binding.chartAreas, binding.chartAge).forEach { chart ->
            chart.description.isEnabled = false
            chart.setUsePercentValues(true)
            chart.setDrawEntryLabels(true)
            chart.setEntryLabelTextSize(11f)
            chart.setEntryLabelColor(color(R.color.text_primary))
            chart.holeRadius = 52f
            chart.transparentCircleRadius = 56f
            chart.setHoleColor(Color.TRANSPARENT)
            chart.legend.orientation = Legend.LegendOrientation.VERTICAL
            chart.legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
            chart.legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            chart.setDrawCenterText(true)
            chart.centerTextRadiusPercent = 90f
        }
    }

    private fun bindWeeklyBarChart(state: JapaDashboardUiState) {
        val entries = state.weeklyBarValues.mapIndexed { i, v ->
            BarEntry(i.toFloat(), v.toFloat())
        }
        val set = BarDataSet(entries, getString(R.string.japa_dashboard_weekly_trend)).apply {
            color = color(R.color.japa_dash_amber)
            valueTextColor = color(R.color.text_primary)
            valueTextSize = 10f
            valueTypeface = Typeface.DEFAULT_BOLD
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String =
                    JapaDashboardMetrics.formatIndianNumber(value.roundToInt().toLong())
            }
            highLightColor = color(R.color.japa_dash_indigo)
        }
        binding.chartWeekly.xAxis.valueFormatter = IndexAxisValueFormatter(state.weeklyBarLabels)
        binding.chartWeekly.data = BarData(set).apply { barWidth = 0.65f }
        binding.chartWeekly.invalidate()
    }

    private fun bindPieChart(
        chart: com.github.mikephil.charting.charts.PieChart,
        slices: List<PieSlice>,
        centerText: String? = null,
        colors: IntArray
    ) {
        if (slices.isEmpty()) {
            chart.clear()
            chart.centerText = getString(R.string.japa_dashboard_no_data)
            chart.invalidate()
            return
        }
        val entries = slices.map { PieEntry(it.value, it.label) }
        val set = PieDataSet(entries, "").apply {
            setColors(*colors)
            sliceSpace = 2f
            valueTextSize = 11f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(chart)
        }
        chart.data = PieData(set)
        if (!centerText.isNullOrBlank()) {
            chart.centerText = centerText
            chart.setCenterTextSize(14f)
            chart.setCenterTextTypeface(Typeface.DEFAULT_BOLD)
            chart.setCenterTextColor(color(R.color.japa_dash_indigo))
        }
        chart.invalidate()
    }

    private fun piePalette(): IntArray = intArrayOf(
        color(R.color.japa_dash_saffron),
        color(R.color.japa_dash_amber),
        color(R.color.japa_dash_indigo),
        color(R.color.japa_dash_indigo_dark),
        color(R.color.secondary_variant),
        color(R.color.info_color)
    )

    private fun color(resId: Int): Int = requireContext().getColor(resId)

    override fun onResume() {
        super.onResume()
        if (!embeddedInHome) {
            mListener?.onFragmentInteraction(
                HeaderTypes.ARROWTITLE,
                getString(R.string.japa_dashboard_title),
                ""
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        weekSpinnerReady = false
        _binding = null
    }

    companion object {
        private const val ARG_EMBEDDED_IN_HOME = "embedded_in_home"

        /** @param embeddedInHome true when hosted inside [HomeFragment] below Quick Access. */
        fun newInstance(embeddedInHome: Boolean = false): JapaDashboardFragment =
            JapaDashboardFragment().apply {
                arguments = bundleOf(ARG_EMBEDDED_IN_HOME to embeddedInHome)
            }
    }
}