package com.shreeramarchakaru.gysrayarmattapp.ui.inbox

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.DeeplinkHandler
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.NotificationInboxRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch
import org.json.JSONObject

class PushInboxFragment : BaseFragment() {

    private lateinit var repository: NotificationInboxRepository
    private lateinit var adapter: InboxAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_push_inbox, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, getString(R.string.notifications), "")
        repository = NotificationInboxRepository(requireContext())
        adapter = InboxAdapter { item -> onMessageClicked(item) }
        val rv = root.findViewById<RecyclerView>(R.id.rvInbox)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        loadInbox()
        return root
    }

    override fun onResume() {
        super.onResume()
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, getString(R.string.notifications), "")
    }

    private fun loadInbox() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = repository.loadInbox()
                adapter.submit(response.List)
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    private fun onMessageClicked(item: InboxMessage) {
        viewLifecycleOwner.lifecycleScope.launch {
            repository.markRead(item.id, status = "2")
            val json = JSONObject().apply {
                put("title", item.title)
                put("linkurl", item.deeplinkurl)
                put("linktype", item.linktype)
                put("message", item.text)
            }
            DeeplinkHandler.handle(mActivity, json)
            loadInbox()
        }
    }

    private class InboxAdapter(
        private val onClick: (InboxMessage) -> Unit
    ) : RecyclerView.Adapter<InboxAdapter.VH>() {

        private val items = mutableListOf<InboxMessage>()

        fun submit(list: List<InboxMessage>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = if (items.isEmpty()) 1 else items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            if (items.isEmpty()) {
                holder.title.setText(R.string.inbox_empty_placeholder)
                holder.subtitle.text = ""
                holder.itemView.setOnClickListener(null)
                return
            }
            val item = items[position]
            holder.title.text = item.title
            holder.subtitle.text = buildString {
                append(item.text)
                if (item.transdate.isNotBlank()) append("\n").append(item.transdate)
                append(" · ").append(if (item.status == "2") "Read" else "Unread")
            }
            holder.itemView.setOnClickListener { onClick(item) }
        }

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(android.R.id.text1)
            val subtitle: TextView = view.findViewById(android.R.id.text2)
        }
    }
}
