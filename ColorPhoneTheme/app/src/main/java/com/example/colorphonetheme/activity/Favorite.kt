package com.example.colorphonetheme.activity

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.colorphonetheme.databinding.ActivityFavoriteBinding
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

class Favorite : AppCompatActivity() {

    private lateinit var binding: ActivityFavoriteBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        addListener()
        setStatusBar(window,true)
    }

    private fun addListener() {
        binding.imgBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }
    }
}