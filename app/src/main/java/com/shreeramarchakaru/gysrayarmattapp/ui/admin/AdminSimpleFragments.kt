package com.shreeramarchakaru.gysrayarmattapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AuthRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.PopupBannerData
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminHeroFragment : BaseFragment() {

    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_hero), "")
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val et = EditText(requireContext()).apply { hint = getString(R.string.image_url) }
        val btn = com.google.android.material.button.MaterialButton(requireContext()).apply {
            text = getString(R.string.save_changes)
        }
        root.addView(et)
        root.addView(btn)
        btn.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    repo.saveHero(et.text.toString().trim())
                    Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    LogUtils.logException(e)
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                }
            }
        }
        return root
    }
}

class AdminPopupFragment : BaseFragment() {
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_popup), "")
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val etBannerId = EditText(requireContext()).apply {
            hint = getString(R.string.popup_banner_id)
        }
        val etShow = AdminSuggestFields.autoComplete(
            requireContext(),
            null,
            getString(R.string.show_popup),
            AdminSuggestFields.displayTf(requireContext(), "T"),
            AdminSuggestFields.tfLabels(requireContext())
        )
        val etUrl = EditText(requireContext()).apply { hint = getString(R.string.image_url) }
        val etInterval = EditText(requireContext()).apply {
            hint = getString(R.string.interval_sec)
            setText("30")
        }
        val etLink = AdminSuggestFields.autoComplete(
            requireContext(),
            null,
            getString(R.string.link_url),
            "ALL##REDIRECT##STARTJAPA",
            AdminSuggestFields.REDIRECT_URLS
        )
        val etType = AdminSuggestFields.autoComplete(
            requireContext(),
            null,
            getString(R.string.link_type),
            AdminSuggestFields.displayLinkType(requireContext(), "1"),
            AdminSuggestFields.linkTypeLabels(requireContext())
        )
        val etClose = AdminSuggestFields.autoComplete(
            requireContext(),
            null,
            getString(R.string.popup_close_btn),
            AdminSuggestFields.displayTf(requireContext(), "F"),
            AdminSuggestFields.tfLabels(requireContext())
        )
        val btn = com.google.android.material.button.MaterialButton(requireContext()).apply {
            text = getString(R.string.save_changes)
        }
        listOf(
            etBannerId, etShow, etUrl, etInterval, etLink, etType, etClose, btn
        ).forEach { root.addView(it) }

        viewLifecycleOwner.lifecycleScope.launch {
            val roleid = AuthRepository.getInstance(requireContext()).getCurrentAppUser().roleid
            val existing = repo.loadPopup(roleid)
            etBannerId.setText(existing.banner_id)
            etShow.setText(AdminSuggestFields.displayTf(requireContext(), existing.showhomepopup))
            etUrl.setText(existing.imageurl)
            etInterval.setText(existing.interval)
            etLink.setText(
                existing.deeplinkurl.ifBlank { "ALL##REDIRECT##STARTJAPA" }
            )
            etType.setText(AdminSuggestFields.displayLinkType(requireContext(), existing.linktype))
            etClose.setText(AdminSuggestFields.displayTf(requireContext(), existing.closeBtn.ifBlank { "F" }))
            btn.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        repo.savePopup(
                            roleid,
                            PopupBannerData(
                                showhomepopup = AdminSuggestFields.storedTf(etShow.text.toString()),
                                imageurl = etUrl.text.toString().trim(),
                                interval = etInterval.text.toString().trim(),
                                deeplinkurl = etLink.text.toString().trim(),
                                linktype = AdminSuggestFields.storedLinkType(etType.text.toString()),
                                banner_id = etBannerId.text.toString().trim(),
                                closeBtn = AdminSuggestFields.storedTf(etClose.text.toString())
                            )
                        )
                        Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        LogUtils.logException(e)
                        Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        return android.widget.ScrollView(requireContext()).apply {
            isFillViewport = true
            addView(
                root,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }
}

