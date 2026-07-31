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
        val etShow = EditText(requireContext()).apply { hint = getString(R.string.show_popup); setText("T") }
        val etUrl = EditText(requireContext()).apply { hint = getString(R.string.image_url) }
        val etInterval = EditText(requireContext()).apply { hint = getString(R.string.interval_sec); setText("30") }
        val etLink = EditText(requireContext()).apply {
            hint = getString(R.string.link_url)
            setText("ALL##REDIRECT##JAPA")
        }
        val etType = EditText(requireContext()).apply { hint = getString(R.string.link_type); setText("1") }
        val btn = com.google.android.material.button.MaterialButton(requireContext()).apply {
            text = getString(R.string.save_changes)
        }
        listOf(etShow, etUrl, etInterval, etLink, etType, btn).forEach { root.addView(it) }

        viewLifecycleOwner.lifecycleScope.launch {
            val roleid = AuthRepository.getInstance(requireContext()).getCurrentAppUser().roleid
            val existing = repo.loadPopup(roleid)
            etShow.setText(existing.showhomepopup)
            etUrl.setText(existing.imageurl)
            etInterval.setText(existing.interval)
            etLink.setText(existing.deeplinkurl)
            etType.setText(existing.linktype)
            btn.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        repo.savePopup(
                            roleid,
                            PopupBannerData(
                                showhomepopup = etShow.text.toString().trim(),
                                imageurl = etUrl.text.toString().trim(),
                                interval = etInterval.text.toString().trim(),
                                deeplinkurl = etLink.text.toString().trim(),
                                linktype = etType.text.toString().trim(),
                                banner_id = existing.banner_id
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
        return root
    }
}

class AdminPushFragment : BaseFragment() {
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_push), "")
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val etUid = EditText(requireContext()).apply { hint = getString(R.string.target_userid) }
        val etTitle = EditText(requireContext()).apply { hint = getString(R.string.push_title) }
        val etMsg = EditText(requireContext()).apply { hint = getString(R.string.push_message) }
        val etLink = EditText(requireContext()).apply {
            hint = getString(R.string.link_url)
            setText("ALL##REDIRECT##JAPA")
        }
        val etType = EditText(requireContext()).apply { hint = getString(R.string.link_type); setText("1") }
        val etImg = EditText(requireContext()).apply { hint = getString(R.string.image_url) }
        val btn = com.google.android.material.button.MaterialButton(requireContext()).apply {
            text = getString(R.string.save_changes)
        }
        val hint = TextView(requireContext()).apply {
            text = getString(R.string.push_queued)
            setPadding(0, 24, 0, 0)
        }
        listOf(etUid, etTitle, etMsg, etLink, etType, etImg, btn, hint).forEach { root.addView(it) }
        btn.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    repo.enqueuePush(
                        targetUserId = etUid.text.toString().trim(),
                        title = etTitle.text.toString().trim(),
                        message = etMsg.text.toString().trim(),
                        linkurl = etLink.text.toString().trim(),
                        linktype = etType.text.toString().trim(),
                        imagepath = etImg.text.toString().trim()
                    )
                    Toast.makeText(requireContext(), R.string.push_queued, Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    LogUtils.logException(e)
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                }
            }
        }
        return root
    }
}
