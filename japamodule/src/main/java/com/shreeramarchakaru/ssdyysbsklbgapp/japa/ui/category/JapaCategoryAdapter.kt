package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.category

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory

class JapaCategoryAdapter(
    private val onClick: (JapaCategory) -> Unit
) : ListAdapter<JapaCategory, JapaCategoryAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_japa_category, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tvTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.tvSubtitle)

        fun bind(category: JapaCategory, onClick: (JapaCategory) -> Unit) {
            title.text = category.title
            val sub = category.subtitle
            if (sub.isNullOrBlank()) {
                subtitle.visibility = View.GONE
            } else {
                subtitle.visibility = View.VISIBLE
                subtitle.text = sub
            }
            itemView.setOnClickListener { onClick(category) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<JapaCategory>() {
        override fun areItemsTheSame(oldItem: JapaCategory, newItem: JapaCategory) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: JapaCategory, newItem: JapaCategory) =
            oldItem == newItem
    }
}