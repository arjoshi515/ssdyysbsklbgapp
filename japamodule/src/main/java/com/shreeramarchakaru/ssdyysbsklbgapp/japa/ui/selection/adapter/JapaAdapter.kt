package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.ItemJapaBinding

class JapaAdapter(
    private val onJapaClick: (JapaItem) -> Unit
) : ListAdapter<JapaItem, JapaAdapter.JapaViewHolder>(JapaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JapaViewHolder {
        val binding: ItemJapaBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_japa,
            parent,
            false
        )
        return JapaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JapaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class JapaViewHolder(
        private val binding: ItemJapaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(japa: JapaItem) {
            binding.japa = japa
            binding.executePendingBindings()

            // Update UI based on japa status
            when {
                japa.isCompleted -> {
                    binding.tvStatus.text = itemView.context.getString(R.string.completed_with_check)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_completed)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.white))
                    binding.tvContinueHint.text =
                        itemView.context.getString(R.string.tap_to_restart_or_view_history)
                }
                japa.isStarted -> {
                    binding.tvStatus.text = itemView.context.getString(R.string.in_progress)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_in_progress)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.white))
                    binding.tvContinueHint.text = itemView.context.getString(R.string.tap_to_continue)
                }
                else -> {
                    binding.tvStatus.text = itemView.context.getString(R.string.not_started)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_not_started)
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(itemView.context, R.color.text_secondary)
                    )
                    binding.tvContinueHint.text = itemView.context.getString(R.string.tap_to_start)
                }
            }

            // Update progress bar color based on completion
            if (japa.isCompleted) {
                binding.progressBar.progressTintList = ContextCompat.getColorStateList(itemView.context, R.color.accent_color)
            } else {
                binding.progressBar.progressTintList = ContextCompat.getColorStateList(itemView.context, R.color.primary_color)
            }

            binding.root.setOnClickListener {
                onJapaClick(japa)
            }

            binding.tvJapaTracked.visibility =
                if (japa.isJapaTracked) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    class JapaDiffCallback : DiffUtil.ItemCallback<JapaItem>() {
        override fun areItemsTheSame(oldItem: JapaItem, newItem: JapaItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: JapaItem, newItem: JapaItem): Boolean {
            return oldItem == newItem
        }
    }
}