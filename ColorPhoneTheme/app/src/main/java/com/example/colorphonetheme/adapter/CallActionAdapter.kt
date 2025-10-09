package com.example.colorphonetheme.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.colorphonetheme.databinding.ItemCallActionBinding
import com.example.colorphonetheme.model.CallAction

class CallActionAdapter(
    private val callActionList: List<CallAction>
    ): RecyclerView.Adapter<CallActionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCallActionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCallActionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = callActionList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = callActionList[position]

        holder.binding.animReceive.setAnimation(item.receiveAnimation)
        holder.binding.animCut.setAnimation(item.cutAnimation)

        holder.binding.animReceive.playAnimation()
        holder.binding.animCut.playAnimation()



    }
}