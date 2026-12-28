package com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter

import android.content.res.ColorStateList
import android.content.res.ColorStateList.*
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemSideMenuBinding

class SideMenuAdapter(
    private val onClick: (SideMenuItem) -> Unit
) : RecyclerView.Adapter<SideMenuAdapter.VH>() {

    private val items = mutableListOf<SideMenuItem>()

    fun submit(list: List<SideMenuItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSideMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    inner class VH(private val binding: ItemSideMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SideMenuItem) {
            binding.tvName.text = item.name
            if (item.imageurl.isNotBlank()) {

/*                binding.ivIcon.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(binding.root.context, R.color.primary_color)
                )*/
                Glide.with(binding.ivIcon)
                    .load(item.imageurl)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(binding.ivIcon)
            }
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
