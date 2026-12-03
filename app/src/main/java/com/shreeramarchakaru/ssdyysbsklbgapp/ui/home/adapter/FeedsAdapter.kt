package com.shreeramarchakaru.ssdyysbsklbgapp.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemFeedBinding

class FeedsAdapter(
    private val onImageClick: (FeedItem) -> Unit
) : RecyclerView.Adapter<FeedsAdapter.VH>() {

    private val items = mutableListOf<FeedItem>()

    fun submit(list: List<FeedItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    inner class VH(private val binding: ItemFeedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FeedItem) {
            binding.tvTitle.text = item.title
            binding.tvDesc.text = item.dsec
            if (item.imgurl.isNotBlank()) {
                Glide.with(binding.ivFeed).load(item.imgurl).into(binding.ivFeed)
            }
            binding.root.setOnClickListener(null)
            binding.tvTitle.setOnClickListener(null)
            binding.tvDesc.setOnClickListener(null)
            binding.ivFeed.setOnClickListener { onImageClick(item) }
        }
    }
}
