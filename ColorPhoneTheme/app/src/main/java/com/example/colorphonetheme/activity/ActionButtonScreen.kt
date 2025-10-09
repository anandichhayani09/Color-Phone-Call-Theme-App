package com.example.colorphonetheme.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.colorphonetheme.R
import com.example.colorphonetheme.databinding.ActivityActionButtonScreenBinding
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

class ActionButtonScreen : AppCompatActivity() {

    private lateinit var binding: ActivityActionButtonScreenBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityActionButtonScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        addListener()
        setStatusBar(window,true)

    }

    private fun addListener() {
        binding.imgBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }

        binding.imgFilter.setOnClickListener {
            addFilter()
        }
    }


    @SuppressLint("InflateParams")
    private fun addFilter() {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.popup_filter, null)

        val popupWindow = PopupWindow(view, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)
        popupWindow.setBackgroundDrawable(ColorDrawable())
        popupWindow.isOutsideTouchable = true
        popupWindow.elevation = 10f

        view.findViewById<TextView>(R.id.tvRandom).setOnClickListener {
            Toast.makeText(this, "Random", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }
        view.findViewById<TextView>(R.id.tvPopular).setOnClickListener {
            Toast.makeText(this, "Popular", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }
        view.findViewById<TextView>(R.id.tvNewest).setOnClickListener {
            Toast.makeText(this, "Newest", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }

        popupWindow.showAsDropDown(binding.imgFilter, 0, 0)
    }

}