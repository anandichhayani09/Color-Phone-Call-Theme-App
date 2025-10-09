package com.example.colorphonetheme.activity

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.colorphonetheme.databinding.ActivitySettingBinding
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

class Setting : AppCompatActivity() {

    private lateinit var binding: ActivitySettingBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        addListener()
        setStatusBar(window,true)
    }

    private fun addListener() {
        binding.imgBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }
        binding.tvFlash.setOnClickListener {
            Toast.makeText(this, "Flash", Toast.LENGTH_SHORT).show()
        }
        binding.tvPrivacyPolicy.setOnClickListener {
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show()
        }
        binding.tvShare.setOnClickListener {
            Toast.makeText(this, "Share", Toast.LENGTH_SHORT).show()
        }
        binding.tvRateUs.setOnClickListener {
            Toast.makeText(this, "Rate Us", Toast.LENGTH_SHORT).show()
        }
        binding.tvCheckUpdate.setOnClickListener {
            Toast.makeText(this, "Check for Update", Toast.LENGTH_SHORT).show()
        }
    }

}