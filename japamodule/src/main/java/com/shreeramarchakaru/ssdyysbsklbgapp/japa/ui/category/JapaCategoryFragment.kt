package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.base.JapaBaseFragment

class JapaCategoryFragment : JapaBaseFragment() {

    private lateinit var viewModel: JapaCategoryViewModel
    private lateinit var adapter: JapaCategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_japa_category, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[JapaCategoryViewModel::class.java]
        adapter = JapaCategoryAdapter { category ->
            val action = JapaCategoryFragmentDirections.actionCategoryToSelection(
                categoryId = category.id,
                bannerCampaignId = null
            )
            findNavController().navigate(action)
        }
        view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvCategories).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@JapaCategoryFragment.adapter
        }
        viewModel.categories.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.refresh()
        shellHost?.onJapaHeaderTitleCount(getString(R.string.japa))
    }
}