package com.shreeramarchakaru.gysrayarmattapp.ui.inbox

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.card.MaterialCardView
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
    private var swipeRefreshLayout: SwipeRefreshLayout? = null
    private var llEmptyState: View? = null
    private var progressBar: View? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_push_inbox, container, false)
        applyHeader()

        repository = NotificationInboxRepository(requireContext())
        adapter = InboxAdapter { item -> onMessageClicked(item) }

        val rv = root.findViewById<RecyclerView>(R.id.rvInbox)
        swipeRefreshLayout = root.findViewById(R.id.swipeRefreshLayout)
        llEmptyState = root.findViewById(R.id.llEmptyState)
        progressBar = root.findViewById(R.id.progressBar)

        // Safe setup for RecyclerView
        rv?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PushInboxFragment.adapter
        }

        swipeRefreshLayout?.setOnRefreshListener {
            loadInbox(showLoading = false)
        }

        loadInbox(showLoading = true)
        return root
    }

    override fun onResume() {
        super.onResume()
        applyHeader()
    }

    private fun applyHeader() {
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, getString(R.string.notifications), "")
    }

    private fun loadInbox(showLoading: Boolean = false) {
        if (showLoading) progressBar?.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = repository.loadInbox()
                val list = response.List ?: emptyList()
                adapter.submit(list)

                llEmptyState?.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                LogUtils.logException(e)
            } finally {
                progressBar?.visibility = View.GONE
                swipeRefreshLayout?.isRefreshing = false
            }
        }
    }

    private fun onMessageClicked(item: InboxMessage) {
        viewLifecycleOwner.lifecycleScope.launch {
            repository.markRead(item.id, status = "2")
            val json = JSONObject().apply {
                put("notifyid", item.id)
                put("id", item.id)
                put("title", item.title)
                put("linkurl", item.deeplinkurl)
                put("deeplinkurl", item.deeplinkurl)
                put("linktype", item.linktype)
                put("message", item.text)
                put("from_push", true)
            }
            DeeplinkHandler.handle(mActivity, json)
            loadInbox(showLoading = false)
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
                .inflate(R.layout.item_inbox_notification, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val context = holder.itemView.context
            val isUnread = item.status != "2"

            holder.tvTitle.text = item.title
            holder.tvMessage.text = item.text
            holder.tvDate.text = item.transdate

            if (isUnread) {
                holder.cardContainer.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.primary_accent_light)
                )
                holder.vUnreadIndicator.visibility = View.VISIBLE
                holder.tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            } else {
                holder.cardContainer.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.card_background)
                )
                holder.vUnreadIndicator.visibility = View.GONE
                holder.tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }

            holder.itemView.setOnClickListener { onClick(item) }
        }

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val cardContainer: MaterialCardView = view.findViewById(R.id.cardContainer)
            val tvTitle: TextView = view.findViewById(R.id.tvTitle)
            val tvMessage: TextView = view.findViewById(R.id.tvMessage)
            val tvDate: TextView = view.findViewById(R.id.tvDate)
            val vUnreadIndicator: View = view.findViewById(R.id.vUnreadIndicator)
        }
    }
}