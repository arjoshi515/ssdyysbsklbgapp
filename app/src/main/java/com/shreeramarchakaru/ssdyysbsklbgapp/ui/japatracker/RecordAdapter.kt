package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils

class RecordAdapter(
    private var records: MutableList<Record>,
    private val onItemClick: (Record) -> Unit,
    private val onCallClickWA: (String, String) -> Unit,
    private val onCallClick: (String) -> Unit
) : RecyclerView.Adapter<RecordAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSlotNumber: TextView = view.findViewById(R.id.tvSlotNumber)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
/*        val tvAge: TextView = view.findViewById(R.id.tvAge)
        val tvSlotTime: TextView = view.findViewById(R.id.tvSlotTime)*/
        val tvJapaCount: TextView = view.findViewById(R.id.tvJapaCount)
        val btnCall: ImageView = view.findViewById(R.id.btnCall)
        val btnWhatsapp: ImageView = view.findViewById(R.id.btnWhatsapp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        holder.tvSlotNumber.text = record.slotNumber
        holder.tvName.text = record.name
        holder.tvPhone.text = record.phone
/*        holder.tvAge.text = "Age: ${record.age}"
        holder.tvSlotTime.text = record.slotTime*/
        holder.tvJapaCount.text = holder.itemView.context.getString(
            R.string.japa_total_and_week,
            record.japaCount,
            record.currentWeekJapa
        )
        holder.itemView.setOnClickListener { onItemClick(record) }

        holder.btnWhatsapp.setOnClickListener {
            LogUtils.logE("", "button clicked phoneNo: ${record.phone}")
            onCallClickWA(record.phone ?: "",record.name ?: "")
        }

        holder.btnCall.setOnClickListener {
            LogUtils.logE("", "button clicked phoneNo: ${record.phone}")
            onCallClick(record.phone ?: "")
        }
    }

    override fun getItemCount(): Int = records.size

    fun updateData(newRecords: List<Record>) {
        records = newRecords.toMutableList()
        notifyDataSetChanged()
    }
}
