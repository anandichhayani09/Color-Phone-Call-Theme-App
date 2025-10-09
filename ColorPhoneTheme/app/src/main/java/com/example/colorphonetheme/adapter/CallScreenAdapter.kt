package com.example.colorphonetheme.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.colorphonetheme.databinding.ItemCallScreenBinding
import com.example.colorphonetheme.model.CallScreen

@SuppressLint("NotifyDataSetChanged")
class CallScreenAdapter(private var callScreenList: List<CallScreen>,
                        private val onClick: (CallScreen) -> Unit
                         ) : RecyclerView.Adapter<CallScreenAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCallScreenBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCallScreenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int =  callScreenList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = callScreenList[position]
        holder.binding.imgScreen.setImageResource(item.imgRes)

        holder.binding.animReceive.setAnimation(item.receiveAnim)
        holder.binding.animCut.setAnimation(item.cutAnim)

        holder.binding.animReceive.playAnimation()
        holder.binding.animCut.playAnimation()

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }


    fun updateList(newList: List<CallScreen>) {
        callScreenList = newList
        notifyDataSetChanged()
    }

}