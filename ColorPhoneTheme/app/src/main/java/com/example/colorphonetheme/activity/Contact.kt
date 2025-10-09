package com.example.colorphonetheme.activity

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.colorphonetheme.R
import com.example.colorphonetheme.adapter.ContactAdapter
import com.example.colorphonetheme.databinding.ActivityContactBinding
import com.example.colorphonetheme.utils.ContactUtils
import com.example.colorphonetheme.utils.PhoneUtils.normalizePhoneNumber
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

@Suppress("DEPRECATION", "SameParameterValue")
class Contact : AppCompatActivity() {

    private lateinit var binding: ActivityContactBinding
    private lateinit var contactAdapter: ContactAdapter
    private var imagePath: String? = null
    private var isImage: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imagePath = if (intent.getBooleanExtra("is_uri", true)) {
            intent.getStringExtra("image_uri")
        } else {
            intent.getIntExtra("imgRes", -1).toString()
        }
        isImage = intent.getBooleanExtra("is_uri", true)

        addListener()
        setStatusBar(window,true)
        contactData()
    }

    private fun addListener() {
        binding.imgBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }

    }

    private fun contactData() {
        val contactList = ContactUtils.getAllContacts(this)
        contactAdapter = ContactAdapter(contactList.toMutableList()) { selectedContact ->
            saveWallpaperToContact(
                name = selectedContact.name,
                phoneNumber = selectedContact.number,
                imagePath = imagePath ?: "",
                isImage = isImage
            )
            successDialog()
        }
        binding.rvContact.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.rvContact.adapter= contactAdapter
    }

    private fun saveWallpaperToContact(name: String, phoneNumber: String, imagePath: String, isImage: Boolean) {
        val normalizedNumber = normalizePhoneNumber(phoneNumber)
        val sharedPref = getSharedPreferences("ContactWallpapers", MODE_PRIVATE)

        with(sharedPref.edit()) {
            putString("$normalizedNumber-name", name)
            putString("$normalizedNumber-image", imagePath)
            putBoolean("$normalizedNumber-isUri", isImage)
            apply()
        }

        Log.d("Contact", "Saved for $normalizedNumber: Name=$name, ImagePath=$imagePath")
    }

    private fun successDialog(){
        val view = layoutInflater.inflate(R.layout.success_dialog, null)

        val okBtn = view.findViewById<Button>(R.id.btnOk)

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(true)
            .create()

        okBtn.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this,Home::class.java)
            startActivity(intent)
            finish()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }


}