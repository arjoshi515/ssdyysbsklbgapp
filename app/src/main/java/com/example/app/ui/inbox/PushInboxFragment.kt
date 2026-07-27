package com.example.app.ui.inbox

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.app.BaseFragment
import com.example.app.R
import com.example.app.constants.HeaderTypes

class PushInboxFragment : BaseFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_push_inbox, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ONLYTITLE, getString(R.string.notifications), "")
        val rv = root.findViewById<RecyclerView>(R.id.rvInbox)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val tv = TextView(parent.context).apply {
                    setPadding(32, 32, 32, 32)
                    textSize = 14f
                }
                return object : RecyclerView.ViewHolder(tv) {}
            }

            override fun getItemCount(): Int = 1

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                (holder.itemView as TextView).text = getString(R.string.inbox_empty_placeholder)
            }
        }
        return root
    }
}
