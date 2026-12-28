package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaCategoryConfigItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminJapaCategoriesBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemAdminJapaCategoryCardBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminJapaCategoriesFragment : BaseFragment() {

    private var _binding: FragmentAdminJapaCategoriesBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }
    private val editors = mutableListOf<CategoryEditor>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminJapaCategoriesBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            getString(R.string.manage_japa_categories),
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnSave.setOnClickListener { save() }
        loadCategories()
    }

    private fun loadCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = repo.loadJapaCategories()
                binding.llCategories.removeAllViews()
                editors.clear()
                list.forEach { item ->
                    val card = ItemAdminJapaCategoryCardBinding.inflate(
                        LayoutInflater.from(requireContext()),
                        binding.llCategories,
                        false
                    )
                    bindCard(card, item)
                    binding.llCategories.addView(card.root)
                    editors.add(CategoryEditor(item.id, card))
                }
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun bindCard(card: ItemAdminJapaCategoryCardBinding, item: JapaCategoryConfigItem) {
        val ctx = requireContext()
        card.tvCategoryId.text = getString(R.string.japa_category_admin_id_label, item.id)
        card.etTitle.setText(item.title)
        card.etJapaTitle.setText(item.japaTitle)
        card.etJapaMantra.setText(item.japaMantra)
        card.etTargetCount.setText(item.targetCount.toString())
        card.etSortOrder.setText(item.sortOrder.toString())
        setupAutoComplete(
            card.etDeepLinkKey,
            AdminSuggestFields.CATEGORY_DEEP_LINK_KEYS,
            item.deepLinkKey
        )
        setupAutoComplete(
            card.etEnabled,
            AdminSuggestFields.tfLabels(ctx),
            AdminSuggestFields.displayTf(ctx, if (item.isEnabled) "T" else "F")
        )
        if (item.id == "custom_japa") {
            card.etJapaTitle.isEnabled = false
            card.etJapaMantra.isEnabled = false
            card.etTargetCount.isEnabled = false
        }
    }

    private fun setupAutoComplete(view: AutoCompleteTextView, options: Array<String>, value: String) {
        view.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, options)
        )
        view.setText(value, false)
        view.threshold = 0
        view.setOnClickListener { view.showDropDown() }
        view.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) view.showDropDown() }
    }

    private fun save() {
        val items = editors.mapNotNull { it.toItem(requireContext()) }
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), R.string.save_failed, Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.saveJapaCategories(items)
                Toast.makeText(requireContext(), R.string.save_changes, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message ?: getString(R.string.save_failed), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        editors.clear()
        _binding = null
    }

    private data class CategoryEditor(
        val categoryId: String,
        val card: ItemAdminJapaCategoryCardBinding
    ) {
        fun toItem(context: android.content.Context): JapaCategoryConfigItem? {
            val title = card.etTitle.text?.toString().orEmpty().trim()
            if (title.isEmpty()) return null
            val target = card.etTargetCount.text?.toString()?.trim()?.toIntOrNull() ?: 1008
            val sort = card.etSortOrder.text?.toString()?.trim()?.toIntOrNull() ?: 0
            val enabled = AdminSuggestFields.storedTf(card.etEnabled.text?.toString().orEmpty()) == "T"
            return JapaCategoryConfigItem(
                id = categoryId,
                title = title,
                japaTitle = card.etJapaTitle.text?.toString().orEmpty().trim(),
                japaMantra = card.etJapaMantra.text?.toString().orEmpty().trim(),
                targetCount = target.coerceAtLeast(1),
                isEnabled = enabled,
                sortOrder = sort,
                deepLinkKey = card.etDeepLinkKey.text?.toString().orEmpty().trim(),
                source = "firebase"
            )
        }
    }
}