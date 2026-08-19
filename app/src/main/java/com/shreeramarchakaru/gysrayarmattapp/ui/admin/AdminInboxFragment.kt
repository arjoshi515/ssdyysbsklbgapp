package com.shreeramarchakaru.gysrayarmattapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.NotificationInboxRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.databinding.FragmentAdminListBinding
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Super Admin CMS for shared inbox `notifications/all`.
 * Add / edit / delete only — does not enqueue `push_queue`.
 */
class AdminInboxFragment : BaseFragment() {

    private var _binding: FragmentAdminListBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }
    private val items = mutableListOf<InboxMessage>()

    private val listAdapter = object : RecyclerView.Adapter<VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = TextView(parent.context).apply {
                setPadding(24, 32, 24, 32)
                textSize = 14f
            }
            return VH(tv)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            (holder.itemView as TextView).text = "${item.title.ifBlank { item.id }}\n${item.text}"
            holder.itemView.setOnClickListener { editAt(position) }
            holder.itemView.setOnLongClickListener {
                confirmDelete(position)
                true
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminListBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_inbox), "")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvItems.adapter = listAdapter
        binding.btnAdd.setText(R.string.add_notification)
        binding.btnSave.visibility = View.GONE
        binding.btnAdd.setOnClickListener { editAt(-1) }
        reload()
    }

    private fun reload() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                items.clear()
                items.addAll(repo.loadBroadcastInbox())
                listAdapter.notifyDataSetChanged()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun editAt(position: Int) {
        val existing = items.getOrNull(position)
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        fun field(hint: String, value: String): EditText {
            val et = EditText(requireContext()).apply {
                this.hint = hint
                setText(value)
            }
            box.addView(et)
            return et
        }
        val etId = field(
            getString(R.string.push_notifyid),
            existing?.id.orEmpty()
        )
        etId.isEnabled = existing == null
        val etTitle = field(getString(R.string.push_title), existing?.title.orEmpty())
        val etText = field(getString(R.string.push_message), existing?.text.orEmpty())
        val etLink = AdminSuggestFields.autoComplete(
            requireContext(),
            box,
            getString(R.string.link_url),
            existing?.deeplinkurl?.ifBlank { "ALL##REDIRECT##JAPA" } ?: "ALL##REDIRECT##JAPA",
            AdminSuggestFields.REDIRECT_URLS
        )
        val etType = AdminSuggestFields.autoComplete(
            requireContext(),
            box,
            getString(R.string.link_type),
            AdminSuggestFields.displayLinkType(requireContext(), existing?.linktype.orEmpty()),
            AdminSuggestFields.linkTypeLabels(requireContext())
        )
        val etStatus = field(
            getString(R.string.inbox_status),
            existing?.status?.ifBlank { "1" } ?: "1"
        )
        val scroll = ScrollView(requireContext()).apply { addView(box) }
        AlertDialog.Builder(requireContext())
            .setTitle(
                if (existing == null) R.string.add_notification else R.string.edit_notification
            )
            .setView(scroll)
            .setPositiveButton(R.string.save_changes) { _, _ ->
                val title = etTitle.text.toString().trim()
                val text = etText.text.toString().trim()
                if (title.isEmpty() || text.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.inbox_required, Toast.LENGTH_SHORT)
                        .show()
                    return@setPositiveButton
                }
                val id = NotificationInboxRepository.resolveNotifyId(etId.text.toString())
                    .ifBlank { existing?.id.orEmpty() }
                    .ifBlank { NotificationInboxRepository.newNotifyId() }
                persist(
                    InboxMessage(
                        id = id,
                        text = text,
                        status = etStatus.text.toString().trim().ifBlank { "1" },
                        transdate = existing?.transdate?.ifBlank { nowStamp() } ?: nowStamp(),
                        title = title,
                        deeplinkurl = etLink.text.toString().trim(),
                        linktype = AdminSuggestFields.storedLinkType(etType.text.toString())
                    )
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun persist(message: InboxMessage) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.upsertBroadcastInbox(message)
                Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
                reload()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun confirmDelete(position: Int) {
        val item = items.getOrNull(position) ?: return
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_notification)
            .setMessage(R.string.delete_notification_confirm)
            .setPositiveButton(R.string.delete_item) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        repo.deleteBroadcastInbox(item.id)
                        Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT)
                            .show()
                        reload()
                    } catch (e: Exception) {
                        LogUtils.logException(e)
                        Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun nowStamp(): String =
        SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date())

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class VH(v: View) : RecyclerView.ViewHolder(v)
}
