package com.alarmmanager.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alarmmanager.databinding.ItemAlarmBinding
import com.alarmmanager.models.Alarm

class AlarmAdapter(private var alarms: MutableList<Alarm>) :
    RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {

    var onDeleteClick: ((model: Alarm) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val view = ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlarmViewHolder(view)
    }

    override fun getItemCount(): Int = alarms.size

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(position)
    }

    fun updateList(newList: MutableList<Alarm>) {
        alarms = newList
        notifyDataSetChanged()
    }


    inner class AlarmViewHolder(val binding: ItemAlarmBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pos: Int) {
            val model = alarms[pos]

            binding.alarmText.text = "${model.hour}:${String.format("%02d", model.minute)}"

            binding.ivDelete.setOnClickListener {
                onDeleteClick?.invoke(model)
            }

        }

    }
}