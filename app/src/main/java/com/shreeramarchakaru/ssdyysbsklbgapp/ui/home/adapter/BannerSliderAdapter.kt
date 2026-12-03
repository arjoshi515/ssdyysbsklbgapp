package com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemBannerSlideBinding

class BannerSliderAdapter(
    private val onItemClick: ((HomeBannerItem) -> Unit)? = null
) : RecyclerView.Adapter<BannerSliderAdapter.VH>() {

    private val items = mutableListOf<HomeBannerItem>()

    fun submit(list: List<HomeBannerItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBannerSlideBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        if (items.isEmpty()) return
        val item = items[position]
        holder.bind(item)
        holder.itemView.setOnClickListener { onItemClick?.invoke(item) }
    }

    class VH(private val binding: ItemBannerSlideBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HomeBannerItem) {
            if (item.imageurl.isNotBlank()) {
                Glide.with(binding.ivBanner)
                    .load(item.imageurl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.bg_top_header_gradient)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(binding.ivBanner)
            }
        }
    }
}