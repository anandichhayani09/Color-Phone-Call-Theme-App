package com.example.colorphonetheme.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.colorphonetheme.R
import com.example.colorphonetheme.databinding.ItemContactBinding
import com.example.colorphonetheme.model.ContactModel

class ContactAdapter(private val contactList: List<ContactModel>,
                     private val onItemSelected: (ContactModel) -> Unit
                        ) : RecyclerView.Adapter<ContactAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ItemContactBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = contactList.size

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val contact = contactList[position]
        val binding = ItemContactBinding.bind(holder.itemView)
        binding.tvContactName.text = contact.name
        binding.tvContactNumber.text = contact.number
        binding.radioButton.isChecked = contact.isSelected


        binding.radioButton.setOnClickListener {
            contactList.forEach { it.isSelected = false }
            contact.isSelected = true      // Select only current
            notifyDataSetChanged()
            onItemSelected(contact)
        }
    }

}