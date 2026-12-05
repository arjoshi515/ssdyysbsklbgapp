package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardMetrics
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.LeaderboardRow
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ItemJapaDashboardLeaderboardBinding

class JapaDashboardLeaderboardAdapter :
    ListAdapter<LeaderboardRow, JapaDashboardLeaderboardAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<LeaderboardRow>() {
        override fun areItemsTheSame(old: LeaderboardRow, new: LeaderboardRow) =
            old.rank == new.rank && old.name == new.name && old.total == new.total

        override fun areContentsTheSame(old: LeaderboardRow, new: LeaderboardRow) = old == new
    }

    class VH(val binding: ItemJapaDashboardLeaderboardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemJapaDashboardLeaderboardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = getItem(position)
        holder.binding.tvRank.text = "#${row.rank}"
        holder.binding.tvName.text = row.name
        holder.binding.tvNameEn.text = row.nameEn
        holder.binding.tvNameEn.visibility =
            if (row.nameEn.isNotBlank() && row.nameEn != row.name) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
        holder.binding.tvArea.text = row.area
        holder.binding.tvTotal.text =
            JapaDashboardMetrics.formatIndianNumber(row.total.toLong())
        holder.binding.progressBar.max = 100
        holder.binding.progressBar.progress =
            (row.progressFraction * 100f).toInt().coerceIn(0, 100)
    }
}