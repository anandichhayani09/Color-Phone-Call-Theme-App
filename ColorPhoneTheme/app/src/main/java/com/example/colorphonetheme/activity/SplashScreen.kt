package com.example.colorphonetheme.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.colorphonetheme.databinding.ActivitySplashScreenBinding
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

@SuppressLint("CustomSplashScreen")
class SplashScreen : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding
    private var progressStatus = 0
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startLoadingProgress()
        setStatusBar(window,false)

    }

    private fun startLoadingProgress() {
        progressStatus = 0
        handler.post(object : Runnable {
            @SuppressLint("SetTextI18n")
            override fun run() {
                if (progressStatus <= 100) {
                    binding.progressBar.progress = progressStatus
                    binding.tvLoading.text = "Loading... $progressStatus%"
                    progressStatus += 2
                    handler.postDelayed(this, 35)
                } else {
                    startActivity(Intent(this@SplashScreen, Home::class.java))
                    finish()
                }
            }
        })
    }
}