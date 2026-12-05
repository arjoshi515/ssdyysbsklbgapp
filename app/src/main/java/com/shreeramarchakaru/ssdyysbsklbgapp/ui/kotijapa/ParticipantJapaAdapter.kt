package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemParticipantJapaBinding

class ParticipantJapaAdapter(
    private val onEditWeeks: (ParticipantJapaEntity) -> Unit
) : ListAdapter<ParticipantJapaEntity, ParticipantJapaAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemParticipantJapaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class Holder(
        private val binding: ItemParticipantJapaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ParticipantJapaEntity) {
            binding.tvRegNo.text = item.regNo
            binding.tvName.text = item.name.ifBlank { item.nameEn }
            binding.tvNameEn.text = item.nameEn
            binding.tvMeta.text = listOfNotNull(
                item.area?.takeIf { it.isNotBlank() },
                item.gender?.takeIf { it.isNotBlank() },
                item.age?.let { "Age $it" },
                item.phoneNuEmber?.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            binding.tvTotal.text = item.total.toString()
            binding.btnEditWeeks.setOnClickListener { onEditWeeks(item) }
            binding.root.setOnClickListener { onEditWeeks(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<ParticipantJapaEntity>() {
        override fun areItemsTheSame(
            oldItem: ParticipantJapaEntity,
            newItem: ParticipantJapaEntity
        ): Boolean = oldItem.regNo == newItem.regNo

        override fun areContentsTheSame(
            oldItem: ParticipantJapaEntity,
            newItem: ParticipantJapaEntity
        ): Boolean = oldItem == newItem
    }
}