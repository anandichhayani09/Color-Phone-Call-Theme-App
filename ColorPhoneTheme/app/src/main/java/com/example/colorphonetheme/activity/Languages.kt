package com.example.colorphonetheme.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.colorphonetheme.databinding.ActivityLanguagesBinding

class Languages : AppCompatActivity() {

    private lateinit var binding: ActivityLanguagesBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLanguagesBinding.inflate(layoutInflater)
        setContentView(binding.root)

    }

}