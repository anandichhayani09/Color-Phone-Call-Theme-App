package com.example.colorphonetheme.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.colorphonetheme.R
import com.example.colorphonetheme.databinding.ItemCategoryBinding
import com.example.colorphonetheme.model.Category
import java.util.Locale

class CategoryAdapter(private val categoryList: List<Category>,
                        private val onClick: (Category) -> Unit
                    ) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

                        private var selectPosition = 0

    inner class ViewHolder(binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = categoryList.size

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val category = categoryList[position]
        val binding = ItemCategoryBinding.bind(holder.itemView)
        binding.tvCategoryName.text = category.name

        if (selectPosition == position) {
            binding.cdvCategory.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.dark_purple))
            binding.tvCategoryName.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.white))
        }
        else {
            binding.cdvCategory.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.white))
            binding.tvCategoryName.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.dark_purple))

        }

        holder.itemView.setOnClickListener {
            selectPosition = position
            notifyDataSetChanged()

            onClick(category)
        }

    }

}