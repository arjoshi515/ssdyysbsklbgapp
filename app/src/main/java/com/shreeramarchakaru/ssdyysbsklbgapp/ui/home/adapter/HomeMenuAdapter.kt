package com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemHomeMenuBinding

class HomeMenuAdapter(
    private val onClick: (HomeMenuItem) -> Unit
) : RecyclerView.Adapter<HomeMenuAdapter.VH>() {

    private val items = mutableListOf<HomeMenuItem>()

    fun submit(list: List<HomeMenuItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHomeMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    inner class VH(private val binding: ItemHomeMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HomeMenuItem) {
            binding.tvName.text = item.name
            if (item.imageurl.isNotBlank()) {
                Glide.with(binding.ivIcon).load(item.imageurl).into(binding.ivIcon)
            }
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
